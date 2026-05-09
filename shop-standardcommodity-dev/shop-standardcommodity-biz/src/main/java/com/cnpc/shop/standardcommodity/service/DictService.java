package com.cnpc.shop.standardcommodity.service;


import java.util.List;
import java.util.Map;

/**
 * 企业电商管理员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
public interface DictService {

    List<String> getLableList(String dictType);

    Map<String,String> getDictMap(String dictType);

    Map<String,String> getDictLabelMap(String dictType);
}
