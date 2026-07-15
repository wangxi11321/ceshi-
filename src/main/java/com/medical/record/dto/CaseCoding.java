package com.medical.record.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.medical.record.entity.Diagnoses;
import com.medical.record.entity.ExamResult;
import com.medical.record.entity.EcgResult;
import com.medical.record.entity.Procedures;
import com.medical.record.entity.TempMedicalOrders;
import com.medical.record.entity.UncategorizedSurgeries;

import lombok.Data;

import com.medical.record.entity.RisResults;

import java.util.List;
import java.util.Map;

/**
 * 病例编码DTO类
 * 对应C#版本的CaseCoding类
 * 包含患者基本信息、诊断信息、手术操作、医嘱和检查报告等
 */
@Data
public class CaseCoding {
    /**
     * 患者ID
     */
    @JsonProperty("PatId")
    private String patId;

    /**
     * 病历号
     */
    @JsonProperty("Blh")
    private String blh;

    /**
     * 患者姓名
     */
    @JsonProperty("Hzxm")
    private String name;

    /**
     * 医疗编号
     */
    @JsonProperty("MedicalNum")
    private String medicalNum;

    /**
     * 年龄
     */
    @JsonProperty("Xsnl")
    private String xsnl;

    /**
     * 性别
     */
    @JsonProperty("Sex")
    private String sex;

    /**
     * 入院日期
     */
    @JsonProperty("Ryrq")
    private String ryrq;

    /**
     * 出院时间
     */
    @JsonProperty("OutHospTime")
    private String outHospTime;


    /**
     * 入院科室名称
     */
    @JsonProperty("Ryksmc")
    private String ryksmc;

    /**
     * 出院科室名称
     */
    @JsonProperty("Cyksmc")
    private String cyksmc;


    /**
     * 出院病区名称
     */
    private String bqmc;


    /**
     * 医生代码
     */
    private String ysdm;


    /**
     * 疾病诊断
     */
    @JsonProperty("Diagnoses")
    private Diagnoses diagnoses;

    /**
     * 手术操作列表
     */
    @JsonProperty("Procedures")
    private List<Procedures> procedures;



    /**
     * 住院记录
     */
    @JsonProperty("InHospRecord")
    private Map<String, String> inHospRecord;

    /**
     * 出院记录
     */
    @JsonProperty("OutHospRecord")
    private Map<String, String> outHospRecord;

    /**
     * 手术记录
     */
    @JsonProperty("OperationRecords")
    private Map<String, String> operationRecords;

    /**
     * 转入记录
     */
    @JsonProperty("TransferInRecord")
    private Map<String, String> transferInRecord;

    /**
     * 转出记录
     */
    @JsonProperty("TransferOutRecord")
    private Map<String, String> transferOutRecord;

    /**
     * 有创操作诊疗记录
     */
    @JsonProperty("InvasiveProcedureRecord")
    private Map<String, String> invasiveProcedureRecord;

    /**
     * 会诊申请单：可以不考虑加载进去
     */
    // @JsonProperty("ConsultationApplicationRecord")
    // private Map<String, String> consultationApplicationRecord;

    /**
     * 主任医师查房记录 --全部取出来
     */
    @JsonProperty("ChiefWardRoundRecord")
    private Map<String, String> chiefWardRoundRecord;

    /**
     * 副主任医师查房记录--全部取出来
     */
    @JsonProperty("AssociateChiefWardRoundRecord")
    private Map<String, String> associateChiefWardRoundRecord;

    /**
     * TODO 术前病程
     * 剖宫产记录单
     */
    @JsonProperty("CesareanSectionRecord")
    private Map<String, String> cesareanSectionRecord;

    /**
     * 阴道分娩记录单
     */
    @JsonProperty("VaginalDeliveryRecord")
    private Map<String, String> vaginalDeliveryRecord;

    /**
     * 日间手术24小时入出院记录
     */
    @JsonProperty("DaySurgery24hRecord")
    private Map<String, String> daySurgery24hRecord;

    /**
     * 24小时内入院死亡记录
     */
    @JsonProperty("DeathWithin24hRecord")
    private Map<String, String> deathWithin24hRecord;

    /**
     * 危急值记录
     */
    @JsonProperty("CriticalValueRecord")
    private Map<String, String> criticalValueRecord;

    /**
     * 抢救记录
     */
    @JsonProperty("RescueRecord")
    private Map<String, String> rescueRecord;

    /**
     * 输血记录
     */
    @JsonProperty("BloodTransfusionRecord")
    private Map<String, String> bloodTransfusionRecord;

    /**
     * 临时医嘱列表
     *  TODO 治疗医嘱
     */
    @JsonProperty("TempMedicalOrders")
    private List<TempMedicalOrders> tempMedicalOrders;

    /**
     * 检查报告列表
     */
    @JsonProperty("RisResults")
    private List<RisResults> risResults;

    /**
     * 病理报告列表
     */
    @JsonProperty("PathologyResult")
    private List<RisResults> pathologyResult;

    /**
     * 检验结果（结构化数据，用于大模型分析）
     */
    @JsonProperty("ExamResults")
    //@JsonInclude(JsonInclude.Include.NON_NULL)
    private ExamResultStructure examResults;

    /**
     * 未归档手术列表
     */
    @JsonProperty("UncategorizedSurgeries")
   // @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<UncategorizedSurgeries> uncategorizedSurgeries;

    /**
     * 未登记手术列表
     */
    @JsonProperty("UnregisteredProcedures")
    private List<Procedures> unregisteredProcedures;

    /**
     * 心电图结果列表
     */
    @JsonProperty("EcgResults")
    private List<EcgResult> ecgResults;

}
