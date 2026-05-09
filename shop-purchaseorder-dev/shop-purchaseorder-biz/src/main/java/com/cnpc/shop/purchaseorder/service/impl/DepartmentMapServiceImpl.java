package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.purchaseorder.dto.DepartmentMapDTO;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import com.cnpc.shop.purchaseorder.mapper.DepartmentMapMapper;
import com.cnpc.shop.purchaseorder.service.DepartmentMapService;
import com.cnpc.shop.purchaseorder.vo.DepartmentMapVO;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 部门与编号关联表
 *
 * @author yangmingquan
 * @date 2025-05-23 14:00:11
 */
@Service
@AllArgsConstructor
public class DepartmentMapServiceImpl extends ServiceImpl<DepartmentMapMapper, DepartmentMap> implements DepartmentMapService {

    private final DepartmentMapMapper departmentMapMapper;
    private final RemoteUserService remoteUserService;
    private final RemoteDeptService remoteDeptService;

    @Override
    public IPage<DepartmentMapVO> pageList(Page<DepartmentMap> page, DepartmentMap query) {
        if (ObjectUtil.isEmpty(query.getDepartmentId())) {
            throw  new ValidateCodeException("请选择部门");
        }

        IPage<DepartmentMap> departmentMapPage = departmentMapMapper.selectPage(page, Wrappers.<DepartmentMap>lambdaQuery()
                .eq(DepartmentMap::getDepartmentId, query.getDepartmentId())
                .like(ObjectUtil.isNotEmpty(query.getRelatedCode()), DepartmentMap::getRelatedCode, query.getRelatedCode())
                .like(ObjectUtil.isNotEmpty(query.getRelatedName()), DepartmentMap::getRelatedName, query.getRelatedName())
                .like(ObjectUtil.isNotEmpty(query.getDeptAbbreviationName()), DepartmentMap::getDeptAbbreviationName, query.getDeptAbbreviationName())
                .like(ObjectUtil.isNotEmpty(query.getType()), DepartmentMap::getType, query.getType()));

        //获取创建人姓名
        String userNames = departmentMapPage.getRecords().stream().map(DepartmentMap::getCreatedBy).distinct().collect(Collectors.joining(","));
        Map<String, String> sysUserMap = remoteUserService.getUserNames(userNames).getData();

        return departmentMapPage.convert(departmentMap -> {
            DepartmentMapVO departmentMapVO = new DepartmentMapVO();
            BeanUtils.copyProperties(departmentMap, departmentMapVO);
            departmentMapVO.setCreatedByName(sysUserMap.get(departmentMapVO.getCreatedBy()));
            return departmentMapVO;
        });
    }

    @Override
    public DepartmentMapVO getMapById(Long id) {
        DepartmentMap departmentMap = departmentMapMapper.selectById(id);
        if (ObjectUtil.isNotEmpty(departmentMap)) {
            DepartmentMapVO departmentMapVO = new DepartmentMapVO();
            BeanUtils.copyProperties(departmentMap, departmentMapVO);
            Map<String, SysUser> sysUserMap = remoteUserService.listUserByUserNumber(departmentMapVO.getCreatedBy(), SecurityConstants.FROM_IN).getData();
            SysUser sysUser = sysUserMap.get(departmentMapVO.getCreatedBy());
            if (ObjectUtil.isNotNull(sysUser)) {
                departmentMapVO.setCreatedByName(sysUser.getFullname());
            }
            return departmentMapVO;
        } else {
            return new DepartmentMapVO();
        }
    }

    @Override
    public Boolean saveMap(DepartmentMapDTO departmentMapDTO) {
        if(ObjectUtil.isEmpty(departmentMapDTO.getDepartmentId())){
            throw new ValidateCodeException("必须关联组织架构部门！");
        }
        //处理关联组织架构名称与简称
        dealRelatedDeptName(departmentMapDTO);
        DepartmentMap departmentMap = new DepartmentMap();
        BeanUtils.copyProperties(departmentMapDTO, departmentMap);
        departmentMapMapper.insert(departmentMap);
        return true;
    }

    private void dealRelatedDeptName(DepartmentMapDTO departmentMapDTO) {
        SysDept sysDept = remoteDeptService.getDeptById(departmentMapDTO.getDepartmentId(), SecurityConstants.FROM_IN).getData();
        if(ObjectUtil.isNotNull(sysDept)){
            departmentMapDTO.setDepartmentName(sysDept.getName());
            departmentMapDTO.setDeptAbbreviationName(sysDept.getDeptAbbreviationName());
        }
    }

    @Override
    public Boolean updateDepartmentMap(DepartmentMapDTO departmentMapDTO) {
        DepartmentMap departmentMap = departmentMapMapper.selectById(departmentMapDTO.getId());
        if (ObjectUtil.isEmpty(departmentMap)) {
            throw new ValidateCodeException("没有待更新的数据");
        }
        if(ObjectUtil.isEmpty(departmentMapDTO.getDepartmentId())){
            throw new ValidateCodeException("必须关联组织架构部门！");
        }
        //处理关联组织架构名称与简称
        dealRelatedDeptName(departmentMapDTO);
        DepartmentMap updateDepartmentMap = new DepartmentMap();
        BeanUtils.copyProperties(departmentMapDTO, updateDepartmentMap);
        departmentMapMapper.updateById(updateDepartmentMap);
        return true;
    }

    /**
     * 获取地区公司信息(云梦泽)
     *
     * @return 地区公司信息列表
     */
    @Override
    public List<DepartmentMap> getDepartmentMapList(List<Integer> deptIds) {
        List<DepartmentMap> departmentMapList = departmentMapMapper.selectList(Wrappers.lambdaQuery(DepartmentMap.class)
                .eq(DepartmentMap::getType, "2")
                .in(CollectionUtil.isNotEmpty(deptIds), DepartmentMap::getDepartmentId, deptIds));
        if(CollectionUtils.isEmpty(departmentMapList)){
            return new ArrayList<>();
        }
        //按地区公司编码去重
        departmentMapList = departmentMapList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(DepartmentMap::getRelatedCode))), ArrayList::new));
        return departmentMapList;
    }
}
