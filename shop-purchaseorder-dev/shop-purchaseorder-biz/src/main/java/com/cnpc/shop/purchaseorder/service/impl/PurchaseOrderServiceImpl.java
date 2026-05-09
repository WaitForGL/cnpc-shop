package com.cnpc.shop.purchaseorder.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelReader;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.read.metadata.ReadSheet;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.entity.SysFile;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.feign.RemoteFileService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.dto.orderimport.PurchaseOrderImport;
import com.cnpc.shop.purchaseorder.entity.*;
import com.cnpc.shop.purchaseorder.enums.OrderStateEnum;
import com.cnpc.shop.purchaseorder.enums.OverDueReasonEnum;
import com.cnpc.shop.purchaseorder.enums.WhetherEnum;
import com.cnpc.shop.purchaseorder.listener.AsyncBatchListener;
import com.cnpc.shop.purchaseorder.listener.AsyncYmzBatchListener;
import com.cnpc.shop.purchaseorder.mapper.MainMetaOrderMapper;
import com.cnpc.shop.purchaseorder.mapper.OfflineDownloadTaskMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsOverduePurchaseOrderBakMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsOverduePurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsPurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.query.OrderTimeoutWarningPageQuery;
import com.cnpc.shop.purchaseorder.query.OverdueOrderQuery;
import com.cnpc.shop.purchaseorder.query.PurchaseOrderListQuery;
import com.cnpc.shop.purchaseorder.query.PurchaseOrderPageQuery;
import com.cnpc.shop.purchaseorder.service.DepartmentMapService;
import com.cnpc.shop.purchaseorder.service.OverduePurchaseEditLogService;
import com.cnpc.shop.purchaseorder.service.PurchaseOrderService;
import com.cnpc.shop.purchaseorder.util.MinioFileUtils;
import com.cnpc.shop.purchaseorder.vo.EsPurchaseOrderVO;
import com.cnpc.shop.purchaseorder.vo.OverdueOrderVO;
import com.cnpc.shop.purchaseorder.vo.OverdueStatisticVO;
import com.cnpc.shop.purchaseorder.vo.PurchaseOrderExportVO;
import com.cnpc.shop.purchaseorder.vo.accountsddashboard.OrderAmountStatisticVO;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.aggregations.Aggregation;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.ParsedSum;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liu2Yuan
 * @date 2025-4-18 15:45:47
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    @Value("${fileUrl.prefix}")
    private String fileUrlPrefix;
    @Value("${fileUrl.biddingSuffix}")
    private String fileUrlBiddingSuffix;
    @Value("${fileUrl.cloudSuffix}")
    private String fileUrlCloudSuffix;
    //删除文件url
    @Value("${minio.delUrl}")
    private  String minioDelUrl;
    //登录url
    @Value("${minio.loginUrl}")
    private  String minioLoginUrl;
    //登录key
    @Value("${minio.accessKey}")
    private  String minioAccessKey;
    @Value("${minio.secretKey}")
    private  String minioSecretKey;

    private final int timeOutParam = 11;
    DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Executor customThreadPool;
    private final EsPurchaseOrderMapper esPurchaseOrderMapper;
    private final EsOverduePurchaseOrderBakMapper esOverduePurchaseOrderBakMapper;
    private final OverduePurchaseEditLogService overduePurchaseEditLogService;
    private final EsOverduePurchaseOrderMapper esOverduePurchaseOrderMapper;
    private final RemoteFileService remoteFileService;
    private final RemoteDeptService remoteDeptService;
    private final DepartmentMapService departmentMapService;
    private final StringRedisTemplate stringRedisTemplate;
    // 缓存生成的key
    private static final Map<String, String> keyCache = new ConcurrentHashMap<>();
    private static final String JOB_USER_NAME ="系统自动处理";
    private static final String PURCHASE_ORDERS = "purchase_orders";

    private static final String TOP_HITS_AGG_NAME = "top_hits_purchase_order";

    private static final String PO_NO = "po_no";

    public final RestHighLevelClient restHighLevelClient;

    // 新增：定义top_hits聚合的名称常量
    private static final String TERMS_AGG_NAME = "purchase_order_no_terms";

    private final MainMetaOrderMapper mainMetaOrderMapper;
    private final OfflineDownloadTaskMapper offlineDownloadTaskMapper;

    @Override
    @SneakyThrows
    public void importThirdPartyOrder(String dataSource, String fileUrl) {
        ExcelReader reader = null;
        int sheetCount;
        try {
            //获取文件地址
            String[] reportPath = CharSequenceUtil.split(fileUrl, StringPool.SLASH);
            //文件名称
            String reportFileName = reportPath[reportPath.length - 1];
            //bucket
            String reportBucket = reportPath[reportPath.length - 2];
            InputStream inputStream = remoteFileService.getFile(reportBucket, reportFileName, SecurityConstants.FROM_IN).body().asInputStream();
            reader = EasyExcel.read(inputStream).build();
            List<ReadSheet> sheets = reader.excelExecutor().sheetList();
            sheetCount = sheets.size();
        } finally {
            if (reader != null) {
                reader.finish();
            }
        }
        //开始读取
        //遍历sheet
        if(ObjectUtil.isEmpty(sheetCount)){
            //默认10页
            sheetCount = 10;
        }
        log.info("待读取文件{}个sheet",sheetCount);
        if(OrderConstant.DATASOURCE_WC.equals(dataSource)){
            for (int i = 0; i < sheetCount; i++) {
                dealWcSheet(i,fileUrl);
            }
        }
        if(OrderConstant.DATASOURCE_YMZ.equals(dataSource)){
            for (int i = 0; i < sheetCount; i++) {
                dealYmzSheet(i,fileUrl);
            }
        }

    }

    @SneakyThrows
    @Override
    public String getCookie() {
        String cookie = null;
        Map<String, Object> params = new HashMap<>(6);
        params.put("accessKey", "minioadmin");
        params.put("secretKey", "Minio123456.");
        // 无需使用代理
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost("http://10.134.22.220:31568/api/v1/login");
        CloseableHttpResponse response = null;
        String result = null;
        try {
            // 将参数转换为 JSON 字符串
            String jsonStr = JSONObject.toJSONString(params);
            // 设置请求体为 JSON 格式
            StringEntity entity = new StringEntity(jsonStr, ContentType.APPLICATION_JSON);
            httpPost.setEntity(entity);
            // 设置请求头
            httpPost.setHeader("Content-type", "application/json");
            // 执行请求
            response = httpClient.execute(httpPost);
            HttpEntity responseEntity = response.getEntity();
            cookie = response.getHeaders("Set-Cookie")[0].getValue();
            if (responseEntity != null) {
                result = EntityUtils.toString(responseEntity, ContentType.getOrDefault(responseEntity).getCharset());
                EntityUtils.consume(responseEntity);
            }
        } catch (IOException e) {
            log.error(e.getMessage());
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                log.error("请求通信时网络时，关闭异常,堆栈轨迹如下", e);
            }
            httpPost.releaseConnection();
        }
        return cookie;
    }

    @Override
    public boolean clearFile(String fileUrl) {
        MinioFileUtils.clearMinioFile(fileUrl,minioDelUrl,minioLoginUrl,minioAccessKey,minioSecretKey);
        return true;
    }

    @SneakyThrows
    private void dealWcSheet(int i, String urlOfFile) {
        //获取文件地址
        String[] reportPath = CharSequenceUtil.split(urlOfFile, StringPool.SLASH);
        //文件名称
        String reportFileName = reportPath[reportPath.length - 1];
        //bucket
        String reportBucket = reportPath[reportPath.length - 2];
        //开始读取
        log.info("开始执行导入三方订单的【{}】文件sheet{}", reportFileName,i+1);
        try(InputStream inputStream1 = remoteFileService.getFile(reportBucket, reportFileName, SecurityConstants.FROM_IN).body().asInputStream()){
            EasyExcelFactory.read(inputStream1, PurchaseOrderImport.class
                            ,new AsyncBatchListener())
                    .autoCloseStream(true)    // 自动关闭流
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(1)         // 标题行位置
                    .sheet(i)         // 读取sheet
                    .doRead();
        } catch (Exception e){
            log.error("读取Excel文件出现异常", e);
            throw new ValidateCodeException("读取Excel文件出现异常: " + e.getMessage());
        }finally {
            // 更新导入记录信息表状态为已结束
            log.info("导入结束");
        }
    }

    @SneakyThrows
    private void dealYmzSheet(int i, String urlOfFile) {
        //获取文件地址
        String[] reportPath = CharSequenceUtil.split(urlOfFile, StringPool.SLASH);
        //文件名称
        String reportFileName = reportPath[reportPath.length - 1];
        //bucket
        String reportBucket = reportPath[reportPath.length - 2];
        //开始读取
        log.info("开始执行导入三方订单的【{}】文件sheet{}", reportFileName,i+1);
        try(InputStream inputStream1 = remoteFileService.getFile(reportBucket, reportFileName, SecurityConstants.FROM_IN).body().asInputStream()){
            EasyExcelFactory.read(inputStream1, PurchaseOrderImport.class
                            ,new AsyncYmzBatchListener())
                    .autoCloseStream(true)    // 自动关闭流
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(1)         // 标题行位置
                    .sheet(i)         // 读取sheet
                    .doRead();
        } catch (Exception e){
            log.error("读取Excel文件出现异常", e);
            throw new ValidateCodeException("读取Excel文件出现异常: " + e.getMessage());
        }finally {
            // 更新导入记录信息表状态为已结束
            log.info("导入结束");
        }
    }

    @Override
    public boolean saveData(String dataSource, List<PurchaseOrderImport> importList) {
        LocalDateTime now = LocalDateTime.now();
        //查询需要更新的数据
        List<String> ids = importList.stream().map(p -> String.format("%s_%s",p.getPurchaseOrderNo(),p.getLineItemNo())).collect(Collectors.toList());
        List<EsPurchaseOrder> thirdPartyOrderList = esPurchaseOrderMapper.selectBatchIds(ids);
        //已存在订单转map，Map<主键,状态>
        Map<String, String> orderStatusMap = new HashMap<>(2667);
        if(CollUtil.isNotEmpty(thirdPartyOrderList)){
            orderStatusMap = thirdPartyOrderList.stream().collect(Collectors.toMap(EsPurchaseOrder::getId, EsPurchaseOrder::getPurchaseOrderStatus));
        }
        //新增与更新列表
        List<EsPurchaseOrder> orderSaveList = new ArrayList<>();
        List<EsPurchaseOrder> orderUpdateList = new ArrayList<>();
        //超时备份列表
        List<EsOverduePurchaseOrderBak> orderBakList = new ArrayList<>();
        //初始化
        Map<String, String> finalOrderStatusMap = orderStatusMap;
        importList.forEach(order -> {
            EsPurchaseOrder esPurchaseOrder = new EsPurchaseOrder();
            BeanUtil.copyProperties(order, esPurchaseOrder);
            esPurchaseOrder.setId(order.getPurchaseOrderNo()+"_"+order.getLineItemNo());
            esPurchaseOrder.setUpdatedTime(now);
            //数据来源
            esPurchaseOrder.setDataSource(dataSource);
            if(finalOrderStatusMap.containsKey(esPurchaseOrder.getId())){
                String oldStatus = finalOrderStatusMap.get(esPurchaseOrder.getId());
                //处理节点日期
                dealNodeDate(oldStatus,esPurchaseOrder);
                orderUpdateList.add(esPurchaseOrder);
            }else {
                orderSaveList.add(esPurchaseOrder);
            }
            //月份
            if(ObjectUtil.isNotEmpty(order.getOrderConfirmationDate())){
                // 定义日期格式
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                // 格式化日期yyyy-MM
                String formattedDate = order.getOrderConfirmationDate().format(formatter);
                esPurchaseOrder.setOrderConfirmationMonth(formattedDate);
            }
            //处理超时备份
            //筛选订单确认日期为11天之前并且状态为未发货的
            if(ObjectUtil.isNotNull(esPurchaseOrder.getOrderConfirmationDate())
                    &&esPurchaseOrder.getOrderConfirmationDate().toLocalDate().isBefore(LocalDate.now().minusDays(timeOutParam))
                    &&OrderStateEnum.PENDING_SEND.getCode().equals(esPurchaseOrder.getPurchaseOrderStatus())){
                //设置超时时间
                esPurchaseOrder.setOrderTimeoutDate(esPurchaseOrder.getOrderConfirmationDate().toLocalDate().plusDays(timeOutParam));
                EsOverduePurchaseOrderBak orderBak = new EsOverduePurchaseOrderBak();
                BeanUtil.copyProperties(esPurchaseOrder, orderBak);
                //时间
                orderBak.setBackUpDate(now);
                //超时标识
                orderBak.setOrderTimeoutFlag("1");
                //超时天数
                orderBak.setOverdueDays((int)ChronoUnit.DAYS.between(esPurchaseOrder.getOrderConfirmationDate().toLocalDate()
                        ,LocalDate.now().minusDays(1)));
                orderBak.setOrderEsId(esPurchaseOrder.getId());
                orderBakList.add(orderBak);
            }
        });
        //处理超时订单备份
        if(CollUtil.isNotEmpty(orderBakList)){
            esOverduePurchaseOrderBakMapper.delete(EsWrappers.lambdaQuery(EsOverduePurchaseOrderBak.class)
                    .in(EsOverduePurchaseOrderBak::getId, orderBakList.stream().map(EsOverduePurchaseOrderBak::getId).collect(Collectors.toList()))
            );
            esOverduePurchaseOrderBakMapper.insertBatch(orderBakList);
        }

        //处理订单信息
        if(CollUtil.isNotEmpty(orderSaveList)){
            log.info("此次保存{}条三方订单。", orderSaveList.size());
            esPurchaseOrderMapper.insertBatch(orderSaveList);
        }
        if(CollUtil.isNotEmpty(orderUpdateList)){
            log.info("此次更新{}条三方订单。", orderUpdateList.size());
            esPurchaseOrderMapper.updateBatchByIds(orderUpdateList);
        }
        //查询订单
        //将订单放入redis中
//        dealOrderCache(dataSource,importList);
        //处理超时订单数据
        addOverdueOrder(ids,orderSaveList,orderUpdateList);
        return true;
    }

    public void addOverdueOrder(List<String> ids,List<EsPurchaseOrder> orderSaveList,List<EsPurchaseOrder> orderUpdateList){
        //查询超时数据
        List<EsOverduePurchaseOrder> overduePurchaseOrders = esOverduePurchaseOrderMapper.selectBatchIds(ids);
        Map<String, EsOverduePurchaseOrder> overdueOrderMap = new HashMap<>(2667);
        if(CollUtil.isNotEmpty(overduePurchaseOrders)){
            overdueOrderMap = overduePurchaseOrders.stream().collect(Collectors.toMap(EsOverduePurchaseOrder::getId, Function.identity()));
        }
        List<EsOverduePurchaseOrder> saveOverduePurchaseOrders = new ArrayList<>();
        List<EsOverduePurchaseOrder> updateOverduePurchaseOrders = new ArrayList<>();
        Map<String, EsOverduePurchaseOrder> finalOverdueOrderMap = overdueOrderMap;
        //新增超时数据
        orderSaveList.forEach(esPurchaseOrder -> {
            EsOverduePurchaseOrder esOverduePurchaseOrder = new EsOverduePurchaseOrder();
            BeanUtil.copyProperties(esPurchaseOrder, esOverduePurchaseOrder);
            dealTimeOut(esPurchaseOrder,esOverduePurchaseOrder);
            if (finalOverdueOrderMap.containsKey(esPurchaseOrder.getId())){
                updateOverduePurchaseOrders.add(esOverduePurchaseOrder);
            }else {
                saveOverduePurchaseOrders.add(esOverduePurchaseOrder);
            }
        });

        List<OverduePurchaseEditLog> logs = new ArrayList<>();
        //修改超时数据
        orderUpdateList.forEach(esPurchaseOrder -> {
            EsOverduePurchaseOrder esOverduePurchaseOrder = new EsOverduePurchaseOrder();
            BeanUtil.copyProperties(esPurchaseOrder, esOverduePurchaseOrder);
            if (finalOverdueOrderMap.containsKey(esPurchaseOrder.getId())){
                EsOverduePurchaseOrder current = finalOverdueOrderMap.get(esPurchaseOrder.getId());
                //当前订单已经是超时订单
                if (WhetherEnum.YES.getCode().equals(current.getOrderTimeoutFlag())){
                    //超时原因不是超时已发货
                    if (!OverDueReasonEnum.EXPIRED_SHIPPED.getCode().equals(current.getTimeoutReason())){
                        //如果超时订单发货，超时原因转到超时已发货。增加处理记录，
                        if (esPurchaseOrder.getPurchaseOrderStatus().equals(OrderStateEnum.PENDING_RECEIVE.getCode()) || esPurchaseOrder.getPurchaseOrderStatus().equals(OrderStateEnum.PENDING_SETTLEMENT.getCode()) ||
                                esPurchaseOrder.getPurchaseOrderStatus().equals(OrderStateEnum.COMPLETION.getCode()) ){
                            esOverduePurchaseOrder.setTimeoutReason(OverDueReasonEnum.EXPIRED_SHIPPED.getCode());
                            String msg = "超时已发货";
                            fillOverduePurchaseOrder(esOverduePurchaseOrder,msg);
                            logs.add(fillLog(esOverduePurchaseOrder,msg));
                        }
                        //如果超时原因是商品寻源、其他，则判断 预计发货时间，如果发货时间之后没有发货，则重新转入待处理tab。增加处理记录
                        else if (OverDueReasonEnum.PRODUCT_SOURCING.getCode().equals(current.getTimeoutReason()) || OverDueReasonEnum.OTHER_REASON.getCode().equals(current.getTimeoutReason())){
                            if (null != current.getExpectDeliveryTime() && current.getExpectDeliveryTime().isBefore(LocalDate.now())){
                                esOverduePurchaseOrder.setTimeoutReason(OverDueReasonEnum.PENDING.getCode());
                                String msg = "预计发货时间次日，订单未发货返回待处理";
                                fillOverduePurchaseOrder(esOverduePurchaseOrder,msg);
                                logs.add(fillLog(esOverduePurchaseOrder,msg));
                            }
                        }
                    }
                }
                //当前订单不是超时数据
                else {
                    dealTimeOut(esPurchaseOrder,esOverduePurchaseOrder);
                }
                updateOverduePurchaseOrders.add(esOverduePurchaseOrder);
            }else {
                dealTimeOut(esPurchaseOrder,esOverduePurchaseOrder);
                saveOverduePurchaseOrders.add(esOverduePurchaseOrder);
            }
        });

        //处理订单信息
        if(CollUtil.isNotEmpty(saveOverduePurchaseOrders)){
            log.info("Overdue此次保存{}条三方订单。", saveOverduePurchaseOrders.size());
            esOverduePurchaseOrderMapper.insertBatch(saveOverduePurchaseOrders);
        }
        if(CollUtil.isNotEmpty(updateOverduePurchaseOrders)){
            log.info("Overdue此次更新{}条三方订单。", updateOverduePurchaseOrders.size());
            esOverduePurchaseOrderMapper.updateBatchByIds(updateOverduePurchaseOrders);
        }

        //更新数据
        if (!logs.isEmpty()) {
            overduePurchaseEditLogService.update(null, Wrappers.<OverduePurchaseEditLog>lambdaUpdate()
                    .set(OverduePurchaseEditLog::getLatest, WhetherEnum.NO.getCode())
                    .eq(OverduePurchaseEditLog::getLatest,WhetherEnum.YES.getCode())
                    .in(OverduePurchaseEditLog::getOrderEsId, logs.stream().map(OverduePurchaseEditLog::getOrderEsId).collect(Collectors.toList()))
            );
            overduePurchaseEditLogService.saveBatch(logs);
        }


    }

    public void fillOverduePurchaseOrder(EsOverduePurchaseOrder esOverduePurchaseOrder,String msg){
        esOverduePurchaseOrder.setHandledBy(JOB_USER_NAME);
        esOverduePurchaseOrder.setHandledTime(LocalDateTime.now());
        esOverduePurchaseOrder.setHandledByFullName(JOB_USER_NAME);
        esOverduePurchaseOrder.setReasonRemark(msg);
    }

    public OverduePurchaseEditLog fillLog(EsOverduePurchaseOrder esOverduePurchaseOrder,String msg){
        OverduePurchaseEditLog log = new OverduePurchaseEditLog();
        log.setTimeoutReason(esOverduePurchaseOrder.getTimeoutReason());
        log.setOrderEsId(esOverduePurchaseOrder.getId());
        log.setPurchaseOrderNo(esOverduePurchaseOrder.getPurchaseOrderNo());
        log.setLineItemNo(esOverduePurchaseOrder.getLineItemNo());
        log.setRevision(0);
        log.setDelFlag(0);
        log.setHandledBy(JOB_USER_NAME);
        log.setHandledTime(LocalDateTime.now());
        log.setHandledByFullName(JOB_USER_NAME);
        log.setLatest(WhetherEnum.YES.getCode());
        log.setReasonRemark(msg);
        return log;
    }

    public void dealTimeOut(EsPurchaseOrder esPurchaseOrder,EsOverduePurchaseOrder esOverduePurchaseOrder){
        //判断定时是否超时
        if(ObjectUtil.isNotNull(esPurchaseOrder.getOrderConfirmationDate())
                &&esPurchaseOrder.getOrderConfirmationDate().toLocalDate().isBefore(LocalDate.now().minusDays(timeOutParam))
                &&OrderStateEnum.PENDING_SEND.getCode().equals(esPurchaseOrder.getPurchaseOrderStatus())){
            //超时日期
            esOverduePurchaseOrder.setOrderTimeoutDate(esPurchaseOrder.getOrderConfirmationDate().toLocalDate().plusDays(timeOutParam));
            //超时标识
            esOverduePurchaseOrder.setOrderTimeoutFlag(WhetherEnum.YES.getCode());
            //超时天数
            esOverduePurchaseOrder.setOverdueDays((int)ChronoUnit.DAYS.between(esPurchaseOrder.getOrderConfirmationDate().toLocalDate(),LocalDate.now().minusDays(1)));
            //超时原因(待处理)
            esOverduePurchaseOrder.setTimeoutReason(OverDueReasonEnum.PENDING.getCode());
            //记录处理人
            String msg = "订单超时，自动设置为超时订单";
            fillLog(esOverduePurchaseOrder,msg);
        }
    }

    /**
     * 处理节点日期
     * @param oldStatus 原状态
     * @param esPurchaseOrder es订单
     */
    private void dealNodeDate(String oldStatus, EsPurchaseOrder esPurchaseOrder) {
        //状态变更判断
        if(CharSequenceUtil.isNotBlank(oldStatus)&&!oldStatus.equals(esPurchaseOrder.getPurchaseOrderStatus())){
            switch (esPurchaseOrder.getPurchaseOrderStatus()){
                case "订单取消":
                    if(ObjectUtil.isNull(esPurchaseOrder.getOrderCancellationDate())){
                        esPurchaseOrder.setOrderCancellationDate(LocalDate.now().minusDays(1).atStartOfDay());
                    }
                    break;
                case "待发货":
                    esPurchaseOrder.setApprovalPassDate(LocalDate.now().minusDays(1));
                    break;
                case "待收货":
                    esPurchaseOrder.setDeliveryDate(LocalDate.now().minusDays(1));
                    break;
                case "待结算":
                    esPurchaseOrder.setReceiptDate(LocalDate.now().minusDays(1));
                    break;
                case "交易完成":
                    esPurchaseOrder.setSettlementDate(LocalDate.now().minusDays(1));
                    break;
                    default:
            }
        }
    }

    private void dealOrderCache(String dataSource, List<PurchaseOrderImport> importList){
        //根据供应商分组
        Map<String, String> supplierMap = importList.stream()
                .collect(Collectors.groupingBy(PurchaseOrderImport::getSupplierName,
                        Collectors.mapping(PurchaseOrderImport::getPurchaseOrderNo, Collectors.joining(StrUtil.COMMA))));
        //遍历供应商处理
        supplierMap.forEach((k,v)->{
//            String key = dataSource+":"+k;
            String key = generateRedisKey(k);
            String value = stringRedisTemplate.opsForValue().get(key);
            if(CharSequenceUtil.isBlank(value)){
                value = CharSequenceUtil.EMPTY;
            }else {
                value = value+StrUtil.COMMA;
            }
            //去重后逗号拼接
            Set<String> set = new HashSet<>(Arrays.asList((value+v).split(",")));
            String newValue = String.join(StrUtil.COMMA,set);
            stringRedisTemplate.opsForValue().set(key,newValue,18, TimeUnit.HOURS);
        });
    }

    /**
     * 生成Redis key
     */
    private String generateRedisKey(String supplier) {
        // 使用缓存避免重复计算
        String cacheKey = supplier;
        return keyCache.computeIfAbsent(cacheKey, k -> {
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] digest = md.digest(k.getBytes(StandardCharsets.UTF_8));
                StringBuilder hexString = new StringBuilder();
                for (byte b : digest) {
                    hexString.append(String.format("%02x", b));
                }
                return hexString.toString();
            } catch (Exception e) {
                throw new ValidateCodeException("MD5加密失败");
            }
        });
    }


    @Override
    public SAPageInfo<EsPurchaseOrder> getEsPurchaseOrderPage(PurchaseOrderPageQuery query) {
        SAPageInfo<EsPurchaseOrder> saPage = null;
        // 首页
        if ("0".equals(query.getNxtPage())) {
            saPage = esPurchaseOrderMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(saPage.getList())) {
                return new SAPageInfo<>();
            }
        } else if ("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())) {
            SAPageInfo<EsPurchaseOrder> next = esPurchaseOrderMapper.searchAfterPage(lambdaEsBuildWrapper(query), query.getNextSearchAfter(), query.getSize());
            if (CollUtil.isEmpty(next.getList())) {
                return next;
            }
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage()) && next.getList().size() < query.getSize()) {
                // 设置当前页（只获取顶层数据）
                query.setNxtPage("0");
                next = esPurchaseOrderMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            }
            return next;
        }
        return saPage;
    }

    @Override
    public Integer getEsOrderCount(PurchaseOrderPageQuery query) {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //状态多选查询
        buildEsOrderQuery(query, wrapper);
        wrapper.select(EsPurchaseOrder::getPurchaseOrderNo,EsPurchaseOrder::getSupplierCode);
        //依据供应商分组
        wrapper.size(400000)
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_SUPPLIER_CODE +".keyword",OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_SUPPLIER_CODE +".keyword"+ OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //初始化供应商分析统计列表
        List<OrderAmountStatisticVO> statisticVos = new ArrayList<>();
        buckets.forEach(bucket -> {
            OrderAmountStatisticVO orderAmountStatisticVO = new OrderAmountStatisticVO();
            orderAmountStatisticVO.setSupplierCode(bucket.getKeyAsString());
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            orderAmountStatisticVO.setOrderCount(parsedStringTerms.getBuckets().size());
            statisticVos.add(orderAmountStatisticVO);
        });
        if(CollUtil.isEmpty(statisticVos)){
            return 0;
        }
        return statisticVos.stream().map(OrderAmountStatisticVO::getOrderCount).filter(ObjectUtil::isNotNull).reduce(Integer::sum).get();
    }

    @Override
    public List<EsPurchaseOrderVO> queryOrderCount(PurchaseOrderPageQuery query) {
        if(CharSequenceUtil.isBlank(query.getSupplierCode())||CharSequenceUtil.isBlank(query.getStatus())){
            throw new ValidateCodeException("参数 supplierCode、status 不能为空");
        }
        Map<Integer, String> statusMap = new HashMap<>();
        statusMap.put(0, "已取消");
        statusMap.put(1, "待发货");
        statusMap.put(2, "待收货");
        statusMap.put(3, "待结算");
        statusMap.put(4, "交易完成");
        statusMap.put(5, "订单售后");
        statusMap.put(6, "拒收");
        statusMap.put(7, "待确认");
        statusMap.put(8, "订单关闭");
        List<EsPurchaseOrderVO> esPurchaseOrderVOS = new ArrayList<>();
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();

        // 1. 构建查询条件（状态多选等原有逻辑）
        buildEsOrderQuery(query, wrapper);

        // 2. 选择需要的基础字段：订单号、供应商编码
        wrapper.select(EsPurchaseOrder::getPurchaseOrderNo, EsPurchaseOrder::getPurchaseOrderStatus);

        // 3. 按订单号分组，获取所有唯一订单号
        wrapper.size(400000)
                .groupBy(EsPurchaseOrder::getPurchaseOrderNo, EsPurchaseOrder::getPurchaseOrderStatus);

        // 4. 执行第一次ES查询：聚合获取唯一订单号
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get(
                OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS
        );
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();

        // 5. 提取所有唯一订单号
        List<String> uniqueOrderNos = buckets.stream()
                .map(Terms.Bucket::getKeyAsString)
                .collect(Collectors.toList());

        // 6. 若没有订单号，直接返回空列表
        if (CollUtil.isEmpty(uniqueOrderNos)) {
            return esPurchaseOrderVOS;
        }

        List<MainMetaOrder> mainMetaOrders = mainMetaOrderMapper.selectList(Wrappers.<MainMetaOrder>lambdaQuery()
                .eq(ObjectUtil.isNotEmpty(query.getStatus()), MainMetaOrder::getDataSource, query.getStatus())
        );
        // 转换为Map<String, MainMetaOrder>（重复purchaseOrderNo取第一条）
        Map<String, MainMetaOrder> mainMetaOrderMap = CollUtil.isEmpty(mainMetaOrders)
                ? new HashMap<>() // 列表为空时返回空Map，避免NPE
                : mainMetaOrders.stream()
                // 过滤purchaseOrderNo为null的元素（可选，避免key为null的异常）
                .filter(order -> order.getPurchaseOrderNo() != null)
                // toMap(键生成器, 值生成器, 重复键合并器)
                .collect(Collectors.toMap(
                        MainMetaOrder::getPurchaseOrderNo, // key：取purchaseOrderNo
                        order -> order, // value：取MainMetaOrder本身
                        (existing, replacement) -> existing // 重复时保留第一个元素
                ));
        // 初始化原子整数，初始值为1（序号从1开始）
        AtomicInteger i = new AtomicInteger(1);
        esPurchaseOrderVOS = buckets.stream().map(b -> {
            EsPurchaseOrderVO ev = new EsPurchaseOrderVO();
            ev.setSupplierCode(query.getSupplierCode());
            ev.setPurchaseOrderNo(b.getKeyAsString());

            // 处理二级聚合的订单状态（注意：需判断桶是否为空，避免索引越界）
            Terms secondLevelTerms = b.getAggregations().get("purchaseOrderStatusTerms");
            if (ObjectUtil.isNotEmpty(secondLevelTerms) && !secondLevelTerms.getBuckets().isEmpty()) {
                Terms.Bucket childBucket = secondLevelTerms.getBuckets().get(0);
                ev.setPurchaseOrderStatus(childBucket.getKeyAsString());
            } else {
                ev.setPurchaseOrderStatus(""); // 无状态时设为空
                log.warn("订单号{}未查询到采购订单状态", b.getKeyAsString());
            }

            // 处理第三方订单信息
            if(ObjectUtil.isNotEmpty(mainMetaOrderMap) && ObjectUtil.isNotEmpty(mainMetaOrderMap.get(b.getKeyAsString()))){
                MainMetaOrder mainMetaOrder = mainMetaOrderMap.get(b.getKeyAsString());
                ev.setOrderNo(mainMetaOrder.getPurchaseOrderNo());
                if(ObjectUtil.isNotEmpty(mainMetaOrder.getOrderStatus()) && ObjectUtil.isNotEmpty(statusMap)){
                    Integer statusCode = Integer.valueOf(mainMetaOrder.getOrderStatus());
                    ev.setOrderStatus(statusMap.getOrDefault(statusCode, "未知状态"));
                }
            }

            // 核心：原子自增获取序号（线程安全）
            ev.setSort(i.getAndIncrement());

            return ev;
        }).collect(Collectors.toList());


        // 10. 返回封装后的结果（不再返回空列表）
        return esPurchaseOrderVOS;
    }

    /**
     * 生成订单excel
     *
     * @param query
     */
    @Override
    public void generateOrderExcel(PurchaseOrderPageQuery query) throws IOException {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = lambdaEsBuildWrapper(query);
        //查看总数是否超excel最大数
        Long totalCount = esPurchaseOrderMapper.selectCount(wrapper);
        Assert.isTrue(totalCount <= 1048570, "查询条件范围数据超过excel最大行数");
        Assert.isTrue(totalCount > 0, "查询范围无数据");
        //写入数据
        wrapper.size(4000);
        wrapper.orderByDesc(EsPurchaseOrder::getOrderCreationDate);
        String userName = SecurityUtils.getUser() != null ? SecurityUtils.getUser().getUsername() : SecurityUtils.getCustomerUser().getUsername();
        Integer userId = SecurityUtils.getUser().getId();
        CompletableFuture.runAsync(() -> {
            File tempExcelFile = null;
            ExcelWriter excelWriter = null;
            try {
                tempExcelFile = File.createTempFile("采购订单_", ".xlsx");
                tempExcelFile.deleteOnExit();
                excelWriter = EasyExcel.write(Files.newOutputStream(tempExcelFile.toPath()), PurchaseOrderImport.class).build();
                SAPageInfo<EsPurchaseOrder> saPage = null;
                int sort = 1; // 序号
                saPage = esPurchaseOrderMapper.searchAfterPage(wrapper, null, 4000);
                writeBatchToExcel(excelWriter, saPage.getList(), sort);
                sort += saPage.getList().size();
                for (int i = 1; i < saPage.getPages(); i++) {
                    saPage = esPurchaseOrderMapper.searchAfterPage(wrapper, saPage.getNextSearchAfter(), 4000);
                    if (CollectionUtils.isEmpty(saPage.getList())) {
                        break;
                    }
                    writeBatchToExcel(excelWriter, saPage.getList(), sort);
                    sort += saPage.getList().size();
                }
                excelWriter.finish();
                //上传文件
                try (FileInputStream fileInputStream = new FileInputStream(tempExcelFile)) {
                    MultipartFile uploadFile = new MockMultipartFile(
                            "file",
                            tempExcelFile.getName(),
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                            fileInputStream
                    );
                    // 9. 调用upload方法上传
                    R<SysFile> sysFile = remoteFileService.clientUpload(uploadFile, userName, SecurityConstants.FROM_IN);
                    if (ObjectUtil.isNotNull(sysFile.getData())) {
                        OfflineDownloadTask offlineDownloadTask = new OfflineDownloadTask();
                        offlineDownloadTask.setRequestParams(JSONUtil.toJsonStr(query));
                        offlineDownloadTask.setFileName(tempExcelFile.getName());
                        offlineDownloadTask.setFileSize(sysFile.getData().getFileSize());
                        offlineDownloadTask.setDownloadUrl(sysFile.getData().getUrl());
                        offlineDownloadTask.setStatus("SUCCESS");
                        offlineDownloadTask.setDownloadType("0");
                        offlineDownloadTask.setUserName(userName);
                        offlineDownloadTask.setUserId(String.valueOf(userId));
                        offlineDownloadTaskMapper.insert(offlineDownloadTask);
                    } else {
                        OfflineDownloadTask offlineDownloadTask = new OfflineDownloadTask();
                        offlineDownloadTask.setRequestParams(JSONUtil.toJsonStr(query));
                        offlineDownloadTask.setStatus("FAIL");
                        offlineDownloadTask.setDownloadType("0");
                        offlineDownloadTask.setUserName(userName);
                        offlineDownloadTask.setUserId(String.valueOf(userId));
                        offlineDownloadTask.setFailReason("上传文件失败" + sysFile.getMsg());
                        offlineDownloadTaskMapper.insert(offlineDownloadTask);
                    }
                }
            } catch (Exception e) {
                log.error("订单文件生成失败", e);
                OfflineDownloadTask offlineDownloadTask = new OfflineDownloadTask();
                offlineDownloadTask.setRequestParams(JSONUtil.toJsonStr(query));
                offlineDownloadTask.setStatus("FAIL");
                offlineDownloadTask.setDownloadType("0");
                offlineDownloadTask.setFailReason("订单文件生成失败," + e);
                offlineDownloadTask.setUserName(userName);
                offlineDownloadTask.setUserId(String.valueOf(userId));
                offlineDownloadTaskMapper.insert(offlineDownloadTask);
            } finally {
                if (tempExcelFile.exists()) {
                    boolean deleted = tempExcelFile.delete();
                    if (!deleted) {
                        log.info("临时Excel文件删除失败：{}", tempExcelFile.getAbsolutePath());
                    }
                }
                // 关闭资源
                if (excelWriter != null) {
                    excelWriter.close();
                }
            }
        }, customThreadPool);
    }

    @Override
    public Page<OfflineDownloadTask> queryDownloadTask(Page<OfflineDownloadTask> page) {
        LambdaQueryWrapper<OfflineDownloadTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(OfflineDownloadTask::getCreateTime);
        queryWrapper.eq(OfflineDownloadTask::getUserName, SecurityUtils.getUser().getUsername());
        queryWrapper.eq(OfflineDownloadTask::getUserId, SecurityUtils.getUser().getId());
        return offlineDownloadTaskMapper.selectPage(page, queryWrapper);
    }

    private void writeBatchToExcel(ExcelWriter excelWriter, List<EsPurchaseOrder> dataList, int startSort) {
        List<PurchaseOrderImport> excelVOList = new ArrayList<>(dataList.size());
        int currentSort = startSort;
        for (EsPurchaseOrder order : dataList) {
            PurchaseOrderImport vo = new PurchaseOrderImport();
            BeanUtil.copyProperties(order, vo); // 复制属性
            vo.setSort(currentSort); // 设置序号
            excelVOList.add(vo);
            currentSort++;
        }
        WriteSheet writeSheet = EasyExcel.writerSheet("采购订单数据").build();
        excelWriter.write(excelVOList, writeSheet);
    }


    private void buildEsOrderQuery(PurchaseOrderPageQuery query, LambdaEsQueryWrapper<EsPurchaseOrder> wrapper) {
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        if(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus())){
            List<String> statusList = Arrays.asList(query.getPurchaseOrderStatus().split(StrUtil.COMMA));
            wrapper.in(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus()), EsPurchaseOrder::getPurchaseOrderStatus, statusList);
        }
        //订单数据来源，比如物采2.0与云梦泽
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDataSource()), EsPurchaseOrder::getDataSource, query.getDataSource());
        //时间查询
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCreationDateStart()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCreationDateEnd()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateStart()), EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateEnd()), EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateStart()), EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateEnd()), EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getDraftTimeStart()), EsPurchaseOrder::getDraftTime, query.getDraftTimeStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getDraftTimeEnd()), EsPurchaseOrder::getDraftTime, query.getDraftTimeEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getErpSendTimeStart()), EsPurchaseOrder::getErpSendTime, query.getErpSendTimeStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getErpSendTimeEnd()), EsPurchaseOrder::getErpSendTime, query.getErpSendTimeEnd());
        //模糊
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsPurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getLineItemNo()), EsPurchaseOrder::getLineItemNo, query.getLineItemNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierCode()), EsPurchaseOrder::getSupplierCode, query.getSupplierCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsPurchaseOrder::getSupplierName, query.getSupplierName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultNumber()), EsPurchaseOrder::getProcurementResultNumber, query.getProcurementResultNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementSchemeNumber()), EsPurchaseOrder::getProcurementSchemeNumber, query.getProcurementSchemeNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getTrusteeUnitName()), EsPurchaseOrder::getTrusteeUnitName, query.getTrusteeUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getEntrustingUnitName()), EsPurchaseOrder::getEntrustingUnitName, query.getEntrustingUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRegionCompany()), EsPurchaseOrder::getRegionCompany, query.getRegionCompany());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsPurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInternalOrganizationName()), EsPurchaseOrder::getInternalOrganizationName, query.getInternalOrganizationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getCreator()), EsPurchaseOrder::getCreator, query.getCreator());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanNumber()), EsPurchaseOrder::getProcurementPlanNumber, query.getProcurementPlanNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanLineItemNumber()), EsPurchaseOrder::getProcurementPlanLineItemNumber, query.getProcurementPlanLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementNumber()), EsPurchaseOrder::getFrameworkAgreementNumber, query.getFrameworkAgreementNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementLineItemNumber()), EsPurchaseOrder::getFrameworkAgreementLineItemNumber, query.getFrameworkAgreementLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCategoryName()), EsPurchaseOrder::getMaterialCategoryName, query.getMaterialCategoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCategoryCode()), EsPurchaseOrder::getMaterialCategoryCode, query.getMaterialCategoryCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialDescription()), EsPurchaseOrder::getMaterialDescription, query.getMaterialDescription());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerCode()), EsPurchaseOrder::getManufacturerCode, query.getManufacturerCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerName()), EsPurchaseOrder::getManufacturerName, query.getManufacturerName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFactoryName()), EsPurchaseOrder::getFactoryName, query.getFactoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInventoryLocationName()), EsPurchaseOrder::getInventoryLocationName, query.getInventoryLocationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultName()), EsPurchaseOrder::getProcurementResultName, query.getProcurementResultName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getContractNo()), EsPurchaseOrder::getContractNo, query.getContractNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRemark()), EsPurchaseOrder::getRemark, query.getRemark());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCode()), EsPurchaseOrder::getMaterialCode, query.getMaterialCode());
        //精确
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderSource()), EsPurchaseOrder::getPurchaseOrderSource, query.getPurchaseOrderSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDomesticOrImported()), EsPurchaseOrder::getDomesticOrImported, query.getDomesticOrImported());
//        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus()), EsPurchaseOrder::getPurchaseOrderStatus, query.getPurchaseOrderStatus());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementResultType()), EsPurchaseOrder::getProcurementResultType, query.getProcurementResultType());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMethod()), EsPurchaseOrder::getProcurementMethod, query.getProcurementMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementCategory()), EsPurchaseOrder::getProcurementCategory, query.getProcurementCategory());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementSource()), EsPurchaseOrder::getProcurementSource, query.getProcurementSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getSourcingMethod()), EsPurchaseOrder::getSourcingMethod, query.getSourcingMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMode()), EsPurchaseOrder::getProcurementMode, query.getProcurementMode());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getWorkOrderType()), EsPurchaseOrder::getWorkOrderType, query.getWorkOrderType());
        //是否内部供应商与是否第三方订单是对立关系吗
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getIsInternalSupplier()), EsPurchaseOrder::getIsInternalSupplier, query.getIsInternalSupplier());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getMaterialLevel()), EsPurchaseOrder::getMaterialLevel, query.getMaterialLevel());
    }

    @Override
    public List<PurchaseOrderImport> exportExcelList(PurchaseOrderPageQuery query) {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = lambdaEsBuildWrapper(query);
        //编码 分类编码名称模糊查询
        wrapper.size(4000);
        wrapper.orderByDesc(EsPurchaseOrder::getOrderCreationDate);
        SAPageInfo<EsPurchaseOrder> saPage = null;
        saPage = esPurchaseOrderMapper.searchAfterPage(wrapper, null, 4000);
        //遍历组装
        List<PurchaseOrderImport> excelVoList = new ArrayList<>();
        int sort = 1;
        if (CollectionUtils.isEmpty(saPage.getList())) {
            return new ArrayList<>();
        }else{
            for (EsPurchaseOrder productPrice : saPage.getList()) {
                PurchaseOrderImport ev = new PurchaseOrderImport();
                BeanUtil.copyProperties(productPrice, ev);
                ev.setSort(sort);
                excelVoList.add(ev);
                sort++;
            }
        }
        for (int i = 1; i < saPage.getPages(); i++) {
            saPage = esPurchaseOrderMapper.searchAfterPage(wrapper, saPage.getNextSearchAfter(), 4000);
            for (EsPurchaseOrder productPrice : saPage.getList()) {
                PurchaseOrderImport ev = new PurchaseOrderImport();
                BeanUtil.copyProperties(productPrice, ev);
                ev.setSort(sort);
                excelVoList.add(ev);
                sort++;
            }
        }
        return excelVoList;
    }

    @Override
    public Boolean createPurchaseOrderIndex() {
        esPurchaseOrderMapper.createIndex();
        return true;
    }

    @Override
    public List<EsPurchaseOrder> getOrderList(PurchaseOrderListQuery query) {
        if (StringUtils.isBlank(query.getPurchaseOrderNo())) {
            throw new ValidateCodeException("采购订单编号不能为空！");
        }
        //获取局级单位名称
        ShopUser user = SecurityUtils.getUser();
        List<SysDept> sysDeptList = remoteDeptService.getBelongBureauDeptBranchDept(user.getDeptId(), SecurityConstants.FROM_IN).getData();
//        SysDept sysDept = sysDeptList.stream().filter(sysDept1 -> "4".equals(sysDept1.getDeptType())).findFirst().orElse(null);

        if (CollectionUtils.isEmpty(sysDeptList)) {
            return new ArrayList<>();
        }
        List<Integer> deptIds = sysDeptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
        // 查询所有局级以及以下的所有部门关联的部门编号
        List<DepartmentMap> departmentMaps = departmentMapService.list(Wrappers.<DepartmentMap>lambdaQuery()
                .in(DepartmentMap::getDepartmentId, deptIds)
                .select(DepartmentMap::getRelatedCode, DepartmentMap::getRelatedName, DepartmentMap::getType)
        );
        if (CollectionUtils.isEmpty(departmentMaps)) {
            return new ArrayList<>();
        }
        List<String> ymzCodeList = new ArrayList<>();
        List<String> wcCodeList = new ArrayList<>();
        for (DepartmentMap departmentMap : departmentMaps) {
            String type = departmentMap.getType();
            if ("1".equals(type)) {
                wcCodeList.add(departmentMap.getRelatedCode());
            } else if ("2".equals(type)) {
                ymzCodeList.add(departmentMap.getRelatedCode());
            }
        }
        //查询条件为订单编号匹配且查询当前用户所在局级单位对应的订单
        //2025-05-23修改，增加创建人以及创建时间的搜索
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsPurchaseOrder::getPurchaseOrderNo,query.getPurchaseOrderNo());
//        wrapper.eq(EsPurchaseOrder::getRegionCompanyName,sysDept.getName());

        wrapper.and(o-> o
                .or(o1->o1.in(CollectionUtils.isNotEmpty(wcCodeList), EsPurchaseOrder::getRegionCompany, wcCodeList).eq(EsPurchaseOrder::getDataSource, OrderConstant.DATASOURCE_WC))
                .or(o2->o2.in(CollectionUtils.isNotEmpty(ymzCodeList), EsPurchaseOrder::getRegionCompany, ymzCodeList).eq(EsPurchaseOrder::getDataSource, OrderConstant.DATASOURCE_YMZ))
        );

        // 创建时间查询
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCreationDateStart()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCreationDateEnd()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateEnd());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getCreator()), EsPurchaseOrder::getCreator, query.getCreator());
        return esPurchaseOrderMapper.selectList(wrapper);
    }

    @Override
    public List<EsPurchaseOrder> getOrderListByIds(List<String> idList) {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.in(EsPurchaseOrder::getId,idList);
        return esPurchaseOrderMapper.selectList(wrapper);
    }

    @Override
    public OverdueStatisticVO getOverdueOrderGroupByUser(OverdueOrderQuery query) {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = getOverdueUserWrapper(query);
        //分组
        //聚合操作需明确指定.keyword后缀（当使用KEYWORD_TEXT时）
        wrapper.size(25000)
                .groupBy("regionCompanyName.keyword")
//                .groupBy("regionCompanyName.keyword","purchaseOrderNo")
                //合计金额
                .sum(EsPurchaseOrder::getLineItemTotalPrice);
                //分组结果数量设置
        //查询es
        SearchResponse searchResponse = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData = searchResponse.getAggregations().get("regionCompanyName.keywordTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData).getBuckets();
        List<OverdueOrderVO> overdueOrderVoList = new ArrayList<>();
        //遍历组装统计信息
        for (Terms.Bucket bucket : buckets) {
            OverdueOrderVO overdueOrderVo = new OverdueOrderVO();
            //采购单位
            overdueOrderVo.setRegionCompanyName(bucket.getKey().toString());
            //订单数
            overdueOrderVo.setOrderCount((int)bucket.getDocCount());
            //金额合计
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            overdueOrderVo.setOrderAmount(BigDecimal.valueOf(parsedSum.getValue()).divide(new BigDecimal(10000),6, RoundingMode.UP).setScale(6, RoundingMode.HALF_UP));
            overdueOrderVoList.add(overdueOrderVo);
        }
        OverdueStatisticVO statisticVo = new OverdueStatisticVO();
        //合计
        statisticVo.setOrderCount(0);
        statisticVo.setOverdueAmountSum(new BigDecimal(0));
        statisticVo.setSupplierCount(0);
        if(CollUtil.isNotEmpty(overdueOrderVoList)){
            BigDecimal overdueAmountSum = overdueOrderVoList.stream().map(OverdueOrderVO::getOrderAmount).filter(ObjectUtil::isNotNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            statisticVo.setOverdueAmountSum(overdueAmountSum.setScale(2, RoundingMode.UP));
            overdueOrderVoList.forEach(o->
                    o.setOrderAmount(o.getOrderAmount().setScale(2, RoundingMode.UP))
            );
        }
        statisticVo.setOverdueOrders(overdueOrderVoList);
        //获取订单数量
        extractedDealUserCount(query, statisticVo);
        return statisticVo;
    }

    /**
     * 获取订单数量
     * @param query q
     * @param statisticVo vo
     */
    private void extractedDealUserCount(OverdueOrderQuery query, OverdueStatisticVO statisticVo) {
        //计数
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapperOrder = getOverdueUserWrapper(query);
        //聚合操作需明确指定.keyword后缀（当使用KEYWORD_TEXT时）
        wrapperOrder.size(25000)
                .groupBy("regionCompanyName.keyword","purchaseOrderNo");
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapperOrder);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("regionCompanyName.keywordTerms");
        List<? extends Terms.Bucket> buckets2 = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        Map<String, Integer> map = new HashMap<>(64);
        for (Terms.Bucket bucket : buckets2) {
            log.info(bucket.toString());
            //订单合计
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("purchaseOrderNoTerms");
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            map.put(bucket.getKey().toString(),parsedStringTerms.getBuckets().size());
        }
        if(CollUtil.isNotEmpty(statisticVo.getOverdueOrders())){
            statisticVo.getOverdueOrders().forEach(d -> {
                d.setOrderCount(map.get(d.getRegionCompanyName()));
            });
        }
    }

    /**
     * 采购用户查询构造器-采购用户与供应商统计合并使用
     * @param query 自定义
     * @return wrapper
     */
    private LambdaEsQueryWrapper<EsPurchaseOrder> getOverdueUserWrapper(OverdueOrderQuery query) {
        //根据采购用户分组
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购订单编号
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsPurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        //采购用户名称
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsPurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        //供应商名称
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsPurchaseOrder::getSupplierName, query.getSupplierName());
        //采购订单状态
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus()), EsPurchaseOrder::getPurchaseOrderStatus, query.getPurchaseOrderStatus());
        //订单确认日期
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if(ObjectUtil.isNotNull(query.getOrderConfirmationDateStart())){
            wrapper.ge(ObjectUtil.isNotNull(query.getOrderConfirmationDateStart()), EsPurchaseOrder::getOrderConfirmationDate,
                    query.getOrderConfirmationDateStart().atTime(0,0,0).format(formatter));
        }
        if(ObjectUtil.isNotNull(query.getOrderConfirmationDateEnd())){
            wrapper.le(ObjectUtil.isNotNull(query.getOrderConfirmationDateEnd()), EsPurchaseOrder::getOrderConfirmationDate,
                    query.getOrderConfirmationDateEnd().atTime(23,59,59).format(formatter));
        }
        //超时条件 下单时间已经过去10天状态依旧是待发货、待收货,
        wrapper.in(EsPurchaseOrder::getPurchaseOrderStatus,"待发货","待收货")
                .lt(EsPurchaseOrder::getOrderConfirmationDate, LocalDate.now().minusDays(timeOutParam).atTime(0,0,0).format(formatter));
        return wrapper;
    }

    @Override
    public OverdueStatisticVO getOverdueOrderGroupBySupplier(OverdueOrderQuery query) {
        //根据采购用户分组
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = getOverdueUserWrapper(query);
        //分组
        //聚合操作需明确指定.keyword后缀（当使用KEYWORD_TEXT时）
        wrapper.size(25000)
                .groupBy("supplierName.keyword")
                //合计金额
                .sum(EsPurchaseOrder::getLineItemTotalPrice);
        //分组结果数量设置
        //查询es
        SearchResponse searchResponse = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData = searchResponse.getAggregations().get("supplierName.keywordTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData).getBuckets();
        List<OverdueOrderVO> overdueOrderVoList = new ArrayList<>();
        //遍历组装统计信息
        for (Terms.Bucket bucket : buckets) {
            log.info(bucket.toString());
            OverdueOrderVO overdueOrderVo = new OverdueOrderVO();
            //采购单位
            overdueOrderVo.setSupplierName(bucket.getKey().toString());
            //订单数
            overdueOrderVo.setOrderCount((int)bucket.getDocCount());
            //金额合计
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            overdueOrderVo.setOrderAmount(BigDecimal.valueOf(parsedSum.getValue()).divide(new BigDecimal(10000),6, RoundingMode.UP).setScale(6, RoundingMode.HALF_UP));
            overdueOrderVoList.add(overdueOrderVo);
        }
        OverdueStatisticVO statisticVo = new OverdueStatisticVO();
        //合计
        statisticVo.setOrderCount(0);
        statisticVo.setOverdueAmountSum(new BigDecimal(0));
        statisticVo.setSupplierCount(0);
        if(CollUtil.isNotEmpty(overdueOrderVoList)){
            BigDecimal overdueAmountSum = overdueOrderVoList.stream().map(OverdueOrderVO::getOrderAmount).filter(ObjectUtil::isNotNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            statisticVo.setOverdueAmountSum(overdueAmountSum.setScale(2, RoundingMode.UP));
            overdueOrderVoList.forEach(o->
                    o.setOrderAmount(o.getOrderAmount().setScale(2, RoundingMode.UP))
            );
        }
        statisticVo.setOverdueOrders(overdueOrderVoList);
        //获取订单数量
        extractedDealSupplierCount(query, statisticVo);
        return statisticVo;
    }

    /**
     * 获取订单数量-供应商
     * @param query q
     * @param statisticVo vo
     */
    private void extractedDealSupplierCount(OverdueOrderQuery query, OverdueStatisticVO statisticVo) {
        //计数
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapperOrder = getOverdueUserWrapper(query);
        //聚合操作需明确指定.keyword后缀（当使用KEYWORD_TEXT时）
        wrapperOrder.size(25000)
                .groupBy("supplierName.keyword","purchaseOrderNo");
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapperOrder);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("supplierName.keywordTerms");
        List<? extends Terms.Bucket> buckets2 = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        Map<String, Integer> map = new HashMap<>();
        for (Terms.Bucket bucket : buckets2) {
            log.info(bucket.toString());
            //金额合计
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("purchaseOrderNoTerms");
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            map.put(bucket.getKey().toString(),parsedStringTerms.getBuckets().size());
        }
        if(CollUtil.isNotEmpty(statisticVo.getOverdueOrders())){
            statisticVo.getOverdueOrders().forEach(d -> {
                d.setOrderCount(map.get(d.getSupplierName()));
            });
        }
    }

    @Override
    public OverdueStatisticVO getOverdueOrderGroupCenter(OverdueOrderQuery query) {
        //查询构造
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = getCenterQueryWrapper(query);
        //分组
        //聚合操作需明确指定.keyword后缀（当使用KEYWORD_TEXT时）
        wrapper.size(25000)
                .groupBy("regionCompanyName.keyword")
                //合计金额
                .sum(EsPurchaseOrder::getLineItemTotalPrice);
        //分组结果数量设置
        //查询es
        SearchResponse searchResponse = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData = searchResponse.getAggregations().get("regionCompanyName.keywordTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData).getBuckets();
        List<OverdueOrderVO> overdueOrderVoList = new ArrayList<>();
        //遍历组装统计信息
        for (Terms.Bucket bucket : buckets) {
//            log.info(bucket.toString());
            OverdueOrderVO overdueOrderVo = new OverdueOrderVO();
            //采购单位
            overdueOrderVo.setRegionCompanyName(bucket.getKey().toString());
            //订单数
            overdueOrderVo.setOrderCount((int)bucket.getDocCount());
            //金额合计
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            overdueOrderVo.setOrderAmount(BigDecimal.valueOf(parsedSum.getValue()).divide(new BigDecimal(10000),6, RoundingMode.UP).setScale(6, RoundingMode.HALF_UP));
            overdueOrderVoList.add(overdueOrderVo);
        }
        //查询
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapperSupplier = getCenterQueryWrapper(query);
        //注意分词类型字段指定keyword查询
        Long count = esPurchaseOrderMapper.selectCount(wrapperSupplier.distinct("supplierName.keyword"));
        if(CollUtil.isNotEmpty(overdueOrderVoList)){
            overdueOrderVoList.get(0).setSupplierCount(count.intValue());
        }
        OverdueStatisticVO statisticVo = new OverdueStatisticVO();
        //合计
        statisticVo.setOrderCount(0);
        statisticVo.setOverdueAmountSum(new BigDecimal(0));
        statisticVo.setSupplierCount(0);
        if(CollUtil.isNotEmpty(overdueOrderVoList)){
            BigDecimal overdueAmountSum = overdueOrderVoList.stream().map(OverdueOrderVO::getOrderAmount).filter(ObjectUtil::isNotNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            statisticVo.setOverdueAmountSum(overdueAmountSum.setScale(2, RoundingMode.UP));
            overdueOrderVoList.forEach(o->
                    o.setOrderAmount(o.getOrderAmount().setScale(2, RoundingMode.UP))
            );
        }
        statisticVo.setOverdueOrders(overdueOrderVoList);
        //获取订单数量
        extractedDealCenterCount(query,statisticVo);
        return statisticVo;
    }

    /**
     * 获取订单数量
     * @param query q
     * @param statisticVo vo
     */
    private void extractedDealCenterCount(OverdueOrderQuery query, OverdueStatisticVO statisticVo) {
        //计数
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapperOrder = getCenterQueryWrapper(query);
        //聚合操作需明确指定.keyword后缀（当使用KEYWORD_TEXT时）
        wrapperOrder.size(25000)
                .groupBy("regionCompanyName.keyword","purchaseOrderNo");
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapperOrder);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("regionCompanyName.keywordTerms");
        List<? extends Terms.Bucket> buckets2 = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        Map<String, Integer> map = new HashMap<>();
        for (Terms.Bucket bucket : buckets2) {
            log.info(bucket.toString());
            //金额合计
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("purchaseOrderNoTerms");
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            map.put(bucket.getKey().toString(),parsedStringTerms.getBuckets().size());
        }
        if(CollUtil.isNotEmpty(statisticVo.getOverdueOrders())){
            statisticVo.getOverdueOrders().forEach(d -> {
                d.setOrderCount(map.get(d.getRegionCompanyName()));
            });
        }
    }

    @Override
    public SAPageInfo<EsPurchaseOrder> getEsOverdueOrderPage(OverdueOrderQuery query) {
        SAPageInfo<EsPurchaseOrder> saPage = null;
        // 首页
        if ("0".equals(query.getNxtPage())) {
            saPage = esPurchaseOrderMapper.searchAfterPage(lambdaEsOverdueBuildWrapper(query), null, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(saPage.getList())) {
                return new SAPageInfo<>();
            }
        } else if ("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())) {
            SAPageInfo<EsPurchaseOrder> next = esPurchaseOrderMapper.searchAfterPage(lambdaEsOverdueBuildWrapper(query), query.getNextSearchAfter(), query.getSize());
            if (CollUtil.isEmpty(next.getList())) {
                return next;
            }
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage()) && next.getList().size() < query.getSize()) {
                // 设置当前页（只获取顶层数据）
                query.setNxtPage("0");
                next = esPurchaseOrderMapper.searchAfterPage(lambdaEsOverdueBuildWrapper(query), null, query.getSize());
            }
            return next;
        }
        return saPage;
    }

    @Override
    public SAPageInfo<EsPurchaseOrder> getTimeoutWarningOrderPage(OrderTimeoutWarningPageQuery query) {
        SAPageInfo<EsPurchaseOrder> saPage = null;

        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.size(20);
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        if ("-1".equals(query.getNxtPage())) {
            wrapper.orderByAsc(EsPurchaseOrder::getId);
        } else {
            wrapper.orderByDesc(EsPurchaseOrder::getId);
        }
        switch (query.getUserType()) {
            case "1":// 集团采购用户
                wrapper.eq(EsPurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
                break;
            case "2":// 采购用户
                wrapper.not().eq(EsPurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
                break;
            default:
                throw new ValidateCodeException("用户类型参数有误！");
        }
//        // 预警日期为空则不返回订单
//        if (ObjectUtils.isEmpty(query.getWarningStartDay()) || ObjectUtils.isEmpty(query.getWarningEndDay())) {
//            return saPage;
//        }
        // 预警日期为空则不返回订单
        if (ObjectUtils.isEmpty(query.getOrderExpirationDateStart()) || ObjectUtils.isEmpty(query.getOrderExpirationDateEnd())) {
            return saPage;
        }
        //id列表
        wrapper.in(ObjectUtil.isNotEmpty(query.getIds()), EsPurchaseOrder::getId, query.getIds());
        //订单数据来源，比如物采2.0与云梦泽
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDataSource()), EsPurchaseOrder::getDataSource, query.getDataSource());
        //时间查询
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCreationDateStart()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCreationDateEnd()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateEnd());
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateStart()), EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateEnd()), EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd());
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateStart()), EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateEnd()), EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateEnd());
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getDraftTimeStart()), EsPurchaseOrder::getDraftTime, query.getDraftTimeStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getDraftTimeEnd()), EsPurchaseOrder::getDraftTime, query.getDraftTimeEnd());
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getErpSendTimeStart()), EsPurchaseOrder::getErpSendTime, query.getErpSendTimeStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getErpSendTimeEnd()), EsPurchaseOrder::getErpSendTime, query.getErpSendTimeEnd());
        //模糊
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsPurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getLineItemNo()), EsPurchaseOrder::getLineItemNo, query.getLineItemNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierCode()), EsPurchaseOrder::getSupplierCode, query.getSupplierCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsPurchaseOrder::getSupplierName, query.getSupplierName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultNumber()), EsPurchaseOrder::getProcurementResultNumber, query.getProcurementResultNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementSchemeNumber()), EsPurchaseOrder::getProcurementSchemeNumber, query.getProcurementSchemeNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getTrusteeUnitName()), EsPurchaseOrder::getTrusteeUnitName, query.getTrusteeUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getEntrustingUnitName()), EsPurchaseOrder::getEntrustingUnitName, query.getEntrustingUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsPurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInternalOrganizationName()), EsPurchaseOrder::getInternalOrganizationName, query.getInternalOrganizationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getCreator()), EsPurchaseOrder::getCreator, query.getCreator());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanNumber()), EsPurchaseOrder::getProcurementPlanNumber, query.getProcurementPlanNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanLineItemNumber()), EsPurchaseOrder::getProcurementPlanLineItemNumber, query.getProcurementPlanLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementNumber()), EsPurchaseOrder::getFrameworkAgreementNumber, query.getFrameworkAgreementNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementLineItemNumber()), EsPurchaseOrder::getFrameworkAgreementLineItemNumber, query.getFrameworkAgreementLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCategoryName()), EsPurchaseOrder::getMaterialCategoryName, query.getMaterialCategoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialDescription()), EsPurchaseOrder::getMaterialDescription, query.getMaterialDescription());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerCode()), EsPurchaseOrder::getManufacturerCode, query.getManufacturerCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerName()), EsPurchaseOrder::getManufacturerName, query.getManufacturerName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFactoryName()), EsPurchaseOrder::getFactoryName, query.getFactoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInventoryLocationName()), EsPurchaseOrder::getInventoryLocationName, query.getInventoryLocationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultName()), EsPurchaseOrder::getProcurementResultName, query.getProcurementResultName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getContractNo()), EsPurchaseOrder::getContractNo, query.getContractNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRemark()), EsPurchaseOrder::getRemark, query.getRemark());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCode()), EsPurchaseOrder::getMaterialCode, query.getMaterialCode());
        //精确
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderSource()), EsPurchaseOrder::getPurchaseOrderSource, query.getPurchaseOrderSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDomesticOrImported()), EsPurchaseOrder::getDomesticOrImported, query.getDomesticOrImported());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementResultType()), EsPurchaseOrder::getProcurementResultType, query.getProcurementResultType());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMethod()), EsPurchaseOrder::getProcurementMethod, query.getProcurementMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementCategory()), EsPurchaseOrder::getProcurementCategory, query.getProcurementCategory());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementSource()), EsPurchaseOrder::getProcurementSource, query.getProcurementSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getSourcingMethod()), EsPurchaseOrder::getSourcingMethod, query.getSourcingMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMode()), EsPurchaseOrder::getProcurementMode, query.getProcurementMode());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getWorkOrderType()), EsPurchaseOrder::getWorkOrderType, query.getWorkOrderType());
        //是否内部供应商与是否第三方订单是对立关系吗
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getIsInternalSupplier()), EsPurchaseOrder::getIsInternalSupplier, query.getIsInternalSupplier());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getMaterialLevel()), EsPurchaseOrder::getMaterialLevel, query.getMaterialLevel());

        // orderConfirmationDate 订单确认日期 年月日 时分秒
        // purchaseOrderStatus 订单状态 = 待发货
        wrapper.eq(EsPurchaseOrder::getPurchaseOrderStatus, "待发货");
        LocalDate now = LocalDate.now();


