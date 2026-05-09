package com.cnpc.shop.admin.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysInChargeOf;
import com.cnpc.shop.admin.api.query.InChargeOfQuery;
import com.cnpc.shop.admin.api.vo.InChargeOfVO;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author shichaochao
 * ClassName:SysInChargeOfMapper.java
 * date:2022-12-06 17:34
 * Description: 分管领导部门范围mapper
 */
@Mapper
public interface SysInChargeOfMapper extends ShopBaseMapper<SysInChargeOf> {

    /**
     * 分页查询
     *
     * @param page  分页参数
     * @param query 查询过滤条件
     * @return 列表数据
     */
    IPage<InChargeOfVO> page(Page<SysInChargeOf> page, @Param("query") InChargeOfQuery query);
}
