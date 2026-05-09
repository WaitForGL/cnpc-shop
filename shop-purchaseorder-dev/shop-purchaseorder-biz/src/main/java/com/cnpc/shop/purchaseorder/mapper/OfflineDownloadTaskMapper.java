package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.OfflineDownloadTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 离线下载任务主表
 *
 * @author yangmingquan
 * @date 2026-01-08 09:22:02
 */
@Mapper
public interface OfflineDownloadTaskMapper extends ShopBaseMapper<OfflineDownloadTask> {

}