//            // 查询预警包含 3 2 1 天的数据，也就是当前日期距离订单确认日期大于等于8天，小于等于10天的数据
//            // 确认日期 >= startDate（即 天数差 <=10）
//            wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, date1.atStartOfDay().format(dateTimeFormatter));
//            // 确认日期 <= endDate（即 天数差 >=8）
//            wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, date3.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));

        if (!ObjectUtils.isEmpty(query.getWarningStartDay()) && !ObjectUtils.isEmpty(query.getWarningEndDay())) {
            // 预警开始时间：1天
            LocalDate date1 = now.minusDays(10 - query.getWarningStartDay() + 1); // 当前日期减10天（下限）
            // 预警结束时间：3天
            LocalDate date3 = now.minusDays(10 - query.getWarningEndDay() + 1);   // 当前日期减8天（上限）
            // 确认日期 >= startDate（即 天数差 <=10）
            wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, date1.atStartOfDay().format(dateTimeFormatter));
            // 确认日期 <= endDate（即 天数差 >=8）
            wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, date3.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));
        }

        if (!ObjectUtils.isEmpty(query.getOrderExpirationDateStart()) && !ObjectUtils.isEmpty(query.getOrderExpirationDateEnd())) {
            // 确认日期 >= startDate（即 天数差 <=10）
            wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, query.getOrderExpirationDateStart().minusDays(timeOutParam).atStartOfDay().format(dateTimeFormatter));
            // 确认日期 <= endDate（即 天数差 >=8）
            wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, query.getOrderExpirationDateEnd().minusDays(timeOutParam).atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));
        }

