package com.cnpc.shop.purchaseorder.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.OverduePurchaseEditLog;
import com.cnpc.shop.purchaseorder.mapper.OverduePurchaseEditLogMapper;
import com.cnpc.shop.purchaseorder.query.overdueeditlog.OverduePurchaseEditLogQuery;
import com.cnpc.shop.purchaseorder.service.OverduePurchaseEditLogService;
import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 超时订单超时原因修改记录
 *
 * @author yangmingquan
 * @date 2025-07-10 15:23:32
 */
@Service
@AllArgsConstructor
public class OverduePurchaseEditLogServiceImpl extends ServiceImpl<OverduePurchaseEditLogMapper, OverduePurchaseEditLog> implements OverduePurchaseEditLogService {

    private OverduePurchaseEditLogMapper overduePurchaseEditLogMapper;

    @Override
    public Page<OverduePurchaseEditLog> getPage(Page<OverduePurchaseEditLog> page, OverduePurchaseEditLogQuery query) {
        page = overduePurchaseEditLogMapper.getPage(page, query);
        //处理上传文件
        getSupportingDocumentList(page.getRecords());
        return page;
    }

    @Override
    public List<OverduePurchaseEditLog> getList(OverduePurchaseEditLogQuery query) {
        List<OverduePurchaseEditLog> records = overduePurchaseEditLogMapper.getPage(new Page<>(-1, -1), query).getRecords();
        //处理上传文件
        getSupportingDocumentList(records);
        return records;
    }

    public void getSupportingDocumentList(List<OverduePurchaseEditLog> records) {
        records.forEach(log -> {
            if (StringUtils.isNotBlank(log.getSupportingDocuments())) {
                List<SupportingDocument> docs = JSON.parseArray(log.getSupportingDocuments(), SupportingDocument.class);
                log.setSupportingDocumentList(docs);
            }
        });
    }
}
