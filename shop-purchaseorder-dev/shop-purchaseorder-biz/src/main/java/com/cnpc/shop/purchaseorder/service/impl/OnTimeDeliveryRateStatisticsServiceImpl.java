package com.cnpc.shop.purchaseorder.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSONObject;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.dto.OnTimeDeliveryRateStatisticsListDTO;
import com.cnpc.shop.purchaseorder.enums.StatisticsDimensionTypeEnum;
import com.cnpc.shop.purchaseorder.query.overdueorder.TimelyDeliveryQuery;
import com.cnpc.shop.purchaseorder.service.OnTimeDeliveryRateStatisticsService;
import com.cnpc.shop.purchaseorder.vo.OnTimeDeliveryRateStatisticsCumulativeExportVO;
import com.cnpc.shop.purchaseorder.vo.OnTimeDeliveryRateStatisticsExport;
import com.cnpc.shop.purchaseorder.vo.OnTimeDeliveryRateStatisticsExportVO;
import com.cnpc.shop.purchaseorder.vo.PurchaseOrderExport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.ScriptQueryBuilder;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Cardinality;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.util.*;
import java.util.stream.Collectors;

import static com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant.OVERDUE_START_TIME;

/**
 * 到货及时率统计
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnTimeDeliveryRateStatisticsServiceImpl implements OnTimeDeliveryRateStatisticsService {

    private final RestHighLevelClient restHighLevelClient;

    private final RemoteDictService remoteDictService;

    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String ES_INDEX = "purchase_order";

    private static final Integer PRECISION_THRESHOLD = 40000;

    /**
     * 字典map
     *
     * @return map
     */
    private Map<String, String> getDictSupplierMap() {
        List<SysDictItem> supplierDictItem = remoteDictService.getDictByTypeFromIn(OverdueStatisticConstant.SUPPLIER_DICT, SecurityConstants.FROM_IN).getData();
        if (CollUtil.isEmpty(supplierDictItem)) {
            return new HashMap<>(4);
        }
        //转字典map
        return supplierDictItem.stream().filter(d -> CharSequenceUtil.isNotBlank(d.getValue())).collect(Collectors.toMap(SysDictItem::getValue, SysDictItem::getLabel));
    }

    /**
     * 设置到货及时率
     *
     * @param dto 需要设置的dto对象
     */
    private void setUpOnTimeDeliveryRate(OnTimeDeliveryRateStatisticsListDTO dto) {
        // 到货及时率：1-（（到货超过 10 天的订单数量 + 超过 10 天未到货的订单数量）/ 有效订单总数量）
        BigDecimal value = BigDecimal.ONE.subtract(divideAndRound(dto.getOverdueOrderQuantity().toString(), dto.getValidOrderQuantity().toString()));
        dto.setOnTimeDeliveryRate(value.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
        // 上一月的到货及时率
        BigDecimal preSubtract = BigDecimal.ONE.subtract(divideAndRound(dto.getPreviousOverdueOrderQuantity().toString(), dto.getPreviousValidOrderQuantity().toString()));
        dto.setPreviousOnTimeDeliveryRate(preSubtract.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
    }

    /**
     * 除法运算
     *
     * @param dividend
     * @param divisor
     * @return
     */
    public BigDecimal divideAndRound(String dividend, String divisor) {
        if (!StringUtils.hasText(dividend) || !StringUtils.hasText(divisor)) {
            return BigDecimal.ZERO;
        }
        if (dividend.equals("0") || divisor.equals("0")) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(dividend)
                .divide(new BigDecimal(divisor), 4, RoundingMode.HALF_UP);
    }

    @Override
    public List<OnTimeDeliveryRateStatisticsListDTO> supplierStatisticsList(TimelyDeliveryQuery query) {
        // 年度不能为空
        Integer year = query.getYear();
        // 类型type 如果为空则以年维度进行统计，每个供应商一条数据
        String type = query.getType();
        // 供应商code如果为空，则统计所有供应商的数据
        String supplierCode = query.getSupplierCode();
        Integer startYear = query.getStartYear();
        Integer endYear = query.getEndYear();
        String monthsStr = query.getMonths();
        List<Integer> months = new ArrayList<>();
        // 1. 校验
        if (null == type) {
            throw new ValidateCodeException("类型不能为空！");
        }
        if ((StatisticsDimensionTypeEnum.MONTHLY.getCode().equals(type) || StatisticsDimensionTypeEnum.QUARTERLY.getCode().equals(type)) && ObjectUtils.isEmpty(year)) {
            throw new ValidateCodeException("请选择年度！");
        }
        if (StatisticsDimensionTypeEnum.YEARLY.getCode().equals(type) && !(!ObjectUtils.isEmpty(startYear) && !ObjectUtils.isEmpty(endYear))) {
            throw new ValidateCodeException("请选择年度");
        }
        if (StatisticsDimensionTypeEnum.DATE.getCode().equals(type) && !(!ObjectUtils.isEmpty(query.getStartDate()) && !ObjectUtils.isEmpty(query.getEndDate()))) {
            throw new ValidateCodeException("请选择日期");
        }
        if (StatisticsDimensionTypeEnum.MONTHLY.getCode().equals(type)) {
            if (!StringUtils.hasText(monthsStr)) {
                months.addAll(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12));
            } else {
                for (String month : monthsStr.split(",")) {
                    months.add(Integer.parseInt(month));
                }
            }
        }
        // 2.数据初始化
        // 获取第一天（1月1日）
        LocalDate firstDay = ObjectUtils.isEmpty(year) ? null : Year.of(year).atDay(1);
        // 获取最后一天（12月31日）
        LocalDate lastDay = ObjectUtils.isEmpty(year) ? null : Year.of(year).atDay(Year.of(year).length());
        // 获取开始时间（2025-01-01 00:00:00）
        String startDate = ObjectUtils.isEmpty(firstDay) ? null : firstDay.atStartOfDay().format(dateTimeFormatter);
        // 获取结束时间（2025-12-31 12:59:59）
        String endDate = ObjectUtils.isEmpty(lastDay) ? null : lastDay.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter);
        // 上一年的第一天与最后一天
        // 获取上一年的开始时间（2024-01-01 00:00:00）
        String lastStartDate = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(1).atStartOfDay().format(dateTimeFormatter);
        String lastStartDateOnYmd = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(1).atStartOfDay().format(dateFormatter);
        String subtractTenLastStartDate = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(1).atStartOfDay().minusDays(10).format(dateTimeFormatter);
        // 获取上一年结束时间（2024-12-31 12:59:59）
        String lastEndDate = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(Year.of(year - 1).length()).atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter);
        String lastEndDateOnYmd = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(Year.of(year - 1).length()).atTime(23, 59, 59, 999_999_999).format(dateFormatter);
        String subtractTenLastEndDate = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(Year.of(year - 1).length()).atTime(23, 59, 59, 999_999_999).minusDays(10).format(dateTimeFormatter);
        // 1. 获取当前年
        int currentYear = LocalDate.now().getYear();
        // 2. 获取当前月（1-12）
        int currentMonth = LocalDate.now().getMonthValue();
        // 3. 获取当前季度（1-4）
        int currentQuarter = LocalDate.now().get(IsoFields.QUARTER_OF_YEAR);
        // 针对统计维度是年的日期进行特殊处理
        if (StatisticsDimensionTypeEnum.YEARLY.getCode().equals(type)) {
            firstDay = Year.of(startYear - 1).atDay(1);
            lastDay = Year.of(endYear).atDay(Year.of(endYear).length());
            startDate = firstDay.atStartOfDay().format(dateTimeFormatter);
            endDate = lastDay.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter);
        }
        // 针对统计维度是日期的进行特殊处理
        if (StatisticsDimensionTypeEnum.DATE.getCode().equals(type)) {
            firstDay = query.getStartDate();
            lastDay = query.getEndDate();
            startDate = firstDay.atStartOfDay().format(dateTimeFormatter);
            endDate = lastDay.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter);
        }
        // 开始时间字符串
        String startDateOnYmd = ObjectUtils.isEmpty(firstDay) ? null : firstDay.atStartOfDay().format(dateFormatter);
        // 往前减十天的开始时间
        String subtractTenStartDate = ObjectUtils.isEmpty(firstDay) ? null : firstDay.atStartOfDay().minusDays(10).format(dateTimeFormatter);
        String endDateOnYmd = ObjectUtils.isEmpty(lastDay) ? null : lastDay.atTime(23, 59, 59, 999_999_999).format(dateFormatter);
        String subtractTenEndDate = ObjectUtils.isEmpty(lastDay) ? null : lastDay.atTime(23, 59, 59, 999_999_999).minusDays(10).format(dateTimeFormatter);
        // 3.统计
        StatisticsDimensionTypeEnum typeEnum = StatisticsDimensionTypeEnum.fromCode(type);
        if (ObjectUtils.isEmpty(typeEnum)) {
            throw new ValidateCodeException("类型参数有误！");
        }
        // 返回结果
        List<OnTimeDeliveryRateStatisticsListDTO> result = new ArrayList<>();
        // 超过10天未到货的订单数量Map
        Map<String, Map<Integer, Long>> overtimeGoodsAfloatMap;
        // 到货超过10天的订单数量Map
        Map<String, Map<Integer, Long>> overtimeHaveArrivedMap;
        // 未超时订单数量Map
        Map<String, Map<Integer, Long>> unexpiredOrderMap;
        // 有效订单总数量Map
        Map<String, Map<Integer, Long>> effectiveOrderMap;

        switch (typeEnum) {
            case MONTHLY: // 月度
                // 超过10天未到货的订单数量：订单确认时间区间 里 收货时间为空的数据
                overtimeGoodsAfloatMap = queryOvertimeGoodsAfloatOnMouth(subtractTenStartDate, subtractTenEndDate, supplierCode);
                // 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
                overtimeHaveArrivedMap = queryOvertimeHaveArrivedOnMouth(subtractTenStartDate, subtractTenEndDate, supplierCode);
                // 当期未超时订单：订单确认时间区间 里 收货时间与订单确认时间差不超过10天的， 且 收货日期再本期内
                unexpiredOrderMap = queryUnexpiredOrderOnMouth(subtractTenStartDate, startDateOnYmd, endDate, endDateOnYmd, supplierCode);
                // 有效订单总数量：当期超时+当期未超时的订单数之和
                effectiveOrderMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(overtimeGoodsAfloatMap);add(overtimeHaveArrivedMap);add(unexpiredOrderMap);}});
                // 获取去年每月的超时订单数量
                Map<String, Map<Integer, Long>> lastOvertimeMap = queryExpiredOrderOnMouth(subtractTenLastStartDate, subtractTenLastEndDate, supplierCode);
                // 获取去年每月的未超时订单
                Map<String, Map<Integer, Long>> lastUnexpiredOrderMap = queryUnexpiredOrderOnMouth(subtractTenLastStartDate, lastStartDateOnYmd, lastEndDate, lastEndDateOnYmd, supplierCode);
                // 获取去年每月的有效订单数量
                Map<String, Map<Integer, Long>> lastValidMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(lastOvertimeMap);add(lastUnexpiredOrderMap);}});

                // 赋值并计算
                if (!ObjectUtils.isEmpty(effectiveOrderMap)) {
                    for (String code : effectiveOrderMap.keySet()) {
                        for (Integer month : effectiveOrderMap.get(code).keySet()) {
                            // 统计月，则不包含当前月(只展示已过完的)
                            if (currentYear == year && month > currentMonth) {
                                continue;
                            }
                            // 如果不为空，则只展示包含的月份
                            if (!CollectionUtils.isEmpty(months) && !months.contains(month)) {
                                continue;
                            }
                            OnTimeDeliveryRateStatisticsListDTO dto = new OnTimeDeliveryRateStatisticsListDTO();
                            dto.setSupplierCode(code);
                            dto.setYear(year);
                            dto.setMonth(month);
                            // 有效订单数量
                            dto.setValidOrderQuantity(effectiveOrderMap.get(code).get(month).intValue());
                            // 上一月有效订单数量
                            if (month == 1) {
                                if (lastValidMap.containsKey(code)) {
                                    dto.setPreviousValidOrderQuantity(lastValidMap.get(code).get(12).intValue());
                                }
                            } else {
                                dto.setPreviousValidOrderQuantity(effectiveOrderMap.get(code).get(month - 1).intValue());
                            }
                            // 超过10天未到货的订单数量
                            if (null != overtimeGoodsAfloatMap && overtimeGoodsAfloatMap.containsKey(code)) {
                                dto.setUnreceivedQuantity(overtimeGoodsAfloatMap.get(code).get(month).intValue());
                            }
                            // 到货超过10天的订单数量
                            if (null != overtimeHaveArrivedMap && overtimeHaveArrivedMap.containsKey(code)) {
                                dto.setExcessiveDeliveryTimeQuantity(overtimeHaveArrivedMap.get(code).get(month).intValue());
                            }
                            // 超时订单数量： 前两个值相加得出
                            dto.setOverdueOrderQuantity(dto.getUnreceivedQuantity() + dto.getExcessiveDeliveryTimeQuantity());
                            // 上一月的超时订单数量
                            if (month == 1) {
                                if (lastOvertimeMap.containsKey(code)) {
                                    dto.setPreviousOverdueOrderQuantity(lastOvertimeMap.get(code).get(12).intValue());
                                }
                            } else {
                                BigDecimal previousOverdueOrder = BigDecimal.ZERO;
                                if (null != overtimeGoodsAfloatMap && overtimeGoodsAfloatMap.containsKey(code)) {
                                    previousOverdueOrder = previousOverdueOrder.add(new BigDecimal(overtimeGoodsAfloatMap.get(code).get(month - 1)));
                                }
                                if (null != overtimeHaveArrivedMap && overtimeHaveArrivedMap.containsKey(code)) {
                                    previousOverdueOrder = previousOverdueOrder.add(new BigDecimal(overtimeHaveArrivedMap.get(code).get(month - 1)));
                                }
                                dto.setPreviousOverdueOrderQuantity(previousOverdueOrder.intValue());
                            }
                            // 设置到货及时率
                            setUpOnTimeDeliveryRate(dto);
                            result.add(dto);
                        }
                    }
                }
                // 同比环比
                for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
                    dto.setYear(year);
                    // 计算环比增长率 = (本期数值 - 上期数值) / 上期数值 × 100%
                    BigDecimal x1 = BigDecimal.ZERO;
                    BigDecimal x2 = BigDecimal.ZERO;
                    if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                        x1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                    }
                    if (StringUtils.hasText(dto.getPreviousOnTimeDeliveryRate())) {
                        x2 = divideAndRound(new BigDecimal(dto.getPreviousOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                    }
                    BigDecimal numerator = x1.subtract(x2);
                    if (BigDecimal.ZERO.compareTo(x2) != 0) {
                        dto.setQoqRatio(numerator.divide(x2, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
                    } else {
                        dto.setQoqRatio(BigDecimal.ZERO + "%");
                    }

                    // 计算同比 = (本期数值 - 上一同期数值) / 上一同期数值 × 100%
                    BigDecimal yoyX1 = BigDecimal.ZERO;
                    BigDecimal yoyX2 = BigDecimal.ZERO;
                    if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                        yoyX1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                    }
                    if (!ObjectUtils.isEmpty(lastOvertimeMap) && lastOvertimeMap.containsKey(dto.getSupplierCode()) && !ObjectUtils.isEmpty(lastValidMap) && lastValidMap.containsKey(dto.getSupplierCode())) {
                        // 上一同期到货及时率
                        // 有效
                        Long overtime = lastOvertimeMap.get(dto.getSupplierCode()).get(dto.getMonth());
                        // 超时
                        Long valid = lastValidMap.get(dto.getSupplierCode()).get(dto.getMonth());
                        if (valid != 0) {
                            BigDecimal value = BigDecimal.ONE.subtract(divideAndRound(valid.toString(), overtime.toString()));
                            yoyX2 = value.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
                        }
                    }
                    if (BigDecimal.ZERO.compareTo(yoyX2) != 0) {
                        dto.setYoyRatio(yoyX1.subtract(yoyX2).divide(yoyX2, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) + "%");
                    } else {
                        dto.setYoyRatio(BigDecimal.ZERO + "%");
                    }
                }
                break;
            case QUARTERLY: // 季度
                // 超过10天未到货的订单数量：订单确认时间区间 里 收货时间为空的数据
                overtimeGoodsAfloatMap = queryOvertimeGoodsAfloatOnQuarter(subtractTenStartDate, subtractTenEndDate, supplierCode);
                // 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
                overtimeHaveArrivedMap = queryOvertimeHaveArrivedOnQuarter(subtractTenStartDate, subtractTenEndDate, supplierCode);
                // 当期未超时订单：订单确认时间区间 里 收货时间与订单确认时间差不超过10天的， 且 收货日期再本期内
                unexpiredOrderMap = queryUnexpiredOrderOnQuarter(subtractTenStartDate, startDateOnYmd, endDate, endDateOnYmd, supplierCode);
                // 有效订单总数量：当期超时+当期未超时的订单数之和
                effectiveOrderMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(overtimeGoodsAfloatMap);add(overtimeHaveArrivedMap);add(unexpiredOrderMap);}});
                // 获取去年每季度的超时订单数量
                Map<String, Map<Integer, Long>> lastQuarterOvertimeMap = queryExpiredOrderOnQuarter(subtractTenLastStartDate, subtractTenLastEndDate, supplierCode);
                // 获取去年每季度的未超时订单
                Map<String, Map<Integer, Long>> lastQuarterUnexpiredOrderMap = queryUnexpiredOrderOnQuarter(subtractTenLastStartDate, lastStartDateOnYmd, lastEndDate, lastEndDateOnYmd, supplierCode);
                // 获取去年每季度的有效订单数量
                Map<String, Map<Integer, Long>> lastQuarterValidMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(lastQuarterOvertimeMap);add(lastQuarterUnexpiredOrderMap);}});


                // 赋值并计算
                if (!ObjectUtils.isEmpty(effectiveOrderMap)) {
                    for (String code : effectiveOrderMap.keySet()) {
                        for (Integer quarter : effectiveOrderMap.get(code).keySet()) {
                            // 统计季度，不包含当前季度(只展示已过完的)
                            if (currentYear == year && quarter > currentQuarter) {
                                continue;
                            }
                            OnTimeDeliveryRateStatisticsListDTO dto = new OnTimeDeliveryRateStatisticsListDTO();
                            dto.setSupplierCode(code);
                            dto.setYear(year);
                            dto.setQuarter(quarter);
                            // 有效订单数量
                            dto.setValidOrderQuantity(effectiveOrderMap.get(code).get(quarter).intValue());

                            // 上一季有效订单数量
                            if (quarter == 1) {
                                if (lastQuarterValidMap.containsKey(code)) {
                                    dto.setPreviousValidOrderQuantity(lastQuarterValidMap.get(code).get(4).intValue());
                                }
                            } else {
                                dto.setPreviousValidOrderQuantity(effectiveOrderMap.get(code).get(quarter - 1).intValue());
                            }

                            // 超过10天未到货的订单数量
                            if (overtimeGoodsAfloatMap.containsKey(code)) {
                                dto.setUnreceivedQuantity(overtimeGoodsAfloatMap.get(code).get(quarter).intValue());
                            }
                            // 到货超过10天的订单数量
                            if (overtimeHaveArrivedMap.containsKey(code)) {
                                dto.setExcessiveDeliveryTimeQuantity(overtimeHaveArrivedMap.get(code).get(quarter).intValue());
                            }

                            // 超时订单数量： 前两个值相加得出
                            dto.setOverdueOrderQuantity(dto.getUnreceivedQuantity() + dto.getExcessiveDeliveryTimeQuantity());

                            // 上一季的超时订单数量
                            if (quarter == 1) {
                                if (lastQuarterOvertimeMap.containsKey(code)) {
                                    dto.setPreviousOverdueOrderQuantity(lastQuarterOvertimeMap.get(code).get(4).intValue());
                                }
                            } else {
                                BigDecimal previousOverdueOrder = BigDecimal.ZERO;
                                if (overtimeGoodsAfloatMap.containsKey(code)) {
                                    previousOverdueOrder = previousOverdueOrder.add(new BigDecimal(overtimeGoodsAfloatMap.get(code).get(quarter - 1)));
                                }
                                if (overtimeHaveArrivedMap.containsKey(code)) {
                                    previousOverdueOrder = previousOverdueOrder.add(new BigDecimal(overtimeHaveArrivedMap.get(code).get(quarter - 1)));
                                }
                                dto.setPreviousOverdueOrderQuantity(previousOverdueOrder.intValue());
                            }
                            // 设置到货及时率
                            setUpOnTimeDeliveryRate(dto);
                            result.add(dto);
                        }
                    }
                }

                // 同比环比
                for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
                    dto.setYear(year);
                    // 计算环比增长率 = (本期数值 - 上期数值) / 上期数值 × 100%
                    BigDecimal x1 = BigDecimal.ZERO;
                    BigDecimal x2 = BigDecimal.ZERO;
                    if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                        x1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                    }
                    if (StringUtils.hasText(dto.getPreviousOnTimeDeliveryRate())) {
                        x2 = divideAndRound(new BigDecimal(dto.getPreviousOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                    }
                    BigDecimal numerator = x1.subtract(x2);
                    if (BigDecimal.ZERO.compareTo(x2) != 0) {
                        dto.setQoqRatio(numerator.divide(x2, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
                    } else {
                        dto.setQoqRatio(BigDecimal.ZERO + "%");
                    }

                    // 计算同比 = (本期数值 - 上一同期数值) / 上一同期数值 × 100%
                    BigDecimal yoyX1 = BigDecimal.ZERO;
                    BigDecimal yoyX2 = BigDecimal.ZERO;
                    if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                        yoyX1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                    }
                    if (!ObjectUtils.isEmpty(lastQuarterOvertimeMap) && lastQuarterOvertimeMap.containsKey(dto.getSupplierCode()) && !ObjectUtils.isEmpty(lastQuarterValidMap) && lastQuarterValidMap.containsKey(dto.getSupplierCode())) {
                        // 上一同期到货及时率
                        // 有效
                        Long overtime = lastQuarterOvertimeMap.get(dto.getSupplierCode()).get(dto.getQuarter());
                        // 超时
                        Long valid = lastQuarterValidMap.get(dto.getSupplierCode()).get(dto.getQuarter());
                        if (valid != 0L) {
                            BigDecimal value = BigDecimal.ONE.subtract(divideAndRound(valid.toString(), overtime.toString()));
                            yoyX2 = value.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
                        }
                    }
                    if (BigDecimal.ZERO.compareTo(yoyX2) != 0) {
                        dto.setYoyRatio(yoyX1.subtract(yoyX2).divide(yoyX2, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) + "%");
                    } else {
                        dto.setYoyRatio(BigDecimal.ZERO + "%");
                    }
                }
                break;
            case YEARLY: // 年度
                // 超过10天未到货的订单数量：订单确认时间区间 里 收货时间为空的数据
                overtimeGoodsAfloatMap = queryOvertimeGoodsAfloatOnYear(subtractTenStartDate, subtractTenEndDate, supplierCode, startYear, endYear);
                // 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
                overtimeHaveArrivedMap = queryOvertimeHaveArrivedOnYear(subtractTenStartDate, subtractTenEndDate, supplierCode, startYear, endYear);
                // 当期未超时订单：订单确认时间区间 里 收货时间与订单确认时间差不超过10天的， 且 收货日期再本期内
                unexpiredOrderMap = queryUnexpiredOrderOnYear(subtractTenStartDate, startDateOnYmd, endDate, endDateOnYmd, supplierCode, startYear, endYear);
                // 有效订单总数量：当期超时+当期未超时的订单数之和
                effectiveOrderMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(overtimeGoodsAfloatMap);add(overtimeHaveArrivedMap);add(unexpiredOrderMap);}});

                // 赋值并计算
                if (!ObjectUtils.isEmpty(effectiveOrderMap)) {
                    for (String code : effectiveOrderMap.keySet()) {
                        for (Integer _year : effectiveOrderMap.get(code).keySet()) {
                            if (_year < startYear || _year > endYear) {
                                continue;
                            }
                            OnTimeDeliveryRateStatisticsListDTO dto = new OnTimeDeliveryRateStatisticsListDTO();
                            dto.setSupplierCode(code);
                            dto.setYear(_year);
                            // 有效订单数量
                            dto.setValidOrderQuantity(effectiveOrderMap.get(code).get(_year).intValue());
                            // 上一年有效订单数量
                            dto.setPreviousValidOrderQuantity(effectiveOrderMap.get(code).get(_year - 1).intValue());

                            if (overtimeGoodsAfloatMap.containsKey(code)) {
                                // 超过10天未到货的订单数量
                                dto.setUnreceivedQuantity(overtimeGoodsAfloatMap.get(code).get(_year).intValue());
                            }
                            if (overtimeHaveArrivedMap.containsKey(code)) {
                                // 到货超过10天的订单数量
                                dto.setExcessiveDeliveryTimeQuantity(overtimeHaveArrivedMap.get(code).get(_year).intValue());
                            }
                            // 超时订单数量： 前两个值相加得出
                            dto.setOverdueOrderQuantity(dto.getUnreceivedQuantity() + dto.getExcessiveDeliveryTimeQuantity());
                            // 上一年超时订单数量
                            int i1 = 0;
                            int i2 = 0;
                            if (overtimeGoodsAfloatMap.containsKey(code)) {
                                i1 = overtimeGoodsAfloatMap.get(code).get(_year - 1).intValue();
                            }
                            if (overtimeHaveArrivedMap.containsKey(code)) {
                                i2 = overtimeHaveArrivedMap.get(code).get(_year - 1).intValue();
                            }
                            dto.setPreviousOverdueOrderQuantity(i1 + i2);
                            // 设置到货及时率
                            setUpOnTimeDeliveryRate(dto);
                            result.add(dto);
                        }
                    }
                }
                // 同比环比
                for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
                    // 计算环比增长率 = (本期数值 - 上期数值) / 上期数值 × 100%
                    BigDecimal x1 = BigDecimal.ZERO;
                    BigDecimal x2 = BigDecimal.ZERO;
                    if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                        x1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                    }
                    if (StringUtils.hasText(dto.getPreviousOnTimeDeliveryRate())) {
                        x2 = divideAndRound(new BigDecimal(dto.getPreviousOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                    }
                    BigDecimal numerator = x1.subtract(x2);
                    if (BigDecimal.ZERO.compareTo(x2) != 0) {
                        String s = numerator.divide(x2, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) + "%";
                        dto.setQoqRatio(s);
                        dto.setYoyRatio(s);
                    } else {
                        dto.setQoqRatio(BigDecimal.ZERO + "%");
                        dto.setYoyRatio(BigDecimal.ZERO + "%");
                    }
                }
                break;
            case DATE: // 日期
                // 超过10天未到货的订单数量：订单确认时间区间 里 收货时间为空的数据
                Map<String, Long> overtimeGoodsAfloatNumMap = queryOvertimeGoodsAfloatOnDate(subtractTenStartDate, subtractTenEndDate, supplierCode);
                // 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
                Map<String, Long> overtimeHaveArrivedNumMap = queryOvertimeHaveArrivedOnDate(subtractTenStartDate, subtractTenEndDate, supplierCode);
                // 当期未超时订单：订单确认时间区间 里 收货时间与订单确认时间差不超过10天的， 且 收货日期再本期内
                Map<String, Long> unexpiredOrderNumMap = queryUnexpiredOrderOnDate(subtractTenStartDate, startDateOnYmd, endDate, endDateOnYmd, supplierCode);
                // 有效订单总数量：当期超时+当期未超时的订单数之和
                Map<String, Long> effectiveOrderNumMap = orderQuantityNumMapMergeHandler(new ArrayList<Map<String, Long>>() {{
                    add(overtimeGoodsAfloatNumMap);
                    add(overtimeHaveArrivedNumMap);
                    add(unexpiredOrderNumMap);
                }});

                // 赋值并计算
                if (!ObjectUtils.isEmpty(effectiveOrderNumMap)) {
                    for (String code : effectiveOrderNumMap.keySet()) {
                        OnTimeDeliveryRateStatisticsListDTO dto = new OnTimeDeliveryRateStatisticsListDTO();
                        dto.setSupplierCode(code);
                        // 有效订单数量
                        dto.setValidOrderQuantity(effectiveOrderNumMap.get(code).intValue());
                        if (overtimeGoodsAfloatNumMap.containsKey(code)) {
                            // 超过10天未到货的订单数量
                            dto.setUnreceivedQuantity(overtimeGoodsAfloatNumMap.get(code).intValue());
                        }
                        if (overtimeHaveArrivedNumMap.containsKey(code)) {
                            // 到货超过10天的订单数量
                            dto.setExcessiveDeliveryTimeQuantity(overtimeHaveArrivedNumMap.get(code).intValue());
                        }
                        // 超时订单数量： 前两个值相加得出
                        dto.setOverdueOrderQuantity(dto.getUnreceivedQuantity() + dto.getExcessiveDeliveryTimeQuantity());
                        // 到货及时率：1-（（到货超过 10 天的订单数量 + 超过 10 天未到货的订单数量）/ 有效订单总数量）
                        BigDecimal value = BigDecimal.ONE.subtract(divideAndRound(dto.getOverdueOrderQuantity().toString(), dto.getValidOrderQuantity().toString()));
                        dto.setOnTimeDeliveryRate(value.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
                        result.add(dto);
                    }
                }
                break;
            default:
                throw new ValidateCodeException("类型参数有误！");
        }
        // 供应商名称赋值
        // key:code,value:name
        Map<String, String> dictSupplierMap = getDictSupplierMap();
        for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
            if (!ObjectUtils.isEmpty(dictSupplierMap) && dictSupplierMap.containsKey(dto.getSupplierCode())) {
                dto.setSupplierName(dictSupplierMap.get(dto.getSupplierCode()));
            }
        }
        result = result.stream().filter(o->StringUtils.hasText(o.getSupplierName())).collect(Collectors.toList());
        return result;
    }

    private Map<String, Long> queryUnexpiredOrderOnDate(String subtractTenStartDate, String startDateOnYmd, String endDate, String endDateOnYmd, String supplierCode) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 添加receiptDate小于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff <= 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 2.5 receiptDate 收货日期范围
        boolQuery.filter(QueryBuilders.rangeQuery("deliveryDate")
                .gte(startDateOnYmd)
                .lte(endDateOnYmd));

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .showTermDocCountError(false)   // 关闭文档计数错误提示（优化性能）
                .subAggregation(
                        // 4.3 第三层：统计唯一订单数量
                        AggregationBuilders.cardinality("distinct_orders_count")
                                .field("purchaseOrderNo")
                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                )
        );

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Long> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();
            Cardinality orderCount = supplierBucket.getAggregations().get("distinct_orders_count");
            resultMap.put(supplier, ObjectUtils.isEmpty(orderCount) ? 0L : orderCount.getValue());
        }
        return resultMap;
    }

    private Map<String, Long> queryOvertimeHaveArrivedOnDate(String subtractTenStartDate, String subtractTenEndDate, String supplierCode) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(subtractTenEndDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态过滤条件
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus", "待发货", "待收货", "待结算", "交易完成"));

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.5 添加receiptDate大于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 3. 构建聚合查询（按供应商分组）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)
                .showTermDocCountError(false)   // 关闭文档计数错误提示（优化性能）
                .subAggregation(
                        // 4.3 第三层：统计唯一订单数量
                        AggregationBuilders.cardinality("distinct_orders_count")
                        .field("purchaseOrderNo")
                        .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                )
        );

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【到货超过10天的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Long> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();
            Cardinality orderCount = supplierBucket.getAggregations().get("distinct_orders_count");
            resultMap.put(supplier, ObjectUtils.isEmpty(orderCount.getValue()) ? 0L : orderCount.getValue());
        }
        return resultMap;
    }

    private Map<String, Long> queryOvertimeGoodsAfloatOnDate(String subtractTenStartDate, String subtractTenEndDate, String supplierCode) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(subtractTenEndDate));

        // 2.2 过滤指定的订单状态
        boolQuery.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 receiptDate 为空 并且 orderConfirmationDate < (当前日期 - 10天)
        // 构建当前日期减10天的条件
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        BoolQueryBuilder receiptAndDateCondition = QueryBuilders.boolQuery();
        // 条件1：receiptDate 为空
        receiptAndDateCondition.mustNot(QueryBuilders.existsQuery("deliveryDate"));
        // 条件2：orderConfirmationDate < (当前日期 - 10天)
        receiptAndDateCondition.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

        boolQuery.filter(receiptAndDateCondition);

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .showTermDocCountError(false)   // 关闭文档计数错误提示（优化性能）
                .subAggregation(
                        // 4.3 第三层：统计唯一订单数量
                        AggregationBuilders.cardinality("distinct_orders_count")
                                .field("purchaseOrderNo")
                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                )
        );
        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超过10天未到货的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Long> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();
            Cardinality orderCount = supplierBucket.getAggregations().get("distinct_orders_count");
            resultMap.put(supplier, ObjectUtils.isEmpty(orderCount.getValue()) ? 0L : orderCount.getValue());
        }
        return resultMap;
    }

    private Map<String, Map<Integer, Long>> queryUnexpiredOrderOnYear(String subtractTenStartDate, String startDateOnYmd, String endDate, String endDateOnYmd, String supplierCode, Integer startYear, Integer endYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 添加receiptDate小于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff <= 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 2.5 receiptDate 收货日期范围
        boolQuery.filter(QueryBuilders.rangeQuery("deliveryDate")
                .gte(startDateOnYmd)
                .lte(endDateOnYmd));

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                .field("deliveryDate")
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）
//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的年份分组
            Histogram yearHistogram = supplierBucket.getAggregations().get("group_by_year");
            for (Histogram.Bucket yearBucket : yearHistogram.getBuckets()) {
                int year = Integer.parseInt(yearBucket.getKeyAsString());  // 格式：yyyy
                // 将该年份的订单号Set存入map
                Cardinality orderCount = yearBucket.getAggregations().get("distinct_orders_count");
                yearOrderNoMap.put(year, orderCount.getValue());
            }

            resultMap.put(supplier, yearOrderNoMap);
        }
        return resultMap;
    }

    private Map<String, Map<Integer, Long>> queryUnexpiredOrderOnQuarter(String subtractTenStartDate, String startDateOnYmd, String endDate, String endDateOnYmd, String supplierCode) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 添加receiptDate小于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff <= 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 2.5 receiptDate 收货日期范围
        boolQuery.filter(QueryBuilders.rangeQuery("deliveryDate")
                .gte(startDateOnYmd)
                .lte(endDateOnYmd));

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_quarter")
                                .field("deliveryDate")
                                .calendarInterval(DateHistogramInterval.QUARTER)  // 按月聚合
                                .format("Q")  // 季度格式
                                .minDocCount(1)  // 只返回有数据的季度

