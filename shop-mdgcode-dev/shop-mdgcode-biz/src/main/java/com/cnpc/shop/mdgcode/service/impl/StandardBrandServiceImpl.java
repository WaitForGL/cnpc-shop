package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.dto.StandardBrandDTO;
import com.cnpc.shop.mdgcode.dto.importparam.StandardBrandImport;
import com.cnpc.shop.mdgcode.entity.StandardBrand;
import com.cnpc.shop.mdgcode.mapper.StandardBrandMapper;
import com.cnpc.shop.mdgcode.query.StandardBrandExportQuery;
import com.cnpc.shop.mdgcode.query.StandardBrandQuery;
import com.cnpc.shop.mdgcode.service.StandardBrandService;
import com.cnpc.shop.mdgcode.util.TreeBuildUtil;
import com.cnpc.shop.mdgcode.vo.StandardBrandExportVO;
import com.cnpc.shop.mdgcode.vo.StandardBrandVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 标准库品牌编码
 *
 * @author yangmingquan
 * @date 2024-12-28 17:42:47
 */
@Service
@RequiredArgsConstructor
public class StandardBrandServiceImpl extends ServiceImpl<StandardBrandMapper, StandardBrand> implements StandardBrandService {

    private final StandardBrandMapper standardBrandMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean importBrand(List<StandardBrandImport> newList) {
        //排除空数据
        newList = newList.stream().filter(i -> ObjectUtil.isNotNull(i.getBrandCode()) && ObjectUtil.isNotNull(i.getBrandName())).collect(Collectors.toList());
        if (ObjectUtil.isEmpty(newList)) {
            throw new ValidateCodeException("表头不正确或没有数据");
        }
        //按照品牌编码字段合并重复数据
        Map<String, StandardBrandImport> uniqueMap = newList.stream()
                .collect(Collectors.toMap(StandardBrandImport::getBrandCode,
                        Function.identity(),
                        (existing, replacement) -> existing));
        List<StandardBrandImport> uniqueNewList = new ArrayList<>(uniqueMap.values());

        List<String> newBrandCodeList = uniqueNewList.stream().map(StandardBrandImport::getBrandCode).collect(Collectors.toList());
        List<StandardBrand> oldList = standardBrandMapper.selectList(Wrappers.<StandardBrand>lambdaQuery().in(StandardBrand::getBrandCode, newBrandCodeList));
        List<String> oldBrandCodeList = oldList.stream().map(StandardBrand::getBrandCode).collect(Collectors.toList());
        //只更新那些只存在于新列表而已有列表不存在的数据
        Set<String> insertBrandCodeSet = TreeBuildUtil .getDifferenceSet(newBrandCodeList, oldBrandCodeList);
        List<StandardBrand> insertList = uniqueNewList.stream().filter(i -> insertBrandCodeSet.contains(i.getBrandCode())).map(i -> {
            StandardBrand standardBrand = new StandardBrand();
            standardBrand.setBrandCode(i.getBrandCode());
            standardBrand.setBrandName(i.getBrandName());
            standardBrand.setDelFlag(0);
            standardBrand.setRevision(0);
            return standardBrand;
        }).collect(Collectors.toList());
        standardBrandMapper.insertBatchSomeColumn(insertList);
        return true;
    }

