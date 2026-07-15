package com.medical.record.service;

import com.medical.record.entity.UncategorizedSurgeries;
import com.medical.record.dto.CaseCoding;
import java.util.List;

/**
 * 未归档手术服务接口
 */

public interface UncategorizedSurgeriesService {

    /**
     * 根据患者首页序号列表查询未归档手术
     * @param syxhList 患者首页序号列表
     * @return 未归档手术列表
     */
    List<UncategorizedSurgeries> getUncategorizedSurgeries(List<String> syxhList);



}
