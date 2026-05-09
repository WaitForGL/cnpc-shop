package com.cnpc.shop.purchaseorder.task;


import com.cnpc.shop.admin.api.feign.RemoteFileService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.service.PurchaseOrderService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderImportTaskService {

    @Value("${fileUrl.prefix}")
    private String fileUrlPrefix;
    //文件前缀
    @Value("${fileUrl.biddingPrefix}")
    private String fileUrlBiddingPrefix;
    @Value("${fileUrl.cloudPrefix}")
    private String fileUrlCloudPrefix;
    //文件后缀
    @Value("${fileUrl.biddingSuffix}")
    private String fileUrlBiddingSuffix;
    @Value("${fileUrl.cloudSuffix}")
    private String fileUrlCloudSuffix;

    private final PurchaseOrderService purchaseOrderService;
    private final RemoteFileService remoteFileService;

    @SneakyThrows
    @XxlJob("dailyImportOrderBidding")
    private void dailyImportOrderBidding() {
        //文件地址
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String fileUrlBidding = fileUrlPrefix +fileUrlBiddingPrefix+ LocalDate.now().minusDays(1).format(formatter) + fileUrlBiddingSuffix;
        XxlJobHelper.log("start--订单更新任务开始执行！");
        purchaseOrderService.importThirdPartyOrder(OrderConstant.DATASOURCE_WC,fileUrlBidding);
        XxlJobHelper.log("end--订单更新任务执行结束！");
        //清除文件
        String fileName = fileUrlBiddingPrefix+ LocalDate.now().minusDays(1).format(formatter) + fileUrlBiddingSuffix;
        Boolean b = remoteFileService.removeFileRemote(fileName, SecurityConstants.FROM_IN).getData();
        if (Boolean.TRUE.equals(b)) {
            XxlJobHelper.log(fileName+" 文件删除成功");
        }
    }

    @SneakyThrows
    @XxlJob("dailyImportOrderCloud")
    private void dailyImportOrderCloud() {
        //文件地址
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String fileUrlCloud = fileUrlPrefix +fileUrlCloudPrefix + LocalDate.now().minusDays(1).format(formatter) + fileUrlCloudSuffix;
        XxlJobHelper.log("start--订单更新任务开始执行！");
        purchaseOrderService.importThirdPartyOrder(OrderConstant.DATASOURCE_YMZ,fileUrlCloud);
        XxlJobHelper.log("end--订单更新任务执行结束！");
        //清除文件
        String fileName = fileUrlCloudPrefix + LocalDate.now().minusDays(1).format(formatter) + fileUrlCloudSuffix;
        Boolean b = remoteFileService.removeFileRemote(fileName, SecurityConstants.FROM_IN).getData();
        if (Boolean.TRUE.equals(b)) {
            XxlJobHelper.log(fileName+" 文件删除成功");
        }
    }

}
