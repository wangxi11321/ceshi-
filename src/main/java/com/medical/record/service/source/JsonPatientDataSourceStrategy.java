package com.medical.record.service.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.record.dto.CaseCoding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * JSON文件数据源策略实现
 * 负责从JSON文件中读取患者数据
 *
 * 设计说明：
 * 1. 单一职责：只负责从JSON文件读取数据，不涉及其他数据源
 * 2. 策略模式实现：实现PatientDataSourceStrategy接口，封装JSON数据访问逻辑
 * 3. 转换逻辑：负责将JSON数据结构转换为CaseCoding领域对象
 * 4. 复用JsonDataLoader：使用现有的JsonDataLoader组件加载JSON数据，避免重复实现
 */
@Component("jsonDataSource")
public class JsonPatientDataSourceStrategy implements PatientDataSourceStrategy {

    private static final Logger log = LoggerFactory.getLogger(JsonPatientDataSourceStrategy.class);
    private static final String SOURCE_TYPE = "json";

    private final JsonDataLoader jsonDataLoader;
    private final ObjectMapper objectMapper;

    @Autowired
    public JsonPatientDataSourceStrategy(JsonDataLoader jsonDataLoader) {
        this.jsonDataLoader = jsonDataLoader;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String getSourceType() {
        return SOURCE_TYPE;
    }

    @Override
    public CaseCoding getPatientBySyxh(String syxh) throws IOException {
        log.info("从JSON文件获取患者信息，syxh: {}", syxh);

        if (!jsonDataLoader.isDataLoaded()) {
            log.error("JSON数据未加载");
            return null;
        }

        JsonNode root = jsonDataLoader.getPatientDataRoot();
        for (JsonNode record : root) {
            if (syxh.equals(getTextValue(record, "PatId"))) {
                return convertToCaseCoding(record);
            }
        }

        log.warn("未找到syxh={}的患者记录", syxh);
        return null;
    }

    @Override
    public List<CaseCoding> searchPatientsByParams(Map<String, String> params) throws IOException {
        return searchPatientsByParams(params, 1, 10);
    }

    @Override
    public List<CaseCoding> searchPatientsByParams(Map<String, String> params, int pageNum, int pageSize) throws IOException {
        log.info("从JSON文件多条件搜索患者，参数: {}, 页码: {}, 页大小: {}", params, pageNum, pageSize);

        if (!jsonDataLoader.isDataLoaded()) {
            log.error("JSON数据未加载");
            return new ArrayList<>();
        }

        JsonNode root = jsonDataLoader.getPatientDataRoot();
        List<CaseCoding> results = new ArrayList<>();

        for (JsonNode record : root) {
            if (matchesSearchParams(record, params)) {
                CaseCoding patient = convertToCaseCoding(record);
                if (patient != null) {
                    results.add(patient);
                }
            }
        }

        log.info("从JSON文件多条件搜索患者，找到 {} 条符合条件的患者记录", results.size());
        if (results.isEmpty()) {
            log.warn("未找到符合条件的患者记录");
            return results;
        }

        // 应用分页
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, results.size());
        if (start >= results.size()) {
            return new ArrayList<>();
        }

        List<CaseCoding> paginatedResults = results.subList(start, end);
        log.info("应用分页后，返回 {} 条患者记录", paginatedResults.size());

        return paginatedResults;
    }

    @Override
    public CaseCoding searchPatients(String keyword) throws IOException {
        log.info("从JSON文件搜索患者，关键字: {}", keyword);

        if (!jsonDataLoader.isDataLoaded()) {
            log.error("JSON数据未加载");
            return null;
        }

        JsonNode root = jsonDataLoader.getPatientDataRoot();
        for (JsonNode record : root) {
            if (matchesKeyword(record, keyword)) {
                return convertToCaseCoding(record);
            }
        }

        log.warn("未找到匹配关键字的患者记录");
        return null;
    }

    @Override
    public CaseCoding getAllPatients() throws IOException {
        log.info("从JSON文件获取所有患者信息");

        if (!jsonDataLoader.isDataLoaded()) {
            log.error("JSON数据未加载");
            return null;
        }

        JsonNode root = jsonDataLoader.getPatientDataRoot();
        CaseCoding result = new CaseCoding();

        for (JsonNode record : root) {
            CaseCoding patient = convertToCaseCoding(record);
            if (patient != null) {
                result.setPatId(patient.getPatId());
                result.setBlh(patient.getBlh());
                break;
            }
        }

        return result;
    }

