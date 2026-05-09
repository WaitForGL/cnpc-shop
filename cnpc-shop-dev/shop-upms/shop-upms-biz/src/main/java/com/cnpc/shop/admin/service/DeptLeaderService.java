package com.cnpc.shop.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.DeptLeaderDTO;
import com.cnpc.shop.admin.api.entity.SysDeptLeader;
import com.cnpc.shop.admin.api.query.DeptLeaderQuery;
import com.cnpc.shop.admin.api.vo.DeptLeaderVO;

/**
 * @author shichaochao
 * ClassName:DeptLeaderService.java
 * date:2022-12-07 15:45
 * Description: 部门领导管理服务
 */
public interface DeptLeaderService {
    /**
     * 新增部门领导部门范围信息
     *
     * @param dto 部门领导部门关系信息
     */
    void save(DeptLeaderDTO dto);

    /**
     * 修改部门领导部门范围信息
     *
     * @param dto 部门领导部门关系信息
     */
    void update(DeptLeaderDTO dto);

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
    IPage<DeptLeaderVO> page(Page<SysDeptLeader> pageRequest, DeptLeaderQuery query);
}