//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            for (Histogram.Bucket quarterBucket : quarterHistogram.getBuckets()) {
                // 解析季度：ES返回格式为"1"/"2"/"3"/"4"，转为Integer（1-4）
                int quarter = Integer.parseInt(quarterBucket.getKeyAsString());

                // 获取该季度的唯一订单数量（与原逻辑一致）
                Cardinality orderCount = quarterBucket.getAggregations().get("distinct_orders_count");
                quarterOrderCountMap.put(quarter, orderCount.getValue()); // 覆盖默认的0
            }

            resultMap.put(supplier, quarterOrderCountMap);
        }
        return resultMap;
    }

    private Map<String, Long> orderQuantityNumMapMergeHandler(List<Map<String, Long>> maps) {
        // 初始化结果Map
        Map<String, Long> result = new HashMap<>();

        // 空列表直接返回空结果
        if (CollectionUtils.isEmpty(maps)) {
            return result;
        }

        // 遍历列表中的每个Map
        for (Map<String, Long> map : maps) {
            for (Map.Entry<String, Long> entry : map.entrySet()) {
                String key = entry.getKey();
                Long value = entry.getValue();
                if (result.containsKey(key)) {
                    result.put(key, result.get(key) + value);
                } else {
                    result.put(key, value);
                }
            }
        }
        return result;
    }

    private Map<String, Map<Integer, Long>> orderQuantityMapMergeHandler(List<Map<String, Map<Integer, Long>>> maps) {
        // 初始化结果Map
        Map<String, Map<Integer, Long>> result = new HashMap<>();

        // 空列表直接返回空结果
        if (CollectionUtils.isEmpty(maps)) {
            return result;
        }

        // 遍历列表中的每个Map
        for (Map<String, Map<Integer, Long>> currentMap : maps) {
            // 遍历当前Map的外层key-value
            for (Map.Entry<String, Map<Integer, Long>> outerEntry : currentMap.entrySet()) {
                String outerKey = outerEntry.getKey(); // 外层key（如供应商编码）
                Map<Integer, Long> innerMap = outerEntry.getValue(); // 内层Map（月份->数量）
                // 结果Map中是否已存在当前外层key
                Map<Integer, Long> mergedInnerMap = result.computeIfAbsent(outerKey, k -> new HashMap<>());
                // 不存在则新建内层Map，放入结果中
                // 合并内层Map：相同Integer key的Long值累加
                if (innerMap != null) { // 避免内层Map为null的情况
                    for (Map.Entry<Integer, Long> innerEntry : innerMap.entrySet()) {
                        Integer innerKey = innerEntry.getKey(); // 内层key（如月份）
                        Long value = innerEntry.getValue(); // 待累加的值
                        // 累加：如果已存在则加value，否则直接放入value
                        mergedInnerMap.put(
                                innerKey,
                                mergedInnerMap.getOrDefault(innerKey, 0L) + (value != null ? value : 0L)
                        );
                    }
                }
            }
        }
        return result;
    }

    /**
     * 未超时订单
     * @param subtractTenStartDate 开始时间
     * @param startDateOnYmd 开始时间
     * @param endDate 结束时间
     * @param endDateOnYmd 结束时间
     * @param supplierCode 供应商
     * @return
     */
    private Map<String, Map<Integer, Long>> queryUnexpiredOrderOnMouth(String subtractTenStartDate, String startDateOnYmd, String endDate, String endDateOnYmd, String supplierCode) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 添加receiptDate小于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff <= 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 2.5 receiptDate 收货日期范围
        boolQuery.filter(QueryBuilders.rangeQuery("deliveryDate")
                .gte(startDateOnYmd)
                .lte(endDateOnYmd));

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_month")
                                .field("deliveryDate")
                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合
                                .format("M")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的月份

