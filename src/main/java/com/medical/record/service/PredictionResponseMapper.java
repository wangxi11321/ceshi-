package com.medical.record.service;

import com.medical.record.dto.PredictionResponse;
import com.medical.record.entity.MedicalRecordPrediction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


/**
 * 预测响应映射器
 * 负责将PredictionResponse对象映射到MedicalRecordPrediction实体
 */
@Component
public class PredictionResponseMapper {

    private static final Logger logger = LoggerFactory.getLogger(PredictionResponseMapper.class);

    /**
     * 将PredictionResponse映射到MedicalRecordPrediction
     * 此方法主要用于处理主要诊断，其他诊断将通过mapOtherDiagnoses方法处理
     * 
     * @param prediction         要映射的预测记录实体
     * @param predictionResponse Python服务返回的预测响应
     * @throws IllegalArgumentException 当没有主要诊断时抛出异常
     */
    public void mapToMedicalRecordPrediction(MedicalRecordPrediction prediction,
            PredictionResponse predictionResponse) {
        
        validatePredictionResponse(predictionResponse, prediction.getSyxh());
        
        try {
            mapMainDiagnosis(prediction, predictionResponse.getMain());
            validateMainDiagnosisCode(prediction);
        } catch (Exception e) {
            logger.error("映射主要诊断失败，syxh: {}, 错误: {}", prediction.getSyxh(), e.getMessage(), e);
            throw new RuntimeException("映射预测响应失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 验证预测响应的有效性
     */
    private void validatePredictionResponse(PredictionResponse response, String syxh) {
        if (response == null) {
            throw new IllegalArgumentException("预测响应为空，syxh: " + syxh);
        }
        
        if (response.getMain() == null) {
            throw new IllegalArgumentException("预测结果中缺少主要诊断，syxh: " + syxh);
        }
    }
    
    /**
     * 映射主要诊断信息
     */
    private void mapMainDiagnosis(MedicalRecordPrediction prediction, 
                                 PredictionResponse.MainDiagnosis mainDiagnosis) {
        // 设置诊断编码和名称
        setDiagnosisCode(prediction, mainDiagnosis.getCode());
        setDiagnosisName(prediction, mainDiagnosis.getName());

        // 设置主要诊断的标识信息
        prediction.setPredictionType(0);
        prediction.setFlag(0);      // 0表示主要诊断
        prediction.setOrd(1);       // 1表示第一顺位
        prediction.setSysFlag(1);   // 系统标识为sys系统
    }
    
    /**
     * 设置诊断编码
     */
    private void setDiagnosisCode(MedicalRecordPrediction prediction, String code) {
        if (hasValidContent(code)) {
            prediction.setCode(code.trim());
        }
    }
    
    /**
     * 设置诊断名称
     */
    private void setDiagnosisName(MedicalRecordPrediction prediction, String name) {
        if (hasValidContent(name)) {
            prediction.setName(name.trim());
        }
    }
    
    /**
     * 验证字符串是否有有效内容
     */
    private boolean hasValidContent(String content) {
        return content != null && !content.trim().isEmpty();
    }
    
    /**
     * 验证主要诊断编码的必要性
     */
    private void validateMainDiagnosisCode(MedicalRecordPrediction prediction) {
        if (!hasValidContent(prediction.getCode())) {
            String errorMsg = "预测结果中缺少诊断编码，syxh: " + prediction.getSyxh();
            logger.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
    }

    /**
     * 将其他诊断映射到多个MedicalRecordPrediction对象
     * 每个其他诊断将创建一个单独的MedicalRecordPrediction对象
     * 
     * @param basePrediction 基础预测记录实体，包含共同信息
     * @param predictionResponse Python服务返回的预测响应
     * @return 其他诊断的MedicalRecordPrediction列表
     */
    public List<MedicalRecordPrediction> mapOtherDiagnoses(MedicalRecordPrediction basePrediction,
            PredictionResponse predictionResponse) {
        
        List<MedicalRecordPrediction> otherDiagnosisPredictions = new ArrayList<>();
        
        if (!hasValidOtherDiagnoses(predictionResponse)) {
            return otherDiagnosisPredictions;
        }
        
        try {
            otherDiagnosisPredictions = processOtherDiagnoses(basePrediction, predictionResponse.getOthers());
        } catch (Exception e) {
            logger.error("映射其他诊断时发生异常，syxh: {}, 错误: {}", 
                    basePrediction.getSyxh(), e.getMessage(), e);
        }
        
        return otherDiagnosisPredictions;
    }
    
    /**
     * 检查是否存在有效的其他诊断
     */
    private boolean hasValidOtherDiagnoses(PredictionResponse response) {
        return response != null && 
               response.getOthers() != null && 
               !response.getOthers().isEmpty();
    }
    
    /**
     * 处理其他诊断列表
     */
    private List<MedicalRecordPrediction> processOtherDiagnoses(MedicalRecordPrediction basePrediction,
                                                               List<PredictionResponse.OtherDiagnosis> otherDiagnoses) {
        List<MedicalRecordPrediction> predictions = new ArrayList<>();
        
        for (int diagnosisIndex = 0; diagnosisIndex < otherDiagnoses.size(); diagnosisIndex++) {
            PredictionResponse.OtherDiagnosis diagnosis = otherDiagnoses.get(diagnosisIndex);
            
            if (isValidDiagnosis(diagnosis)) {
                MedicalRecordPrediction prediction = createOtherDiagnosisPrediction(
                    basePrediction, diagnosis, diagnosisIndex + 1);
                predictions.add(prediction);
            }
        }
        
        return predictions;
    }
    
    /**
     * 验证诊断是否有效
     */
    private boolean isValidDiagnosis(PredictionResponse.OtherDiagnosis diagnosis) {
        return diagnosis != null && hasValidContent(diagnosis.getCode());
    }
    
    /**
     * 创建其他诊断预测对象
     */
    private MedicalRecordPrediction createOtherDiagnosisPrediction(MedicalRecordPrediction basePrediction,
                                                                  PredictionResponse.OtherDiagnosis diagnosis,
                                                                  int orderIndex) {
        MedicalRecordPrediction prediction = cloneBasePrediction(basePrediction);
        
        // 设置诊断信息
        prediction.setCode(diagnosis.getCode().trim());
        setDiagnosisName(prediction, diagnosis.getName());
        
        // 设置其他诊断的标识信息
        prediction.setPredictionType(1);
        prediction.setFlag(1);      // 1表示其他诊断
        prediction.setOrd(orderIndex); // 排序从2开始递增
        prediction.setSysFlag(1);   // 系统标识为sys系统
        
        return prediction;
    }
    
    /**
     * 克隆基础预测对象，复制共同信息
     * 
     * @param basePrediction 基础预测对象
     * @return 克隆的预测对象
     */
    private MedicalRecordPrediction cloneBasePrediction(MedicalRecordPrediction basePrediction) {
        MedicalRecordPrediction clone = new MedicalRecordPrediction();
        
        // 复制基础字段
        clone.setSyxh(basePrediction.getSyxh());
        clone.setBah(basePrediction.getBah());
       // clone.setRawData(basePrediction.getRawData());
        clone.setPredictionStatus(basePrediction.getPredictionStatus());
        clone.setTriggerType(basePrediction.getTriggerType());
        clone.setModelVersion(basePrediction.getModelVersion());
        clone.setApiVersion(basePrediction.getApiVersion());
        clone.setIsReference(basePrediction.getIsReference());
        clone.setReviewStatus(basePrediction.getReviewStatus());
        clone.setCreateTime(basePrediction.getCreateTime());
        clone.setUpdateTime(basePrediction.getUpdateTime());
        clone.setCreateBy(basePrediction.getCreateBy());
        clone.setUpdateBy(basePrediction.getUpdateBy());
        clone.setPredictionDuration(basePrediction.getPredictionDuration());
        // 复制出院日期
        clone.setCyrq(basePrediction.getCyrq());
        
        return clone;
    }
}