package com.cnpc.shop.mdgcode.task;

import com.cnpc.shop.admin.api.feign.RemoteFileService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.mdgcode.service.AlphaCodeManageService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * @author liu2Yuan
 * @date 2025/6/23 17:09
 * @description: A码定时任务
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AlphaCodeTaskService {

    @Value("${fileUrl.alphaPrefix}")
    private String alphaPrefix;
    @Value("${fileUrl.alphaAttrPrefix}")
    private String alphaAttrPrefix;
    @Value("${fileUrl.alphaAttrSuffix}")
    private String alphaAttrSuffix;

    @Value("${fileCountLimit}")
    private Integer fileCountLimit;

    private final AlphaCodeManageService alphaCodeManageService;
    private final RemoteFileService remoteFileService;

    @SneakyThrows
    @XxlJob("dailyImportAlphaCode")
    private void dailyImportAlphaCode() {
        //文件地址
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        log.info("导入文件上限:{}",fileCountLimit);
        //遍历
        try {
            for (int i = 1; i <= fileCountLimit; i++) {
                //属性阈值主数据_20250623_1.xlsx
                String fileUrlBidding = alphaPrefix + alphaAttrPrefix + LocalDate.now().minusDays(1).format(formatter) + "_" + i + alphaAttrSuffix;
                XxlJobHelper.log("start--A码信息更新任务开始执行！");
                alphaCodeManageService.importAlphaCodeRpa(fileUrlBidding);
                XxlJobHelper.log("end--A码信息更新任务执行结束！");
                //清除文件
                String fileName = alphaAttrPrefix + LocalDate.now().minusDays(1).format(formatter) + "_" + i + alphaAttrSuffix;
                Boolean b = remoteFileService.removeFileRemote(fileName, SecurityConstants.FROM_IN).getData();
                if (Boolean.TRUE.equals(b)) {
                    XxlJobHelper.log(fileName + " 文件删除成功");
                }
            }
        } finally {
            XxlJobHelper.log("start--开始处理A码冻结状态！");
            alphaCodeManageService.frozenStateHandler();
            XxlJobHelper.log("end--A码冻结状态执行结束！");
        }
    }
}