//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                int month = Integer.parseInt(monthBucket.getKeyAsString()); // 月份（1-12）
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                monthOrderNoMap.put(month, orderCount.getValue());
            }

            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }


    /**
     * 查询超时订单
     * 条件：
     * 1. orderConfirmationDate 在 date1 到 date2 区间
     * 2. purchaseOrderStatus 为 待发货、待收货、待结算、交易完成 之一
     * 3. (receiptDate 为空 并且 orderConfirmationDate < 当前日期 - 10天) 或 (receiptDate 不为空且 > orderConfirmationDate + 10天)
     * <p>
     * //     * @param startDate 起始日期（格式：yyyy-MM-dd HH:mm:ss）
     * //     * @param endDate   结束日期（格式：yyyy-MM-dd HH:mm:ss）
     *
     * @return 供应商名称 -> 订单数量的映射
     * @throws IOException ES查询异常
     */
    private Map<String, Map<Integer, Long>> queryExpiredOrderOnYear(String startDate, String endDate, String supplierCode, Integer startYear, Integer endYear) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建外层 bool 查询（所有条件用 filter 组合）
        BoolQueryBuilder outerBool = QueryBuilders.boolQuery();

        // 2.1 添加 orderConfirmationDate 日期范围条件
        outerBool.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加 purchaseOrderStatus 条件（in 列表）
        outerBool.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            outerBool.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 构建 receiptDate 相关的或条件（should）
        BoolQueryBuilder receiptDateBool = QueryBuilders.boolQuery();

        // 计算当前日期 - 10天（用于第一个条件）
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // 2.4.1 条件一：receiptDate 为空 并且 orderConfirmationDate < 当前日期 - 10天
        BoolQueryBuilder receiptNullAndConfirmEarly = QueryBuilders.boolQuery();
        // 子条件1：receiptDate 为空
        receiptNullAndConfirmEarly.mustNot(QueryBuilders.existsQuery("receiptDate"));
        // 子条件2：orderConfirmationDate < 当前日期 - 10天
        receiptNullAndConfirmEarly.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

//        // 2.4.1 条件一：receiptDate 为空
//        BoolQueryBuilder receiptDateNull = QueryBuilders.boolQuery()
//                .mustNot(QueryBuilders.existsQuery("receiptDate"));

        // 2.4.2 条件二：receiptDate 不为空且超过确认日期10天
        BoolQueryBuilder receiptDateOverdue = QueryBuilders.boolQuery();
        receiptDateOverdue.must(QueryBuilders.existsQuery("receiptDate"));
        String script = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def receiptDate = doc['receiptDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, receiptDate);return daysDiff > 10;";
        receiptDateOverdue.must(QueryBuilders.scriptQuery(new Script(script)));

        // 组合两个或条件
        receiptDateBool.should(receiptNullAndConfirmEarly);
        receiptDateBool.should(receiptDateOverdue);

        // 将 receiptDate 条件加入外层查询
        outerBool.filter(receiptDateBool);

        // 3. 构建聚合（两层：供应商 -> 年份）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多返回100个供应商分组
                .subAggregation(
                        // 第二层聚合：按年份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                .field("orderConfirmationDate")
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）
                                .subAggregation(
                                        // 第三层：按订单号分组（获取该年份下的所有purchaseOrderNo）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(outerBool);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询并解析结果
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超时订单】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组聚合结果
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的年份分组
            Histogram yearHistogram = supplierBucket.getAggregations().get("group_by_year");
            for (Histogram.Bucket yearBucket : yearHistogram.getBuckets()) {
                int year = Integer.parseInt(yearBucket.getKeyAsString());  // 格式：yyyy
                // 获取该年份的唯一订单数量（与原逻辑一致）
                Cardinality orderCount = yearBucket.getAggregations().get("distinct_orders_count");
                yearOrderNoMap.put(year, orderCount.getValue());
            }

            resultMap.put(supplier, yearOrderNoMap);
        }

        return resultMap;
    }

    /**
     * 查询超时订单
     * 条件：
     * 1. orderConfirmationDate 在 date1 到 date2 区间
     * 2. purchaseOrderStatus 为 待发货、待收货、待结算、交易完成 之一
     * 3. (receiptDate 为空 并且 orderConfirmationDate < 当前日期 - 10天) 或 (receiptDate 不为空且 > orderConfirmationDate + 10天)
     * <p>
     * //     * @param startDate 起始日期（格式：yyyy-MM-dd HH:mm:ss）
     * //     * @param endDate   结束日期（格式：yyyy-MM-dd HH:mm:ss）
     *
     * @return 供应商名称 -> 订单数量的映射
     * @throws IOException ES查询异常
     */
    private Map<String, Map<Integer, Long>> queryAccumulatedExpiredOrderOnYear(String startDate, String endDate, String supplierCode, Integer startYear, Integer endYear) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建外层 bool 查询（所有条件用 filter 组合）
        BoolQueryBuilder outerBool = QueryBuilders.boolQuery();

        // 2.1 添加 orderConfirmationDate 日期范围条件
        outerBool.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加 purchaseOrderStatus 条件（in 列表）
        outerBool.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            outerBool.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 构建 receiptDate 相关的或条件（should）
        BoolQueryBuilder receiptDateBool = QueryBuilders.boolQuery();

        // 计算当前日期 - 10天（用于第一个条件）
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // 2.4.1 条件一：receiptDate 为空 并且 orderConfirmationDate < 当前日期 - 10天
        BoolQueryBuilder receiptNullAndConfirmEarly = QueryBuilders.boolQuery();
        // 子条件1：receiptDate 为空
        receiptNullAndConfirmEarly.mustNot(QueryBuilders.existsQuery("receiptDate"));
        // 子条件2：orderConfirmationDate < 当前日期 - 10天
        receiptNullAndConfirmEarly.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

//        // 2.4.1 条件一：receiptDate 为空
//        BoolQueryBuilder receiptDateNull = QueryBuilders.boolQuery()
//                .mustNot(QueryBuilders.existsQuery("receiptDate"));

        // 2.4.2 条件二：receiptDate 不为空且超过确认日期10天
        BoolQueryBuilder receiptDateOverdue = QueryBuilders.boolQuery();
        receiptDateOverdue.must(QueryBuilders.existsQuery("receiptDate"));
        String script = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def receiptDate = doc['receiptDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, receiptDate);return daysDiff > 10;";
        receiptDateOverdue.must(QueryBuilders.scriptQuery(new Script(script)));

        // 组合两个或条件
        receiptDateBool.should(receiptNullAndConfirmEarly);
        receiptDateBool.should(receiptDateOverdue);

        // 将 receiptDate 条件加入外层查询
        outerBool.filter(receiptDateBool);

        // 3. 构建聚合（两层：供应商 -> 年份）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多返回100个供应商分组
                .subAggregation(
                        // 第二层聚合：按年份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                .field("orderConfirmationDate")
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）
                                .subAggregation(
                                        // 第三层：按订单号分组（获取该年份下的所有purchaseOrderNo）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(outerBool);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询并解析结果
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超时订单】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组聚合结果
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的「年度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_year");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
//                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= endYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year <= endYear) {
                    // 设置各个月份的数据
                    yearOrderNoMap.put(year, (long) initNumber);
                }
            }
            resultMap.put(supplier, yearOrderNoMap);
        }

        return resultMap;
    }

    /**
     * 有效订单总数量：订单状态为：待发货、待收货、待结算、交易完成状态的订单数量
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    private Map<String, Map<Integer, Long>> queryEffectiveOrderOnYear(String startDate, String endDate, String supplierCode, Integer startYear, Integer endYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合查询（按供应商分组）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)
                .subAggregation(
                        // 第二层聚合：按年份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                .field("orderConfirmationDate")
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）
                                .subAggregation(
                                        // 第三层：按订单号分组（获取该年份下的所有purchaseOrderNo）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组聚合结果
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的年份分组
            Histogram yearHistogram = supplierBucket.getAggregations().get("group_by_year");
            for (Histogram.Bucket yearBucket : yearHistogram.getBuckets()) {
                int year = Integer.parseInt(yearBucket.getKeyAsString());  // 格式：yyyy
                // 获取该年份的唯一订单数量（与原逻辑一致）
                Cardinality orderCount = yearBucket.getAggregations().get("distinct_orders_count");
                yearOrderNoMap.put(year, orderCount.getValue());
            }

            resultMap.put(supplier, yearOrderNoMap);
        }

        return resultMap;
    }

    /**
     * 有效订单总数量：订单状态为：待发货、待收货、待结算、交易完成状态的订单数量
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    private Map<String, Map<Integer, Long>> queryAccumulatedEffectiveOrderOnYear(String startDate, String endDate, String supplierCode, Integer startYear, Integer endYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合查询（按供应商分组）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)
                .subAggregation(
                        // 第二层聚合：按年份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                .field("orderConfirmationDate")
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）
                                .subAggregation(
                                        // 第三层：按订单号分组（获取该年份下的所有purchaseOrderNo）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组聚合结果
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的「年度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_year");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
//                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= endYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year <= endYear) {
                    // 设置各个月份的数据
                    yearOrderNoMap.put(year, (long) initNumber);
                }
            }
            resultMap.put(supplier, yearOrderNoMap);
        }

        return resultMap;
    }

    /**
     * 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    private Map<String, Map<Integer, Long>> queryOvertimeHaveArrivedOnYear(String startDate, String endDate, String supplierCode, Integer startYear, Integer endYear) {
        /**
         * POST /purchase_order/_search
         * {
         *   "size": 0,  // 不返回原始文档，只返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. orderConfirmationDate 在 date1 到 date2 区间
         *         {
         *           "range": {
         *             "orderConfirmationDate": {
         *               "gte": "2025-04-01 00:00:00",  // 替换为实际 startDate
         *               "lte": "2025-04-30 23:59:59"  // 替换为实际 endDate
         *             }
         *           }
         *         },
         *         // 2. receiptDate 不为空（字段存在且有值）
         *         {
         *           "exists": {
         *             "field": "receiptDate"
         *           }
         *         },
         *         // 3. receiptDate > orderConfirmationDate + 10天
         *         {
         *           "script": {
         *             "script": {
         *               "source": "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def receiptDate = doc['receiptDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, receiptDate);return daysDiff > 10;",
         *               "lang": "painless"
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_supplier": {  // 按供应商分组
         *       "terms": {
         *         "field": "supplierName.keyword",  // 精确分组（必须用 keyword 类型）
         *         "size": 100  // 最多返回10000个分组（默认10个）
         *       },
         *       "aggs": {
         *         "group_by_year": {  // 第二层聚合：按订单确认日期的年份分组
         *           "date_histogram": {
         *             "field": "orderConfirmationDate",
         *             "calendar_interval": "year",  // 按年份聚合
         *             "format": "yyyy"  // 年份格式（如：2023、2024）
         *           }
         *         }
         *       }
         *     }
         *   }
         * }
         */
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态过滤条件
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus", "待发货", "待收货", "待结算", "交易完成"));

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.5 添加receiptDate大于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 3. 构建聚合查询（按供应商分组）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)
                .subAggregation(
                        // 第二层聚合：按年份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                // 使用脚本计算调整后的日期（加10天）
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）
                                .subAggregation(
                                        // 第三层：按订单号分组（获取该年份下的所有purchaseOrderNo）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));


        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【到货超过10天的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组聚合结果
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的年份分组
            Histogram yearHistogram = supplierBucket.getAggregations().get("group_by_year");
            for (Histogram.Bucket yearBucket : yearHistogram.getBuckets()) {
                int year = Integer.parseInt(yearBucket.getKeyAsString());  // 格式：yyyy
                // 将该年份的订单号Set存入map
                Cardinality orderCount = yearBucket.getAggregations().get("distinct_orders_count");
                yearOrderNoMap.put(year, orderCount.getValue());
            }

            resultMap.put(supplier, yearOrderNoMap);
        }

        return resultMap;
    }

    /**
     * 年度累计-到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    private Map<String, Map<Integer, Long>> queryAccumulatedOvertimeHaveArrivedOnYear(String startDate, String endDate, String supplierCode, Integer startYear, Integer endYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态过滤条件
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus", "待发货", "待收货", "待结算", "交易完成"));

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.5 添加receiptDate大于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 3. 构建聚合查询（按供应商分组）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)
                .subAggregation(
                        // 第二层聚合：按年份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                // 使用脚本计算调整后的日期（加10天）
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）
                                .subAggregation(
                                        // 第三层：按订单号分组（获取该年份下的所有purchaseOrderNo）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));


        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【到货超过10天的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组聚合结果
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的「年度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_year");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
//                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= endYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year <= endYear) {
                    // 设置各个月份的数据
                    yearOrderNoMap.put(year, (long) initNumber);
                }
            }
            resultMap.put(supplier, yearOrderNoMap);
        }

        return resultMap;
    }

    /**
     * 超过10天未到货的订单数量
     * 条件：
     * 1. orderConfirmationDate 年份为2025
     * 2. purchaseOrderStatus in ("待发货", "待收货", "待结算", "交易完成")
     * 3. receiptDate 为空 并且 orderConfirmationDate < 当前日期 - 10天
     *
     * @param subtractTenStartDate    开始时间
     * @param subtractTenEndDate      结束时间
     * @param supplierCode 供应商编码如果为空，则统计所有供应商的数据
     * @param startYear
     * @param endYear
     * @return Map：供应商 -> 计数
     * @throws IOException ES查询异常
     */
    private Map<String, Map<Integer, Long>> queryOvertimeGoodsAfloatOnYear(String subtractTenStartDate, String subtractTenEndDate, String supplierCode, Integer startYear, Integer endYear) {
        /**
         * 语句示例：查询 2025 年订单确认日期、指定状态且收货日期为空的数据
         * POST /purchase_order/_search
         * {
         *   "size": 1000,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. orderConfirmationDate 确认日期区间
         *         {
         *           "range": {
         *             "orderConfirmationDate": {
         *               "gte": "2025-01-01 00:00:00",
         *               "lte": "2025-12-31 23:59:59",
         *               "format": "yyyy-MM-dd HH:mm:ss"
         *             }
         *           }
         *         },
         *         // 2. purchaseOrderStatus 在指定状态列表中
         *         {
         *           "terms": {
         *             "purchaseOrderStatus": ["待发货", "待收货", "待结算", "交易完成"]
         *           }
         *         },
         *         // 3. receiptDate 为空（字段不存在或值为 null）
         *         {
         *           "bool": {
         *             "must_not": {
         *               "exists": {
         *                 "field": "receiptDate"
         *               }
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_supplier": {  // 聚合：按供应商分组
         *       "terms": {
         *         "field": "supplierName.keyword",
         *         "size": 100  // 最多返回1000个供应商分组
         *       },
         *       "aggs": {
         *         "group_by_year": {  // 第二层聚合：按订单确认日期的年份分组
         *           "date_histogram": {
         *             "field": "orderConfirmationDate",
         *             "calendar_interval": "year",  // 按年份聚合
         *             "format": "yyyy"  // 年份格式（如：2023、2024）
         *           }
         *         }
         *       }
         *     }
         *   }
         * }
         */

        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 过滤2025年的订单确认日期
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(subtractTenEndDate)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 2.2 过滤指定的订单状态
        boolQuery.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 过滤receiptDate为空的记录
//        boolQuery.filter(QueryBuilders.boolQuery()
//                .mustNot(QueryBuilders.existsQuery("receiptDate")));
        // 2.3 receiptDate 为空 并且 orderConfirmationDate < (当前日期 - 10天)
        // 构建当前日期减10天的条件
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        BoolQueryBuilder receiptAndDateCondition = QueryBuilders.boolQuery();
        // 条件1：receiptDate 为空
        receiptAndDateCondition.mustNot(QueryBuilders.existsQuery("deliveryDate"));
        // 条件2：orderConfirmationDate < (当前日期 - 10天)
        receiptAndDateCondition.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

        boolQuery.filter(receiptAndDateCondition);

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合（两层：供应商 -> 年份）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多返回100个供应商分组
                .subAggregation(
                        // 第二层聚合：按年份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）
                                .subAggregation(
                                        // 第三层：按订单号分组（获取该年份下的所有purchaseOrderNo）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超过10天未到货的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组聚合结果
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的年份分组
            Histogram yearHistogram = supplierBucket.getAggregations().get("group_by_year");
            for (Histogram.Bucket yearBucket : yearHistogram.getBuckets()) {
                int year = Integer.parseInt(yearBucket.getKeyAsString());  // 格式：yyyy
                // 获取该年份的唯一订单数量（与原逻辑一致）
                Cardinality orderCount = yearBucket.getAggregations().get("distinct_orders_count");
                yearOrderNoMap.put(year, orderCount.getValue());
            }

            resultMap.put(supplier, yearOrderNoMap);
        }

        return resultMap;
    }

    /**
     * 年度累计-超过10天未到货的订单数量
     * 条件：
     * 1. orderConfirmationDate 年份为2025
     * 2. purchaseOrderStatus in ("待发货", "待收货", "待结算", "交易完成")
     * 3. receiptDate 为空 并且 orderConfirmationDate < 当前日期 - 10天
     *
     * @param startDate    开始时间
     * @param endDate      结束时间
     * @param supplierCode 供应商编码如果为空，则统计所有供应商的数据
     * @param startYear
     * @param endYear
     * @return Map：供应商 -> 计数
     * @throws IOException ES查询异常
     */
    private Map<String, Map<Integer, Long>> queryAccumulatedOvertimeGoodsAfloatOnYear(String startDate, String endDate, String supplierCode, Integer startYear, Integer endYear) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 过滤2025年的订单确认日期
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 2.2 过滤指定的订单状态
        boolQuery.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 过滤receiptDate为空的记录
//        boolQuery.filter(QueryBuilders.boolQuery()
//                .mustNot(QueryBuilders.existsQuery("receiptDate")));
        // 2.3 receiptDate 为空 并且 orderConfirmationDate < (当前日期 - 10天)
        // 构建当前日期减10天的条件
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        BoolQueryBuilder receiptAndDateCondition = QueryBuilders.boolQuery();
        // 条件1：receiptDate 为空
        receiptAndDateCondition.mustNot(QueryBuilders.existsQuery("deliveryDate"));
        // 条件2：orderConfirmationDate < (当前日期 - 10天)
        receiptAndDateCondition.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

        boolQuery.filter(receiptAndDateCondition);

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合（两层：供应商 -> 年份）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多返回100个供应商分组
                .subAggregation(
                        // 第二层聚合：按年份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）
                                .subAggregation(
                                        // 第三层：按订单号分组（获取该年份下的所有purchaseOrderNo）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超过10天未到货的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组聚合结果
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的「年度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_year");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
//                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= endYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year <= endYear) {
                    // 设置各个月份的数据
                    yearOrderNoMap.put(year, (long) initNumber);
                }
            }
            resultMap.put(supplier, yearOrderNoMap);
        }

        return resultMap;
    }

    /**
     * 查询超时订单
     * 条件：
     * 1. orderConfirmationDate 在 date1 到 date2 区间
     * 2. purchaseOrderStatus 为 待发货、待收货、待结算、交易完成 之一
     * 3. receiptDate 为空 或 (receiptDate 不为空且 > orderConfirmationDate + 10天)
     * <p>
     * //     * @param startDate 起始日期（格式：yyyy-MM-dd HH:mm:ss）
     * //     * @param endDate   结束日期（格式：yyyy-MM-dd HH:mm:ss）
     *
     * @return 供应商名称 -> 订单数量的映射
     * @throws IOException ES查询异常
     */
    private Map<String, Map<Integer, Long>> queryExpiredOrderOnMouth(String subtractTenLastStartDate, String subtractTenLastEndDate, String supplierCode) {
        // 1. 创建搜索请求与SourceBuilder
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建核心查询条件：公共条件 + 二选一的业务条件
        BoolQueryBuilder mainBoolQuery = QueryBuilders.boolQuery();

        // -------------------------- 2.1 公共过滤条件（两个原查询都包含）--------------------------
        // 2.1.1 订单创建日期 >= 系统起始时间
        mainBoolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));

        // 2.1.2 订单确认日期范围（起止与原代码一致）
        mainBoolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenLastStartDate)
                .lte(subtractTenLastEndDate));

        // 2.1.3 订单状态过滤（固定值与原代码一致）
        mainBoolQuery.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.1.4 供应商过滤（非空时生效，与原代码一致）
        if (StringUtils.hasText(supplierCode)) {
            mainBoolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // -------------------------- 2.2 业务条件：二选一（未到货超10天 OR 到货超10天）--------------------------
        BoolQueryBuilder businessShouldQuery = QueryBuilders.boolQuery();

        // 2.2.1 子条件1：超过10天未到货（原第一个查询的核心条件）
        // 构建“当前日期-10天”的字符串（格式与原代码一致）
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        BoolQueryBuilder unReceivedOverTenDays = QueryBuilders.boolQuery()
                .mustNot(QueryBuilders.existsQuery("deliveryDate")) // receiptDate为空（未到货）
                .filter(QueryBuilders.rangeQuery("orderConfirmationDate") // 确认日期 < 10天前
                        .lt(tenDaysAgoStr)
                        .format("yyyy-MM-dd HH:mm:ss"));

        // 2.2.2 子条件2：到货超过10天（原第二个查询的核心条件）
        String receivedOverTenDaysScript = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();" +
                "def deliveryDate = doc['deliveryDate'].value;" +
                "long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);" +
                "return daysDiff > 10;";

        BoolQueryBuilder receivedOverTenDays = QueryBuilders.boolQuery();
        Script script = new Script(receivedOverTenDaysScript);
        receivedOverTenDays.filter(QueryBuilders.scriptQuery(script));

        receivedOverTenDays.filter(QueryBuilders.existsQuery("deliveryDate")); // 先确保receiptDate不为空（已到货）
        // 将两个子条件加入should，设置“至少满足一个”
        businessShouldQuery.should(unReceivedOverTenDays)
                .should(receivedOverTenDays)
                .minimumShouldMatch(1); // 关键：确保二选一生效

        // 将业务条件加入主查询
        mainBoolQuery.filter(businessShouldQuery);

        // 3. 构建聚合（与两个原查询完全一致，复用逻辑）
        TermsAggregationBuilder supplierAgg = AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100); // 最多100个供应商

        // 3.2 第二层聚合：按“订单确认日期+10天”按月分组
        supplierAgg.subAggregation(
                AggregationBuilders.dateHistogram("group_by_month")
                        .script(new Script(ScriptType.INLINE, "painless",
                                "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                        "return date.plusDays(10).toInstant().toEpochMilli();",
                                Collections.emptyMap()))
                        .calendarInterval(DateHistogramInterval.MONTH)
                        .format("M") // 月份格式（1-12）
                        .minDocCount(1) // 只返回有数据的月份
                        // 3.3 第三层聚合：统计唯一订单数量
                        .subAggregation(
                                AggregationBuilders.cardinality("distinct_orders_count")
                                        .field("purchaseOrderNo")
                                        .precisionThreshold(PRECISION_THRESHOLD)
                        )
        );

        // 将聚合加入SourceBuilder
        sourceBuilder.aggregation(supplierAgg);

        // 4. 不返回原始文档，仅返回聚合结果（与原代码一致）
        sourceBuilder.size(0);
        sourceBuilder.query(mainBoolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询并解析结果
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超时订单】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                int month = Integer.parseInt(monthBucket.getKeyAsString()); // 月份（1-12）
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                monthOrderNoMap.put(month, orderCount.getValue());
            }

            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }

    /**
     * 月度累计-查询超时订单
     * 条件：
     * 1. orderConfirmationDate 在 date1 到 date2 区间
     * 2. purchaseOrderStatus 为 待发货、待收货、待结算、交易完成 之一
     * 3. receiptDate 为空 或 (receiptDate 不为空且 > orderConfirmationDate + 10天)
     * <p>
     * //     * @param startDate 起始日期（格式：yyyy-MM-dd HH:mm:ss）
     * //     * @param endDate   结束日期（格式：yyyy-MM-dd HH:mm:ss）
     *
     * @return 供应商名称 -> 订单数量的映射
     * @throws IOException ES查询异常
     */
    private Map<String, Map<Integer, Long>> queryAccumulatedExpiredOrderOnMouth(String startDate, String endDate, String supplierCode, int selectedYear) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建外层 bool 查询（所有条件用 filter 组合）
        BoolQueryBuilder outerBool = QueryBuilders.boolQuery();
        // 2.0 创建日期开始范围
        outerBool.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加 orderConfirmationDate 日期范围条件
        outerBool.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加 purchaseOrderStatus 条件（in 列表）
        outerBool.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            outerBool.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 构建 receiptDate 相关的或条件（should）
        BoolQueryBuilder receiptDateBool = QueryBuilders.boolQuery();

        // 计算当前日期 - 10天（用于第一个条件）
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // 2.4.1 条件一：receiptDate 为空 并且 orderConfirmationDate < 当前日期 - 10天
        BoolQueryBuilder receiptNullAndConfirmEarly = QueryBuilders.boolQuery();
        // 子条件1：receiptDate 为空
        receiptNullAndConfirmEarly.mustNot(QueryBuilders.existsQuery("deliveryDate"));
        // 子条件2：orderConfirmationDate < 当前日期 - 10天
        receiptNullAndConfirmEarly.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

