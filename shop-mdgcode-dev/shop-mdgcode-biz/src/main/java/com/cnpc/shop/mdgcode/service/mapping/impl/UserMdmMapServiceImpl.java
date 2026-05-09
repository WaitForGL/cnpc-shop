package com.cnpc.shop.mdgcode.service.mapping.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.dto.mapping.UserMdmMapDTO;
import com.cnpc.shop.mdgcode.entity.mapping.UserMdmMap;
import com.cnpc.shop.mdgcode.mapper.MdmCategoryMapper;
import com.cnpc.shop.mdgcode.mapper.mapping.UserMdmMapMapper;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.UserQuery;
import com.cnpc.shop.mdgcode.service.mapping.UserMdmMapService;
import com.cnpc.shop.mdgcode.util.TreeBuildUtil;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.SysUserVO;
import com.cnpc.shop.mdgcode.vo.mapping.UserMdmMapBatchDelVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 电商运营专员与MDM分类映射管理表
 *
 * @author yangmingquan
 * @date 2024-12-26 15:12:20
 */
@Service
@RequiredArgsConstructor
public class UserMdmMapServiceImpl extends ServiceImpl<UserMdmMapMapper, UserMdmMap> implements UserMdmMapService {

    private final RemoteUserService remoteUserService;

    private final UserMdmMapMapper userMdmMapMapper;

    private final MdmCategoryMapper mdmCategoryMapper;


    @Override
    public List<SysUserVO> getUserList(UserQuery userQuery) {
        R<List<SysUser>> allUserListR = remoteUserService.userListByRoleCode(CategoryConstant.ROLE_CODE_REQUEST_SUBMISSION_OFFICER, SecurityConstants.FROM_IN);
        if (ObjectUtil.isEmpty(allUserListR.getData())) {
            return Collections.emptyList();
        }
        List<SysUserVO> allUserVOList = allUserListR.getData().stream().map(s->BeanUtil.copyProperties(s, SysUserVO.class)).collect(Collectors.toList());
        if (ObjectUtil.isEmpty(userQuery.getMdmCatCode())) {
            return allUserVOList;
        }
        List<Integer> userIdList = userMdmMapMapper.selectUserIdList(userQuery);
        if (ObjectUtil.isEmpty(userIdList)) {
            return Collections.emptyList();
        }
        return allUserVOList.stream().filter(sysUserVO -> userIdList.contains(sysUserVO.getUserId())).collect(Collectors.toList());
    }

    @Override
    public List<MdmCategoryTreeVO> getMdmTree(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        List<MdmCategoryTreeVO> categoryList = mdmCategoryMapper.selectMdmCategoryTree();
        if (ObjectUtil.isEmpty(categoryList)) {
            return Collections.emptyList();
        }
        // 第一步：将所有节点以分类编码为键存入Map，方便后续快速查找
        Map<String, MdmCategoryTreeVO> nodes = categoryList.stream().collect(Collectors.toMap(MdmCategoryTreeVO::getCatCode, i -> i));
        List<MdmCategoryTreeVO> result = new ArrayList<>();
        if (ObjectUtil.isEmpty(nodes)) {
            return Collections.emptyList();
        }
        //如果查询条件中的用户信息没有值，那么返回整棵树，否则只返回与第三方分类有对应关系的那些MDM分类
        List<MdmCategoryTreeVO> leafMdmCategoryTreeVOList;
        if (ObjectUtil.isNotEmpty(mdmCategoryTreeQuery.getUserId())) {
            leafMdmCategoryTreeVOList = userMdmMapMapper.filterForMdmTree(mdmCategoryTreeQuery);
            //该列表为要展示的叶子节点的列表
            leafMdmCategoryTreeVOList.forEach(treeVO -> {
                MdmCategoryTreeVO mdmCategoryTree = nodes.get(treeVO.getCatCode());
                if (ObjectUtil.isNotEmpty(mdmCategoryTree)) {
                    BeanUtil.copyProperties(mdmCategoryTree, treeVO);
                }
            });
            TreeBuildUtil.recursionBuildMdmTree(result, leafMdmCategoryTreeVOList, nodes);
        } else {
            result = TreeBuildUtil.buildMdmTreeFromTop(categoryList, nodes);
        }
        return result;
    }

