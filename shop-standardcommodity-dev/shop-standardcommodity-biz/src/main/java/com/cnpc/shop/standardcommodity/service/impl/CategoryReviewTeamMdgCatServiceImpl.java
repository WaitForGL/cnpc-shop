package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamMdgCat;
import com.cnpc.shop.standardcommodity.mapper.CategoryReviewTeamMdgCatMapper;
import com.cnpc.shop.standardcommodity.service.CategoryReviewTeamMdgCatService;
import org.springframework.stereotype.Service;

/**
 * 采购品类审核组-A码分类（大类）
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
@Service
public class CategoryReviewTeamMdgCatServiceImpl extends ServiceImpl<CategoryReviewTeamMdgCatMapper, CategoryReviewTeamMdgCat> implements CategoryReviewTeamMdgCatService {

    @Override
    public void physicalDelByReviewTeamId(Long reviewTeamId) {
        baseMapper.physicalDelByReviewTeamId(reviewTeamId);
    }
}