//        // 2.4.1 条件一：receiptDate 为空
//        BoolQueryBuilder receiptDateNull = QueryBuilders.boolQuery()
//                .mustNot(QueryBuilders.existsQuery("receiptDate"));

        // 2.4.2 条件二：receiptDate 不为空且超过确认日期10天
        BoolQueryBuilder receiptDateOverdue = QueryBuilders.boolQuery();
        receiptDateOverdue.must(QueryBuilders.existsQuery("deliveryDate"));
        String script = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        receiptDateOverdue.must(QueryBuilders.scriptQuery(new Script(script)));

        // 组合两个或条件
        receiptDateBool.should(receiptNullAndConfirmEarly);
        receiptDateBool.should(receiptDateOverdue);
        receiptDateBool.minimumShouldMatch(1); // 关键：确保二选一生效


        // 将 receiptDate 条件加入外层查询
        outerBool.filter(receiptDateBool);

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_month")
                                .script(new Script(ScriptType.INLINE, "painless",
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合
                                .format("YYYY-M")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的月份
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(outerBool);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询并解析结果
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超时订单】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            int currentYear = currentDate.getYear();
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
                    monthOrderNoMap.put(month, (long) initNumber);
                }
            }
            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }


    /**
     * 查询超时订单
     * 条件：
     * 1. orderConfirmationDate 在 date1 到 date2 区间
     * 2. purchaseOrderStatus 为 待发货、待收货、待结算、交易完成 之一
     * 3. receiptDate 为空 或 (receiptDate 不为空且 > orderConfirmationDate + 10天)
     * <p>
     * //     * @param startDate 起始日期（格式：yyyy-MM-dd HH:mm:ss）
     * //     * @param endDate   结束日期（格式：yyyy-MM-dd HH:mm:ss）
     *
     * @return 供应商名称 -> 订单数量的映射
     * @throws IOException ES查询异常
     */
    private Map<String, Map<Integer, Long>> queryExpiredOrderOnQuarter(String subtractTenLastStartDate, String subtractTenLastEndDate, String supplierCode) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建外层 bool 查询（所有条件用 filter 组合）
        BoolQueryBuilder outerBool = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        outerBool.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加 orderConfirmationDate 日期范围条件
        outerBool.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenLastStartDate)
                .lte(subtractTenLastEndDate));

        // 2.2 添加 purchaseOrderStatus 条件（in 列表）
        outerBool.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            outerBool.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 构建 receiptDate 相关的或条件（should）
        BoolQueryBuilder receiptDateBool = QueryBuilders.boolQuery();

        // 计算当前日期 - 10天（用于第一个条件）
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // 2.4.1 条件一：receiptDate 为空 并且 orderConfirmationDate < 当前日期 - 10天
        BoolQueryBuilder receiptNullAndConfirmEarly = QueryBuilders.boolQuery();
        // 子条件1：receiptDate 为空
        receiptNullAndConfirmEarly.mustNot(QueryBuilders.existsQuery("deliveryDate"));
        // 子条件2：orderConfirmationDate < 当前日期 - 10天
        receiptNullAndConfirmEarly.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

//        // 2.4.1 条件一：receiptDate 为空
//        BoolQueryBuilder receiptDateNull = QueryBuilders.boolQuery()
//                .mustNot(QueryBuilders.existsQuery("receiptDate"));

        // 2.4.2 条件二：receiptDate 不为空且超过确认日期10天
        BoolQueryBuilder receiptDateOverdue = QueryBuilders.boolQuery();
        receiptDateOverdue.must(QueryBuilders.existsQuery("deliveryDate"));
        String script = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        receiptDateOverdue.must(QueryBuilders.scriptQuery(new Script(script)));

        // 组合两个或条件
        receiptDateBool.should(receiptNullAndConfirmEarly);
        receiptDateBool.should(receiptDateOverdue);
        receiptDateBool.minimumShouldMatch(1); // 关键：确保二选一生效

        // 将 receiptDate 条件加入外层查询
        outerBool.filter(receiptDateBool);

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按季度聚合
                        AggregationBuilders.dateHistogram("group_by_quarter") // 聚合名称改为季度相关
                                .script(new Script(ScriptType.INLINE, "painless",
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.QUARTER) // 间隔改为「季度」
                                .format("Q") // 季度格式：1=Q1，2=Q2，3=Q3，4=Q4
                                .minDocCount(1) // 只返回有数据的季度
//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(outerBool);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询并解析结果
        SearchResponse response = null;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超时订单】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            for (Histogram.Bucket quarterBucket : quarterHistogram.getBuckets()) {
                // 解析季度：ES返回格式为"1"/"2"/"3"/"4"，转为Integer（1-4）
                int quarter = Integer.parseInt(quarterBucket.getKeyAsString());

                // 获取该季度的唯一订单数量（与原逻辑一致）
                Cardinality orderCount = quarterBucket.getAggregations().get("distinct_orders_count");
                quarterOrderCountMap.put(quarter, orderCount.getValue()); // 覆盖默认的0
            }

            resultMap.put(supplier, quarterOrderCountMap);
        }
        return resultMap;
    }

    /**
     * 查询超时订单
     * 条件：
     * 1. orderConfirmationDate 在 date1 到 date2 区间
     * 2. purchaseOrderStatus 为 待发货、待收货、待结算、交易完成 之一
     * 3. receiptDate 为空 或 (receiptDate 不为空且 > orderConfirmationDate + 10天)
     * <p>
     * //     * @param startDate 起始日期（格式：yyyy-MM-dd HH:mm:ss）
     * //     * @param endDate   结束日期（格式：yyyy-MM-dd HH:mm:ss）
     *
     * @return 供应商名称 -> 订单数量的映射
     * @throws IOException ES查询异常
     */
    private Map<String, Map<Integer, Long>> queryAccumulatedExpiredOrderOnQuarter(String startDate, String endDate, String supplierCode, int selectedYear) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建外层 bool 查询（所有条件用 filter 组合）
        BoolQueryBuilder outerBool = QueryBuilders.boolQuery();
        // 2.0 创建日期开始范围
        outerBool.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加 orderConfirmationDate 日期范围条件
        outerBool.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加 purchaseOrderStatus 条件（in 列表）
        outerBool.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            outerBool.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 构建 receiptDate 相关的或条件（should）
        BoolQueryBuilder receiptDateBool = QueryBuilders.boolQuery();

        // 计算当前日期 - 10天（用于第一个条件）
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // 2.4.1 条件一：receiptDate 为空 并且 orderConfirmationDate < 当前日期 - 10天
        BoolQueryBuilder receiptNullAndConfirmEarly = QueryBuilders.boolQuery();
        // 子条件1：receiptDate 为空
        receiptNullAndConfirmEarly.mustNot(QueryBuilders.existsQuery("deliveryDate"));
        // 子条件2：orderConfirmationDate < 当前日期 - 10天
        receiptNullAndConfirmEarly.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