    /**
     * 导出品牌编码
     *
     * @param standardBrandExportQuery 要导出的id列表
     */
    @Override
    public List<StandardBrandExportVO> getExportList(StandardBrandExportQuery standardBrandExportQuery) {
        // 如果 orderType 为空，设置默认值为 "1"
        boolean isOrderTypeBlank = CharSequenceUtil.isBlank(standardBrandExportQuery.getOrderType());
        if (isOrderTypeBlank) {
            standardBrandExportQuery.setOrderType("1");
        }
        // 构建查询条件
        boolean hasIds = CollUtil.isNotEmpty(standardBrandExportQuery.getIds());
        boolean isOrderAsc = CharSequenceUtil.isNotBlank(standardBrandExportQuery.getOrderType()) && "1".equals(standardBrandExportQuery.getOrderType());
        boolean isOrderDesc = CharSequenceUtil.isNotBlank(standardBrandExportQuery.getOrderType()) && "2".equals(standardBrandExportQuery.getOrderType());
        //获取品牌数据
        List<StandardBrand> exportList = standardBrandMapper.selectList(Wrappers.<StandardBrand>lambdaQuery()
                .in(hasIds, StandardBrand::getId, standardBrandExportQuery.getIds())
                .like(ObjectUtil.isNotEmpty(standardBrandExportQuery.getBrandCode()), StandardBrand::getBrandCode, standardBrandExportQuery.getBrandCode())
                .like(ObjectUtil.isNotEmpty(standardBrandExportQuery.getBrandName()), StandardBrand::getBrandName, standardBrandExportQuery.getBrandName())
                .orderByAsc(isOrderAsc, StandardBrand::getBrandCode)
                .orderByDesc(isOrderDesc, StandardBrand::getBrandCode)
                .orderByDesc(StandardBrand::getUpdatedTime));
        // 检查查询结果是否为空
        if (CollUtil.isEmpty(exportList)) {
            throw new ValidateCodeException("数据为空请检查后重试");
        }
        // 将 StandardBrand 对象转换为 StandardBrandExportVO 对象
        return exportList.stream()
                .map(i -> {
                    StandardBrandExportVO vo = new StandardBrandExportVO();
                    BeanUtil.copyProperties(i, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<StandardBrandVO> getList(StandardBrandQuery standardBrandQuery) {
        if (ObjectUtil.isEmpty(standardBrandQuery.getBrandCode()) && ObjectUtil.isEmpty(standardBrandQuery.getBrandName())) {
            return standardBrandMapper.getListByNumber(standardBrandQuery, CategoryConstant.DEFAULT_LIST_NUMBER);
        }
        return standardBrandMapper.getList(standardBrandQuery);
    }

    @Override
    public IPage<StandardBrandVO> pageList(Page<StandardBrand> page, StandardBrandQuery standardBrandQuery) {
        if(CharSequenceUtil.isBlank(standardBrandQuery.getOrderType())){
            standardBrandQuery.setOrderType("1");
        }
        LambdaQueryWrapper<StandardBrand> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.like(ObjectUtil.isNotEmpty(standardBrandQuery.getBrandCode()), StandardBrand::getBrandCode, standardBrandQuery.getBrandCode())
                .like(ObjectUtil.isNotEmpty(standardBrandQuery.getBrandName()), StandardBrand::getBrandName, standardBrandQuery.getBrandName())
                .orderByAsc(CharSequenceUtil.isNotBlank(standardBrandQuery.getOrderType())&&"1".equals(standardBrandQuery.getOrderType()), StandardBrand::getBrandCode)
                .orderByDesc(CharSequenceUtil.isNotBlank(standardBrandQuery.getOrderType())&&"2".equals(standardBrandQuery.getOrderType()), StandardBrand::getBrandCode)
                .orderByDesc(StandardBrand::getUpdatedTime);

        IPage<StandardBrand> iPage = standardBrandMapper.selectPage(page, lambdaQueryWrapper);
        return iPage.convert(i -> BeanUtil.copyProperties(i, StandardBrandVO.class));
    }

    @Override
    public StandardBrandVO getStandardBrandById(Long id) {
        StandardBrand standardBrand = standardBrandMapper.selectById(id);
        return BeanUtil.copyProperties(standardBrand, StandardBrandVO.class);
    }

    @Override
    public Boolean saveStandardBrand(StandardBrandDTO standardBrandDTO) {
        //如果要新增的数据已经存在则无法新增
        StandardBrand standardBrand = standardBrandMapper.selectById(standardBrandDTO.getId());
        if (ObjectUtil.isNotEmpty(standardBrand)) {
            throw new ValidateCodeException("数据已存在，无法新增");
        }
        StandardBrand standardBrandNew = BeanUtil.copyProperties(standardBrandDTO, StandardBrand.class);
        standardBrandMapper.insert(standardBrandNew);
        return true;
    }

    @Override
    public Boolean updateStandardBrandById(StandardBrandDTO standardBrandDTO) {
        //如果要修改的数据不存在则报错
        StandardBrand standardBrand = standardBrandMapper.selectById(standardBrandDTO.getId());
        if (ObjectUtil.isEmpty(standardBrand)) {
            throw new ValidateCodeException("数据不存在，无法修改");
        }
        BeanUtil.copyProperties(standardBrandDTO, standardBrand);
        standardBrandMapper.updateById(standardBrand);
        return true;
    }

    @Override
    public List<StandardBrandVO> getListByName(String brandName) {
        if (StringUtils.isNotBlank(brandName)) {
            StandardBrandQuery standardBrandQuery = new StandardBrandQuery();
            standardBrandQuery.setBrandName(brandName);
            return standardBrandMapper.getList(standardBrandQuery);
        }
        return standardBrandMapper.getListByNumber(new StandardBrandQuery(), CategoryConstant.DEFAULT_LIST_NUMBER);
    }
}
