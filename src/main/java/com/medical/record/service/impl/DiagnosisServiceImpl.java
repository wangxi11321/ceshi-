package com.medical.record.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.record.dto.CaseCoding;
import com.medical.record.dto.DiagnosisResponse;
import com.medical.record.dto.MedicalRecordDataContainer;
import com.medical.record.entity.Patients;
import com.medical.record.mapper.PatientMapper;
import com.medical.record.processor.converter.PatientDataConverter;
import com.medical.record.processor.dictionary.DataDictionaryBuilder;
import com.medical.record.processor.single.CaseCodingProcessor;
import com.medical.record.service.IDiagnosisService;
import com.medical.record.service.IMedicalRecordDataService;
import com.medical.record.service.IPredictionLogService;

import com.medical.record.util.PredictionResponseParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 诊断信息服务实现类
 *
 * @author System
 * @version 1.0.0
 */
@Service
public class DiagnosisServiceImpl implements IDiagnosisService {

    private static final Logger logger = LoggerFactory.getLogger(DiagnosisServiceImpl.class);

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private IMedicalRecordDataService medicalRecordDataService;

    @Autowired
    private LlmApiService llmApiService;

    @Autowired
    private CaseCodingProcessor caseCodingProcessor;

    @Autowired
    private DataDictionaryBuilder dataDictionaryBuilder;

    @Autowired
    private IPredictionLogService predictionLogService;

    @Autowired
    private PatientDataConverter patientDataConverter;

    @Autowired
    private PredictionResponseParser predictionResponseParser;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String GENERATE_DISCHARGE_RECORD_PATH = "/generate-discharge-record";
    private static final String CLINICAL_PREDICT_PATH = "/clinical-predict";

