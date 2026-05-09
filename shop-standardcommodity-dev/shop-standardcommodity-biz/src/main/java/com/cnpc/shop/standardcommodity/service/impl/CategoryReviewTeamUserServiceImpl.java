package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamUser;
import com.cnpc.shop.standardcommodity.mapper.CategoryReviewTeamUserMapper;
import com.cnpc.shop.standardcommodity.service.CategoryReviewTeamUserService;
import org.springframework.stereotype.Service;

/**
 * 采购品类审核组用户
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
@Service
public class CategoryReviewTeamUserServiceImpl extends ServiceImpl<CategoryReviewTeamUserMapper, CategoryReviewTeamUser> implements CategoryReviewTeamUserService {

    @Override
    public void physicalDelByReviewTeamId(Long reviewTeamId) {
        baseMapper.physicalDelByReviewTeamId(reviewTeamId);
    }
}
