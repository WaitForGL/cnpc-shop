package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.dto.UnitOfMeasurementDTO;
import com.cnpc.shop.mdgcode.dto.importparam.UnitOfMeasurementImport;
import com.cnpc.shop.mdgcode.entity.UnitOfMeasurement;
import com.cnpc.shop.mdgcode.mapper.UnitOfMeasurementMapper;
import com.cnpc.shop.mdgcode.query.UnitOfMeasurementQuery;
import com.cnpc.shop.mdgcode.service.UnitOfMeasurementService;
import com.cnpc.shop.mdgcode.util.TreeBuildUtil;
import com.cnpc.shop.mdgcode.vo.UnitOfMeasurementVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 计量单位信息表
 *
 * @author yangmingquan
 * @date 2024-12-26 15:13:45
 */
@Service
public class UnitOfMeasurementServiceImpl extends ServiceImpl<UnitOfMeasurementMapper, UnitOfMeasurement> implements UnitOfMeasurementService {

    private final UnitOfMeasurementMapper unitOfMeasurementMapper;

    public UnitOfMeasurementServiceImpl(UnitOfMeasurementMapper unitOfMeasurementMapper) {
        this.unitOfMeasurementMapper = unitOfMeasurementMapper;
    }

    @Override
    public IPage<UnitOfMeasurementVO> pageList(Page<UnitOfMeasurement> page, UnitOfMeasurementQuery unitOfMeasurementQuery) {
        LambdaQueryWrapper<UnitOfMeasurement> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(ObjectUtil.isNotEmpty(unitOfMeasurementQuery.getUnitOfMeasurement()), UnitOfMeasurement::getUnitOfMeasurement, unitOfMeasurementQuery.getUnitOfMeasurement())
                .like(ObjectUtil.isNotEmpty(unitOfMeasurementQuery.getUnitOfMeasurementDescription()), UnitOfMeasurement::getUnitOfMeasurementDescription, unitOfMeasurementQuery.getUnitOfMeasurementDescription());
        IPage<UnitOfMeasurement> pageList = this.page(page, queryWrapper);
        return pageList.convert(unitOfMeasurement -> {
            UnitOfMeasurementVO unitOfMeasurementVO = new UnitOfMeasurementVO();
            BeanUtil.copyProperties(unitOfMeasurement, unitOfMeasurementVO);
            return unitOfMeasurementVO;
        });
    }

    @Override
    public UnitOfMeasurementVO getUnitById(Long id) {
        UnitOfMeasurement unitOfMeasurement = this.getById(id);
        UnitOfMeasurementVO unitOfMeasurementVO = new UnitOfMeasurementVO();
        BeanUtil.copyProperties(unitOfMeasurement, unitOfMeasurementVO);
        return unitOfMeasurementVO;
    }

    @Override
    public List<UnitOfMeasurementVO> getList(UnitOfMeasurementQuery unitOfMeasurementQuery) {
        return unitOfMeasurementMapper.getList(unitOfMeasurementQuery);
    }

    @Override
    public Boolean saveUnitOfMeasurement(UnitOfMeasurementDTO unitOfMeasurementDTO) {
        //校验是否已经存在
        Integer count = baseMapper.selectCount(Wrappers.<UnitOfMeasurement>lambdaQuery()
                .eq(UnitOfMeasurement::getUnitOfMeasurement, unitOfMeasurementDTO.getUnitOfMeasurement())
                .eq(UnitOfMeasurement::getUnitOfMeasurementDescription, unitOfMeasurementDTO.getUnitOfMeasurementDescription()));
        if (count > 0) {
            throw new ValidateCodeException("数据已存在");
        }
        UnitOfMeasurement unitOfMeasurement = new UnitOfMeasurement();
        BeanUtil.copyProperties(unitOfMeasurementDTO, unitOfMeasurement);
        return this.save(unitOfMeasurement);
    }

    @Override
    public Boolean updateUnitOfMeasurement(UnitOfMeasurementDTO unitOfMeasurementDTO) {
        UnitOfMeasurement unitOfMeasurement = this.getById(unitOfMeasurementDTO.getId());
        if (ObjectUtil.isEmpty(unitOfMeasurement)) {
            throw new ValidateCodeException("数据不存在");
        }
        BeanUtil.copyProperties(unitOfMeasurementDTO, unitOfMeasurement);
        return this.updateById(unitOfMeasurement);
    }

    @Override
    public Boolean removeUnitOfMeasurement(UnitOfMeasurementDTO unitOfMeasurementDTO) {
        Integer count = baseMapper.selectCount(Wrappers.<UnitOfMeasurement>lambdaQuery()
                .eq(UnitOfMeasurement::getId, unitOfMeasurementDTO.getId()));
        if (count == 0) {
            throw new ValidateCodeException("数据不存在");
        }
        return this.removeById(unitOfMeasurementDTO.getId());
    }

    @Override
    public Boolean importUnit(List<UnitOfMeasurementImport> newList) {
        //排除空数据
        newList = newList.stream().filter(i -> ObjectUtil.isNotNull(i.getUnitOfMeasurement()) && ObjectUtil.isNotNull(i.getUnitOfMeasurementDescription())).collect(Collectors.toList());
        if (ObjectUtil.isEmpty(newList)) {
            throw new ValidateCodeException("表头不正确或没有数据");
        }
        //按照计量单位字段合并重复数据
        Map<String, UnitOfMeasurementImport> uniqueMap = newList.stream()
                .collect(Collectors.toMap(UnitOfMeasurementImport::getUnitOfMeasurement,
                        Function.identity(),
                        (existing, replacement) -> existing));
        List<UnitOfMeasurementImport> uniqueNewList = new ArrayList<>(uniqueMap.values());

        List<String> newUnitList = uniqueNewList.stream().map(UnitOfMeasurementImport::getUnitOfMeasurement).collect(Collectors.toList());
        List<UnitOfMeasurement> oldList = baseMapper.selectList(Wrappers.<UnitOfMeasurement>lambdaQuery().in(UnitOfMeasurement::getUnitOfMeasurement, newUnitList));
        List<String> oldUnitList = oldList.stream().map(UnitOfMeasurement::getUnitOfMeasurement).collect(Collectors.toList());
        Set<String> insertUnitSet = TreeBuildUtil.getDifferenceSet(newUnitList, oldUnitList);
        List<UnitOfMeasurement> insertList = uniqueNewList.stream().filter(i -> insertUnitSet.contains(i.getUnitOfMeasurement())).map(i -> {
            UnitOfMeasurement unitOfMeasurement = new UnitOfMeasurement();
            BeanUtil.copyProperties(i, unitOfMeasurement);
            unitOfMeasurement.setDelFlag(0);
            unitOfMeasurement.setRevision(0);
            return unitOfMeasurement;
        }).collect(Collectors.toList());
        unitOfMeasurementMapper.insertBatchSomeColumn(insertList);
        return true;
    }

    @Override
    public List<UnitOfMeasurementVO> getListByName(String description) {
        if(StringUtils.isNotBlank(description)){
            UnitOfMeasurementQuery unitOfMeasurementQuery = new UnitOfMeasurementQuery();
            unitOfMeasurementQuery.setUnitOfMeasurementDescription(description);
            return unitOfMeasurementMapper.getList(unitOfMeasurementQuery);
        }
        return unitOfMeasurementMapper.getListByNumber(new UnitOfMeasurementQuery(), CategoryConstant.DEFAULT_LIST_NUMBER);
    }
}
