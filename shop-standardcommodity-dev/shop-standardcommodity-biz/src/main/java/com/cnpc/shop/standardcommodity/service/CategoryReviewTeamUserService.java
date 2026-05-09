package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamUser;

/**
 * 采购品类审核组用户
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
public interface CategoryReviewTeamUserService extends IService<CategoryReviewTeamUser> {

    void physicalDelByReviewTeamId(Long reviewTeamId);
}