//        // 1天
//        LocalDate date1 = now.minusDays(10); // 当前日期减10天（下限）
//        // 2天
//        LocalDate date2 = now.minusDays(9); // 当前日期减10天（下限）
//        // 3天
//        LocalDate date3 = now.minusDays(8);   // 当前日期减8天（上限）
//
//        if (ObjectUtils.isEmpty(query.getWarningDay())) {
//            // 查询预警包含 3 2 1 天的数据，也就是当前日期距离订单确认日期大于等于8天，小于等于10天的数据
//            // 确认日期 >= startDate（即 天数差 <=10）
//            wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, date1.atStartOfDay().format(dateTimeFormatter));
//            // 确认日期 <= endDate（即 天数差 >=8）
//            wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, date3.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));
//        } else {
//            switch (query.getWarningDay()) {
//                case 1:
//                    // 确认日期 >= startDate（即 天数差 <=10）
//                    wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, date1.atStartOfDay().format(dateTimeFormatter));
//                    // 确认日期 <= endDate（即 天数差 >=8）
//                    wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, date1.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));
//                    break;
//                case 2:
//                    // 确认日期 >= startDate（即 天数差 <=10）
//                    wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, date2.atStartOfDay().format(dateTimeFormatter));
//                    // 确认日期 <= endDate（即 天数差 >=8）
//                    wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, date2.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));
//                    break;
//                case 3:
//                    // 确认日期 >= startDate（即 天数差 <=10）
//                    wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, date3.atStartOfDay().format(dateTimeFormatter));
//                    // 确认日期 <= endDate（即 天数差 >=8）
//                    wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, date3.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));
//                    break;
//                default:
//                    throw new ValidateCodeException("选择的预警超时（天）有误，请选择正确的预警超时（天）！");
//            }
//        }

        // 首页
        if ("0".equals(query.getNxtPage())) {
            saPage = esPurchaseOrderMapper.searchAfterPage(wrapper, null, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(saPage.getList())) {
                return new SAPageInfo<>();
            }
        } else if ("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())) {
            SAPageInfo<EsPurchaseOrder> next = esPurchaseOrderMapper.searchAfterPage(wrapper, query.getNextSearchAfter(), query.getSize());
            if (CollUtil.isEmpty(next.getList())) {
                return next;
            }
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage()) && next.getList().size() < query.getSize()) {
                // 设置当前页（只获取顶层数据）
                query.setNxtPage("0");
                next = esPurchaseOrderMapper.searchAfterPage(wrapper, null, query.getSize());
            }
            if (null != next && CollectionUtils.isNotEmpty(next.getList())) {
                next.getList().forEach(order -> {
                    // 1. 空值处理：避免 NPE，可根据业务设置默认值或跳过处理
                    LocalDateTime confirmationDateTime = order.getOrderConfirmationDate();

                    // 2. 提取日期并计算天数差（明确变量含义）
                    LocalDate orderConfirmationDate = confirmationDateTime.toLocalDate();
                    long daysBetween = ChronoUnit.DAYS.between(orderConfirmationDate, now);

                    // 3. 安全转换
                    int remainingWarningDays = 10 - Math.toIntExact(daysBetween) + 1; // 安全转换 long → int
                    // 设置 预警超时（天）
                    order.setWarningDay(remainingWarningDays);

                    // 设置 超时日期
                    order.setOrderTimeoutDate(confirmationDateTime.toLocalDate().plusDays(timeOutParam));
                });
            }
            return next;
        }
        if (null != saPage && CollectionUtils.isNotEmpty(saPage.getList())) {
            saPage.getList().forEach(order -> {
                // 1. 空值处理：避免 NPE，可根据业务设置默认值或跳过处理
                LocalDateTime confirmationDateTime = order.getOrderConfirmationDate();

                // 2. 提取日期并计算天数差（明确变量含义）
                LocalDate orderConfirmationDate = confirmationDateTime.toLocalDate();
                long daysBetween = ChronoUnit.DAYS.between(orderConfirmationDate, now);

                // 3. 安全转换
                int remainingWarningDays = 10 - Math.toIntExact(daysBetween) + 1; // 安全转换 long → int
                // 设置 预警超时（天）
                order.setWarningDay(remainingWarningDays);

                // 设置 超时日期
                order.setOrderTimeoutDate(confirmationDateTime.toLocalDate().plusDays(timeOutParam));
            });
        }
        return saPage;
    }

    @Override
    public Integer getTimeoutWarningOrderCount(OrderTimeoutWarningPageQuery query) {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.size(200000);
        wrapper.select(EsPurchaseOrder::getPurchaseOrderNo);
        switch (query.getUserType()) {
            case "1":// 集团采购用户
                wrapper.eq(EsPurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
                break;
            case "2":// 采购用户
                wrapper.not().eq(EsPurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
                break;
            default:
                throw new ValidateCodeException("用户类型参数有误！");
        }
//        // 预警日期为空则不返回订单
//        if (ObjectUtils.isEmpty(query.getWarningStartDay()) || ObjectUtils.isEmpty(query.getWarningEndDay())) {
//            return 0;
//        }
        // 预警日期为空则不返回订单
        if (ObjectUtils.isEmpty(query.getOrderExpirationDateStart()) || ObjectUtils.isEmpty(query.getOrderExpirationDateEnd())) {
            return 0;
        }
        //id列表
        wrapper.in(ObjectUtil.isNotEmpty(query.getIds()), EsPurchaseOrder::getId, query.getIds());
        //订单数据来源，比如物采2.0与云梦泽
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDataSource()), EsPurchaseOrder::getDataSource, query.getDataSource());
        //时间查询
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCreationDateStart()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCreationDateEnd()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateEnd());
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateStart()), EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateEnd()), EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd());
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateStart()), EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateEnd()), EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateEnd());
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getDraftTimeStart()), EsPurchaseOrder::getDraftTime, query.getDraftTimeStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getDraftTimeEnd()), EsPurchaseOrder::getDraftTime, query.getDraftTimeEnd());
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getErpSendTimeStart()), EsPurchaseOrder::getErpSendTime, query.getErpSendTimeStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getErpSendTimeEnd()), EsPurchaseOrder::getErpSendTime, query.getErpSendTimeEnd());
        //模糊
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsPurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getLineItemNo()), EsPurchaseOrder::getLineItemNo, query.getLineItemNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierCode()), EsPurchaseOrder::getSupplierCode, query.getSupplierCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsPurchaseOrder::getSupplierName, query.getSupplierName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultNumber()), EsPurchaseOrder::getProcurementResultNumber, query.getProcurementResultNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementSchemeNumber()), EsPurchaseOrder::getProcurementSchemeNumber, query.getProcurementSchemeNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getTrusteeUnitName()), EsPurchaseOrder::getTrusteeUnitName, query.getTrusteeUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getEntrustingUnitName()), EsPurchaseOrder::getEntrustingUnitName, query.getEntrustingUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsPurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInternalOrganizationName()), EsPurchaseOrder::getInternalOrganizationName, query.getInternalOrganizationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getCreator()), EsPurchaseOrder::getCreator, query.getCreator());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanNumber()), EsPurchaseOrder::getProcurementPlanNumber, query.getProcurementPlanNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanLineItemNumber()), EsPurchaseOrder::getProcurementPlanLineItemNumber, query.getProcurementPlanLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementNumber()), EsPurchaseOrder::getFrameworkAgreementNumber, query.getFrameworkAgreementNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementLineItemNumber()), EsPurchaseOrder::getFrameworkAgreementLineItemNumber, query.getFrameworkAgreementLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCategoryName()), EsPurchaseOrder::getMaterialCategoryName, query.getMaterialCategoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialDescription()), EsPurchaseOrder::getMaterialDescription, query.getMaterialDescription());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerCode()), EsPurchaseOrder::getManufacturerCode, query.getManufacturerCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerName()), EsPurchaseOrder::getManufacturerName, query.getManufacturerName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFactoryName()), EsPurchaseOrder::getFactoryName, query.getFactoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInventoryLocationName()), EsPurchaseOrder::getInventoryLocationName, query.getInventoryLocationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultName()), EsPurchaseOrder::getProcurementResultName, query.getProcurementResultName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getContractNo()), EsPurchaseOrder::getContractNo, query.getContractNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRemark()), EsPurchaseOrder::getRemark, query.getRemark());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCode()), EsPurchaseOrder::getMaterialCode, query.getMaterialCode());
        //精确
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderSource()), EsPurchaseOrder::getPurchaseOrderSource, query.getPurchaseOrderSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDomesticOrImported()), EsPurchaseOrder::getDomesticOrImported, query.getDomesticOrImported());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementResultType()), EsPurchaseOrder::getProcurementResultType, query.getProcurementResultType());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMethod()), EsPurchaseOrder::getProcurementMethod, query.getProcurementMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementCategory()), EsPurchaseOrder::getProcurementCategory, query.getProcurementCategory());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementSource()), EsPurchaseOrder::getProcurementSource, query.getProcurementSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getSourcingMethod()), EsPurchaseOrder::getSourcingMethod, query.getSourcingMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMode()), EsPurchaseOrder::getProcurementMode, query.getProcurementMode());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getWorkOrderType()), EsPurchaseOrder::getWorkOrderType, query.getWorkOrderType());
        //是否内部供应商与是否第三方订单是对立关系吗
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getIsInternalSupplier()), EsPurchaseOrder::getIsInternalSupplier, query.getIsInternalSupplier());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getMaterialLevel()), EsPurchaseOrder::getMaterialLevel, query.getMaterialLevel());

        // orderConfirmationDate 订单确认日期 年月日 时分秒
        // purchaseOrderStatus 订单状态 = 待发货
        wrapper.eq(EsPurchaseOrder::getPurchaseOrderStatus, "待发货");
        LocalDate now = LocalDate.now();


