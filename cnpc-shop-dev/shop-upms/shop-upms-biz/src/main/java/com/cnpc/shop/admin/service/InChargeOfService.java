package com.cnpc.shop.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.InChargeOfDTO;
import com.cnpc.shop.admin.api.entity.SysInChargeOf;
import com.cnpc.shop.admin.api.query.InChargeOfQuery;
import com.cnpc.shop.admin.api.vo.InChargeOfVO;

/**
 * @author shichaochao
 * ClassName:InChargeOfService.java
 * date:2022-12-06 17:05
 * Description: 分管领导管理服务
 */
public interface InChargeOfService {
    /**
     * 新增分管领导部门范围信息
     *
     * @param dto 分管领导部门关系信息
     */
    void save(InChargeOfDTO dto);

    /**
     * 修改分管领导部门范围信息
     *
     * @param dto 分管领导部门关系信息
     */
    void update(InChargeOfDTO dto);

    /**
     * 删除
     *
     * @param userId 用户id
     */
    void delete(Long userId);

    /**
     * 分页查询
     *
     * @param pageRequest 分页参数
     * @param query       查询过滤条件
     * @return 列表数据
     */
    IPage<InChargeOfVO> page(Page<SysInChargeOf> pageRequest, InChargeOfQuery query);
}
