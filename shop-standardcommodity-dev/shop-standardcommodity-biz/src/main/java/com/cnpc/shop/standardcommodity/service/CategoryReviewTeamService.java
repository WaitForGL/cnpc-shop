package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.CategoryReviewTeamDTO;
import com.cnpc.shop.standardcommodity.dto.CategoryReviewTeamUserLevelDTO;
import com.cnpc.shop.standardcommodity.dto.TeamLevelReviewAuthorityDTO;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeam;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamUser;

import java.util.List;
import java.util.Map;

/**
 * 采购品类审核组
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
public interface CategoryReviewTeamService extends IService<CategoryReviewTeam> {

    Boolean saveCategoryReviewTeam(CategoryReviewTeamDTO categoryReviewTeamDTO);

    Boolean del(Long id);

    IPage<CategoryReviewTeamDTO> getCategoryReviewTeamPage(Page<CategoryReviewTeam> page, CategoryReviewTeam categoryReviewTeam);

    /**
     * 根据username查询对应的mdm分类CodeList
     * @param userName
     * @return
     */
    List<String> queryMdmCodeListByUserName(String userName);

    /**
     * 根据username查询对应的mdg分类CodeList
     * @param userName
     * @return
     */
    List<String> queryMdgCodeListByUserName(String userName);

    List<String> queryMdgTopCodeListByUserName(String userName);

    List<String> queryCategoryReviewTeamCatCodes(Long reviewTeamId);

    /**
     * 获取当前用户的审核权限
     * @return
     */
    CategoryReviewTeamUser getUserReviewAuthority();

    /**
     * 获取当前用户的按钮文本
     * @return
     */
    CategoryReviewTeamUserLevelDTO getUserReviewButtonLabel();

    List<CategoryReviewTeamDTO> getCategoryReviewTeamList(CategoryReviewTeam categoryReviewTeam);
}
