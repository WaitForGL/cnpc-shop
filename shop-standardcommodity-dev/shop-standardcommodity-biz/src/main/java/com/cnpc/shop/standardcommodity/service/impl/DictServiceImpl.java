package com.cnpc.shop.standardcommodity.service.impl;

import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.standardcommodity.service.DictService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 获取用户角色
 *
 * @author yangmingquan
 * @date 2025-06-10 16:27:50
 */
@Service
@AllArgsConstructor
public class DictServiceImpl implements DictService {

    private final RemoteDictService remoteDictService;

    @Override
    public List<String> getLableList(String dictType) {
        //查询下架原因字典
        List<SysDictItem> dictItems = remoteDictService.getDictByTypeFromIn(dictType, SecurityConstants.FROM_IN).getData();
        return dictItems.stream().map(SysDictItem::getLabel).collect(Collectors.toList());
    }

    @Override
    public Map<String,String> getDictMap(String dictType) {
        //查询下架原因字典
        List<SysDictItem> dictItems = remoteDictService.getDictByTypeFromIn(dictType, SecurityConstants.FROM_IN).getData();
        return  dictItems.stream().collect(Collectors.toMap(SysDictItem::getValue, SysDictItem::getLabel));
    }

    @Override
    public Map<String,String> getDictLabelMap(String dictType) {
        //查询下架原因字典
        List<SysDictItem> dictItems = remoteDictService.getDictByTypeFromIn(dictType, SecurityConstants.FROM_IN).getData();
        return  dictItems.stream().collect(Collectors.toMap(SysDictItem::getLabel,SysDictItem::getValue));
    }

}
