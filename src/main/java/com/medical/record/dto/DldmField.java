package com.medical.record.dto;

import lombok.Data;

/**
 * DLDM字段对象
 * <p>
 * 出院记录中每个字段的标准化结构，包含DLDM代码标识、节点名称和实际内容
 * 便于前端动态渲染和国际化处理
 * <p>
 * 文档版本：v1.2
 * 最后更新：2026-03-27
 *
 * @author System
 * @version 1.0.0
 */
@Data
public class DldmField {

    /**
     * DLDM代码标识
     * 例如："DLDM.104" 表示住院简要病史
     */
    private String dldm;

    /**
     * 节点名称
     * 例如："住院简要病史"、"辅助检查"等
     */
    private String dldm_name;

    /**
     * 字段实际内容
     * 存储该字段的详细文本内容
     */
    private String content;
}