//            // 查询预警包含 3 2 1 天的数据，也就是当前日期距离订单确认日期大于等于8天，小于等于10天的数据
//            // 确认日期 >= startDate（即 天数差 <=10）
//            wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, date1.atStartOfDay().format(dateTimeFormatter));
//            // 确认日期 <= endDate（即 天数差 >=8）
//            wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, date3.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));

        if (!ObjectUtils.isEmpty(query.getWarningStartDay()) && !ObjectUtils.isEmpty(query.getWarningEndDay())) {
            // 预警开始时间：1天
            LocalDate date1 = now.minusDays(10 - query.getWarningStartDay() + 1); // 当前日期减10天（下限）
            // 预警结束时间：3天
            LocalDate date3 = now.minusDays(10 - query.getWarningEndDay() + 1);   // 当前日期减8天（上限）
            // 确认日期 >= startDate（即 天数差 <=10）
            wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, date1.atStartOfDay().format(dateTimeFormatter));
            // 确认日期 <= endDate（即 天数差 >=8）
            wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, date3.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));
        }

        if (!ObjectUtils.isEmpty(query.getOrderExpirationDateStart()) && !ObjectUtils.isEmpty(query.getOrderExpirationDateEnd())) {
            // 确认日期 >= startDate（即 天数差 <=10）
            wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, query.getOrderExpirationDateStart().minusDays(timeOutParam).atStartOfDay().format(dateTimeFormatter));
            // 确认日期 <= endDate（即 天数差 >=8）
            wrapper.le(EsPurchaseOrder::getOrderConfirmationDate, query.getOrderExpirationDateEnd().minusDays(timeOutParam).atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter));
        }
        wrapper.groupBy(EsPurchaseOrder::getPurchaseOrderNo);
        SearchResponse searchResponse = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        return buckets.size();
    }

    @Override
    public void export(OrderTimeoutWarningPageQuery query, HttpServletRequest req, HttpServletResponse resp) {
        query.setSize(10000);
        query.setNxtPage("0");
        try {
            SAPageInfo<EsPurchaseOrder> timeoutWarningOrderPage = this.getTimeoutWarningOrderPage(query);
            List<PurchaseOrderExportVO> exports = new ArrayList<>();
            int i = 1;
            for (EsPurchaseOrder purchaseOrder : timeoutWarningOrderPage.getList()) {
                PurchaseOrderExportVO exportVO = new PurchaseOrderExportVO();
                BeanUtils.copyProperties(purchaseOrder, exportVO);
                exportVO.setRowNumber(i);
                exportVO.setQuantity(purchaseOrder.getQuantity() ==null?0:purchaseOrder.getQuantity().intValue());
                i++;
                exports.add(exportVO);
            }
            OutputStream outputStream = FileUtils.initDownload(req, resp, "超时订单预警.xlsx");
            //导出到excel
            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("超时订单预警", "数据"),
                    PurchaseOrderExportVO.class, exports);
            //写入信息
            workbook.write(outputStream);
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

    private LambdaEsQueryWrapper<EsPurchaseOrder> lambdaEsOverdueBuildWrapper(OverdueOrderQuery query) {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.size(20);
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        if ("-1".equals(query.getNxtPage())) {
            wrapper.orderByAsc(EsPurchaseOrder::getId);
        } else {
            wrapper.orderByDesc(EsPurchaseOrder::getId);
        }
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //状态多选查询
        if(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus())){
            List<String> statusList = Arrays.asList(query.getPurchaseOrderStatus().split(StrUtil.COMMA));
            wrapper.in(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus()), EsPurchaseOrder::getPurchaseOrderStatus, statusList);
        }
        //精确查询
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsPurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsPurchaseOrder::getSupplierName, query.getSupplierName());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsPurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        //订单确认日期
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if(ObjectUtil.isNotNull(query.getOrderConfirmationDateStart())){
            wrapper.ge(ObjectUtil.isNotNull(query.getOrderConfirmationDateStart()), EsPurchaseOrder::getOrderConfirmationDate,
                    query.getOrderConfirmationDateStart().atTime(0,0,0).format(formatter));
        }
        if(ObjectUtil.isNotNull(query.getOrderConfirmationDateEnd())){
            wrapper.le(ObjectUtil.isNotNull(query.getOrderConfirmationDateEnd()), EsPurchaseOrder::getOrderConfirmationDate,
                    query.getOrderConfirmationDateEnd().atTime(23,59,59).format(formatter));
        }
        //超时条件 下单时间已经过去10天状态依旧是待发货、待收货,
        wrapper.in(EsPurchaseOrder::getPurchaseOrderStatus,"待发货","待收货")
                .lt(EsPurchaseOrder::getOrderConfirmationDate, LocalDate.now().minusDays(timeOutParam).atTime(0,0,0).format(formatter));
        return wrapper;
    }

    private static LambdaEsQueryWrapper<EsPurchaseOrder> getCenterQueryWrapper(OverdueOrderQuery query) {
        //根据采购用户分组
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购订单编号
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsPurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        //采购用户名称.中国石油天然气集团公司
        wrapper.eq(EsPurchaseOrder::getRegionCompanyName,"中国石油天然气集团公司");
        //供应商名称
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsPurchaseOrder::getSupplierName, query.getSupplierName());
        //采购订单状态
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus()), EsPurchaseOrder::getPurchaseOrderStatus, query.getPurchaseOrderStatus());
        //订单确认日期
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if(ObjectUtil.isNotNull(query.getOrderConfirmationDateStart())){
            wrapper.ge(ObjectUtil.isNotNull(query.getOrderConfirmationDateStart()), EsPurchaseOrder::getOrderConfirmationDate,
                    query.getOrderConfirmationDateStart().atTime(0,0,0).format(formatter));
        }
        if(ObjectUtil.isNotNull(query.getOrderConfirmationDateEnd())){
            wrapper.le(ObjectUtil.isNotNull(query.getOrderConfirmationDateEnd()), EsPurchaseOrder::getOrderConfirmationDate,
                    query.getOrderConfirmationDateEnd().atTime(23,59,59).format(formatter));
        }
        //超时条件 下单时间已经过去10天状态依旧是待发货、待收货,
        wrapper.in(EsPurchaseOrder::getPurchaseOrderStatus,"待发货","待收货")
                .lt(EsPurchaseOrder::getOrderConfirmationDate, LocalDate.now().minusDays(11).atTime(0,0,0).format(formatter));
        return wrapper;
    }

    private LambdaEsQueryWrapper<EsPurchaseOrder> lambdaEsBuildWrapper(PurchaseOrderPageQuery query) {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.size(20);
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        if ("-1".equals(query.getNxtPage())) {
            wrapper.orderByAsc(EsPurchaseOrder::getId);
        } else {
            wrapper.orderByDesc(EsPurchaseOrder::getId);
        }
        //id列表
        wrapper.in(ObjectUtil.isNotEmpty(query.getIds()), EsPurchaseOrder::getId, query.getIds());
        //状态多选查询
        if(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus())){
            List<String> statusList = Arrays.asList(query.getPurchaseOrderStatus().split(StrUtil.COMMA));
            wrapper.in(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus()), EsPurchaseOrder::getPurchaseOrderStatus, statusList);
        }
        //订单数据来源，比如物采2.0与云梦泽
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDataSource()), EsPurchaseOrder::getDataSource,query.getDataSource());
        //时间查询
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCreationDateStart()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCreationDateEnd()), EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateStart()), EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateEnd()), EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateStart()), EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateEnd()), EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getDraftTimeStart()), EsPurchaseOrder::getDraftTime, query.getDraftTimeStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getDraftTimeEnd()), EsPurchaseOrder::getDraftTime, query.getDraftTimeEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getErpSendTimeStart()), EsPurchaseOrder::getErpSendTime, query.getErpSendTimeStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getErpSendTimeEnd()), EsPurchaseOrder::getErpSendTime, query.getErpSendTimeEnd());
        //模糊
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsPurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getLineItemNo()), EsPurchaseOrder::getLineItemNo, query.getLineItemNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierCode()), EsPurchaseOrder::getSupplierCode, query.getSupplierCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsPurchaseOrder::getSupplierName, query.getSupplierName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultNumber()), EsPurchaseOrder::getProcurementResultNumber, query.getProcurementResultNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementSchemeNumber()), EsPurchaseOrder::getProcurementSchemeNumber, query.getProcurementSchemeNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getTrusteeUnitName()), EsPurchaseOrder::getTrusteeUnitName, query.getTrusteeUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getEntrustingUnitName()), EsPurchaseOrder::getEntrustingUnitName, query.getEntrustingUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRegionCompany()), EsPurchaseOrder::getRegionCompany, query.getRegionCompany());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsPurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInternalOrganizationName()), EsPurchaseOrder::getInternalOrganizationName, query.getInternalOrganizationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getCreator()), EsPurchaseOrder::getCreator, query.getCreator());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanNumber()), EsPurchaseOrder::getProcurementPlanNumber, query.getProcurementPlanNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanLineItemNumber()), EsPurchaseOrder::getProcurementPlanLineItemNumber, query.getProcurementPlanLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementNumber()), EsPurchaseOrder::getFrameworkAgreementNumber, query.getFrameworkAgreementNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementLineItemNumber()), EsPurchaseOrder::getFrameworkAgreementLineItemNumber, query.getFrameworkAgreementLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCategoryName()), EsPurchaseOrder::getMaterialCategoryName, query.getMaterialCategoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCategoryCode()), EsPurchaseOrder::getMaterialCategoryCode, query.getMaterialCategoryCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialDescription()), EsPurchaseOrder::getMaterialDescription, query.getMaterialDescription());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerCode()), EsPurchaseOrder::getManufacturerCode, query.getManufacturerCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerName()), EsPurchaseOrder::getManufacturerName, query.getManufacturerName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFactoryName()), EsPurchaseOrder::getFactoryName, query.getFactoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInventoryLocationName()), EsPurchaseOrder::getInventoryLocationName, query.getInventoryLocationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultName()), EsPurchaseOrder::getProcurementResultName, query.getProcurementResultName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getContractNo()), EsPurchaseOrder::getContractNo, query.getContractNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRemark()), EsPurchaseOrder::getRemark, query.getRemark());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCode()), EsPurchaseOrder::getMaterialCode, query.getMaterialCode());
        //精确
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderSource()), EsPurchaseOrder::getPurchaseOrderSource, query.getPurchaseOrderSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDomesticOrImported()), EsPurchaseOrder::getDomesticOrImported, query.getDomesticOrImported());
//        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus()), EsPurchaseOrder::getPurchaseOrderStatus, query.getPurchaseOrderStatus());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementResultType()), EsPurchaseOrder::getProcurementResultType, query.getProcurementResultType());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMethod()), EsPurchaseOrder::getProcurementMethod, query.getProcurementMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementCategory()), EsPurchaseOrder::getProcurementCategory, query.getProcurementCategory());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementSource()), EsPurchaseOrder::getProcurementSource, query.getProcurementSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getSourcingMethod()), EsPurchaseOrder::getSourcingMethod, query.getSourcingMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMode()), EsPurchaseOrder::getProcurementMode, query.getProcurementMode());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getWorkOrderType()), EsPurchaseOrder::getWorkOrderType, query.getWorkOrderType());
        //是否内部供应商与是否第三方订单是对立关系吗
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getIsInternalSupplier()), EsPurchaseOrder::getIsInternalSupplier, query.getIsInternalSupplier());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getMaterialLevel()), EsPurchaseOrder::getMaterialLevel, query.getMaterialLevel());
        return wrapper;
    }
}
