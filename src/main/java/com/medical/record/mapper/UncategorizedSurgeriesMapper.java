package com.medical.record.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.medical.record.entity.UncategorizedSurgeries;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;

/**
 * 未归档手术Mapper
 */
@Mapper
@DS("orderDb")
public interface UncategorizedSurgeriesMapper {

    /**
     * 查询未归档手术
     * @param syxhList 患者首页序号列表
     * @return 未归档手术列表
     */
    List<UncategorizedSurgeries> getUncategorizedSurgeries(List<String> syxhList);

}
