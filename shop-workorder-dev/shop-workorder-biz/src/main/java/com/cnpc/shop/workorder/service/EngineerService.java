package com.cnpc.shop.workorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.workorder.dto.ResponsibleCategoryConfigDTO;
import com.cnpc.shop.workorder.entity.Engineer;
import com.cnpc.shop.workorder.query.EngineerQuery;
import com.cnpc.shop.workorder.vo.EngineerVO;

import java.util.List;
import java.util.Map;

/**
 * 工程师表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
public interface EngineerService extends IService<Engineer> {


    /**
     * 分页查询
     * @param page      分页对象
     * @param query     查询条件
     * @return          工程师分页
     */
    IPage<EngineerVO> getEngineerPage(Page<Engineer> page, EngineerQuery query);

    /**
     * 配置工程师负责类别
     * @param responsibleCategoryConfigDTO      配置工程师负责类别
     * @return                                  Boolean
     */
    Boolean responsibleCategoryConfig(ResponsibleCategoryConfigDTO responsibleCategoryConfigDTO);


    /**
     * 查询客服列表
     * @param workOrderCategoryId 分类id
     * @return
     */
    List<EngineerVO> getEngineerList(String workOrderCategoryId);

    /**
     * 根据用户名查询客服名称
     * @param userName 用户名
     * @return 客服名称
     */
    String getCustomerServiceNameByUserName(String userName);

    /**
     * 根据用户名列表查询对应的客服名称
     * @param userNames 用户名列表
     * @return 对应map
     */
    Map<String, String> getCustomerServiceNamesByUserNames(List<String> userNames);
}
