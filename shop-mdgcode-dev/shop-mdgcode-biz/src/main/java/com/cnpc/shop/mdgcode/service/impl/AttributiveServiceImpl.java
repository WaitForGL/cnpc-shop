package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.feign.RemoteFileService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.data.tenant.TenantContextHolder;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.constant.MqConstant;
import com.cnpc.shop.mdgcode.dto.importparam.RpaAttributiveImport;
import com.cnpc.shop.mdgcode.entity.Attributive;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.mdgcode.listener.RpaAsyncBatchListener;
import com.cnpc.shop.mdgcode.mapper.AttributiveMapper;
import com.cnpc.shop.mdgcode.mapper.AttributiveValueMapper;
import com.cnpc.shop.mdgcode.service.AttributiveService;
import com.cnpc.shop.mdgcode.service.AttributiveValueService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 属性特征
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AttributiveServiceImpl extends ServiceImpl<AttributiveMapper, Attributive> implements AttributiveService {

    @Autowired
    private CacheManager cacheManager;
    private final AttributiveMapper attributiveMapper;
    private final AttributiveValueMapper attributiveValueMapper;
    private final AttributiveValueService attributiveValueService;
    private final RemoteFileService remoteFileService;
    private final RabbitTemplate rabbitTemplate;

    @Override
    @SneakyThrows
    public void importAttributiveRpa(String fileUrl) {
        //凌晨执行，与es订单定时任务错开
        //清除mdg缓存
        clearAllMdgCodeDetailsCache();
        //首先补充更新时间为空的记录
        LocalDateTime yesterday = LocalDate.now().minusDays(1).atTime(23,59,0);
        attributiveMapper.update(null,Wrappers.<Attributive>lambdaUpdate()
                .set(Attributive::getUpdatedTime, yesterday)
                .isNull(Attributive::getUpdatedTime)
        );
        attributiveValueMapper.update(null,Wrappers.<AttributiveValue>lambdaUpdate()
                .set(AttributiveValue::getUpdatedTime, yesterday)
                .isNull(AttributiveValue::getUpdatedTime)
        );

        //获取文件地址
        String[] reportPath = CharSequenceUtil.split(fileUrl, StringPool.SLASH);
        //文件名称
        String reportFileName = reportPath[reportPath.length - 1];
        //bucket
        String reportBucket = reportPath[reportPath.length - 2];
        InputStream inputStream = remoteFileService.getFile(reportBucket, reportFileName, SecurityConstants.FROM_IN).body().asInputStream();
        //开始读取
        log.info("开始执行导入A码特征信息的文件");
        try{
            EasyExcelFactory.read(inputStream, RpaAttributiveImport.class
                            ,new RpaAsyncBatchListener())
                    .autoCloseStream(true)    // 自动关闭流
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(2)      // 标题行位置
                    .sheet(0)         // 读取第一个sheet
                    .doRead();
        } catch (Exception e){
            log.error("读取Excel文件出现异常", e);
            throw new ValidateCodeException("读取Excel文件出现异常: " + e.getMessage());
        }
    }

    /**
     * 清除mdg详情缓存。注意拼接租户id
     */
    public void clearAllMdgCodeDetailsCache() {
        //租户id
        TenantContextHolder.setTenantId(1);
        //清除缓存
        Cache cache = cacheManager.getCache(CategoryConstant.MDG_CODE_DETAILS);
        if (cache != null) {
            cache.clear(); // 清除该缓存分区所有数据
        }
    }

    @Override
    public void saveAttributiveRpa(List<RpaAttributiveImport> importList) {
        //涉及现有特性数据中全部标记为弃用，除了"其它"
        dealEnableData(importList.stream().map(RpaAttributiveImport::getAttrCode).distinct().collect(Collectors.toList()));
        //更新时间
        LocalDateTime updateTime = LocalDateTime.now();
        //更新品类描述
        //去重后获得map
        Map<String, String> codeNameMap = importList.stream().collect(Collectors.toMap(RpaAttributiveImport::getAttrCode, RpaAttributiveImport::getAttrName,
                (existing, replacement)->existing));
        //查询特征列表
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .in(Attributive::getAttrCode, codeNameMap.keySet())
        );
        if(CollUtil.isNotEmpty(attributiveList)){
            attributiveList.forEach(attr -> attr.setAttrName(codeNameMap.get(attr.getAttrCode())));
            //更新特征描述
            log.info("开始本批次特征描述更新。");
            this.saveOrUpdateBatch(attributiveList);
        }
        //更新特征值
        //如果时间在昨天数据且在文件中不存在就是弃用（带X也是停用数据）。不处理其它
        //初始化新增与编辑列表
        List<AttributiveValue> saveList = new ArrayList<>();
        List<AttributiveValue> updateList = new ArrayList<>();
        //查询已经存在的特征值列表。注意这里已经初始化更新为弃用的数据
        List<AttributiveValue> existAttrValueList = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery()
                .in(AttributiveValue::getAttrValue, importList.stream().map(RpaAttributiveImport::getAttrValue).collect(Collectors.toList())));
        if(CollUtil.isNotEmpty(existAttrValueList)){
            List<String> existValueList = existAttrValueList.stream().map(AttributiveValue::getAttrValue).collect(Collectors.toList());
            //existValueList转map
            Map<String, AttributiveValue> existValueMap = existAttrValueList.stream().collect(Collectors.toMap(AttributiveValue::getAttrValue, Function.identity(),(e,r)->e));
            //遍历组装
            importList.forEach(i -> {
                AttributiveValue attributiveValue = new AttributiveValue();
                //设置启用
                attributiveValue.setEnable("1");
                if("X".equals(i.getEnable())){
                    attributiveValue.setEnable("0");
                }
                //判断更新还是新增
                if(existValueList.contains(i.getAttrValue())){
                    //获取存在的记录
                    AttributiveValue existAttributiveValue = existValueMap.get(i.getAttrValue());
                    if(ObjectUtil.isNotNull(existAttributiveValue)){
                        existAttributiveValue.setAttrValueDescriptionZh(i.getAttrValueDescriptionZh());
                        existAttributiveValue.setAttrValueExplain(i.getAttrValueExplain());
                        existAttributiveValue.setUpdatedTime(updateTime);
                        if("X".equals(i.getEnable())){
                            existAttributiveValue.setEnable("0");
                        }else {
                            existAttributiveValue.setEnable("1");
                        }
                        updateList.add(existAttributiveValue);
                    }
                }else {
                    BeanUtil.copyProperties(i,attributiveValue,"enable");
                    attributiveValue.setUpdatedTime(updateTime);
                    saveList.add(attributiveValue);
                }
            });
        }else {
            //遍历组装
            importList.forEach(i -> {
                AttributiveValue attributiveValue = new AttributiveValue();
                //设置启用
                attributiveValue.setEnable("1");
                if("X".equals(i.getEnable())){
                    attributiveValue.setEnable("0");
                }
                //新增
                BeanUtil.copyProperties(i,attributiveValue,"enable");
                attributiveValue.setUpdatedTime(updateTime);
                saveList.add(attributiveValue);
            });
        }
        //保存更新
        if(CollUtil.isNotEmpty(saveList)){
            log.info("此次新增特性值{}条。",saveList.size());
            attributiveValueService.saveBatch(saveList);
        }
        if(CollUtil.isNotEmpty(updateList)){
            log.info("此次更新特性值{}条。",updateList.size());
            attributiveValueService.updateBatchById(updateList);
            //筛选停用特征值
            List<AttributiveValue> deprecatedList = updateList.stream().filter(u -> "0".equals(u.getEnable())).collect(Collectors.toList());
            if(CollUtil.isNotEmpty(deprecatedList)){
                //将停用特性值发送至消息
                rabbitTemplate.convertAndSend(MqConstant.MDG_EXCHANGE,MqConstant.STOP_ROUTING_KEY, JSON.toJSONString(deprecatedList));
            }
        }
    }

    private void dealEnableData(List<String> attrCodeList) {
        //涉及现有特性数据中全部标记为弃用，除了"其他"
        attributiveValueMapper.update(null,Wrappers.<AttributiveValue>lambdaUpdate()
                .set(AttributiveValue::getEnable, "0")
                //其它
                .notLike(AttributiveValue::getAttrValue, CategoryConstant.MDG_OTHER_STATUS_INDICATORS)
                //特征编号列表
                .in(AttributiveValue::getAttrCode, attrCodeList)
                //时间在今天之前。这里是考虑到每次2000条中不是完整的特征信息
                .lt(AttributiveValue::getUpdatedTime, LocalDate.now().atTime(0,0,0))
        );
    }


}
