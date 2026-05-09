package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.standardcommodity.dto.CategoryReviewTeamDTO;
import com.cnpc.shop.standardcommodity.dto.CategoryReviewTeamUserLevelDTO;
import com.cnpc.shop.standardcommodity.dto.CategoryReviewTeamUserDTO;
import com.cnpc.shop.standardcommodity.dto.TeamLevelReviewAuthorityDTO;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeam;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamMdgCat;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamUser;
import com.cnpc.shop.standardcommodity.mapper.CategoryReviewTeamMapper;
import com.cnpc.shop.standardcommodity.service.CategoryReviewTeamMdgCatService;
import com.cnpc.shop.standardcommodity.service.CategoryReviewTeamService;
import com.cnpc.shop.standardcommodity.service.CategoryReviewTeamUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 采购品类审核组
 *
 * @author yangmingquan
 * @date 2025-10-12 12:02:02
 */
@Service
@RequiredArgsConstructor
public class CategoryReviewTeamServiceImpl extends ServiceImpl<CategoryReviewTeamMapper, CategoryReviewTeam> implements CategoryReviewTeamService {

    private final CategoryReviewTeamUserService categoryReviewTeamUserService;
    private final CategoryReviewTeamMdgCatService categoryReviewTeamMdgCatService;
    private final RemoteCategoryService remoteCategoryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveCategoryReviewTeam(CategoryReviewTeamDTO categoryReviewTeamDTO) {
        List<CategoryReviewTeamUserLevelDTO> teamUsersLevel = categoryReviewTeamDTO.getCategoryReviewTeamUsersLevel();
        if (CollectionUtils.isEmpty(teamUsersLevel) || !teamUsersLevel.stream().map(CategoryReviewTeamUserLevelDTO::getReviewLevel).collect(Collectors.toList()).contains(1)) {
            throw new ValidateCodeException("必须选择审核层级为一级的人员！");
        }
        List<CategoryReviewTeamUser> reviewTeamUsers = new ArrayList<>();
        for (CategoryReviewTeamUserLevelDTO teamUsersLevelDTO : teamUsersLevel) {
            List<TeamLevelReviewAuthorityDTO> authorityList = teamUsersLevelDTO.getReviewAuthorityList();
            if (CollectionUtils.isEmpty(authorityList)) {
                throw new ValidateCodeException("权限配置有误！");
            }
            // 权限参数校验
//            boolean b = verificationLevelReviewAuthority(authorityList);
//            if (!b) {
//                throw new ValidateCodeException("权限配置有误！");
//            }
            if (ObjectUtils.isNotEmpty(teamUsersLevelDTO.getReviewLevel()) && !CollectionUtils.isEmpty(teamUsersLevelDTO.getCategoryReviewTeamUserDTOS())) {
                for (CategoryReviewTeamUserDTO reviewTeamUserDTO : teamUsersLevelDTO.getCategoryReviewTeamUserDTOS()) {
                    CategoryReviewTeamUser reviewTeamUser = new CategoryReviewTeamUser();
                    BeanUtils.copyProperties(reviewTeamUserDTO, reviewTeamUser);
                    reviewTeamUser.setReviewLevel(teamUsersLevelDTO.getReviewLevel());
                    // 权限
                    for (TeamLevelReviewAuthorityDTO dto : authorityList) {
                        switch (dto.getButton()) {
                            case "firstPending":
                                reviewTeamUser.setFirstButtonPendingLabel(dto.getLabel());
                                break;
                            case "firstApprove":
                                reviewTeamUser.setFirstButtonApproveLabel(dto.getLabel());
                                break;
                            case "firstRejected":
                                reviewTeamUser.setFirstButtonRejectedLabel(dto.getLabel());
                                break;
                            case "firstReturn":
                                reviewTeamUser.setFirstButtonReturnLabel(dto.getLabel());
                                break;
                            case "secondApprove":
                                reviewTeamUser.setSecondButtonApproveLabel(dto.getLabel());
                                break;
                            case "secondReturn":
                                reviewTeamUser.setSecondButtonReturnLabel(dto.getLabel());
                                break;
                            case "thirdAgree":
                                reviewTeamUser.setThirdButtonAgreeLabel(dto.getLabel());
                                break;
                            case "thirdDisagree":
                                reviewTeamUser.setThirdButtonDisagreeLabel(dto.getLabel());
                                break;
                            default:
                                throw new ValidateCodeException("权限配置有误！");
                        }
                    }
                    reviewTeamUser.setAuthRequiredOpinions(teamUsersLevelDTO.getAuthRequiredOpinions());
                    reviewTeamUsers.add(reviewTeamUser);
                }
            }
        }

        List<CategoryReviewTeamMdgCat> reviewTeamMdgCats = categoryReviewTeamDTO.getCategoryReviewTeamMdgCats();
        categoryReviewTeamDTO.setCreatedFullName(SecurityUtils.getUser().getFullname());
        // 校验名称是否已存在
        if (!StringUtils.hasText(categoryReviewTeamDTO.getTeamName())) {
            throw new ValidateCodeException("审核组名称不能为空！");
        }
        if (CollectionUtils.isEmpty(reviewTeamUsers)) {
            throw new ValidateCodeException("请选择用户！");
        }
        if (CollectionUtils.isEmpty(reviewTeamMdgCats)) {
            throw new ValidateCodeException("请选择A码分类！");
        }
        int count = this.count(Wrappers.<CategoryReviewTeam>lambdaQuery()
                .eq(CategoryReviewTeam::getTeamName, categoryReviewTeamDTO.getTeamName())
                .ne(ObjectUtils.isNotEmpty(categoryReviewTeamDTO.getId()), CategoryReviewTeam::getId, categoryReviewTeamDTO.getId())
        );
        if (count > 0) {
            throw new ValidateCodeException("审核组名称已存在！");
        }
        // 校验人员是否存在
        List<String> userNames = reviewTeamUsers.stream().map(CategoryReviewTeamUser::getUserName).collect(Collectors.toList());
        int userSize = userNames.size();
        userNames = userNames.stream().distinct().collect(Collectors.toList());
        if (userSize != userNames.size()) {
            throw new ValidateCodeException("同一个人员不能配置多次，请调整！");
        }
        List<CategoryReviewTeamUser> failUserList = categoryReviewTeamUserService.list(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .in(CategoryReviewTeamUser::getUserName, userNames)
                .ne(ObjectUtils.isNotEmpty(categoryReviewTeamDTO.getId()), CategoryReviewTeamUser::getReviewTeamId, categoryReviewTeamDTO.getId())
                .select(CategoryReviewTeamUser::getUserName, CategoryReviewTeamUser::getUserFullName)
        );
        if (!CollectionUtils.isEmpty(failUserList)) {
            String msg = failUserList.stream().map(CategoryReviewTeamUser::getUserFullName).collect(Collectors.joining(","));
            throw new ValidateCodeException("以下人员已配置过了，不能重复配置：" + msg);
        }
        // 校验分类是否已存在
        List<String> mdgCodes = reviewTeamMdgCats.stream().map(CategoryReviewTeamMdgCat::getCatCode).distinct().collect(Collectors.toList());
        List<CategoryReviewTeamMdgCat> failTeamMdgCats = categoryReviewTeamMdgCatService.list(Wrappers.<CategoryReviewTeamMdgCat>lambdaQuery()
                .in(CategoryReviewTeamMdgCat::getCatCode, mdgCodes)
                .ne(ObjectUtils.isNotEmpty(categoryReviewTeamDTO.getId()), CategoryReviewTeamMdgCat::getReviewTeamId, categoryReviewTeamDTO.getId())
                .select(CategoryReviewTeamMdgCat::getCatName, CategoryReviewTeamMdgCat::getCatCode)
        );
        if (!CollectionUtils.isEmpty(failTeamMdgCats)) {
            String msg = failTeamMdgCats.stream().map(CategoryReviewTeamMdgCat::getCatName).collect(Collectors.joining(","));
            throw new ValidateCodeException("以下分类已配置过了，不能重复配置：" + msg);
        }
        // 物理删除
        if (ObjectUtils.isNotEmpty(categoryReviewTeamDTO.getId())) {
            categoryReviewTeamUserService.physicalDelByReviewTeamId(categoryReviewTeamDTO.getId());
            categoryReviewTeamMdgCatService.physicalDelByReviewTeamId(categoryReviewTeamDTO.getId());
        }
        CategoryReviewTeam categoryReviewTeam = new CategoryReviewTeam();
        BeanUtils.copyProperties(categoryReviewTeamDTO, categoryReviewTeam);
        this.saveOrUpdate(categoryReviewTeam);
        // 人员处理
        Set<String> existingUserName = new HashSet<>();
        for (CategoryReviewTeamUser reviewTeamUser : reviewTeamUsers) {
            if (existingUserName.contains(reviewTeamUser.getUserName())) {
                continue;
            }
            reviewTeamUser.setReviewTeamId(categoryReviewTeam.getId());
            existingUserName.add(reviewTeamUser.getUserName());
        }
        reviewTeamUsers = reviewTeamUsers.stream().filter(o -> ObjectUtils.isNotEmpty(o.getReviewTeamId())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(reviewTeamUsers)) {
            categoryReviewTeamUserService.saveBatch(reviewTeamUsers);
        }
        // 分类处理
        Set<String> existingCatSet = new HashSet<>();
        for (CategoryReviewTeamMdgCat reviewTeamMdgCat : reviewTeamMdgCats) {
            if (existingCatSet.contains(reviewTeamMdgCat.getCatCode())) {
                continue;
            }
            reviewTeamMdgCat.setReviewTeamId(categoryReviewTeam.getId());
            existingCatSet.add(reviewTeamMdgCat.getCatCode());
        }
        reviewTeamMdgCats = reviewTeamMdgCats.stream().filter(o -> ObjectUtils.isNotEmpty(o.getReviewTeamId())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(reviewTeamMdgCats)) {
            categoryReviewTeamMdgCatService.saveBatch(reviewTeamMdgCats);
        }
        return Boolean.TRUE;
    }

//    /**
//     * 权限参数校验
//     * @param authorityList
//     * @return
//     */
//    private boolean verificationLevelReviewAuthority(List<TeamLevelReviewAuthorityDTO> authorityList) {
//        Set<String> buttonSet = authorityList.stream().map(TeamLevelReviewAuthorityDTO::getButton).collect(Collectors.toSet());
//        if (buttonSet.size() != 4 || !buttonSet.contains("approved") || !buttonSet.contains("returned") || !buttonSet.contains("rejected") || !buttonSet.contains("returnStart")) {
//            return false;
//        }
//        for (TeamLevelReviewAuthorityDTO dto : authorityList) {
////            if (!StringUtils.hasText(dto.getLabel())) {
////                return false;
////            }
//            if (!"0".equals(dto.getVisible()) && !"1".equals(dto.getVisible())) {
//                return false;
//            }
//        }
//        return true;
//    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean del(Long id) {
        categoryReviewTeamUserService.physicalDelByReviewTeamId(id);
        categoryReviewTeamMdgCatService.physicalDelByReviewTeamId(id);
        this.removeById(id);
        return Boolean.TRUE;
    }

    @Override
    public IPage<CategoryReviewTeamDTO> getCategoryReviewTeamPage(Page<CategoryReviewTeam> page, CategoryReviewTeam categoryReviewTeam) {
        Page<CategoryReviewTeam> reviewTeamPage = this.page(page, Wrappers.query(categoryReviewTeam));
        if (CollectionUtils.isEmpty(reviewTeamPage.getRecords())) {
            return reviewTeamPage.convert(o-> {
                CategoryReviewTeamDTO dto = new CategoryReviewTeamDTO();
                BeanUtils.copyProperties(categoryReviewTeam, dto);
                return dto;
            });
        }
        List<Long> ids = reviewTeamPage.getRecords().stream().map(CategoryReviewTeam::getId).collect(Collectors.toList());
        Map<Long, List<CategoryReviewTeamUser>> reviewTeamUserMap = new HashMap<>();
        Map<Long, List<CategoryReviewTeamMdgCat>> reviewTeamMdgCatMap = new HashMap<>();
        List<CategoryReviewTeamUser> categoryReviewTeamUsers = categoryReviewTeamUserService.list(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .in(CategoryReviewTeamUser::getReviewTeamId, ids)
        );
        categoryReviewTeamUsers.forEach(reviewTeamUser -> {
            if (reviewTeamUserMap.containsKey(reviewTeamUser.getReviewTeamId())) {
                reviewTeamUserMap.get(reviewTeamUser.getReviewTeamId()).add(reviewTeamUser);
            } else {
                reviewTeamUserMap.put(reviewTeamUser.getReviewTeamId(), new ArrayList<CategoryReviewTeamUser>(){{add(reviewTeamUser);}});
            }
        });
        List<CategoryReviewTeamMdgCat> categoryReviewTeamMdgCats = categoryReviewTeamMdgCatService.list(Wrappers.<CategoryReviewTeamMdgCat>lambdaQuery()
                .in(CategoryReviewTeamMdgCat::getReviewTeamId, ids)
        );
        categoryReviewTeamMdgCats.forEach(reviewTeamMdgCat -> {
            if (reviewTeamMdgCatMap.containsKey(reviewTeamMdgCat.getReviewTeamId())) {
                reviewTeamMdgCatMap.get(reviewTeamMdgCat.getReviewTeamId()).add(reviewTeamMdgCat);
            } else {
                reviewTeamMdgCatMap.put(reviewTeamMdgCat.getReviewTeamId(), new ArrayList<CategoryReviewTeamMdgCat>(){{add(reviewTeamMdgCat);}});
            }
        });
        return reviewTeamPage.convert(o->{
            CategoryReviewTeamDTO dto = new CategoryReviewTeamDTO();
            BeanUtils.copyProperties(o, dto);
            if (reviewTeamUserMap.containsKey(dto.getId())) {
                List<CategoryReviewTeamUser> reviewTeamUsers = reviewTeamUserMap.get(dto.getId());
                Map<Integer, List<CategoryReviewTeamUserDTO>> userDTOHashMap = new HashMap<>();
                for (CategoryReviewTeamUser teamUser : reviewTeamUsers) {
                    CategoryReviewTeamUserDTO reviewTeamUserDTO = new CategoryReviewTeamUserDTO();
                    BeanUtils.copyProperties(teamUser, reviewTeamUserDTO);
                    if (userDTOHashMap.containsKey(teamUser.getReviewLevel())) {
                        userDTOHashMap.get(teamUser.getReviewLevel()).add(reviewTeamUserDTO);
                    } else {
                        userDTOHashMap.put(teamUser.getReviewLevel(), new ArrayList<CategoryReviewTeamUserDTO>(){{add(reviewTeamUserDTO);}});
                    }
                }

                List<CategoryReviewTeamUserLevelDTO> userLevelDTOS = new ArrayList<>();
                for (Integer level : userDTOHashMap.keySet()) {
                    CategoryReviewTeamUserLevelDTO levelDTO = new CategoryReviewTeamUserLevelDTO();
                    levelDTO.setReviewLevel(level);
                    levelDTO.setCategoryReviewTeamUserDTOS(userDTOHashMap.get(level));
                    if (ObjectUtils.isNotEmpty(levelDTO.getCategoryReviewTeamUserDTOS())) {
                        CategoryReviewTeamUserDTO categoryReviewTeamUserDTO = levelDTO.getCategoryReviewTeamUserDTOS().get(0);
                        levelDTO.setAuthRequiredOpinions(categoryReviewTeamUserDTO.getAuthRequiredOpinions());
                        // 用户构建层级审核权限
                        List<TeamLevelReviewAuthorityDTO> reviewAuthorityList = buildTeamLevelReviewAuthority(categoryReviewTeamUserDTO, level);
                        levelDTO.setReviewAuthorityList(reviewAuthorityList);
                    }
                    userLevelDTOS.add(levelDTO);
                }
                dto.setCategoryReviewTeamUsersLevel(userLevelDTOS);
            }
            if (reviewTeamMdgCatMap.containsKey(dto.getId())) {
                dto.setCategoryReviewTeamMdgCats(reviewTeamMdgCatMap.get(dto.getId()));
            }
            return dto;
        });
    }

    private List<TeamLevelReviewAuthorityDTO> buildTeamLevelReviewAuthority(CategoryReviewTeamUserDTO categoryReviewTeamUserDTO, Integer level) {
        List<TeamLevelReviewAuthorityDTO> resultList = new ArrayList<>();
        switch (level) {
            case 1:
                // 通过(待处理)
                TeamLevelReviewAuthorityDTO firstPending = new TeamLevelReviewAuthorityDTO();
                firstPending.setButton("firstPending");
                firstPending.setLabel(categoryReviewTeamUserDTO.getFirstButtonPendingLabel());
                resultList.add(firstPending);
                // 通过
                TeamLevelReviewAuthorityDTO firstApprove = new TeamLevelReviewAuthorityDTO();
                firstApprove.setButton("firstApprove");
                firstApprove.setLabel(categoryReviewTeamUserDTO.getFirstButtonApproveLabel());
                resultList.add(firstApprove);
                // 拒绝
                TeamLevelReviewAuthorityDTO firstRejected = new TeamLevelReviewAuthorityDTO();
                firstRejected.setButton("firstRejected");
                firstRejected.setLabel(categoryReviewTeamUserDTO.getFirstButtonRejectedLabel());
                resultList.add(firstRejected);
                // 驳回
                TeamLevelReviewAuthorityDTO firstReturn = new TeamLevelReviewAuthorityDTO();
                firstReturn.setButton("firstReturn");
                firstReturn.setLabel(categoryReviewTeamUserDTO.getFirstButtonReturnLabel());
                resultList.add(firstReturn);
                break;
            case 2:
                // 通过
                TeamLevelReviewAuthorityDTO secondApprove = new TeamLevelReviewAuthorityDTO();
                secondApprove.setButton("secondApprove");
                secondApprove.setLabel(categoryReviewTeamUserDTO.getSecondButtonApproveLabel());
                resultList.add(secondApprove);
                // 驳回
                TeamLevelReviewAuthorityDTO secondReturn = new TeamLevelReviewAuthorityDTO();
                secondReturn.setButton("secondReturn");
                secondReturn.setLabel(categoryReviewTeamUserDTO.getSecondButtonReturnLabel());
                resultList.add(secondReturn);
                break;
            case 3:
                // 同意
                TeamLevelReviewAuthorityDTO thirdAgree = new TeamLevelReviewAuthorityDTO();
                thirdAgree.setButton("thirdAgree");
                thirdAgree.setLabel(categoryReviewTeamUserDTO.getThirdButtonAgreeLabel());
                resultList.add(thirdAgree);
                // 不同意
                TeamLevelReviewAuthorityDTO thirdDisagree = new TeamLevelReviewAuthorityDTO();
                thirdDisagree.setButton("thirdDisagree");
                thirdDisagree.setLabel(categoryReviewTeamUserDTO.getThirdButtonDisagreeLabel());
                resultList.add(thirdDisagree);
                break;
        }
        return resultList;
    }

    @Override
    public List<String> queryMdmCodeListByUserName(String userName) {
        List<String> result = new ArrayList<>();
        // 1.查询用户都有哪些组
        List<CategoryReviewTeamUser> list = categoryReviewTeamUserService.list(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .eq(CategoryReviewTeamUser::getUserName, userName)
                .select(CategoryReviewTeamUser::getReviewTeamId)
        );
        if (CollectionUtils.isEmpty(list)) {
            return result;
        }
        List<Long> ids = list.stream().map(CategoryReviewTeamUser::getReviewTeamId).collect(Collectors.toList());
        List<CategoryReviewTeamMdgCat> categoryReviewTeamMdgCats = categoryReviewTeamMdgCatService.list(Wrappers.<CategoryReviewTeamMdgCat>lambdaQuery()
                .in(CategoryReviewTeamMdgCat::getReviewTeamId, ids)
                .select(CategoryReviewTeamMdgCat::getCatCode)
        );
        if (CollectionUtils.isEmpty(categoryReviewTeamMdgCats)) {
            return result;
        }
        List<String> mdgCateCodes = categoryReviewTeamMdgCats.stream().map(CategoryReviewTeamMdgCat::getCatCode).distinct().collect(Collectors.toList());
        return remoteCategoryService.queryLastLevelByCodeList(mdgCateCodes, SecurityConstants.FROM_IN).getData();
    }

    @Override
    public List<String> queryMdgCodeListByUserName(String userName) {
        List<String> result = new ArrayList<>();
        // 1.查询用户都有哪些组
        CategoryReviewTeamUser oneTeamUser = categoryReviewTeamUserService.getOne(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .eq(CategoryReviewTeamUser::getUserName, userName)
                .last("limit 1")
                .select(CategoryReviewTeamUser::getReviewTeamId)
        );
        if (ObjectUtils.isEmpty(oneTeamUser)) {
            return result;
        }
        List<CategoryReviewTeamMdgCat> categoryReviewTeamMdgCats = categoryReviewTeamMdgCatService.list(Wrappers.<CategoryReviewTeamMdgCat>lambdaQuery()
                .eq(CategoryReviewTeamMdgCat::getReviewTeamId, oneTeamUser.getReviewTeamId())
                .select(CategoryReviewTeamMdgCat::getCatCode)
        );
        if (CollectionUtils.isEmpty(categoryReviewTeamMdgCats)) {
            return result;
        }
        List<String> mdgCateCodes = categoryReviewTeamMdgCats.stream().map(CategoryReviewTeamMdgCat::getCatCode).distinct().collect(Collectors.toList());
        return remoteCategoryService.queryLastLevelByMdgCodeList(mdgCateCodes, SecurityConstants.FROM_IN).getData();
    }

    @Override
    public List<String> queryMdgTopCodeListByUserName(String userName) {
        List<String> result = new ArrayList<>();
        // 1.查询用户都有哪些组
        CategoryReviewTeamUser oneTeamUser = categoryReviewTeamUserService.getOne(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .eq(CategoryReviewTeamUser::getUserName, userName)
                .last("limit 1")
                .select(CategoryReviewTeamUser::getReviewTeamId)
        );
        if (ObjectUtils.isEmpty(oneTeamUser)) {
            return result;
        }
        List<CategoryReviewTeamMdgCat> categoryReviewTeamMdgCats = categoryReviewTeamMdgCatService.list(Wrappers.<CategoryReviewTeamMdgCat>lambdaQuery()
                .eq(CategoryReviewTeamMdgCat::getReviewTeamId, oneTeamUser.getReviewTeamId())
                .select(CategoryReviewTeamMdgCat::getCatCode)
        );
        result = categoryReviewTeamMdgCats.stream().map(CategoryReviewTeamMdgCat::getCatCode).distinct().collect(Collectors.toList());
        return result;
    }

    @Override
    public List<String> queryCategoryReviewTeamCatCodes(Long reviewTeamId) {
        List<String> result = new ArrayList<>();
        List<CategoryReviewTeamMdgCat> categoryReviewTeamMdgCats = categoryReviewTeamMdgCatService.list(Wrappers.<CategoryReviewTeamMdgCat>lambdaQuery()
                .isNotNull(CategoryReviewTeamMdgCat::getReviewTeamId)
                .ne(reviewTeamId != 0L, CategoryReviewTeamMdgCat::getReviewTeamId, reviewTeamId)
                .select(CategoryReviewTeamMdgCat::getCatCode)
        );
        if (!CollectionUtils.isEmpty(categoryReviewTeamMdgCats)) {
            result = categoryReviewTeamMdgCats.stream().map(CategoryReviewTeamMdgCat::getCatCode).distinct().collect(Collectors.toList());
        }
        return result;
    }

    @Override
    public CategoryReviewTeamUser getUserReviewAuthority() {
        ShopUser user = SecurityUtils.getUser();
        return categoryReviewTeamUserService.getOne(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .eq(CategoryReviewTeamUser::getUserName, user.getUsername())
                .last("limit 1")
        );
    }

    @Override
    public CategoryReviewTeamUserLevelDTO getUserReviewButtonLabel() {
        CategoryReviewTeamUserLevelDTO result = new CategoryReviewTeamUserLevelDTO();
        List<TeamLevelReviewAuthorityDTO> buttonList = new ArrayList<>();
        result.setReviewAuthorityList(buttonList);
        ShopUser user = SecurityUtils.getUser();
        CategoryReviewTeamUser one = categoryReviewTeamUserService.getOne(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .eq(CategoryReviewTeamUser::getUserName, user.getUsername())
                .last("limit 1")
        );
        if (ObjectUtils.isEmpty(one)) {
            return result;
        }
        result.setAuthRequiredOpinions(one.getAuthRequiredOpinions());
        Integer level = one.getReviewLevel();
        switch (level) {
            case 1:
                buttonList.add(new TeamLevelReviewAuthorityDTO("firstPending", one.getFirstButtonPendingLabel()));
                buttonList.add(new TeamLevelReviewAuthorityDTO("firstApprove", one.getFirstButtonApproveLabel()));
                buttonList.add(new TeamLevelReviewAuthorityDTO("firstRejected", one.getFirstButtonRejectedLabel()));
                buttonList.add(new TeamLevelReviewAuthorityDTO("firstReturn", one.getFirstButtonReturnLabel()));
                break;
            case 2:
                buttonList.add(new TeamLevelReviewAuthorityDTO("secondApprove", one.getSecondButtonApproveLabel()));
                buttonList.add(new TeamLevelReviewAuthorityDTO("secondReturn", one.getSecondButtonReturnLabel()));
                break;
            case 3:
                buttonList.add(new TeamLevelReviewAuthorityDTO("thirdAgree", one.getThirdButtonAgreeLabel()));
                buttonList.add(new TeamLevelReviewAuthorityDTO("thirdDisagree", one.getThirdButtonDisagreeLabel()));
                break;
        }
        return result;
    }

    @Override
    public List<CategoryReviewTeamDTO> getCategoryReviewTeamList(CategoryReviewTeam categoryReviewTeam) {
        List<CategoryReviewTeam> reviewTeamList = this.list( Wrappers.query(categoryReviewTeam));
        if (CollectionUtils.isEmpty(reviewTeamList)) {
            return new ArrayList<>();
        }
        List<Long> ids = reviewTeamList.stream().map(CategoryReviewTeam::getId).collect(Collectors.toList());
        Map<Long, List<CategoryReviewTeamMdgCat>> reviewTeamMdgCatMap = new HashMap<>();
        List<CategoryReviewTeamMdgCat> categoryReviewTeamMdgCats = categoryReviewTeamMdgCatService.list(Wrappers.<CategoryReviewTeamMdgCat>lambdaQuery()
                .in(CategoryReviewTeamMdgCat::getReviewTeamId, ids)
        );
        categoryReviewTeamMdgCats.forEach(reviewTeamMdgCat -> {
            if (reviewTeamMdgCatMap.containsKey(reviewTeamMdgCat.getReviewTeamId())) {
                reviewTeamMdgCatMap.get(reviewTeamMdgCat.getReviewTeamId()).add(reviewTeamMdgCat);
            } else {
                reviewTeamMdgCatMap.put(reviewTeamMdgCat.getReviewTeamId(), new ArrayList<CategoryReviewTeamMdgCat>(){{add(reviewTeamMdgCat);}});
            }
        });
        List<CategoryReviewTeamDTO> result = new ArrayList<>();
        reviewTeamList.forEach(reviewTeam -> {
            CategoryReviewTeamDTO dto = new CategoryReviewTeamDTO();
            BeanUtils.copyProperties(reviewTeam, dto);
            if (reviewTeamMdgCatMap.containsKey(dto.getId())) {
                //设置审核组配置的大类
                List<CategoryReviewTeamMdgCat> simpleCategoryReviewTeamMdgCat = reviewTeamMdgCatMap.get(dto.getId());
                dto.setCategoryReviewTeamMdgCats(simpleCategoryReviewTeamMdgCat);
                String mdgTopCatCodes = simpleCategoryReviewTeamMdgCat.stream().map(CategoryReviewTeamMdgCat::getCatCode).collect(Collectors.joining(","));
                dto.setMdgTopCatCodes(mdgTopCatCodes);
            }
            result.add(dto);
        });
        return result;
    }
}
