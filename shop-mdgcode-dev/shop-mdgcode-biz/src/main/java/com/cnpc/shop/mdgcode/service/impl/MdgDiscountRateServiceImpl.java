package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.EasyExcelFactory;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.dto.MdgDiscountRateDTO;
import com.cnpc.shop.mdgcode.dto.importparam.MdgDiscountRateImport;
import com.cnpc.shop.mdgcode.entity.MdgDiscountRate;
import com.cnpc.shop.mdgcode.mapper.MdgDiscountRateMapper;
import com.cnpc.shop.mdgcode.query.MdgDiscountRateQuery;
import com.cnpc.shop.mdgcode.service.MdgDiscountRateService;
import com.cnpc.shop.mdgcode.listener.ExcelBatchReadListener;
import com.cnpc.shop.mdgcode.vo.MdgDiscountRateVO;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * mdg分类折扣率映射表
 *
 * @author yangmingquan
 * @date 2025-12-25 11:18:03
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class MdgDiscountRateServiceImpl extends ServiceImpl<MdgDiscountRateMapper, MdgDiscountRate> implements MdgDiscountRateService {

    @Override
    public IPage<MdgDiscountRateVO> pageList(Page<MdgDiscountRate> page, MdgDiscountRateQuery query) {
        if (ObjectUtil.isEmpty(query.getCatCode())) {
            throw new ValidateCodeException("请选择分类");
        }

        IPage<MdgDiscountRate> discountRatePage = this.page(page, Wrappers.<MdgDiscountRate>lambdaQuery()
                .eq(MdgDiscountRate::getCatCode, query.getCatCode()));

        if (ObjectUtil.isEmpty(discountRatePage)) {
            return new Page<>();
        }

        return discountRatePage.convert(mdgDiscountRate -> {
            MdgDiscountRateVO mdgDiscountRateVO = new MdgDiscountRateVO();
            BeanUtils.copyProperties(mdgDiscountRate, mdgDiscountRateVO);
            return mdgDiscountRateVO;
        });
    }

    @Override
    public MdgDiscountRateVO getDataById(Long id) {
        MdgDiscountRate mdgDiscountRate = this.getById(id);
        if (ObjectUtil.isEmpty(mdgDiscountRate)) {
            return new MdgDiscountRateVO();
        }
        MdgDiscountRateVO mdgDiscountRateVO = new MdgDiscountRateVO();
        BeanUtils.copyProperties(mdgDiscountRate, mdgDiscountRateVO);
        return mdgDiscountRateVO;
    }

    @Override
    public Boolean saveData(MdgDiscountRateDTO discountRateDTO) {
        // 先搜索已有数据，同一分类同一电商只有一条数据
        MdgDiscountRate mdgDiscountRate = this.getOne(Wrappers.<MdgDiscountRate>lambdaQuery()
                .eq(MdgDiscountRate::getCatCode, discountRateDTO.getCatCode())
                .eq(MdgDiscountRate::getSupplierCode, discountRateDTO.getSupplierCode()));
        if (ObjectUtil.isNotEmpty(mdgDiscountRate)) {
            throw new ValidateCodeException("数据已存在，无法新增");
        }
        MdgDiscountRate insert =  new MdgDiscountRate();
        BeanUtils.copyProperties(discountRateDTO, insert);
        insert.setId(null);
        return this.save(insert);
    }

    @Override
    public Boolean updateData(MdgDiscountRateDTO discountRateDTO) {
        // 先搜索已有数据
        MdgDiscountRate mdgDiscountRate = this.getOne(Wrappers.<MdgDiscountRate>lambdaQuery()
                .eq(MdgDiscountRate::getCatCode, discountRateDTO.getCatCode())
                .eq(MdgDiscountRate::getSupplierCode, discountRateDTO.getSupplierCode()));
        if (ObjectUtil.isEmpty(mdgDiscountRate)) {
            throw new ValidateCodeException("数据不存在，无法更新");
        }

        BeanUtils.copyProperties(discountRateDTO, mdgDiscountRate);
        return this.updateById(mdgDiscountRate);
    }

    @Override
    public Boolean removeData(MdgDiscountRateDTO discountRateDTO) {
        // 先搜索已有数据
        MdgDiscountRate mdgDiscountRate = this.getById(discountRateDTO.getId());
        if (ObjectUtil.isEmpty(mdgDiscountRate)) {
            throw new ValidateCodeException("数据不存在，无法删除");
        }
        return this.removeById(mdgDiscountRate.getId());
    }

    @Override
    @SneakyThrows
    public void export(HttpServletResponse response) {
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("MDG商品折扣率.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

        List<MdgDiscountRateVO> exportList = new ArrayList<>();
        // 导出时导出全部
        List<MdgDiscountRate> mdgDiscountRateList = this.list();
        final int[] i = {1};
        if (ObjectUtil.isNotEmpty(mdgDiscountRateList)) {
            exportList = mdgDiscountRateList.stream().map(mdgDiscountRate -> {
                MdgDiscountRateVO mdgDiscountRateVO = new MdgDiscountRateVO();
                BeanUtils.copyProperties(mdgDiscountRate, mdgDiscountRateVO);
                mdgDiscountRateVO.setNumber(i[0]);
                i[0] += 1;
                return mdgDiscountRateVO;
            }).collect(Collectors.toList());
        }

        EasyExcel.write(response.getOutputStream(), MdgDiscountRateVO.class).sheet("MDG商品折扣率").doWrite(exportList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean importDiscountRateImport(MultipartFile upload) {

        List<MdgDiscountRate> allDataList = this.list();

        Map<String, MdgDiscountRate> resultMap = new HashMap<>(12);

        for (MdgDiscountRate item : allDataList) {
            if (item.getCatCode() != null && item.getSupplierCode() != null) {
                String key = buildKey(item.getCatCode(), item.getSupplierCode());
                resultMap.put(key, item);
            }
        }

        List<MdgDiscountRate> insertList = new ArrayList<>();
        List<MdgDiscountRate> updateList = new ArrayList<>();

        try (InputStream inputStream = upload.getInputStream()) {
            // 使用EasyExcel进行读取，注册分页读取监听器
            EasyExcelFactory.read(inputStream, MdgDiscountRateImport.class, new ExcelBatchReadListener<MdgDiscountRateImport>(dataList -> {
                ThreadUtil.sleep(1000);

                dataList = dataList.stream().filter(data -> data.getCatCode() != null && data.getSupplierCode() != null).collect(Collectors.toList());

                // 数据校验与分类处理
                processData(dataList, resultMap, insertList, updateList);
            })).sheet().doRead();
        } catch (IOException e) {
            log.error("读取Excel文件出现异常", e);
            throw new ValidateCodeException("读取Excel文件出现异常: " + e.getMessage());
        }

        // 对数据进行更新与保存
        if (CollUtil.isNotEmpty(insertList)) {
            batchInsert(insertList);
        }

        // 分批更新
        if (CollUtil.isNotEmpty(updateList)) {
            batchUpdate(updateList);
        }


       return true;
    }

    @Override
    public Boolean check(MdgDiscountRateQuery query) {
        if (ObjectUtil.isEmpty(query.getCatCodes())) {
            return false;
        }

        // 将逗号拼接的字符串转换为列表
        List<String> catCodeList = Arrays.asList(query.getCatCodes().split(","));

        // 去重，判空
        catCodeList = catCodeList.stream().filter(ObjectUtil::isNotEmpty).distinct().collect(Collectors.toList());
        if (ObjectUtil.isEmpty(catCodeList)) {
            return false;
        }
        List<MdgDiscountRate> resultList = baseMapper.selectList(Wrappers.<MdgDiscountRate>lambdaQuery()
                .in(MdgDiscountRate::getCatCode, catCodeList));

        if (ObjectUtil.isEmpty(resultList)) {
            return true;
        }
        Map<String, List<MdgDiscountRate>> resultMap = resultList.stream().collect(Collectors.groupingBy(MdgDiscountRate::getCatCode));
        return resultMap.values().stream()
                .anyMatch(list -> list == null || list.isEmpty());
    }

    private void processData(List<MdgDiscountRateImport> dataList, Map<String, MdgDiscountRate> resultMap, List<MdgDiscountRate> insertList, List<MdgDiscountRate> updateList) {
        // 与全量数据做对比，如果在，那么可能更新，如果不在，那么新增
        for (MdgDiscountRateImport item : dataList) {
            if (ObjectUtil.isEmpty(item.getDiscountRate())) {
                item.setDiscountRate(BigDecimal.ZERO);
            }
            MdgDiscountRate oldData = resultMap.get(buildKey(item.getCatCode(), item.getSupplierCode()));
            if (ObjectUtil.isEmpty(oldData)) {
                // 没有旧数据时新增
                MdgDiscountRate newData = new MdgDiscountRate();
                BeanUtils.copyProperties(item, newData);
                insertList.add(newData);
            } else {
                // 如果折扣率变化，那么更新折扣率
                if (oldData.getDiscountRate().compareTo(item.getDiscountRate()) != 0) {
                    oldData.setDiscountRate(item.getDiscountRate());
                    updateList.add(oldData);
                }
            }
        }
    }

    private void batchInsert(List<MdgDiscountRate> insertList) {
        if (CollUtil.isEmpty(insertList)) {
            return;
        }

        // 1. 先按 catCode 和 supplierCode 去重，保留第一条
        List<MdgDiscountRate> deduplicatedList = deduplicateByCatAndSupplier(insertList);

        if (CollUtil.isEmpty(deduplicatedList)) {
            log.info("去重后插入列表为空");
            return;
        }

        log.info("插入数据去重前：{} 条，去重后：{} 条", insertList.size(), deduplicatedList.size());

        // 2. 分批插入
        int total = deduplicatedList.size();
        int batchSize = 500;
        int batches = (int) Math.ceil((double) total / batchSize);

        for (int i = 0; i < batches; i++) {
            int fromIndex = i * batchSize;
            int toIndex = Math.min((i + 1) * batchSize, total);

            List<MdgDiscountRate> batch = new ArrayList<>(
                    deduplicatedList.subList(fromIndex, toIndex)
            );

            try {
                boolean success = this.saveBatch(batch);
                if (!success) {
                    log.error("第 {} 批插入失败，数据量：{}", i + 1, batch.size());
                    throw new RuntimeException(String.format("第 %d 批插入失败", i + 1));
                } else {
                    log.info("第 {} 批插入成功，数据量：{}", i + 1, batch.size());
                }
            } catch (Exception e) {
                log.error("第 {} 批插入异常：{}", i + 1, e.getMessage(), e);
                throw e;
            }
        }
    }

    /**
     * 分批更新（先去重）
     */
    private void batchUpdate(List<MdgDiscountRate> updateList) {
        if (CollUtil.isEmpty(updateList)) {
            return;
        }

        // 1. 先按 catCode 和 supplierCode 去重，保留第一条
        List<MdgDiscountRate> deduplicatedList = deduplicateByCatAndSupplier(updateList);

        if (CollUtil.isEmpty(deduplicatedList)) {
            log.info("去重后更新列表为空");
            return;
        }

        log.info("更新数据去重前：{} 条，去重后：{} 条", updateList.size(), deduplicatedList.size());

        // 2. 分批更新
        int total = deduplicatedList.size();
        int batchSize = 500;
        int batches = (int) Math.ceil((double) total / batchSize);

        for (int i = 0; i < batches; i++) {
            int fromIndex = i * batchSize;
            int toIndex = Math.min((i + 1) * batchSize, total);

            List<MdgDiscountRate> batch = new ArrayList<>(
                    deduplicatedList.subList(fromIndex, toIndex)
            );

            try {
                boolean success = this.updateBatchById(batch);
                if (!success) {
                    log.error("第 {} 批更新失败，数据量：{}", i + 1, batch.size());
                    throw new RuntimeException(String.format("第 %d 批更新失败", i + 1));
                } else {
                    log.info("第 {} 批更新成功，数据量：{}", i + 1, batch.size());
                }
            } catch (Exception e) {
                log.error("第 {} 批更新异常：{}", i + 1, e.getMessage(), e);
                throw e;
            }
        }
    }

    /**
     * 按 catCode 和 supplierCode 去重，保留第一条
     */
    private List<MdgDiscountRate> deduplicateByCatAndSupplier(List<MdgDiscountRate> list) {
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }

        // 使用 Map 来去重，key 为 catCode_supplierCode，value 为对象
        Map<String, MdgDiscountRate> uniqueMap = new LinkedHashMap<>();
        int duplicateCount = 0;

        for (MdgDiscountRate item : list) {
            // 检查必要字段是否为空
            if (ObjectUtil.isNull(item) ||
                    ObjectUtil.isEmpty(item.getCatCode()) ||
                    ObjectUtil.isEmpty(item.getSupplierCode())) {
                log.warn("跳过数据：catCode 或 supplierCode 为空");
                continue;
            }

            String key = buildKey(item.getCatCode(), item.getSupplierCode());

            if (uniqueMap.containsKey(key)) {
                duplicateCount++;
                MdgDiscountRate existing = uniqueMap.get(key);
                log.debug("发现重复数据，key: {}，已有记录 ID: {}，跳过新记录",
                        key, existing.getId());
            } else {
                uniqueMap.put(key, item);
            }
        }

        if (duplicateCount > 0) {
            log.info("发现 {} 条重复数据，已过滤", duplicateCount);
        }

        return new ArrayList<>(uniqueMap.values());
    }

    /**
     * 构建去重用的 Key
     */
    private String buildKey(String catCode, String supplierCode) {
        return catCode + "|" + supplierCode;
    }

}