//        // 2.4.1 条件一：receiptDate 为空
//        BoolQueryBuilder receiptDateNull = QueryBuilders.boolQuery()
//                .mustNot(QueryBuilders.existsQuery("receiptDate"));

        // 2.4.2 条件二：receiptDate 不为空且超过确认日期10天
        BoolQueryBuilder receiptDateOverdue = QueryBuilders.boolQuery();
        receiptDateOverdue.must(QueryBuilders.existsQuery("deliveryDate"));
        String script = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        receiptDateOverdue.must(QueryBuilders.scriptQuery(new Script(script)));

        // 组合两个或条件
        receiptDateBool.should(receiptNullAndConfirmEarly);
        receiptDateBool.should(receiptDateOverdue);
        receiptDateBool.minimumShouldMatch(1); // 关键：确保二选一生效

        // 将 receiptDate 条件加入外层查询
        outerBool.filter(receiptDateBool);

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按季度聚合
                        AggregationBuilders.dateHistogram("group_by_quarter") // 聚合名称改为季度相关
                                .script(new Script(ScriptType.INLINE, "painless",
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.QUARTER) // 间隔改为「季度」
                                .format("YYYY-Q") // 季度格式：1=Q1，2=Q2，3=Q3，4=Q4
                                .minDocCount(1) // 只返回有数据的季度
//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(outerBool);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询并解析结果
        SearchResponse response = null;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超时订单】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
                    quarterOrderCountMap.put(month, (long) initNumber);
                }
            }
            resultMap.put(supplier, quarterOrderCountMap);
        }
        return resultMap;
    }


    /**
     * 有效订单总数量：订单状态为：待发货、待收货、待结算、交易完成状态的订单数量
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    public Map<String, Map<Integer, Long>> queryEffectiveOrderOnMouth(String startDate, String endDate, String supplierCode) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_month")
                                .field("orderConfirmationDate")
                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合
                                .format("M")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的月份
//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                int month = Integer.parseInt(monthBucket.getKeyAsString()); // 月份（1-12）
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                monthOrderNoMap.put(month, orderCount.getValue());
            }

            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }

    /**
     * 累计月度-有效订单总数量：订单状态为：待发货、待收货、待结算、交易完成状态的订单数量
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    public Map<String, Map<Integer, Long>> queryAccumulatedEffectiveOrderOnMouth(String startDate, String endDate, String supplierCode, int selectedYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_month")
                                .field("orderConfirmationDate")
                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合
                                .format("YYYY-M")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的月份
//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
                    monthOrderNoMap.put(month, (long) initNumber);
                }
            }
            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }

    /**
     * 有效订单总数量：订单状态为：待发货、待收货、待结算、交易完成状态的订单数量
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    public Map<String, Map<Integer, Long>> queryEffectiveOrderOnQuarter(String startDate, String endDate, String supplierCode) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按季度聚合
                        AggregationBuilders.dateHistogram("group_by_quarter")
                                .field("orderConfirmationDate")
                                .calendarInterval(DateHistogramInterval.QUARTER)  // 按季度聚合
                                .format("Q")  // 季度格式
                                .minDocCount(1)  // 只返回有数据的季度
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            for (Histogram.Bucket quarterBucket : quarterHistogram.getBuckets()) {
                // 解析季度：ES返回格式为"1"/"2"/"3"/"4"，转为Integer（1-4）
                int quarter = Integer.parseInt(quarterBucket.getKeyAsString());

                // 获取该季度的唯一订单数量（与原逻辑一致）
                Cardinality orderCount = quarterBucket.getAggregations().get("distinct_orders_count");
                quarterOrderCountMap.put(quarter, orderCount.getValue()); // 覆盖默认的0
            }

            resultMap.put(supplier, quarterOrderCountMap);
        }
        return resultMap;
    }

    /**
     * 有效订单总数量：订单状态为：待发货、待收货、待结算、交易完成状态的订单数量
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    public Map<String, Map<Integer, Long>> queryAccumulatedEffectiveOrderOnQuarter(String startDate, String endDate, String supplierCode, int selectedYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按季度聚合
                        AggregationBuilders.dateHistogram("group_by_quarter")
                                .field("orderConfirmationDate")
                                .calendarInterval(DateHistogramInterval.QUARTER)  // 按季度聚合
                                .format("YYYY-Q")  // 季度格式
                                .minDocCount(1)  // 只返回有数据的季度
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
                    quarterOrderCountMap.put(month, (long) initNumber);
                }
            }
            resultMap.put(supplier, quarterOrderCountMap);
        }
        return resultMap;
    }


    /**
     * 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    public Map<String, Map<Integer, Long>> queryOvertimeHaveArrivedOnMouth(String subtractTenStartDate, String subtractTenEndDate, String supplierCode) {
        /**
         * POST /purchase_order/_search
         * {
         *   "size": 0,  // 不返回原始文档，只返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. orderConfirmationDate 在 date1 到 date2 区间
         *         {
         *           "range": {
         *             "orderConfirmationDate": {
         *               "gte": "2025-04-01 00:00:00",  // 替换为实际 startDate
         *               "lte": "2025-04-30 23:59:59"  // 替换为实际 endDate
         *             }
         *           }
         *         },
         *         // 2. receiptDate 不为空（字段存在且有值）
         *         {
         *           "exists": {
         *             "field": "receiptDate"
         *           }
         *         },
         *         // 3. receiptDate > orderConfirmationDate + 10天
         *         {
         *           "script": {
         *             "script": {
         *               "source": "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def receiptDate = doc['receiptDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, receiptDate);return daysDiff > 10;",
         *               "lang": "painless"
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_supplier": {  // 按供应商分组
         *       "terms": {
         *         "field": "supplierName.keyword",  // 精确分组（必须用 keyword 类型）
         *         "size": 100  // 最多返回10000个分组（默认10个）
         *       }
         *       ,
         *       "aggs": {
         *         "group_by_month": {  // 第二层聚合：按订单确认日期的月份分组
         *           "date_histogram": {
         *             "field": "orderConfirmationDate",
         *             "calendar_interval": "month",  // 按月度聚合
         *             "format": "M",  // 月份格式（如：4,11）
         *             "min_doc_count": 1  // 只返回有数据的月份
         *           }
         *         }
         *       }
         *     }
         *   }
         * }
         */
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(subtractTenEndDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态过滤条件
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus", "待发货", "待收货", "待结算", "交易完成"));

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.5 添加receiptDate大于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 3. 构建聚合查询（按供应商分组）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_month")
                                // 使用脚本计算调整后的日期（加10天）
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合（基于调整后日期）
                                .format("M")  // 月份格式（1-12）
                                .minDocCount(1)  // 只返回有数据的月份

//                                .field("orderConfirmationDate")
//                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合
//                                .format("M")  // 月份格式
//                                .minDocCount(1)  // 只返回有数据的月份

//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【到货超过10天的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                int month = Integer.parseInt(monthBucket.getKeyAsString()); // 月份（1-12）

                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                monthOrderNoMap.put(month, orderCount.getValue());
            }

            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }

    /**
     * 月度累计 - 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    public Map<String, Map<Integer, Long>> queryAccumulatedOvertimeHaveArrivedOnMouth(String startDate, String endDate, String supplierCode, int selectedYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态过滤条件
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus", "待发货", "待收货", "待结算", "交易完成"));

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.5 添加receiptDate大于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 3. 构建聚合查询（按供应商分组）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_month")
                                // 使用脚本计算调整后的日期（加10天）
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合
                                .format("YYYY-M")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的月份
//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【到货超过10天的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
                    monthOrderNoMap.put(month, (long) initNumber);
                }
            }
            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }

    /**
     * 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    public Map<String, Map<Integer, Long>> queryOvertimeHaveArrivedOnQuarter(String subtractTenStartDate, String subtractTenEndDate, String supplierCode) {
        /**
         * POST /purchase_order/_search
         * {
         *   "size": 0,  // 不返回原始文档，只返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. orderConfirmationDate 在 date1 到 date2 区间
         *         {
         *           "range": {
         *             "orderConfirmationDate": {
         *               "gte": "2025-04-01 00:00:00",  // 替换为实际 startDate
         *               "lte": "2025-04-30 23:59:59"  // 替换为实际 endDate
         *             }
         *           }
         *         },
         *         // 2. receiptDate 不为空（字段存在且有值）
         *         {
         *           "exists": {
         *             "field": "receiptDate"
         *           }
         *         },
         *         // 3. receiptDate > orderConfirmationDate + 10天
         *         {
         *           "script": {
         *             "script": {
         *               "source": "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def receiptDate = doc['receiptDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, receiptDate);return daysDiff > 10;",
         *               "lang": "painless"
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_supplier": {  // 按供应商分组
         *       "terms": {
         *         "field": "supplierName.keyword",  // 精确分组（必须用 keyword 类型）
         *         "size": 100  // 最多返回10000个分组（默认10个）
         *       }
         *       ,
         *       "aggs": {
         *         "group_by_month": {  // 第二层聚合：按订单确认日期的月份分组
         *           "date_histogram": {
         *             "field": "orderConfirmationDate",
         *             "calendar_interval": "month",  // 按月度聚合
         *             "format": "M",  // 月份格式（如：4,11）
         *             "min_doc_count": 1  // 只返回有数据的月份
         *           }
         *         }
         *       }
         *     }
         *   }
         * }
         */
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(subtractTenEndDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态过滤条件
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus", "待发货", "待收货", "待结算", "交易完成"));

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.5 添加receiptDate大于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 3. 构建聚合查询（按供应商分组）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_quarter")
                                // 使用脚本计算调整后的日期（加10天）
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.QUARTER)  // 按月聚合
                                .format("Q")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的季度
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【到货超过10天的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            for (Histogram.Bucket quarterBucket : quarterHistogram.getBuckets()) {
                // 解析季度：ES返回格式为"1"/"2"/"3"/"4"，转为Integer（1-4）
                int quarter = Integer.parseInt(quarterBucket.getKeyAsString());

                // 获取该季度的唯一订单数量（与原逻辑一致）
                Cardinality orderCount = quarterBucket.getAggregations().get("distinct_orders_count");
                quarterOrderCountMap.put(quarter, orderCount.getValue()); // 覆盖默认的0
            }

            resultMap.put(supplier, quarterOrderCountMap);
        }
        return resultMap;
    }

    /**
     * 季度累计-到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
     * <p>
     * //     * @param startDate 订单确认日期起始时间 (格式: yyyy-MM-dd HH:mm:ss)
     * //     * @param endDate   订单确认日期结束时间 (格式: yyyy-MM-dd HH:mm:ss)
     *
     * @return 供应商名称与对应订单数量的映射
     * @throws IOException ES查询发生错误
     */
    public Map<String, Map<Integer, Long>> queryAccumulatedOvertimeHaveArrivedOnQuarter(String startDate, String endDate, String supplierCode, int selectedYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态过滤条件
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus", "待发货", "待收货", "待结算", "交易完成"));

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.5 添加receiptDate大于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff > 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 3. 构建聚合查询（按供应商分组）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_quarter")
                                // 使用脚本计算调整后的日期（加10天）
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.QUARTER)  // 按月聚合
                                .format("YYYY-Q")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的季度
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【到货超过10天的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
                    quarterOrderCountMap.put(month, (long) initNumber);
                }
            }
            resultMap.put(supplier, quarterOrderCountMap);
        }
        return resultMap;
    }


    /**
     * 月份分组计数
     * 条件：
     * 1. orderConfirmationDate 年份
     * 2. purchaseOrderStatus in ("待发货", "待收货", "待结算", "交易完成")
     * 3. receiptDate 为空
     *
     * @param subtractTenStartDate    开始时间
     * @param subtractTenEndDate      结束时间
     * @param supplierCode 供应商Code如果为空，则统计所有供应商的数据
     * @return 嵌套Map：供应商 -> 月份(yyyy-MM) -> 计数
     * @throws IOException ES查询异常
     */
    public Map<String, Map<Integer, Long>> queryOvertimeGoodsAfloatOnMouth(String subtractTenStartDate, String subtractTenEndDate, String supplierCode) {
        /**
         * 语句示例：查询 2025 年订单确认日期、指定状态且收货日期为空的数据，并按供应商和月份分组计数
         * POST /purchase_order/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. orderConfirmationDate 的年份为 2025
         *         {
         *           "range": {
         *             "orderConfirmationDate": {
         *               "gte": "2025-01-01 00:00:00",
         *               "lte": "2025-12-31 23:59:59",
         *               "format": "yyyy-MM-dd HH:mm:ss"
         *             }
         *           }
         *         },
         *         // 2. purchaseOrderStatus 在指定状态列表中
         *         {
         *           "terms": {
         *             "purchaseOrderStatus": ["待发货", "待收货", "待结算", "交易完成"]
         *           }
         *         },
         *         // 3. receiptDate 为空（字段不存在或值为 null）
         *         {
         *           "bool": {
         *             "must_not": {
         *               "exists": {
         *                 "field": "receiptDate"
         *               }
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_supplier": {  // 第一层聚合：按供应商分组
         *       "terms": {
         *         "field": "supplierName.keyword",
         *         "size": 100  // 最多返回1000个供应商分组
         *       },
         *       "aggs": {
         *         "group_by_month": {  // 第二层聚合：按订单确认日期的月份分组
         *           "date_histogram": {
         *             "field": "orderConfirmationDate",
         *             "calendar_interval": "month",  // 按月度聚合
         *             "format": "M",  // 月份格式（如：4,11）
         *             "min_doc_count": 1  // 只返回有数据的月份
         *           }
         *         }
         *       }
         *     }
         *   }
         * }
         */

        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(subtractTenEndDate));

        // 2.2 过滤指定的订单状态
        boolQuery.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

//        // 2.3 过滤receiptDate为空的记录
//        boolQuery.filter(QueryBuilders.boolQuery()
//                .mustNot(QueryBuilders.existsQuery("receiptDate")));
        // 2.3 receiptDate 为空 并且 orderConfirmationDate < (当前日期 - 10天)
        // 构建当前日期减10天的条件
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        BoolQueryBuilder receiptAndDateCondition = QueryBuilders.boolQuery();
        // 条件1：receiptDate 为空
        receiptAndDateCondition.mustNot(QueryBuilders.existsQuery("deliveryDate"));
        // 条件2：orderConfirmationDate < (当前日期 - 10天)
        receiptAndDateCondition.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

        boolQuery.filter(receiptAndDateCondition);

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_month")
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合（基于调整后日期）
                                .format("M")  // 月份格式（1-12）
                                .minDocCount(1)  // 只返回有数据的月份

//                                .field("orderConfirmationDate")
//                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合
//                                .format("M")  // 月份格式
//                                .minDocCount(1)  // 只返回有数据的月份

