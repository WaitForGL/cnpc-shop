package com.cnpc.shop.admin.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysDeptLeader;
import com.cnpc.shop.admin.api.query.DeptLeaderQuery;
import com.cnpc.shop.admin.api.vo.DeptLeaderVO;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author shichaochao
 * ClassName:SysDeptLeaderMapper.java
 * date:2022-12-07 15:47
 * Description: 部门领导部门范围mapper
 */
@Mapper
public interface SysDeptLeaderMapper extends ShopBaseMapper<SysDeptLeader> {

    /**
     * 分页查询
     *
     * @param page  分页参数
     * @param query 查询过滤条件
     * @return 列表数据
     */
    IPage<DeptLeaderVO> page(Page<SysDeptLeader> page, @Param("query") DeptLeaderQuery query);
}
