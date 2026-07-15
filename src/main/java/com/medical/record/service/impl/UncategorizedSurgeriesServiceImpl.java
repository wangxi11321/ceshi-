package com.medical.record.service.impl;

import com.medical.record.entity.UncategorizedSurgeries;
import com.medical.record.mapper.UncategorizedSurgeriesMapper;
import com.medical.record.service.UncategorizedSurgeriesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 未归档手术服务实现类
 */
@Service
public class UncategorizedSurgeriesServiceImpl implements UncategorizedSurgeriesService {

    @Autowired
    private UncategorizedSurgeriesMapper uncategorizedSurgeriesMapper;

    /**
     * 根据患者首页序号列表查询未归档手术
     * @param syxhList 患者首页序号列表
     * @return 未归档手术列表
     */
    @Override
    public List<UncategorizedSurgeries> getUncategorizedSurgeries(List<String> syxhList) {
        if (CollectionUtils.isEmpty(syxhList)) {
            return new ArrayList<>();
        }
        try {
            return uncategorizedSurgeriesMapper.getUncategorizedSurgeries(syxhList);
        } catch (Exception e) {
            // 记录异常并重新抛出
            throw new RuntimeException("查询未归档手术失败", e);
        }
    }

}