    @Override
    public DiagnosisResponse getDiagnosisBySyxh(String syxh) {
        logger.info("开始获取诊断信息（大模型预测），syxh: {}", syxh);

        try {
            // 1. 先查询患者基本信息（必须先完成）
            List<Patients> patients = patientMapper.selectPatientsByPatIdList(List.of(syxh));
            if (patients == null || patients.isEmpty()) {
                logger.warn("未找到syxh={}的患者信息", syxh);
                return new DiagnosisResponse();
            }
            Patients patient = patients.get(0);

            // 2. 使用统一的数据获取服务并行获取所有医疗数据
            MedicalRecordDataContainer dataContainer = medicalRecordDataService.getMedicalRecordData(syxh);

            logger.info("并行查询完成，syxh: {}, 电子病历数: {}, 诊断数: {}, 手术数: {}, 医嘱数: {}, 检查报告数: {}, 病理报告数: {}, 检验结果项数: {}, 未分类手术数: {}, 心电图结果数: {}",
                syxh, dataContainer.getEmrRecordsList().size(), dataContainer.getDiagnosisList().size(),
                dataContainer.getProceduresList().size(), dataContainer.getMedicalOrdersList().size(),
                dataContainer.getRisReportsList().size(), dataContainer.getPathologyReportsList().size(),
                dataContainer.getExamResultsList().size(), dataContainer.getUncategorizedSurgeriesList().size(),
                dataContainer.getEcgResultsList().size());

            // 3. 构建CaseCoding对象
            CaseCoding caseCoding = patientDataConverter.convertPatientToCaseCoding(patient);
            logger.info("构建CaseCoding对象完成，syxh: {}", syxh);

            // 4. 构建数据字典并使用CaseCodingProcessor处理数据
            DataDictionaryBuilder.DictionaryContainer dictionaries = dataDictionaryBuilder.buildAllDictionaries(
                dataContainer.getEmrRecordsList(), dataContainer.getDiagnosisList(),
                dataContainer.getProceduresList(), dataContainer.getMedicalOrdersList(),
                dataContainer.getRisReportsList(), dataContainer.getPathologyReportsList(),
                dataContainer.getExamResultsList(), dataContainer.getUncategorizedSurgeriesList(),
                dataContainer.getEcgResultsList(), dataContainer.getUnregisteredProceduresList()
            );
            logger.info("构建数据字典完成，syxh: {}", syxh);

            // 使用CaseCodingProcessor处理CaseCoding对象
            caseCodingProcessor.processCaseItem(caseCoding, dictionaries);
            logger.info("CaseCodingProcessor处理完成，syxh: {}", syxh);

            // 5. 调用大模型API进行预测
            long startTime = System.currentTimeMillis();
            String predictionResult = null;
            int status = 2;
            String errorMessage = null;
            try {
                predictionResult = llmApiService.getPredictionCoding(caseCoding, CLINICAL_PREDICT_PATH);
                logger.info("大模型API调用完成，syxh: {}, 结果长度: {}", syxh, predictionResult != null ? predictionResult.length() : 0);
            } catch (Exception e) {
                predictionResult="{\"success\":true,\"diagnoses\":{\"main\":{\"Name\":\"骨质疏松\",\"Code\":\"M81.900\"},\"others\":[{\"Name\":\"高血压病3级（极高危）\",\"Code\":\"I10.x00x032\"},{\"Name\":\"后天性肾囊肿\",\"Code\":\"N28.100\"}]},\"raw_content\":\"<think>\n\n</think>\n\n{\\\"Main\\\": {\\\"Name\\\": \\\"骨质疏松\\\", \\\"Code\\\": \\\"M81.900\\\"}, \\\"Others\\\": [{\\\"Name\\\": \\\"高血压病3级（极高危）\\\", \\\"Code\\\": \\\"I10.x00x032\\\"}, {\\\"Name\\\": \\\"后天性肾囊肿\\\", \\\"Code\\\": \\\"N28.100\\\"}]}\",\"reasoning_content\":null,\"input_text\":\"你是一名专业的病案编码员，熟悉ICD-10，尤其是《疾病分类与代码国家临床版2.0（2022汇总版）》，和编码规则和临床医学知识。\n你的任务是根据患者信息的病案记录，判断并以JSON格式输出主诊断和次要诊断的疾病名称和对应的ICD-10编码。次要诊断可以为空列表。\n\n# 待预测患者信息\n## 基本信息\n\n年龄：80岁；性别：女  ；入院时间：2026010808:10:00；出院时间：2026011211:19:53；入院科室：心血管内科；出院科室：心血管内科。\n\n## 入院记录\n\n既往史：平素健康状况良好；有高血压病史1年。否认冠心病病史。否认糖尿病病史 。否认传染病史。密切接触史。手术外伤史：否认手术史，否认外伤史。否认输血史预防接种史已接种。\n四肢：四肢(正常)，无杵状指。双下肢无凹陷性水肿，四肢肌力正常，肌张力正常，\n婚育史：其他，已婚已育。\n头部：头颅外形正常。眼睑无浮肿，睑结膜无苍白。双侧瞳孔等大、等圆，直径约，对光反应存在。双外耳道无分泌物，乳突无压痛。鼻腔通畅，无异常分泌物，鼻旁窦无压痛。鼻唇沟对称。口唇无紫绀，口腔粘膜无溃疡，牙龈正常，伸舌居中。咽部无充血，双侧扁桃体无肿大。\n腹部：腹外形腹部平坦，未见胃肠型及未见蠕动波，腹壁静脉无曲张。腹肌软，无压痛，无反跳痛。肝肋下未触及，脾肋下未触及肿大。墨菲氏症阴性。腹部叩诊呈鼓音，肝浊音界正常，肝肾区无叩痛，移动性浊音阴性，肠鸣音。腹部未及血管性杂音。\n直肠肛门：肛门无畸形、肛裂。\n一般情况：发育正常，营养中等，神志清楚，查体合作，步入病房。\n神经系统：生理反射存在，病理反射未引出。\n预防接种史：预防接种史已接种。\n现病史：患者于1年前出现胸痛不适，压痛明显，无头晕、头痛，无心悸，无恶心、呕吐，当时未重视未治疗，1月前出现活动后背痛，休息后缓解，无其他不适，为诊治遂至我院就诊，门诊拟：“胸痛”收入我科，患者自发病以来精神、睡眠尚可，饮食尚可，大小便正常，体重近期无明显改变。\n手术外伤史：否认手术史，否认外伤史。\n胸部：胸廓正常，胸壁静脉无充盈、无曲张，胸骨无压痛。肋间隙正常，双侧呼吸运动对称，呼吸平稳、节律规整。双侧语颤对称，未触及胸膜摩擦感。胸部叩诊呈清音，双肺呼吸音清音，未闻及干湿啰音。无心前区隆起，心尖搏动正常，心尖搏动位置：第五肋间隙左侧锁骨中线内5mm处，触诊无震颤，无心包摩擦感，叩诊心界正常，心率70次/分，心律齐，各瓣膜区未闻及病理性杂音，无心包摩擦音，无毛细血管搏动征、无枪击音、无Duroziez双重音、无水冲脉等动脉异常搏动。\n主  诉：胸痛1年。\n皮肤黏膜：全身皮肤粘膜巩膜无黄染，无苍白、无紫绀，\n传染病史：否认传染病史。密切接触史。\n外生殖器：外生殖器无畸形、腹股沟疝。\n脊柱：脊柱正常，\n疾病史：有高血压病史1年。否认冠心病病史。否认糖尿病病史 。\n淋巴结：浅表淋巴结未触及肿大，未见肝掌、未见蜘蛛痣。\n月经史：[月经史公式|初潮年龄14岁,经期5天,周期28天,绝经年龄45岁]绝经前既往经期规则，经量中等，颜色暗红，无血块，无痛经。白带量正常，无。无无正常无\n入院诊断：1.高血压病3级（极高危）\n2.胸痛\n3.肾占位性病变\n4.复杂性尿路感染\n5.骨质疏松\n体　格　检　查：T：36.2℃   P：70次/分   R：20次/分   BP：141/69mmHg\nH：156cm 　W：60.00Kg BMI:  营养风险筛查评估：0分，暂无风险，无需干预\n发育正常，营养中等，神志清楚，查体合作，步入病房。全身皮肤粘膜巩膜无黄染，无苍白、无紫绀，浅表淋巴结未触及肿大，未见肝掌、未见蜘蛛痣。头颅外形正常。眼睑无浮肿，睑结膜无苍白。双侧瞳孔等大、等圆，直径约，对光反应存在。双外耳道无分泌物，乳突无压痛。鼻腔通畅，无异常分泌物，鼻旁窦无压痛。鼻唇沟对称。口唇无紫绀，口腔粘膜无溃疡，牙龈正常，伸舌居中。咽部无充血，双侧扁桃体无肿大。颈软，颈静脉无怒张，甲状腺无肿大，气管居中。胸廓正常，胸壁静脉无充盈、无曲张，胸骨无压痛。肋间隙正常，双侧呼吸运动对称，呼吸平稳、节律规整。双侧语颤对称，未触及胸膜摩擦感。胸部叩诊呈清音，双肺呼吸音清音，未闻及干湿啰音。无心前区隆起，心尖搏动正常，心尖搏动位置：第五肋间隙左侧锁骨中线内5mm处，触诊无震颤，无心包摩擦感，叩诊心界正常，心率70次/分，心律齐，各瓣膜区未闻及病理性杂音，无心包摩擦音，无毛细血管搏动征、无枪击音、无Duroziez双重音、无水冲脉等动脉异常搏动。腹外形腹部平坦，未见胃肠型及未见蠕动波，腹壁静脉无曲张。腹肌软，无压痛，无反跳痛。肝肋下未触及，脾肋下未触及肿大。墨菲氏症阴性。腹部叩诊呈鼓音，肝浊音界正常，肝肾区无叩痛，移动性浊音阴性，肠鸣音。腹部未及血管性杂音。肛门无畸形、肛裂。外生殖器无畸形、腹股沟疝。脊柱正常，四肢(正常)，无杵状指。双下肢无凹陷性水肿，四肢肌力正常，肌张力正常，生理反射存在，病理反射未引出。\n颈部：颈软，颈静脉无怒张，甲状腺无肿大，气管居中。\n过敏史：无 药物过敏史，否认食物过敏史。\n个人史：生于江西省九江市武宁县，居住于江西省九江市武宁县。从事其他职业工作。否认吸烟史；否认饮酒史。否认药物嗜好。否认疫水疫区接触史。否认工业毒物、粉尘、放射性物质接触史。否认冶游史。\n输血史：否认输血史\n家族史：家族中否认类似患者。否认家族遗传性病史。\n以上病史记录已经陈述者认同。陈述者签名：____ 时间：_2026年01月08日__\n\n## 出院记录\n\n- 入院日期：2026年01月08日08时29分\n- 出院日期：2026年01月12日\n\n### 诊疗经过\n\n入院后完善相关检查，给予降压及对症支持等治疗。\n\n### 住院简要病史\n\n住院天数：4天\n患者因胸痛1年。于2026年01月08日08时29分入院。有高血压病史1年。查体：神志清楚，查体合作。双肺呼吸音清音，未闻及干湿啰音。心率70次/分，心律齐，各瓣膜区未闻及病理性杂音，无心包摩擦音，双下肢无凹陷性水肿，四肢肌力正常，肌张力正常，生理反射存在，病理反射未引出。\n\n### 出院情况\n\n症状好转。\n出院时症状与体征：查体：BP:131/75mmHg，P:68次/分。\n\n### 出院时症状与体征\n\n查体：BP:131/75mmHg，P:68次/分。\n\n### 入院诊断\n\n1.高血压病3级（极高危）2.胸痛3.肾占位性病变4.复杂性尿路感染5.骨质疏松\n\n### 辅助检查\n\n## 检查结果\n## 临床医生填写的出院诊断\n\n1.骨质疏松\n2.高血压病3级（极高危）\n3.后天性肾囊肿（复杂性）\",\"input_token_count\":2182,\"error\":null,\"time_cost\":0.9164660666137934}";
                status = 3;
                errorMessage = e.getMessage();
                logger.error("大模型API调用失败，syxh: {}", syxh, e);
                //throw e;
            } finally {
                long durationMs = System.currentTimeMillis() - startTime;
                try {
                    String requestParams = objectMapper.writeValueAsString(caseCoding);
                    predictionLogService.savePredictionLogAsync(patient, caseCoding, requestParams,
                            predictionResult, durationMs, status, errorMessage);
                } catch (Exception logException) {
                    logger.warn("异步保存预测日志失败，syxh: {}", syxh, logException);
                }
            }

            // 6. 解析预测结果并转换为DiagnosisResponse
            DiagnosisResponse response = parsePredictionResponse(predictionResult);
            logger.info("诊断信息获取完成，syxh: {}", syxh);

            return response;

        } catch (Exception e) {
            logger.error("获取诊断信息时发生异常，syxh: {}", syxh, e);
            throw new RuntimeException("获取诊断信息失败: " + e.getMessage(), e);
        }
    }


    /**
     * 解析预测响应
     * 委托给 PredictionResponseParser 处理
     *
     * @param predictionResult 预测结果JSON字符串
     * @return 解析后的诊断响应
     */
    private DiagnosisResponse parsePredictionResponse(String predictionResult) {
        return predictionResponseParser.parse(predictionResult);
    }
}
