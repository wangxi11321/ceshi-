package com.medical.record.dto;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 检验结果结构化数据模型
 * 
 * 用于存储和传递患者的检验结果信息，采用层级结构：
 * ExamResultStructure → ExamProject → ExamItem
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class ExamResultStructure implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 检验项目列表
     * 每个元素代表一个检验项目（如血常规、生化等）
     */
    private List<ExamProject> ExamResults;

    /**
     * 检验项目
     * 表示一个具体的检验项目，包含该项目下的所有检验指标
     */
    @Data
    public static class ExamProject implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 审核日期
         * 检验报告的审核时间，格式通常为 yyyy-MM-dd HH:mm:ss
         */
        private String approveDate;

        /**
         * 项目名称
         * 检验项目的中文名称，如"血常规"、"肝功能"等
         */
        private String projectName;

        /**
         * 检验指标列表
         * 该项目下的具体检验指标集合
         */
        private List<ExamItem> examItems;
    }

    /**
     * 检验指标项
     * 表示检验项目中的一个具体指标
     */
    @Data
    public static class ExamItem implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 指标中文名
         * 检验指标的中文名称，如"白细胞计数"、"血红蛋白"等
         */
        private String itemCName;

        /**
         * 指标英文名
         * 检验指标的英文名称
         */
        private String itemEName;

        /**
         * 单位
         * 检验结果的计量单位，如"×10^9/L"、"g/L"等
         */
        private String itemUnit;

        /**
         * 检验结果值
         * 指标的实际测量结果，可能包含数值和单位
         */
        private String examResult;

        /**
         * 参考范围
         * 该指标的正常参考值范围，如"4.0-10.0"
         */
        private String referPrint;

        /**
         * 异常标志
         * 标记结果是否异常，常见值：↑（偏高）、↓（偏低）、阳性等
         */
        private String valueFlag;
    }
}