//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超过10天未到货的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                int month = Integer.parseInt(monthBucket.getKeyAsString()); // 月份（1-12）
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                monthOrderNoMap.put(month, orderCount.getValue());
            }

            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }

    public Map<String, Map<Integer, Long>> queryOvertimeGoodsAfloatOnQuarter(String subtractTenStartDate, String subtractTenEndDate, String supplierCode) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(subtractTenEndDate));

        // 2.2 订单状态过滤
        boolQuery.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 receiptDate为空且订单确认日期 < 当前日期-10天（与原逻辑一致）
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        BoolQueryBuilder receiptAndDateCondition = QueryBuilders.boolQuery();
        receiptAndDateCondition.mustNot(QueryBuilders.existsQuery("deliveryDate")); // receiptDate为空
        receiptAndDateCondition.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss")); // 确认日期早于10天前
        boolQuery.filter(receiptAndDateCondition);

        // 2.4 供应商过滤（与原逻辑一致）
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合：两层（供应商 -> 季度）+ 第三层（唯一订单计数）
        // 3.1 第一层：按供应商分组（与原逻辑一致）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多返回100个供应商
                .subAggregation(
                        // 3.2 第二层：按季度聚合
                        AggregationBuilders.dateHistogram("group_by_quarter") // 聚合名称改为季度相关
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.QUARTER) // 间隔改为「季度」
                                .format("Q") // 季度格式：1=Q1，2=Q2，3=Q3，4=Q4
                                .minDocCount(1) // 只返回有数据的季度
                                .subAggregation(
                                        // 3.3 第三层：统计唯一订单数量（与原逻辑一致）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo") // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果（与原逻辑一致）
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询（与原逻辑一致）
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超过10天未到货的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果（核心修改：将「月份映射」改为「季度映射」）
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            for (Histogram.Bucket quarterBucket : quarterHistogram.getBuckets()) {
                // 解析季度：ES返回格式为"1"/"2"/"3"/"4"，转为Integer（1-4）
                int quarter = Integer.parseInt(quarterBucket.getKeyAsString());

                // 获取该季度的唯一订单数量（与原逻辑一致）
                Cardinality orderCount = quarterBucket.getAggregations().get("distinct_orders_count");
                quarterOrderCountMap.put(quarter, orderCount.getValue()); // 覆盖默认的0
            }

            resultMap.put(supplier, quarterOrderCountMap);
        }

        return resultMap;
    }

    public Map<String, Map<Integer, Long>> queryAccumulatedOvertimeGoodsAfloatOnQuarter(String startDate, String endDate, String supplierCode, int selectedYear) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件（与原逻辑一致，无修改）
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 订单状态过滤
        boolQuery.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

        // 2.3 receiptDate为空且订单确认日期 < 当前日期-10天（与原逻辑一致）
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        BoolQueryBuilder receiptAndDateCondition = QueryBuilders.boolQuery();
        receiptAndDateCondition.mustNot(QueryBuilders.existsQuery("deliveryDate")); // receiptDate为空
        receiptAndDateCondition.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss")); // 确认日期早于10天前
        boolQuery.filter(receiptAndDateCondition);

        // 2.4 供应商过滤（与原逻辑一致）
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合：两层（供应商 -> 季度）+ 第三层（唯一订单计数）
        // 3.1 第一层：按供应商分组（与原逻辑一致）
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多返回100个供应商
                .subAggregation(
                        // 3.2 第二层：按季度聚合
                        AggregationBuilders.dateHistogram("group_by_quarter") // 聚合名称改为季度相关
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.QUARTER) // 间隔改为「季度」
                                .format("YYYY-Q") // 季度格式：1=Q1，2=Q2，3=Q3，4=Q4
                                .minDocCount(1) // 只返回有数据的季度
                                .subAggregation(
                                        // 3.3 第三层：统计唯一订单数量（与原逻辑一致）
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo") // 订单号需为keyword类型
                                                .precisionThreshold(PRECISION_THRESHOLD) // 精度阈值（1000以内误差≤1%）
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果（与原逻辑一致）
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询（与原逻辑一致）
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超过10天未到货的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果（核心修改：将「月份映射」改为「季度映射」）
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
                    quarterOrderCountMap.put(month, (long) initNumber);
                }
            }
            resultMap.put(supplier, quarterOrderCountMap);
        }

        return resultMap;
    }

    @Override
    public void export(TimelyDeliveryQuery query, HttpServletRequest req, HttpServletResponse resp) {
        List<OnTimeDeliveryRateStatisticsListDTO> statisticsListDTOS = this.supplierStatisticsList(query);
        List<OnTimeDeliveryRateStatisticsExportVO> exports = new ArrayList<>(statisticsListDTOS.size());
        int i = 1;
        try {
            for (OnTimeDeliveryRateStatisticsListDTO statisticsListDTO : statisticsListDTOS) {
                OnTimeDeliveryRateStatisticsExportVO exportVO = new OnTimeDeliveryRateStatisticsExportVO();
                BeanUtils.copyProperties(statisticsListDTO, exportVO);
                exportVO.setRowNumber(i);
                exports.add(exportVO);
                i++;
            }
            OutputStream outputStream = FileUtils.initDownload(req, resp, "到货及时率.xlsx");
            //导出到excel
            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("到货及时率", "数据"),
                    OnTimeDeliveryRateStatisticsExportVO.class, exports);
            //写入信息
            workbook.write(outputStream);
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

    @Override
    public void exportCumulative(TimelyDeliveryQuery query, HttpServletRequest req, HttpServletResponse resp) {
        List<OnTimeDeliveryRateStatisticsListDTO> statisticsListDTOS = this.cumulativeSupplierStatisticsList(query);
        List<OnTimeDeliveryRateStatisticsCumulativeExportVO> exports = new ArrayList<>(statisticsListDTOS.size());
        int i = 1;
        try {
            for (OnTimeDeliveryRateStatisticsListDTO statisticsListDTO : statisticsListDTOS) {
                OnTimeDeliveryRateStatisticsCumulativeExportVO exportVO = new OnTimeDeliveryRateStatisticsCumulativeExportVO();
                BeanUtils.copyProperties(statisticsListDTO, exportVO);
                exportVO.setRowNumber(i);
                exports.add(exportVO);
                i++;
            }
            OutputStream outputStream = FileUtils.initDownload(req, resp, "累计到货及时率.xlsx");
            //导出到excel
            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("累计到货及时率", "数据"),
                    OnTimeDeliveryRateStatisticsCumulativeExportVO.class, exports);
            //写入信息
            workbook.write(outputStream);
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

    @Override
    public List<OnTimeDeliveryRateStatisticsListDTO> cumulativeSupplierStatisticsList(TimelyDeliveryQuery query) {
        // 年度不能为空
        Integer year = query.getYear();
        // 类型type 如果为空则以年维度进行统计，每个供应商一条数据
        String type = query.getType();
        // 供应商code如果为空，则统计所有供应商的数据
        String supplierCode = query.getSupplierCode();
        Integer startYear = query.getStartYear();
        Integer endYear = query.getEndYear();
        String monthsStr = query.getMonths();
        List<Integer> months = new ArrayList<>();
        // 1. 校验
        if (null == type) {
            throw new ValidateCodeException("类型不能为空！");
        }
        if ((StatisticsDimensionTypeEnum.MONTHLY.getCode().equals(type) || StatisticsDimensionTypeEnum.QUARTERLY.getCode().equals(type)) && ObjectUtils.isEmpty(year)) {
            throw new ValidateCodeException("请选择年度！");
        }
        if (StatisticsDimensionTypeEnum.YEARLY.getCode().equals(type) && !(!ObjectUtils.isEmpty(startYear) && !ObjectUtils.isEmpty(endYear))) {
            throw new ValidateCodeException("请选择年度");
        }
        if (StatisticsDimensionTypeEnum.MONTHLY.getCode().equals(type)) {
            if (!StringUtils.hasText(monthsStr)) {
                months.addAll(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12));
            } else {
                for (String month : monthsStr.split(",")) {
                    months.add(Integer.parseInt(month));
                }
            }
        }
        // 2.数据初始化
        // 获取第一天（1月1日）
        LocalDate firstDay = ObjectUtils.isEmpty(year) ? null : Year.of(year).atDay(1);
        // 获取最后一天（12月31日）
        LocalDate lastDay = ObjectUtils.isEmpty(year) ? null : Year.of(year).atDay(Year.of(year).length());
        // 获取开始时间（2025-01-01 00:00:00）
        String startDate = ObjectUtils.isEmpty(firstDay) ? null : firstDay.atStartOfDay().format(dateTimeFormatter);
        // 获取结束时间（2025-12-31 12:59:59）
        String endDate = ObjectUtils.isEmpty(lastDay) ? null : lastDay.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter);
        // 上一年的第一天与最后一天
        // 获取上一年的开始时间（2024-01-01 00:00:00）
        String lastStartDate = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(1).atStartOfDay().format(dateTimeFormatter);
        String lastStartDateOnYmd = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(1).atStartOfDay().format(dateFormatter);
        String subtractTenLastStartDate = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(1).atStartOfDay().minusDays(10).format(dateTimeFormatter);
        // 获取上一年结束时间（2024-12-31 12:59:59）
        String lastEndDate = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(Year.of(year - 1).length()).atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter);
        String lastEndDateOnYmd = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(Year.of(year - 1).length()).atTime(23, 59, 59, 999_999_999).format(dateFormatter);
        String subtractTenLastEndDate = ObjectUtils.isEmpty(year) ? null : Year.of(year - 1).atDay(Year.of(year - 1).length()).atTime(23, 59, 59, 999_999_999).minusDays(10).format(dateTimeFormatter);
        // 累计的开始日期，固定为2024-07-01 , 修改成 2025-08-01(因为系统上线时间为8月)
        LocalDate initialDate = LocalDate.of(2025, 8, 1);
        String initialDateStr = initialDate.atStartOfDay().format(dateTimeFormatter);
        String initialDateOnYmd = initialDate.format(dateFormatter);
        String subtractTenInitialDateStr = LocalDate.of(2025, 7, 22).atStartOfDay().format(dateTimeFormatter);
        // 1. 获取当前年
        int currentYear = LocalDate.now().getYear();
        // 2. 获取当前月（1-12）
        int currentMonth = LocalDate.now().getMonthValue();
        // 3. 获取当前季度（1-4）
        int currentQuarter = LocalDate.now().get(IsoFields.QUARTER_OF_YEAR);
        // 针对统计维度是年的日期进行特殊处理
        if (StatisticsDimensionTypeEnum.YEARLY.getCode().equals(type)) {
            firstDay = Year.of(startYear - 1).atDay(1);
            lastDay = Year.of(endYear).atDay(Year.of(endYear).length());
            startDate = firstDay.atStartOfDay().format(dateTimeFormatter);
            endDate = lastDay.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter);
        }
        // 开始时间字符串
        String startDateOnYmd = ObjectUtils.isEmpty(firstDay) ? null : firstDay.atStartOfDay().format(dateFormatter);
        // 往前减十天的开始时间
        String subtractTenStartDate = ObjectUtils.isEmpty(firstDay) ? null : firstDay.atStartOfDay().minusDays(10).format(dateTimeFormatter);
        String endDateOnYmd = ObjectUtils.isEmpty(lastDay) ? null : lastDay.atTime(23, 59, 59, 999_999_999).format(dateFormatter);
        String subtractTenEndDate = ObjectUtils.isEmpty(lastDay) ? null : lastDay.atTime(23, 59, 59, 999_999_999).minusDays(10).format(dateTimeFormatter);


        // 3.统计
        StatisticsDimensionTypeEnum typeEnum = StatisticsDimensionTypeEnum.fromCode(type);
        if (ObjectUtils.isEmpty(typeEnum)) {
            throw new ValidateCodeException("类型参数有误！");
        }
        // 返回结果
        List<OnTimeDeliveryRateStatisticsListDTO> result = new ArrayList<>();
        // 累计超过10天未到货的订单数量Map
        Map<String, Map<Integer, Long>> accumulatedOvertimeGoodsAfloatMap;
        // 累计到货超过10天的订单数量Map
        Map<String, Map<Integer, Long>> accumulatedOvertimeHaveArrivedMap;
        // 累计未超时订单数量Map
        Map<String, Map<Integer, Long>> accumulatedUnexpiredOrderMap;
        // 获取累计的超时订单数量
        Map<String, Map<Integer, Long>> accumulatedOvertimeMap;
        // 获取累计的有效订单总数量
        Map<String, Map<Integer, Long>> accumulatedEffectiveOrderMap;

        switch (typeEnum) {
            case MONTHLY: // 月度
                // 累计超过10天未到货的订单数量：订单确认时间区间 里 收货时间为空的数据
                accumulatedOvertimeGoodsAfloatMap = queryAccumulatedOvertimeGoodsAfloatOnMouth(subtractTenInitialDateStr, subtractTenEndDate, supplierCode, year);
                // 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
                accumulatedOvertimeHaveArrivedMap = queryAccumulatedOvertimeHaveArrivedOnMouth(subtractTenInitialDateStr, subtractTenEndDate, supplierCode, year);
                // 当期未超时订单：订单确认时间区间 里 收货时间与订单确认时间差不超过10天的， 且 收货日期再本期内
                accumulatedUnexpiredOrderMap = queryAccumulatedUnexpiredOrderOnMouth(subtractTenInitialDateStr, initialDateOnYmd, endDate, endDateOnYmd, supplierCode, year);
                // 有效订单总数量：当期超时+当期未超时的订单数之和
                accumulatedEffectiveOrderMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(accumulatedOvertimeGoodsAfloatMap);add(accumulatedOvertimeHaveArrivedMap);add(accumulatedUnexpiredOrderMap);}});
                // 获取去年每月的超时订单数量
                Map<String, Map<Integer, Long>> accumulatedLastOvertimeMap = queryAccumulatedExpiredOrderOnMouth(subtractTenInitialDateStr, lastEndDate, supplierCode,year-1);
                // 获取去年每月的未超时订单
                Map<String, Map<Integer, Long>> accumulatedLastUnexpiredOrderMap = queryAccumulatedUnexpiredOrderOnMouth(initialDateStr, initialDateOnYmd, lastEndDate, lastEndDateOnYmd, supplierCode, year-1);
                // 获取去年每月的有效订单数量
                Map<String, Map<Integer, Long>> lastValidMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(accumulatedLastOvertimeMap);add(accumulatedLastUnexpiredOrderMap);}});

                // 赋值并计算
                if (!ObjectUtils.isEmpty(accumulatedEffectiveOrderMap)) {
                    for (String code : accumulatedEffectiveOrderMap.keySet()) {
                        for (Integer month : accumulatedEffectiveOrderMap.get(code).keySet()) {
                            // 统计月，则不包含当前月(只展示已过完的)
                            if (currentYear == year && month > currentMonth) {
                                continue;
                            }
                            // 如果不为空，则只展示包含的月份
                            if (!CollectionUtils.isEmpty(months) && !months.contains(month)) {
                                continue;
                            }
                            OnTimeDeliveryRateStatisticsListDTO dto = new OnTimeDeliveryRateStatisticsListDTO();
                            dto.setSupplierCode(code);
                            dto.setYear(year);
                            dto.setMonth(month);
                            // 有效订单数量
                            dto.setValidOrderQuantity(accumulatedEffectiveOrderMap.get(code).get(month).intValue());
                            // 上一月有效订单数量
                            if (month == 1) {
                                if (lastValidMap.containsKey(code)) {
                                    dto.setPreviousValidOrderQuantity(lastValidMap.get(code).get(12).intValue());
                                }
                            } else {
                                dto.setPreviousValidOrderQuantity(accumulatedEffectiveOrderMap.get(code).get(month - 1).intValue());
                            }
                            // 超过10天未到货的订单数量
                            if (null != accumulatedOvertimeGoodsAfloatMap && accumulatedOvertimeGoodsAfloatMap.containsKey(code)) {
                                dto.setUnreceivedQuantity(accumulatedOvertimeGoodsAfloatMap.get(code).get(month).intValue());
                            }
                            // 到货超过10天的订单数量
                            if (null != accumulatedOvertimeHaveArrivedMap && accumulatedOvertimeHaveArrivedMap.containsKey(code)) {
                                dto.setExcessiveDeliveryTimeQuantity(accumulatedOvertimeHaveArrivedMap.get(code).get(month).intValue());
                            }
                            // 超时订单数量： 前两个值相加得出
                            dto.setOverdueOrderQuantity(dto.getUnreceivedQuantity() + dto.getExcessiveDeliveryTimeQuantity());
                            // 上一月的超时订单数量
                            if (month == 1) {
                                if (accumulatedLastOvertimeMap.containsKey(code)) {
                                    dto.setPreviousOverdueOrderQuantity(accumulatedLastOvertimeMap.get(code).get(12).intValue());
                                }
                            } else {
//                                result.forEach(o -> {
//                                    if (code.equals(o.getSupplierCode()) && o.getMonth() == (month - 1)) {
//                                        dto.setPreviousOverdueOrderQuantity(o.getOverdueOrderQuantity());
//                                    }
//                                });
                                BigDecimal previousOverdueOrder = BigDecimal.ZERO;
                                if (accumulatedOvertimeGoodsAfloatMap != null && accumulatedOvertimeGoodsAfloatMap.containsKey(code)) {
                                    previousOverdueOrder = previousOverdueOrder.add(new BigDecimal(accumulatedOvertimeGoodsAfloatMap.get(code).get(month - 1)));
                                }
                                if (accumulatedOvertimeHaveArrivedMap != null && accumulatedOvertimeHaveArrivedMap.containsKey(code)) {
                                    previousOverdueOrder = previousOverdueOrder.add(new BigDecimal(accumulatedOvertimeHaveArrivedMap.get(code).get(month - 1)));
                                }
                                dto.setPreviousOverdueOrderQuantity(previousOverdueOrder.intValue());
                            }
                            // 设置到货及时率
                            setUpOnTimeDeliveryRate(dto);
                            result.add(dto);
                        }
                    }
                }
                // 累计到货及时率：1-（（到货超过 10 天的订单数量 + 超过 10 天未到货的订单数量）/ 有效订单总数量）（统计维度：2024年7月到当月最后一日）
                // 选择的结束日期不早于2024年7月1日时，进行计算累计到货及时率
                if (!initialDate.isAfter(lastDay)) {
                    // 查询超时订单
                    accumulatedOvertimeMap = queryAccumulatedExpiredOrderOnMouth(initialDate.atStartOfDay().format(dateTimeFormatter), endDate, supplierCode,year);
                    // 查询有效订单总数量
                    accumulatedEffectiveOrderMap = queryAccumulatedEffectiveOrderOnMouth(initialDate.atStartOfDay().format(dateTimeFormatter), endDate, supplierCode,year);
                    // 计算累计到货及时率
                    if (!ObjectUtils.isEmpty(accumulatedOvertimeMap) && !ObjectUtils.isEmpty(accumulatedEffectiveOrderMap)) {
                        for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
                            String code = dto.getSupplierCode();
                            if (accumulatedOvertimeMap.containsKey(code)) {
//                                BigDecimal value = BigDecimal.ONE.subtract(divideAndRound(accumulatedOvertimeMap.get(code).get(dto.getMonth()).toString(), accumulatedEffectiveOrderMap.get(code).get(dto.getMonth())).toString());
//                                dto.setOrderConfirmationDateStart(value.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
                            }
                            dto.setYear(year);
                            // 计算环比增长率 = (本期数值 - 上期数值) / 上期数值 × 100%
                            BigDecimal x1 = BigDecimal.ZERO;
                            BigDecimal x2 = BigDecimal.ZERO;
                            if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                                x1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            if (StringUtils.hasText(dto.getPreviousOnTimeDeliveryRate())) {
                                x2 = divideAndRound(new BigDecimal(dto.getPreviousOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            BigDecimal numerator = x1.subtract(x2);
                            if (BigDecimal.ZERO.compareTo(x2) != 0) {
                                dto.setQoqRatio(numerator.divide(x2, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
                            } else {
                                dto.setQoqRatio(BigDecimal.ZERO + "%");
                            }
                            // 计算同比 = (本期数值 - 上一同期数值) / 上一同期数值 × 100%
                            BigDecimal yoyX1 = BigDecimal.ZERO;
                            BigDecimal yoyX2 = BigDecimal.ZERO;
                            if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                                yoyX1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            if (!ObjectUtils.isEmpty(accumulatedLastOvertimeMap) && accumulatedLastOvertimeMap.containsKey(code) && !ObjectUtils.isEmpty(lastValidMap) && lastValidMap.containsKey(code)) {
                                // 上一同期到货及时率
                                // 有效
                                Long overtime = accumulatedLastOvertimeMap.get(code).get(dto.getMonth());
                                // 超时
                                Long valid = lastValidMap.get(code).get(dto.getMonth());
                                if (valid != 0L) {
                                    yoyX2 = BigDecimal.ONE.subtract(divideAndRound(valid.toString(), overtime.toString()));
                                }
                            }
                            if (BigDecimal.ZERO.compareTo(yoyX2) != 0) {
                                dto.setYoyRatio(yoyX1.subtract(yoyX2).divide(yoyX2, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) + "%");
                            } else {
                                dto.setYoyRatio(BigDecimal.ZERO + "%");
                            }
                        }
                    } else {
                        for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
                            dto.setYear(year);
                            // 计算环比增长率 = (本期数值 - 上期数值) / 上期数值 × 100%
                            BigDecimal x1 = BigDecimal.ZERO;
                            BigDecimal x2 = BigDecimal.ZERO;
                            if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                                x1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            if (StringUtils.hasText(dto.getPreviousOnTimeDeliveryRate())) {
                                x2 = divideAndRound(new BigDecimal(dto.getPreviousOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            BigDecimal numerator = x1.subtract(x2);
                            if (BigDecimal.ZERO.compareTo(x2) != 0) {
                                dto.setQoqRatio(numerator.divide(x2, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
                            } else {
                                dto.setQoqRatio(BigDecimal.ZERO + "%");
                            }

                            // 计算同比 = (本期数值 - 上一同期数值) / 上一同期数值 × 100%
                            BigDecimal yoyX1 = BigDecimal.ZERO;
                            BigDecimal yoyX2 = BigDecimal.ZERO;
                            if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                                yoyX1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            if (!ObjectUtils.isEmpty(accumulatedLastOvertimeMap) && accumulatedLastOvertimeMap.containsKey(dto.getSupplierCode()) && !ObjectUtils.isEmpty(lastValidMap) && lastValidMap.containsKey(dto.getSupplierCode())) {
                                // 上一同期到货及时率
                                // 有效
                                Long overtime = accumulatedLastOvertimeMap.get(dto.getSupplierCode()).get(dto.getMonth());
                                // 超时
                                Long valid = lastValidMap.get(dto.getSupplierCode()).get(dto.getMonth());
                                if (valid != 0) {
                                    BigDecimal value = BigDecimal.ONE.subtract(divideAndRound(valid.toString(), overtime.toString()));
                                    yoyX2 = value.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
                                }
                            }
                            if (BigDecimal.ZERO.compareTo(yoyX2) != 0) {
                                dto.setYoyRatio(yoyX1.subtract(yoyX2).divide(yoyX2, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) + "%");
                            } else {
                                dto.setYoyRatio(BigDecimal.ZERO + "%");
                            }
                        }
                    }
                }
                break;
            case QUARTERLY: // 季度
//                // 超过10天未到货的订单数量：订单确认时间区间 里 收货时间为空的数据
                accumulatedOvertimeGoodsAfloatMap = queryAccumulatedOvertimeGoodsAfloatOnQuarter(subtractTenInitialDateStr, subtractTenEndDate, supplierCode,year);
//                // 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
                accumulatedOvertimeHaveArrivedMap = queryAccumulatedOvertimeHaveArrivedOnQuarter(subtractTenInitialDateStr, subtractTenEndDate, supplierCode,year);
                // 当期未超时订单：订单确认时间区间 里 收货时间与订单确认时间差不超过10天的， 且 收货日期再本期内
                accumulatedUnexpiredOrderMap = queryAccumulatedUnexpiredOrderOnQuarter(initialDateStr, initialDateOnYmd, endDate, endDateOnYmd, supplierCode, year);
//                // 有效订单总数量：订单状态为：待发货、待收货、待结算、交易完成状态的订单数量
                accumulatedEffectiveOrderMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(accumulatedOvertimeGoodsAfloatMap);add(accumulatedOvertimeHaveArrivedMap);add(accumulatedUnexpiredOrderMap);}});
                // 获取去年每季度的超时订单数量
                Map<String, Map<Integer, Long>> lastQuarterOvertimeMap = queryAccumulatedExpiredOrderOnQuarter(subtractTenInitialDateStr, lastEndDate, supplierCode,year-1);
                // 获取去年每季度的未超时订单
                Map<String, Map<Integer, Long>> accumulatedLastQuarterUnexpiredOrderMap = queryAccumulatedUnexpiredOrderOnQuarter(initialDateStr, initialDateOnYmd, lastEndDate, lastEndDateOnYmd, supplierCode, year-1);
                // 获取去年每季度的有效订单数量
                Map<String, Map<Integer, Long>> lastQuarterValidMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(lastQuarterOvertimeMap);add(accumulatedLastQuarterUnexpiredOrderMap);}});

                // 赋值并计算
                if (!ObjectUtils.isEmpty(accumulatedEffectiveOrderMap)) {
                    for (String code : accumulatedEffectiveOrderMap.keySet()) {
                        for (Integer quarter : accumulatedEffectiveOrderMap.get(code).keySet()) {
                            // 统计季度，不包含当前季度(只展示已过完的)
                            if (currentYear == year && quarter > currentQuarter) {
                                continue;
                            }
                            OnTimeDeliveryRateStatisticsListDTO dto = new OnTimeDeliveryRateStatisticsListDTO();
                            dto.setSupplierCode(code);
                            dto.setYear(year);
                            dto.setQuarter(quarter);
                            // 有效订单数量
                            dto.setValidOrderQuantity(accumulatedEffectiveOrderMap.get(code).get(quarter).intValue());

                            // 上一季有效订单数量
                            if (quarter == 1) {
                                if (lastQuarterValidMap.containsKey(code)) {
                                    dto.setPreviousValidOrderQuantity(lastQuarterValidMap.get(code).get(4).intValue());
                                }
                            } else {
                                dto.setPreviousValidOrderQuantity(accumulatedEffectiveOrderMap.get(code).get(quarter - 1).intValue());
                            }

                            // 超过10天未到货的订单数量
                            if (accumulatedOvertimeGoodsAfloatMap.containsKey(code)) {
                                dto.setUnreceivedQuantity(accumulatedOvertimeGoodsAfloatMap.get(code).get(quarter).intValue());
                            }
                            // 到货超过10天的订单数量
                            if (accumulatedOvertimeHaveArrivedMap.containsKey(code)) {
                                dto.setExcessiveDeliveryTimeQuantity(accumulatedOvertimeHaveArrivedMap.get(code).get(quarter).intValue());
                            }

                            // 超时订单数量： 前两个值相加得出
                            dto.setOverdueOrderQuantity(dto.getUnreceivedQuantity() + dto.getExcessiveDeliveryTimeQuantity());

                            // 上一季的超时订单数量
                            if (quarter == 1) {
                                if (lastQuarterOvertimeMap.containsKey(code)) {
                                    dto.setPreviousOverdueOrderQuantity(lastQuarterOvertimeMap.get(code).get(4).intValue());
                                }
                            } else {
                                result.forEach(o -> {
                                    if (code.equals(o.getSupplierCode()) && o.getQuarter() == (quarter - 1)) {
                                        dto.setPreviousOverdueOrderQuantity(o.getOverdueOrderQuantity());
                                    }
                                });
                                BigDecimal previousOverdueOrder = BigDecimal.ZERO;
                                if (accumulatedOvertimeGoodsAfloatMap.containsKey(code)) {
                                    previousOverdueOrder = previousOverdueOrder.add(new BigDecimal(accumulatedOvertimeGoodsAfloatMap.get(code).get(quarter - 1)));
                                }
                                if (accumulatedOvertimeHaveArrivedMap.containsKey(code)) {
                                    previousOverdueOrder = previousOverdueOrder.add(new BigDecimal(accumulatedOvertimeHaveArrivedMap.get(code).get(quarter - 1)));
                                }
                                dto.setPreviousOverdueOrderQuantity(previousOverdueOrder.intValue());
                            }
                            // 设置到货及时率
                            setUpOnTimeDeliveryRate(dto);
                            result.add(dto);
                        }
                    }
                }

                // 累计到货及时率：1-（（到货超过 10 天的订单数量 + 超过 10 天未到货的订单数量）/ 有效订单总数量）（统计维度：2024年7月到当月最后一日）
                // 选择的结束日期不早于2024年7月1日时，进行计算累计到货及时率
                if (!initialDate.isAfter(lastDay)) {
                    // 查询超时订单
                    accumulatedOvertimeMap = queryAccumulatedExpiredOrderOnQuarter(initialDate.atStartOfDay().format(dateTimeFormatter), endDate, supplierCode,year-1);

                    // 查询有效订单总数量
                    accumulatedEffectiveOrderMap = queryAccumulatedEffectiveOrderOnQuarter(initialDate.atStartOfDay().format(dateTimeFormatter), endDate, supplierCode,year-1);
                    // 计算累计到货及时率
                    if (!ObjectUtils.isEmpty(accumulatedOvertimeMap) && !ObjectUtils.isEmpty(accumulatedEffectiveOrderMap)) {
                        for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
                            String code = dto.getSupplierCode();
//                            if (accumulatedOvertimeMap.containsKey(code)) {
//                                BigDecimal value = BigDecimal.ONE.subtract(divideAndRound(accumulatedOvertimeMap.get(code).get(dto.getQuarter()), accumulatedEffectiveOrderMap.get(code).get(dto.getQuarter())));
//                                dto.setOrderConfirmationDateStart(value.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
//                            }

                            dto.setYear(year);
                            // 计算环比增长率 = (本期数值 - 上期数值) / 上期数值 × 100%
                            BigDecimal x1 = BigDecimal.ZERO;
                            BigDecimal x2 = BigDecimal.ZERO;
                            if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                                x1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            if (StringUtils.hasText(dto.getPreviousOnTimeDeliveryRate())) {
                                x2 = divideAndRound(new BigDecimal(dto.getPreviousOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            BigDecimal numerator = x1.subtract(x2);
                            if (BigDecimal.ZERO.compareTo(x2) != 0) {
                                dto.setQoqRatio(numerator.divide(x2, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
                            } else {
                                dto.setQoqRatio(BigDecimal.ZERO + "%");
                            }

                            // 计算同比 = (本期数值 - 上一同期数值) / 上一同期数值 × 100%
                            BigDecimal yoyX1 = BigDecimal.ZERO;
                            BigDecimal yoyX2 = BigDecimal.ZERO;
                            if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                                yoyX1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            if (!ObjectUtils.isEmpty(lastQuarterOvertimeMap) && lastQuarterOvertimeMap.containsKey(code) && !ObjectUtils.isEmpty(lastQuarterValidMap) && lastQuarterValidMap.containsKey(code)) {
                                // 上一同期到货及时率
                                // 有效
                                Long overtime = lastQuarterOvertimeMap.get(code).get(dto.getQuarter());
                                // 超时
                                Long valid = lastQuarterValidMap.get(code).get(dto.getQuarter());
                                if (valid != 0L) {
                                    yoyX2 = BigDecimal.ONE.subtract(divideAndRound(valid.toString(), overtime.toString()));
                                }
                            }
                            if (BigDecimal.ZERO.compareTo(yoyX2) != 0) {
                                dto.setYoyRatio(yoyX1.subtract(yoyX2).divide(yoyX2, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) + "%");
                            } else {
                                dto.setYoyRatio(BigDecimal.ZERO + "%");
                            }

                        }
                    } else {
                        for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
                            dto.setYear(year);
                            // 计算环比增长率 = (本期数值 - 上期数值) / 上期数值 × 100%
                            BigDecimal x1 = BigDecimal.ZERO;
                            BigDecimal x2 = BigDecimal.ZERO;
                            if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                                x1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            if (StringUtils.hasText(dto.getPreviousOnTimeDeliveryRate())) {
                                x2 = divideAndRound(new BigDecimal(dto.getPreviousOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            BigDecimal numerator = x1.subtract(x2);
                            if (BigDecimal.ZERO.compareTo(x2) != 0) {
                                dto.setQoqRatio(numerator.divide(x2, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
                            } else {
                                dto.setQoqRatio(BigDecimal.ZERO + "%");
                            }

                            // 计算同比 = (本期数值 - 上一同期数值) / 上一同期数值 × 100%
                            BigDecimal yoyX1 = BigDecimal.ZERO;
                            BigDecimal yoyX2 = BigDecimal.ZERO;
                            if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                                yoyX1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            if (!ObjectUtils.isEmpty(lastQuarterOvertimeMap) && lastQuarterOvertimeMap.containsKey(dto.getSupplierCode()) && !ObjectUtils.isEmpty(lastQuarterValidMap) && lastQuarterValidMap.containsKey(dto.getSupplierCode())) {
                                // 上一同期到货及时率
                                // 有效
                                Long overtime = lastQuarterOvertimeMap.get(dto.getSupplierCode()).get(dto.getQuarter());
                                // 超时
                                Long valid = lastQuarterValidMap.get(dto.getSupplierCode()).get(dto.getQuarter());
                                if (valid != 0L) {
                                    BigDecimal value = BigDecimal.ONE.subtract(divideAndRound(valid.toString(), overtime.toString()));
                                    yoyX2 = value.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
                                }
                            }
                            if (BigDecimal.ZERO.compareTo(yoyX2) != 0) {
                                dto.setYoyRatio(yoyX1.subtract(yoyX2).divide(yoyX2, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) + "%");
                            } else {
                                dto.setYoyRatio(BigDecimal.ZERO + "%");
                            }
                        }
                    }
                }
                break;
            case YEARLY: // 年度
                // 超过10天未到货的订单数量：订单确认时间区间 里 收货时间为空的数据
                accumulatedOvertimeGoodsAfloatMap = queryAccumulatedOvertimeGoodsAfloatOnYear(subtractTenInitialDateStr, subtractTenEndDate, supplierCode, startYear, endYear);
                // 到货超过10天的订单数量：订单确认时间区间 里 收货时间与订单确认时间差超过10天的
                accumulatedOvertimeHaveArrivedMap = queryAccumulatedOvertimeHaveArrivedOnYear(subtractTenInitialDateStr, subtractTenEndDate, supplierCode, startYear, endYear);
                // 当期未超时订单：订单确认时间区间 里 收货时间与订单确认时间差不超过10天的， 且 收货日期再本期内
                accumulatedUnexpiredOrderMap = queryAccumulatedUnexpiredOrderOnYear(initialDateStr, initialDateOnYmd, endDate, endDateOnYmd, supplierCode, startYear, endYear);
                // 有效订单总数量：当期超时+当期未超时的订单数之和
                accumulatedEffectiveOrderMap = orderQuantityMapMergeHandler(new ArrayList<Map<String, Map<Integer, Long>>>(){{add(accumulatedOvertimeGoodsAfloatMap);add(accumulatedOvertimeHaveArrivedMap);add(accumulatedUnexpiredOrderMap);}});

                // 赋值并计算
                if (!ObjectUtils.isEmpty(accumulatedEffectiveOrderMap)) {
                    for (String code : accumulatedEffectiveOrderMap.keySet()) {
                        for (Integer _year : accumulatedEffectiveOrderMap.get(code).keySet()) {
                            if (_year < startYear || _year > endYear) {
                                continue;
                            }
                            OnTimeDeliveryRateStatisticsListDTO dto = new OnTimeDeliveryRateStatisticsListDTO();
                            dto.setSupplierCode(code);
                            dto.setYear(_year);
                            // 有效订单数量
                            dto.setValidOrderQuantity(accumulatedEffectiveOrderMap.get(code).get(_year).intValue());
                            // 上一年有效订单数量
                            dto.setPreviousValidOrderQuantity(accumulatedEffectiveOrderMap.get(code).get(_year - 1).intValue());

                            if (accumulatedOvertimeGoodsAfloatMap.containsKey(code)) {
                                // 超过10天未到货的订单数量
                                dto.setUnreceivedQuantity(accumulatedOvertimeGoodsAfloatMap.get(code).get(_year).intValue());
                            }
                            if (accumulatedOvertimeHaveArrivedMap.containsKey(code)) {
                                // 到货超过10天的订单数量
                                dto.setExcessiveDeliveryTimeQuantity(accumulatedOvertimeHaveArrivedMap.get(code).get(_year).intValue());
                            }
                            // 超时订单数量： 前两个值相加得出
                            dto.setOverdueOrderQuantity(dto.getUnreceivedQuantity() + dto.getExcessiveDeliveryTimeQuantity());
                            // 上一年超时订单数量
                            int i1 = 0;
                            int i2 = 0;
                            if (accumulatedOvertimeGoodsAfloatMap.containsKey(code)) {
                                i1 = accumulatedOvertimeGoodsAfloatMap.get(code).get(_year - 1).intValue();
                            }
                            if (accumulatedOvertimeGoodsAfloatMap.containsKey(code)) {
                                i2 = accumulatedOvertimeGoodsAfloatMap.get(code).get(_year - 1).intValue();
                            }
                            dto.setPreviousOverdueOrderQuantity(i1 + i2);
                            // 设置到货及时率
                            setUpOnTimeDeliveryRate(dto);
                            result.add(dto);
                        }
                    }
                }
                // 累计到货及时率：1-（（到货超过 10 天的订单数量 + 超过 10 天未到货的订单数量）/ 有效订单总数量）（统计维度：2024年7月到当月最后一日）
                // 选择的结束日期不早于2024年7月1日时，进行计算累计到货及时率
                if (!initialDate.isAfter(lastDay)) {
                    // 查询超时订单
                    accumulatedOvertimeMap = queryAccumulatedExpiredOrderOnYear(initialDate.atStartOfDay().format(dateTimeFormatter), endDate, supplierCode, startYear, endYear);
                    // 查询有效订单总数量
                    accumulatedEffectiveOrderMap = queryAccumulatedEffectiveOrderOnYear(initialDate.atStartOfDay().format(dateTimeFormatter), endDate, supplierCode, startYear, endYear);
                    // 计算累计到货及时率
                    if (!ObjectUtils.isEmpty(accumulatedOvertimeMap) && !ObjectUtils.isEmpty(accumulatedEffectiveOrderMap)) {
                        for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
                            String supplier = dto.getSupplierCode();
//                            if (accumulatedOvertimeMap.containsKey(supplier)) {
//                                BigDecimal value = BigDecimal.ONE.subtract(divideAndRound(accumulatedOvertimeMap.get(supplier).get(dto.getYear()), accumulatedEffectiveOrderMap.get(supplier).get(dto.getYear())));
//                                dto.setOrderConfirmationDateStart(value.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%");
//                            }
                            // 计算环比增长率 = (本期数值 - 上期数值) / 上期数值 × 100%
                            BigDecimal x1 = BigDecimal.ZERO;
                            BigDecimal x2 = BigDecimal.ZERO;
                            if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                                x1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            if (StringUtils.hasText(dto.getPreviousOnTimeDeliveryRate())) {
                                x2 = divideAndRound(new BigDecimal(dto.getPreviousOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                            }
                            BigDecimal numerator = x1.subtract(x2);
                            if (BigDecimal.ZERO.compareTo(x2) != 0) {
                                String s = numerator.divide(x2, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) + "%";
                                dto.setQoqRatio(s);
                                dto.setYoyRatio(s);
                            } else {
                                dto.setQoqRatio(BigDecimal.ZERO + "%");
                                dto.setYoyRatio(BigDecimal.ZERO + "%");
                            }
                        }
                    }
                } else {
                    for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
                        // 计算环比增长率 = (本期数值 - 上期数值) / 上期数值 × 100%
                        BigDecimal x1 = BigDecimal.ZERO;
                        BigDecimal x2 = BigDecimal.ZERO;
                        if (StringUtils.hasText(dto.getOnTimeDeliveryRate())) {
                            x1 = divideAndRound(new BigDecimal(dto.getOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                        }
                        if (StringUtils.hasText(dto.getPreviousOnTimeDeliveryRate())) {
                            x2 = divideAndRound(new BigDecimal(dto.getPreviousOnTimeDeliveryRate().replace("%", "")).toString(), "100");
                        }
                        BigDecimal numerator = x1.subtract(x2);
                        if (BigDecimal.ZERO.compareTo(x2) != 0) {
                            String s = numerator.divide(x2, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) + "%";
                            dto.setQoqRatio(s);
                            dto.setYoyRatio(s);
                        } else {
                            dto.setQoqRatio(BigDecimal.ZERO + "%");
                            dto.setYoyRatio(BigDecimal.ZERO + "%");
                        }
                    }
                }
                break;
            default:
                throw new ValidateCodeException("类型参数有误！");
        }
        // 供应商名称赋值
        // key:code,value:name
        Map<String, String> dictSupplierMap = getDictSupplierMap();
        for (OnTimeDeliveryRateStatisticsListDTO dto : result) {
            if (!ObjectUtils.isEmpty(dictSupplierMap) && dictSupplierMap.containsKey(dto.getSupplierCode())) {
                dto.setSupplierName(dictSupplierMap.get(dto.getSupplierCode()));
            }
        }
        result = result.stream().filter(o->StringUtils.hasText(o.getSupplierName())).collect(Collectors.toList());
        return result;
    }

    @Override
    public void overdueOrValidOrdersExport(TimelyDeliveryQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LocalDate startDate = query.getStartDate();
        LocalDate endDate = query.getEndDate();
        String supplierCode = query.getSupplierCode();
        // 1. 设置响应头（解决文件名中文乱码 + 指定文件类型）
        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("订单汇总数据", "UTF-8").replaceAll("\\+", "%20");
        resp.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + fileName + ".xlsx");

        List<OnTimeDeliveryRateStatisticsExport> orderCountList = queryOrderCountData(query);       // 订单数量数据
        List<PurchaseOrderExport> overdueOrderList = queryOverdueOrderData(startDate, endDate, supplierCode); // 超时订单数据
        List<PurchaseOrderExport> validOrderList = queryValidOrderData(startDate, endDate, supplierCode, overdueOrderList);       // 有效订单数据
        // 2. 构建 Excel 写入器，依次添加 3 个 Sheet
        // 3. 使用ExcelWriter手动创建多Sheet（避免链式调用doWrite关闭流）
        try (ExcelWriter excelWriter = EasyExcel.write(resp.getOutputStream()).build()) {
            // Sheet1：订单数量数据
            WriteSheet sheet1 = EasyExcel.writerSheet(0, "订单数量数据")
                    .head(OnTimeDeliveryRateStatisticsExport.class)
                    .build();
            excelWriter.write(orderCountList, sheet1);

            // Sheet2：超时订单
            WriteSheet sheet2 = EasyExcel.writerSheet(1, "超时订单")
                    .head(PurchaseOrderExport.class)
                    .build();
            excelWriter.write(overdueOrderList, sheet2);

            // Sheet3：有效订单
            WriteSheet sheet3 = EasyExcel.writerSheet(2, "有效订单")
                    .head(PurchaseOrderExport.class)
                    .build();
            excelWriter.write(validOrderList, sheet3);
        }
    }

    /**
     * 有效订单数据
     *
     * @param startDate        开始时间
     * @param endDate          结束时间
     * @param supplierCode     供应商编码
     * @param overdueOrderList 超时订单
     * @return 有效订单数据
     */
    private List<PurchaseOrderExport> queryValidOrderData(LocalDate startDate, LocalDate endDate, String supplierCode, List<PurchaseOrderExport> overdueOrderList) {
        String subtractTenStartDate = ObjectUtils.isEmpty(startDate) ? null : startDate.atStartOfDay().minusDays(10).format(dateTimeFormatter);
        String endDateOnYmd = ObjectUtils.isEmpty(endDate) ? null : endDate.atTime(23, 59, 59, 999_999_999).format(dateFormatter);
        String startDateOnYmd = ObjectUtils.isEmpty(startDate) ? null : startDate.atStartOfDay().format(dateFormatter);
        String endDateStr = endDate.atTime(23, 59, 59, 999_999_999).format(dateTimeFormatter);

        List<PurchaseOrderExport> resultList = new ArrayList<>();
        // 查询未超时
        // 1. 初始化滚动查询
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        searchRequest.scroll(TimeValue.timeValueMinutes(5)); // 滚动上下文保留5分钟
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        // 构建查询条件
        // 2. 构建核心查询条件
        // 2. 构建查询条件（保留所有过滤条件，移除聚合）
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 2.1 订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(endDateStr)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 2.2 收货日期（deliveryDate）不为空
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 订单状态过滤（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.4 供应商过滤（可选）
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode));
        }

        // 2.5 收货日期 <= 订单确认日期 + 10天（脚本条件）
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff <= 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 2.6 收货日期范围过滤
        boolQuery.filter(QueryBuilders.rangeQuery("deliveryDate")
                .gte(startDateOnYmd)
                .lte(endDateOnYmd));

        sourceBuilder.size(3000);
        sourceBuilder.from(0); // 分页起始位置（默认第0页，如需分页可动态调整）
        sourceBuilder.query(boolQuery);
        sourceBuilder.trackTotalHits(true); // 统计总命中数（便于分页计算）
        sourceBuilder.timeout(TimeValue.timeValueMinutes(5)); // 超时时间（适配大数据量）
        searchRequest.source(sourceBuilder);

        try {
            // 2. 执行初始化查询
            SearchResponse initResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            String scrollId = initResponse.getScrollId();
            // 解析第一批数据
            resultList.addAll(processOrderData(initResponse));

            // 3. 循环滚动获取剩余数据
            while (true) {
                SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                scrollRequest.scroll(TimeValue.timeValueMinutes(5));
                SearchResponse scrollResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                scrollId = scrollResponse.getScrollId();
                // 解析当前批次数据
                resultList.addAll(processOrderData(scrollResponse));
                // 无数据时退出循环
                if (scrollResponse.getHits().getHits().length == 0) {
                    break;
                }
            }

            // 4. 清理滚动上下文
            ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
            clearScrollRequest.addScrollId(scrollId);
            restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            throw new RuntimeException("滚动查询超时订单失败", e);
        }
        // 添加超时订单
        if (!CollectionUtils.isEmpty(overdueOrderList)) {
            resultList.addAll(overdueOrderList);
        }
        return resultList;
    }

    /**
     * 超时订单数据
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param supplierCode 供应商编码
     * @return 订单数据
     */
    private List<PurchaseOrderExport> queryOverdueOrderData(LocalDate startDate, LocalDate endDate, String supplierCode) {
        String subtractTenStartDate = ObjectUtils.isEmpty(startDate) ? null : startDate.atStartOfDay().minusDays(10).format(dateTimeFormatter);
        String subtractTenEndDate = ObjectUtils.isEmpty(endDate) ? null : endDate.atTime(23, 59, 59, 999_999_999).minusDays(10).format(dateTimeFormatter);
        List<PurchaseOrderExport> resultList = new ArrayList<>();
        // 1. 初始化滚动查询
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        searchRequest.scroll(TimeValue.timeValueMinutes(5)); // 滚动上下文保留5分钟
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        // 构建查询条件
        // 2. 构建核心查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 公共条件：订单创建日期范围 + 订单确认日期范围 + 订单状态
        // 公共过滤条件（所有订单都需满足）
        BoolQueryBuilder commonFilter = QueryBuilders.boolQuery();
        // 2.0.1 订单创建日期 >= 固定起始时间
        commonFilter.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME)
                .format("yyyy-MM-dd HH:mm:ss"));
        // 2.0.2 订单确认日期范围
        commonFilter.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(subtractTenStartDate)
                .lte(subtractTenEndDate)
                .format("yyyy-MM-dd HH:mm:ss"));
        // 2.0.3 订单状态过滤
        commonFilter.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));
        // 2.0.4 供应商过滤（可选）
        if (StringUtils.hasText(supplierCode)) {
            commonFilter.filter(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode));
        }

        // 将公共条件加入主查询
        boolQuery.filter(commonFilter);

        // 2.1 合并两个超时条件（should = 或逻辑）
        BoolQueryBuilder overdueCondition = QueryBuilders.boolQuery();
        // 条件1：receiptDate为空 且 orderConfirmationDate < 当前日期-10天（未到货超时）
        BoolQueryBuilder condition1 = QueryBuilders.boolQuery();
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        condition1.mustNot(QueryBuilders.existsQuery("deliveryDate")); // receiptDate为空（代码中实际是deliveryDate）
        condition1.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 条件2：receiptDate不为空 且 receiptDate > orderConfirmationDate + 10天（到货但超时）
        BoolQueryBuilder condition2 = QueryBuilders.boolQuery();
        condition2.filter(QueryBuilders.existsQuery("deliveryDate")); // receiptDate不为空
        // 脚本：计算deliveryDate与orderConfirmationDate的天数差 > 10
        String scriptSource =
                "def confirmZoned = doc['orderConfirmationDate'].value;" +
                        "LocalDate confirmDate = confirmZoned.toLocalDate();" +
                        "def deliveryZoned = doc['deliveryDate'].value;" +
                        "LocalDate deliveryDate = deliveryZoned.toLocalDate();" +
                        "long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);" +
                        "return daysDiff > 10;";
        Script script = new Script(Script.DEFAULT_SCRIPT_TYPE, "painless", scriptSource, Collections.emptyMap());
        ScriptQueryBuilder scriptQuery = QueryBuilders.scriptQuery(script);
        condition2.filter(scriptQuery);

        // 两个条件用should合并（满足其一即可）
        overdueCondition.should(condition1);
        overdueCondition.should(condition2);
        // 至少满足一个条件
        overdueCondition.minimumShouldMatch(1);

        // 将超时条件加入主查询
        boolQuery.filter(overdueCondition);
        sourceBuilder.query(boolQuery);
        sourceBuilder.size(3000);
        searchRequest.source(sourceBuilder);

        try {
            // 2. 执行初始化查询
            SearchResponse initResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            String scrollId = initResponse.getScrollId();
            // 解析第一批数据
            resultList.addAll(processOrderData(initResponse));

            // 3. 循环滚动获取剩余数据
            while (true) {
                SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                scrollRequest.scroll(TimeValue.timeValueMinutes(5));
                SearchResponse scrollResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                scrollId = scrollResponse.getScrollId();
                // 解析当前批次数据
                resultList.addAll(processOrderData(scrollResponse));
                // 无数据时退出循环
                if (scrollResponse.getHits().getHits().length == 0) {
                    break;
                }
            }

            // 4. 清理滚动上下文
            ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
            clearScrollRequest.addScrollId(scrollId);
            restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            throw new RuntimeException("滚动查询超时订单失败", e);
        }
        return resultList;
    }

    // 解析/处理订单数据
    private List<PurchaseOrderExport> processOrderData(SearchResponse response) {
        List<PurchaseOrderExport> result = new ArrayList<>();
        for (SearchHit hit : response.getHits().getHits()) {
            PurchaseOrderExport purchaseOrderExport = JSONObject.parseObject(hit.getSourceAsString(), PurchaseOrderExport.class);
            result.add(purchaseOrderExport);
        }
        return result;
    }



    private List<OnTimeDeliveryRateStatisticsExport> queryOrderCountData(TimelyDeliveryQuery query) {
        List<OnTimeDeliveryRateStatisticsListDTO> statisticsListDTOS = this.supplierStatisticsList(query);
        List<OnTimeDeliveryRateStatisticsExport> exports = new ArrayList<>(statisticsListDTOS.size());
        int i = 1;
        for (OnTimeDeliveryRateStatisticsListDTO statisticsListDTO : statisticsListDTOS) {
            OnTimeDeliveryRateStatisticsExport export = new OnTimeDeliveryRateStatisticsExport();
            BeanUtils.copyProperties(statisticsListDTO, export);
            export.setRowNumber(i);
            exports.add(export);
            i++;
        }
        return exports;
    }

    private Map<String, Map<Integer, Long>> queryAccumulatedUnexpiredOrderOnYear(String initialDateStr, String initialDateOnYmd, String endDate, String endDateOnYmd, String supplierCode, Integer startYear, Integer endYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(initialDateStr)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 添加receiptDate小于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff <= 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 2.5 receiptDate 收货日期范围
        boolQuery.filter(QueryBuilders.rangeQuery("deliveryDate")
                .gte(initialDateOnYmd)
                .lte(endDateOnYmd));

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_year")
                                .field("deliveryDate")
                                .calendarInterval(DateHistogramInterval.YEAR)  // 按年份聚合
                                .format("yyyy")  // 年份格式（如：2023）

//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> yearOrderNoMap = new TreeMap<>();
            for (int i = (startYear - 1); i <= endYear; i++) {
                yearOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的「年度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_year");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
//                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= endYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year <= endYear) {
                    // 设置各个月份的数据
                    yearOrderNoMap.put(year, (long) initNumber);
                }
            }
            resultMap.put(supplier, yearOrderNoMap);
        }

        return resultMap;
    }

    private Map<String, Map<Integer, Long>> queryAccumulatedUnexpiredOrderOnQuarter(String initialDateStr, String initialDateOnYmd, String endDate, String endDateOnYmd, String supplierCode, Integer selectedYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(initialDateStr)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 添加receiptDate小于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff <= 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 2.5 receiptDate 收货日期范围
        boolQuery.filter(QueryBuilders.rangeQuery("deliveryDate")
                .gte(initialDateOnYmd)
                .lte(endDateOnYmd));

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_quarter")
                                .field("deliveryDate")
                                .calendarInterval(DateHistogramInterval.QUARTER)  // 按月聚合
                                .format("YYYY-Q")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的月份

//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化：供应商的「季度→订单数」映射（1-4季度，默认0）
            Map<Integer, Long> quarterOrderCountMap = new TreeMap<>();
            for (int quarter = 1; quarter <= 4; quarter++) {
                quarterOrderCountMap.put(quarter, 0L); // 无数据的季度默认计数0
            }

            // 获取该供应商下的「季度聚合结果」（核心修改：聚合名称改为group_by_quarter）
            Histogram quarterHistogram = supplierBucket.getAggregations().get("group_by_quarter");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : quarterHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
                    quarterOrderCountMap.put(month, (long) initNumber);
                }
            }
            resultMap.put(supplier, quarterOrderCountMap);
        }
        return resultMap;
    }

    private Map<String, Map<Integer, Long>> queryAccumulatedUnexpiredOrderOnMouth(String initialDateStr, String initialDateOnYmd, String endDate, String endDateOnYmd, String supplierCode, Integer selectedYear) {
        // 1. 创建搜索请求，指定索引名称
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(initialDateStr)
                .lte(endDate));

        // 2.2 添加receiptDate不为空的条件
        boolQuery.filter(QueryBuilders.existsQuery("deliveryDate"));

        // 2.3 添加订单状态条件（匹配四个指定状态）
        boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"));

        // 2.3 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 2.4 添加receiptDate小于orderConfirmationDate加10天的条件
        String scriptSource = "def confirmDate = doc['orderConfirmationDate'].value.toLocalDate();def deliveryDate = doc['deliveryDate'].value;long daysDiff = ChronoUnit.DAYS.between(confirmDate, deliveryDate);return daysDiff <= 10;";
        Script script = new Script(scriptSource);
        boolQuery.filter(QueryBuilders.scriptQuery(script));

        // 2.5 receiptDate 收货日期范围
        boolQuery.filter(QueryBuilders.rangeQuery("deliveryDate")
                .gte(initialDateOnYmd)
                .lte(endDateOnYmd));

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_month")
                                .field("deliveryDate")
                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合
                                .format("YYYY-M")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的月份

