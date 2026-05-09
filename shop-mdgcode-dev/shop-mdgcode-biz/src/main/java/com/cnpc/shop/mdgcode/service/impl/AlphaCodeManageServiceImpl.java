package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.feign.RemoteFileService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.entity.AlphaCodeLibrary;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.listener.RpaAlphaCodeBatchListener;
import com.cnpc.shop.mdgcode.mapper.AlphaCodeLibraryMapper;
import com.cnpc.shop.mdgcode.mapper.CategoryMapper;
import com.cnpc.shop.mdgcode.service.AlphaCodeLibraryService;
import com.cnpc.shop.mdgcode.service.AlphaCodeManageService;
import com.cnpc.shop.mdgcode.vo.alphacode.AlphaCodeImport;
import com.cnpc.shop.standardcommodity.api.feign.RemoteNeedsRequestService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liu2Yuan
 * @date 2025/7/1 10:29
 * @description: A码管理业务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AlphaCodeManageServiceImpl implements AlphaCodeManageService {

    private final AlphaCodeLibraryMapper alphaCodeLibraryMapper;
    private final CategoryMapper categoryMapper;
    private final RemoteFileService remoteFileService;
    private final AlphaCodeLibraryService alphaCodeLibraryService;
    private final RemoteNeedsRequestService remoteNeedsRequestService;


    @Override
    @SneakyThrows
    public void importAlphaCodeRpa(String fileUrl) {
        //凌晨执行，与es订单定时任务错开
        //获取文件地址
        String[] reportPath = CharSequenceUtil.split(fileUrl, StringPool.SLASH);
        //文件名称
        String reportFileName = reportPath[reportPath.length - 1];
        //bucket
        String reportBucket = reportPath[reportPath.length - 2];
        InputStream inputStream = remoteFileService.getFile(reportBucket, reportFileName, SecurityConstants.FROM_IN).body().asInputStream();
        //开始读取
        log.info("开始执行导入A码信息的文件");
        try{
            EasyExcelFactory.read(inputStream, AlphaCodeImport.class
                            ,new RpaAlphaCodeBatchListener())
                    .autoCloseStream(true)    // 自动关闭流
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(1)      // 标题行位置
                    .sheet(0)         // 读取第一个sheet
                    .doRead();
        } catch (Exception e){
            log.error("读取Excel文件出现异常", e);
            throw new ValidateCodeException("读取Excel文件出现异常: " + e.getMessage());
        }
    }

    @Override
    public Boolean saveAlphaCodeRpa(List<AlphaCodeImport> importList) {
        //查询关联品类编码是否存在
        List<Category> categoryList = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .in(Category::getCatCode, importList.stream().map(AlphaCodeImport::getAlphaMaterialGroup).collect(Collectors.toList()))
                .eq(Category::getCatLevel,4)
        );
        if(CollUtil.isEmpty(categoryList)){
            return false;
        }
        List<String> catCodes = categoryList.stream().map(Category::getCatCode).collect(Collectors.toList());
        //遍历筛选
        importList = importList.stream().filter(i-> catCodes.contains(i.getAlphaMaterialGroup())).collect(Collectors.toList());
        //查询已经存在的A码
        List<AlphaCodeLibrary> alphaCodeListExist = alphaCodeLibraryMapper.selectList(Wrappers.<AlphaCodeLibrary>lambdaQuery()
                .in(AlphaCodeLibrary::getAlphaCode, importList.stream().map(AlphaCodeImport::getAlphaCode).collect(Collectors.toList()))
        );
        //初始化新增与编辑列表
        List<AlphaCodeLibrary> saveList = new ArrayList<>();
        List<AlphaCodeLibrary> updateList = new ArrayList<>();
        //鉴空
        if(CollUtil.isNotEmpty(alphaCodeListExist)){
            List<String> alphaCodeExists = alphaCodeListExist.stream().map(AlphaCodeLibrary::getAlphaCode).collect(Collectors.toList());
            //existValueList转map
            Map<String, AlphaCodeLibrary> codeLibraryMap = alphaCodeListExist.stream().collect(Collectors.toMap(AlphaCodeLibrary::getAlphaCode, Function.identity(),(e, r)->e));
            importList.forEach(i->{
                if(alphaCodeExists.contains(i.getAlphaCode())){
                    AlphaCodeLibrary library = codeLibraryMap.get(i.getAlphaCode());
                    if(ObjectUtil.isNotNull(library)){
                        CopyOptions copyOptions = CopyOptions.create().setIgnoreNullValue(true);
                        BeanUtil.copyProperties(i, library, copyOptions);
                        updateList.add(library);
                    }
                }else {
                    AlphaCodeLibrary alphaCodeLibrary = new AlphaCodeLibrary();
                    BeanUtil.copyProperties(i, alphaCodeLibrary);
                    saveList.add(alphaCodeLibrary);
                }
            });
        }else {
            importList.forEach(i -> {
                AlphaCodeLibrary alphaCodeLibrary = new AlphaCodeLibrary();
                BeanUtil.copyProperties(i, alphaCodeLibrary);
                saveList.add(alphaCodeLibrary);
            });
        }

        //保存更新
        if(CollUtil.isNotEmpty(saveList)){
            log.info("此次新增A码{}条。",saveList.size());
            alphaCodeLibraryService.saveBatch(saveList);
        }
        if(CollUtil.isNotEmpty(updateList)){
            log.info("此次更新A码{}条。",updateList.size());
            alphaCodeLibraryService.updateBatchById(updateList);
        }
        return true;
    }

    @Override
    public void frozenStateHandler() {
        // 1.更新A码库状态
        boolean update = alphaCodeLibraryService.update(Wrappers.<AlphaCodeLibrary>lambdaUpdate()
                .in(AlphaCodeLibrary::getCrossFactoryStatus, "S2", "S3")
                .set(AlphaCodeLibrary::getWhetherFreeze, "1")
        );
        if (!update) {
            return;
        }
        List<AlphaCodeLibrary> codeLibraries = alphaCodeLibraryService.list(Wrappers.<AlphaCodeLibrary>lambdaQuery()
                .eq(AlphaCodeLibrary::getWhetherFreeze, "1")
        );
        if (CollUtil.isNotEmpty(codeLibraries)) {
            List<String> aCodes = codeLibraries.stream().map(AlphaCodeLibrary::getAlphaCode).distinct().collect(Collectors.toList());
            remoteNeedsRequestService.aCodeFrozenStatusHandler(aCodes);
        }
    }
}
