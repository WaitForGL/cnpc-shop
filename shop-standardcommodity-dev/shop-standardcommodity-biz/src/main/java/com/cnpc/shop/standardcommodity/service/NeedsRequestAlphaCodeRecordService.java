package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.alphacoderecord.AlphaCodeRecordUpdateDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestAlphaCodeRecord;
import com.cnpc.shop.standardcommodity.query.alphacoderecord.AlphaCodeRecordQuery;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * rpa系统A码查询记录表
 *
 * @author yangmingquan
 * @date 2025-06-25 16:51:15
 */
public interface NeedsRequestAlphaCodeRecordService extends IService<NeedsRequestAlphaCodeRecord> {

    Page<NeedsRequestAlphaCodeRecord> getRecordPage(Page<NeedsRequestAlphaCodeRecord> page, AlphaCodeRecordQuery query);

    R<Boolean> updateAlphaCode(@RequestBody AlphaCodeRecordUpdateDTO dto);
}
