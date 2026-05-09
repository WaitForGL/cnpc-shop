package com.cnpc.shop.mdgcode.task;

import com.cnpc.shop.admin.api.feign.RemoteFileService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.mdgcode.service.AttributiveService;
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
 * @description: 定时任务
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MdgCodeTaskService {

    @Value("${fileUrl.prefix}")
    private String fileUrlPrefix;
    @Value("${fileUrl.mdgAttrPrefix}")
    private String mdgAttrPrefix;
    @Value("${fileUrl.mdgAttrSuffix}")
    private String mdgAttrSuffix;
    @Value("${attrFileCountLimit}")
    private Integer attrFileCountLimit;


    private final AttributiveService attributiveService;
    private final RemoteFileService remoteFileService;

    @SneakyThrows
    @XxlJob("dailyImportMdgAttr")
    private void dailyImportMdgAttr() {
        //文件地址
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        //遍历
        for (int i = 1; i <= attrFileCountLimit; i++) {
            //属性阈值主数据_20250623_1.xlsx
            String fileUrlBidding = fileUrlPrefix +mdgAttrPrefix+ LocalDate.now().minusDays(1).format(formatter) +"_"+ i+mdgAttrSuffix;
            XxlJobHelper.log("start--A码特性信息更新任务开始执行！");
            attributiveService.importAttributiveRpa(fileUrlBidding);
            XxlJobHelper.log("end--A码特性信息更新任务执行结束！");
            //清除文件
            String fileName = mdgAttrPrefix+ LocalDate.now().minusDays(1).format(formatter) +"_"+ i+mdgAttrSuffix;
            Boolean b = remoteFileService.removeFileRemote(fileName, SecurityConstants.FROM_IN).getData();
            if (Boolean.TRUE.equals(b)) {
                XxlJobHelper.log(fileName+" 文件删除成功");
            }
        }
    }
}
