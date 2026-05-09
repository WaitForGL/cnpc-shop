package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.purchaseorder.constant.SupplierConstant;
import com.cnpc.shop.purchaseorder.dto.SupplierDTO;
import com.cnpc.shop.purchaseorder.entity.Supplier;
import com.cnpc.shop.purchaseorder.entity.SupplierContact;
import com.cnpc.shop.purchaseorder.mapper.SupplierContactMapper;
import com.cnpc.shop.purchaseorder.mapper.SupplierMapper;
import com.cnpc.shop.purchaseorder.query.SupplierPageQuery;
import com.cnpc.shop.purchaseorder.service.SupplierContactService;
import com.cnpc.shop.purchaseorder.service.SupplierService;
import com.cnpc.shop.purchaseorder.vo.SupplierVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 供应商表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Service
@RequiredArgsConstructor
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    private final SupplierMapper supplierMapper;
    private final SupplierContactMapper supplierContactMapper;
    private final SupplierContactService supplierContactService;
    private final RemoteUserService remoteUserService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveSupplier(SupplierDTO supplierDto) {
        Supplier supplier = new Supplier();
        //属性复制
        BeanUtil.copyProperties(supplierDto, supplier);
        //判断id是否为空
        if (CharSequenceUtil.isNotBlank(supplierDto.getId())) {
            Supplier supplierExist = supplierMapper.selectById(supplierDto.getId());
            if (ObjectUtil.isNull(supplierExist)) {
                throw new ValidateCodeException("当前供应商已被删除");
            }
            //校验名称编码是否重复
            int count = supplierMapper.selectCount(Wrappers.<Supplier>lambdaQuery()
                    .and(w ->
                            w.eq(Supplier::getSupplierCode, supplierDto.getSupplierCode())
                                    .or().eq(Supplier::getSupplierName, supplierDto.getSupplierName())
                    )
                    .ne(Supplier::getId, supplierDto.getId())
            );
            if (count > 0) {
                throw new ValidateCodeException("供应商名称或编码与现有记录重复");
            }
            BeanUtil.copyProperties(supplierDto, supplier);
            supplierMapper.updateById(supplier);
        } else {
            //校验名称编码是否重复
            int count = supplierMapper.selectCount(Wrappers.<Supplier>lambdaQuery()
                    .and(w ->
                            w.eq(Supplier::getSupplierCode, supplierDto.getSupplierCode())
                                    .or().eq(Supplier::getSupplierName, supplierDto.getSupplierName())
                    )
            );
            if (count > 0) {
                throw new ValidateCodeException("供应商名称或编码与现有记录重复");
            }
            supplierMapper.insert(supplier);
        }
        //联系人信息
        //处理联系人信息
        if (ObjectUtil.isNotEmpty(supplierDto.getContactList())) {
            //主要联系人不能超过1个
            long count = supplierDto.getContactList().stream().filter(c -> SupplierConstant.SUPPLIER_CONTACT_PRIMARY.equals(c.getMainFlag())).count();
            if (count > 1) {
                throw new ValidateCodeException("主要联系人不超过一个");
            }
            //删除不在当前新增对象中的司机信息
            List<String> contactIds = supplierDto.getContactList().stream().map(SupplierContact::getId).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toList());
            if (ObjectUtil.isEmpty(contactIds)) {
                supplierContactMapper.delete(Wrappers.<SupplierContact>lambdaQuery().eq(SupplierContact::getSupplierId, supplierDto.getId()));
            } else {
                supplierContactMapper.delete(Wrappers.<SupplierContact>lambdaQuery()
                        .eq(SupplierContact::getSupplierId, supplier.getId())
                        .notIn(SupplierContact::getId, contactIds)
                );
            }
            //处理联系人信息
            supplierDto.getContactList().forEach(c -> {
                c.setSupplierId(supplier.getId());
                c.setSupplierCode(supplier.getSupplierCode());
            });
            supplierContactService.saveOrUpdateBatch(supplierDto.getContactList());
        } else {
            supplierContactMapper.delete(Wrappers.<SupplierContact>lambdaQuery().eq(SupplierContact::getSupplierId, supplier.getId()));
        }
        return true;
    }

    @Override
    public IPage<SupplierVO> getSupplierPage(Page<Supplier> page, SupplierPageQuery query) {
        //分页查询
        Page<Supplier> supplierPage = supplierMapper.selectPage(page, Wrappers.<Supplier>lambdaQuery()
                .like(CharSequenceUtil.isNotBlank(query.getSupplierName()), Supplier::getSupplierName, query.getSupplierName())
                .like(CharSequenceUtil.isNotBlank(query.getSupplierCode()), Supplier::getSupplierCode, query.getSupplierCode())
                .like(CharSequenceUtil.isNotBlank(query.getSupplierType()), Supplier::getSupplierType, query.getSupplierType())
                .orderByDesc(Supplier::getCreatedTime)
        );
        //鉴空
        if (CollUtil.isEmpty(supplierPage.getRecords())) {
            return new Page<SupplierVO>().setCurrent(1).setSize(20);
        }
        //查询关联联系人
        List<SupplierContact> contactList = supplierContactMapper.selectList(Wrappers.<SupplierContact>lambdaQuery()
                .in(SupplierContact::getSupplierId, supplierPage.getRecords().stream().map(Supplier::getId).collect(Collectors.toList()))
        );
        //分组
        Map<String, List<SupplierContact>> groupMap = new HashMap<>(32);
        if (CollUtil.isNotEmpty(contactList)) {
            groupMap = contactList.stream().collect(Collectors.groupingBy(SupplierContact::getSupplierId));
        }
        //创建人名称
        //获取创建人姓名
        String userNames = supplierPage.getRecords().stream().map(Supplier::getCreatedBy).distinct().collect(Collectors.joining(","));
        Map<String, String> sysUserMap = remoteUserService.getUserNames(userNames).getData();
        //遍历组装
        Map<String, List<SupplierContact>> finalGroupMap = groupMap;
        return supplierPage.convert(r -> {
            SupplierVO supplierVO = new SupplierVO();
            BeanUtil.copyProperties(r, supplierVO);
            supplierVO.setContactList(finalGroupMap.get(r.getId()));
            supplierVO.setCreatedByName(sysUserMap.get(r.getCreatedBy()));
            return supplierVO;
        });
    }
}
