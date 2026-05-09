package com.cnpc.shop.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.PositionDTO;
import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.admin.api.query.PositionPageQuery;
import com.cnpc.shop.admin.api.vo.PositionInfoVO;

/**
 * @author shichaochao
 * ClassName:PositionManagementService.java
 * date:2022-12-05 18:39
 * Description: 职位管理服务
 */
public interface PositionManagementService {

    /**
     * 新增
     *
     * @param dto 职位信息
     */
    void save(PositionDTO dto);

    /**
     * 职位信息分页查询
     *
     * @param pageRequest 分页条件
     * @param query       查询过滤条件
     * @return 职位信息列表
     */
    IPage<PositionInfoVO> page(Page<SysPost> pageRequest, PositionPageQuery query);

    /**
     * 修改职位信息
     * @param dto 职位信息
     */
    void update(PositionDTO dto);

    /**
     * 删除职位信息
     * @param id 职位id
     */
    void delete(Long id);
}
