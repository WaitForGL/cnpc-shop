package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamMdgCat;

/**
 * 采购品类审核组-A码分类（大类）
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
public interface CategoryReviewTeamMdgCatService extends IService<CategoryReviewTeamMdgCat> {

    void physicalDelByReviewTeamId(Long reviewTeamId);
}