//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 设置不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【有效订单总数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
                    monthOrderNoMap.put(month, (long) initNumber);
                }
            }
            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }


    /**
     * 累计月份分组计数
     * 条件：
     * 1. orderConfirmationDate 年份
     * 2. purchaseOrderStatus in ("待发货", "待收货", "待结算", "交易完成")
     * 3. receiptDate 为空
     *
     * @param startDate    开始时间
     * @param endDate      结束时间
     * @param supplierCode 供应商Code如果为空，则统计所有供应商的数据
     * @return 嵌套Map：供应商 -> 月份(yyyy-MM) -> 计数
     * @throws IOException ES查询异常
     */
    public Map<String, Map<Integer, Long>> queryAccumulatedOvertimeGoodsAfloatOnMouth(String startDate, String endDate, String supplierCode, int selectedYear) {
        /**
         * 语句示例：查询 2025 年订单确认日期、指定状态且收货日期为空的数据，并按供应商和月份分组计数
         * POST /purchase_order/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. orderConfirmationDate 的年份为 2025
         *         {
         *           "range": {
         *             "orderConfirmationDate": {
         *               "gte": "2025-01-01 00:00:00",
         *               "lte": "2025-12-31 23:59:59",
         *               "format": "yyyy-MM-dd HH:mm:ss"
         *             }
         *           }
         *         },
         *         // 2. purchaseOrderStatus 在指定状态列表中
         *         {
         *           "terms": {
         *             "purchaseOrderStatus": ["待发货", "待收货", "待结算", "交易完成"]
         *           }
         *         },
         *         // 3. receiptDate 为空（字段不存在或值为 null）
         *         {
         *           "bool": {
         *             "must_not": {
         *               "exists": {
         *                 "field": "receiptDate"
         *               }
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_supplier": {  // 第一层聚合：按供应商分组
         *       "terms": {
         *         "field": "supplierName.keyword",
         *         "size": 100  // 最多返回1000个供应商分组
         *       },
         *       "aggs": {
         *         "group_by_month": {  // 第二层聚合：按订单确认日期的月份分组
         *           "date_histogram": {
         *             "field": "orderConfirmationDate",
         *             "calendar_interval": "month",  // 按月度聚合
         *             "format": "M",  // 月份格式（如：4,11）
         *             "min_doc_count": 1  // 只返回有数据的月份
         *           }
         *         }
         *       }
         *     }
         *   }
         * }
         */

        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(ES_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.0 创建日期开始范围
        boolQuery.filter(QueryBuilders.rangeQuery("orderCreationDate")
                .gte(OVERDUE_START_TIME));
        // 2.1 添加订单确认日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(startDate)
                .lte(endDate));

        // 2.2 过滤指定的订单状态
        boolQuery.filter(QueryBuilders.termsQuery(
                "purchaseOrderStatus",
                "待发货", "待收货", "待结算", "交易完成"
        ));

//        // 2.3 过滤receiptDate为空的记录
//        boolQuery.filter(QueryBuilders.boolQuery()
//                .mustNot(QueryBuilders.existsQuery("receiptDate")));
        // 2.3 receiptDate 为空 并且 orderConfirmationDate < (当前日期 - 10天)
        // 构建当前日期减10天的条件
        LocalDate currentDate = LocalDate.now();
        LocalDate tenDaysAgo = currentDate.minusDays(10);
        String tenDaysAgoStr = tenDaysAgo.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        BoolQueryBuilder receiptAndDateCondition = QueryBuilders.boolQuery();
        // 条件1：receiptDate 为空
        receiptAndDateCondition.mustNot(QueryBuilders.existsQuery("deliveryDate"));
        // 条件2：orderConfirmationDate < (当前日期 - 10天)
        receiptAndDateCondition.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .lt(tenDaysAgoStr)
                .format("yyyy-MM-dd HH:mm:ss"));

        boolQuery.filter(receiptAndDateCondition);

        // 2.4 供应商过滤
        if (StringUtils.hasText(supplierCode)) {
            boolQuery.filter(QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("supplierCode.keyword", supplierCode)));
        }

        // 3. 构建聚合（两层：供应商 -> 月份/季度/年(年只聚合一层，不聚合第二层)）
        // 3.1 第一层：按供应商分组
        sourceBuilder.aggregation(AggregationBuilders.terms("group_by_supplier")
                .field("supplierCode.keyword")
                .size(100)  // 最多100个供应商
                .subAggregation(
                        // 3.2 第二层：按月份分组
                        AggregationBuilders.dateHistogram("group_by_month")
                                .script(new Script(ScriptType.INLINE, "painless",
                                        // 脚本逻辑：解析原始日期，加10天，返回毫秒级时间戳（供聚合使用）
                                        "ZonedDateTime date = doc['orderConfirmationDate'].value; " +
                                                "return date.plusDays(10).toInstant().toEpochMilli();",
                                        Collections.emptyMap()))
                                .calendarInterval(DateHistogramInterval.MONTH)  // 按月聚合
                                .format("YYYY-M")  // 月份格式
                                .minDocCount(1)  // 只返回有数据的月份
//                                .subAggregation(
//                                        // 第三层：按订单号分组（获取该月份下的所有purchaseOrderNo）
//                                        AggregationBuilders.terms("group_by_order_no")
//                                                .field("purchaseOrderNo")  // 订单号需为keyword类型
//                                                .size(esMaxSize)  // 每个月份最多返回10000个订单号（根据实际调整）2100000000 5000000 65536
//                                )
                                .subAggregation(
                                        // 4.3 第三层：统计唯一订单数量
                                        AggregationBuilders.cardinality("distinct_orders_count")
                                                .field("purchaseOrderNo")
                                                .precisionThreshold(PRECISION_THRESHOLD) // 提高精度，适用于1000以内的基数
                                )
                ));

        // 4. 不返回原始文档，仅返回聚合结果
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题【超过10天未到货的订单数量】数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        Map<String, Map<Integer, Long>> resultMap = new HashMap<>();

        // 获取供应商分组
        Terms supplierTerms = response.getAggregations().get("group_by_supplier");
        for (Terms.Bucket supplierBucket : supplierTerms.getBuckets()) {
            String supplier = supplierBucket.getKeyAsString();

            // 初始化该供应商的月份->订单号Set映射（1-12月，默认空Set）
            Map<Integer, Long> monthOrderNoMap = new TreeMap<>();
            for (int i = 1; i <= 12; i++) {
                monthOrderNoMap.put(i, 0L);
            }

            // 获取该供应商下的月份分组
            Histogram monthHistogram = supplierBucket.getAggregations().get("group_by_month");
            int currentYear = currentDate.getYear();
            int initNumber = 0;
            for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
                String keyAsString = monthBucket.getKeyAsString();
                int year = Integer.parseInt(keyAsString.split("-")[0]);
                int month = Integer.parseInt(keyAsString.split("-")[1]);
                // 获取唯一订单数量
                Cardinality orderCount = monthBucket.getAggregations().get("distinct_orders_count");
                if (year <= selectedYear) {
                    initNumber = initNumber + Integer.parseInt(String.valueOf(orderCount.getValue()));
                }
                if (year == selectedYear) {
                    // 设置各个月份的数据
//                    monthOrderNoMap.put(month, orderCount.getValue());
                    monthOrderNoMap.put(month, (long) initNumber);
                }
            }
//            int finalInitNumber = initNumber;
//            monthOrderNoMap.forEach((k, v) -> monthOrderNoMap.put(k, v + finalInitNumber));
            resultMap.put(supplier, monthOrderNoMap);
        }
        return resultMap;
    }

}