    @Override
    public List<MdmCatVO> getListByUserId(Integer userId) {
        List<UserMdmMap> userMdmMapList = userMdmMapMapper.selectList(Wrappers.<UserMdmMap>lambdaQuery()
                .eq(UserMdmMap::getUserId, userId));
        if (ObjectUtil.isEmpty(userMdmMapList)) {
            return Collections.emptyList();
        }
        return userMdmMapList.stream().map(userMdmMap -> {
            MdmCatVO vo = new MdmCatVO();
            vo.setCatCode(userMdmMap.getMdmCode());
            vo.setCatName(userMdmMap.getMdmName());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Boolean saveMap(UserMdmMapDTO userMdmMapDTO) {
        List<UserMdmMap> oldList = userMdmMapMapper.selectList(Wrappers.<UserMdmMap>lambdaQuery()
                .eq(UserMdmMap::getUserId, userMdmMapDTO.getUserId()));

        List<UserMdmMap> newList = userMdmMapDTO.getUserMdmMapList();

        Set<String> oldMdmCodes = new HashSet<>();
        Set<String> newMdmCodes = new HashSet<>();
        if (ObjectUtil.isNotEmpty(oldList)) {
            oldMdmCodes = oldList.stream().map(UserMdmMap::getMdmCode).collect(Collectors.toSet());
        }
        if (!org.springframework.util.CollectionUtils.isEmpty(newList)) {
            newList.forEach(o-> {
                o.setUserId(userMdmMapDTO.getUserId());
                o.setUsername(userMdmMapDTO.getUsername());
                o.setFullname(userMdmMapDTO.getFullname());
            });
            newMdmCodes = newList.stream().map(UserMdmMap::getMdmCode).collect(Collectors.toSet());
        }
        // 原来不存在的新增
        if (!org.springframework.util.CollectionUtils.isEmpty(newList)) {
            // 差集
            Set<String> insertMdmCodes = getDifferenceSet(newMdmCodes, oldMdmCodes);
            List<UserMdmMap> insertList = new ArrayList<>();
            for (UserMdmMap o : newList) {
                if (insertMdmCodes.contains(o.getMdmCode())) {
                    o.setDelFlag(0);
                    o.setRevision(0);
                    o.setId(null);
                    insertList.add(o);
                }
            }
            // 插入
            if (!org.springframework.util.CollectionUtils.isEmpty(insertList)) {
                userMdmMapMapper.insertBatchSomeColumn(insertList);
            }
        }
        return true;
    }

    @Override
    public Map<Integer, List<UserMdmMap>> getMapByUserIds(List<Integer> userIds) {
        LambdaQueryWrapper<UserMdmMap> queryWrapper = Wrappers.<UserMdmMap>lambdaQuery()
                .in(UserMdmMap::getUserId, userIds);
        List<UserMdmMap> userMdmMapList = userMdmMapMapper.selectList(queryWrapper);
        if (ObjectUtil.isEmpty(userMdmMapList)) {
            return Collections.emptyMap();
        }
        return userMdmMapList.stream().collect(Collectors.groupingBy(UserMdmMap::getUserId));
    }

    @Override
    public Boolean removeBatch(UserMdmMapBatchDelVO userMdmMapBatchDelVO) {
        if (ObjectUtil.isEmpty(userMdmMapBatchDelVO.getUserId())) {
            throw new ValidateCodeException("无法删除，请选择要删除关联的运营管理员");
        }
        if (ObjectUtil.isEmpty(userMdmMapBatchDelVO.getCatCodeList())) {
            throw new ValidateCodeException("无法删除，请先选择要删除的分类");
        }

        return this.remove(Wrappers.<UserMdmMap>lambdaQuery()
                .eq(UserMdmMap::getUserId, userMdmMapBatchDelVO.getUserId())
                .in(UserMdmMap::getMdmCode, userMdmMapBatchDelVO.getCatCodeList()));
    }

    Set<String> getDifferenceSet(Set<String> minuend, Set<String> subtrahend) {
        // 差集
        Set<String> result = new HashSet<>(minuend);
        if (!org.springframework.util.CollectionUtils.isEmpty(subtrahend)) {
            result.removeAll(subtrahend);
        }
        return result;
    }
}