    @Override
    public List<CaseCoding> getAllPatientsList() throws IOException {
        log.info("从JSON文件获取所有患者列表");

        if (!jsonDataLoader.isDataLoaded()) {
            log.error("JSON数据未加载");
            return new ArrayList<>();
        }

        JsonNode root = jsonDataLoader.getPatientDataRoot();
        List<CaseCoding> patients = new ArrayList<>();

        for (JsonNode record : root) {
            CaseCoding patient = convertToCaseCoding(record);
            if (patient != null) {
                patients.add(patient);
            }
        }

        // 随机返回300条数据
        if (patients.size() > 300) {
            List<CaseCoding> randomPatients = new ArrayList<>(patients);
            Collections.shuffle(randomPatients);
            patients = randomPatients.subList(0, 300);
            log.info("随机选择 {} 条患者记录", patients.size());
        }

        log.info("成功获取 {} 条患者记录", patients.size());
        return patients;
    }

    @Override
    public int countPatientsByParams(Map<String, String> params) throws IOException {
        log.info("从JSON文件统计符合条件的患者总数，参数: {}", params);

        if (!jsonDataLoader.isDataLoaded()) {
            log.error("JSON数据未加载");
            return 0;
        }

        JsonNode root = jsonDataLoader.getPatientDataRoot();
        int count = 0;

        for (JsonNode record : root) {
            if (matchesSearchParams(record, params)) {
                count++;
            }
        }

        log.info("从JSON文件统计符合条件的患者总数: {}", count);
        return count;
    }

    /**
     * 验证记录是否匹配多条件搜索参数
     *
     * @param record JSON记录节点
     * @param params 搜索参数
     * @return 是否匹配
     */
    private boolean matchesSearchParams(JsonNode record, Map<String, String> params) {
        // 首页序号匹配
        if (params.containsKey("syxh") && !params.get("syxh").isEmpty()) {
            if (!params.get("syxh").equals(getTextValue(record, "PatId"))) {
                return false;
            }
        }

        // 病案号匹配
        if (params.containsKey("blh") && !params.get("blh").isEmpty()) {
            if (!params.get("blh").equals(getTextValue(record, "Blh"))) {
                return false;
            }
        }

        // 姓名匹配（支持模糊查询）
        if (params.containsKey("name") && !params.get("name").isEmpty()) {
            String name = getTextValue(record, "Hzxm");
            if (name == null || !name.contains(params.get("name"))) {
                return false;
            }
        }

        // 科室匹配（支持模糊查询，匹配出院科室）
        if (params.containsKey("department") && !params.get("department").isEmpty()) {
            String cyksmc = getTextValue(record, "Cyksmc");
            if (cyksmc == null || !cyksmc.contains(params.get("department"))) {
                return false;
            }
        }



        return true;
    }

    /**
     * 验证记录是否匹配关键字
     *
     * @param record JSON记录节点
     * @param keyword 搜索关键字
     * @return 是否匹配
     */
    private boolean matchesKeyword(JsonNode record, String keyword) {
        String patId = getTextValue(record, "PatId");
        if (patId != null && patId.contains(keyword)) {
            return true;
        }

        String blh = getTextValue(record, "Blh");
        if (blh != null && blh.contains(keyword)) {
            return true;
        }

        String name = getTextValue(record, "Hzxm");
        if (name != null && name.contains(keyword)) {
            return true;
        }

        return false;
    }

    /**
     * 将JSON节点转换为CaseCoding对象
     *
     * @param patientNode 患者JSON节点
     * @return CaseCoding对象，转换失败返回null
     */
    private CaseCoding convertToCaseCoding(JsonNode patientNode) {
        try {
            return objectMapper.treeToValue(patientNode, CaseCoding.class);
        } catch (Exception e) {
            log.error("转换JsonNode到CaseCoding失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 安全获取JSON节点的文本值
     *
     * @param node JSON节点
     * @param fieldName 字段名
     * @return 字段值，不存在或为空返回null
     */
    private String getTextValue(JsonNode node, String fieldName) {
        if (node.has(fieldName) && !node.get(fieldName).isNull()) {
            return node.get(fieldName).asText();
        }
        return null;
    }
}
