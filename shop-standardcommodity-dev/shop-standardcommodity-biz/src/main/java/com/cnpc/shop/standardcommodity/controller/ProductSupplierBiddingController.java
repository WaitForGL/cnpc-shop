package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.dto.ProductSupplierBiddingExcel;
import com.cnpc.shop.standardcommodity.entity.es.CnpcProductSupplierBidding;
import com.cnpc.shop.standardcommodity.query.ProductSupplierQuery;
import com.cnpc.shop.standardcommodity.service.ProductSupplierBiddingServer;
import com.cnpc.shop.standardcommodity.vo.ImportProductSupplierResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @title: ProductSupplierBiddingController
 * @Author: wangyangyang
 * @Data: 2024/12/15 11:38
 * @Version 1.0
 */
@RestController
@AllArgsConstructor
@RequestMapping("/productSupplierBidding")
@Api(value = "productSupplierBidding", tags = "Es竞价商品库")
@Slf4j
public class ProductSupplierBiddingController {

    private static final Logger logger = LoggerFactory.getLogger(ProductSupplierBiddingController.class);

    private static final String[] ALLOWED_EXCEL_EXTENSIONS = {".xlsx", ".xls"};

    private final ProductSupplierBiddingServer productSupplierBiddingServer;

    /**
     * 导入Es竞价商品库excel文件的方法
     *
     * @param excelFile 客户端上传的包含Es竞价商品库数据的Excel文件
     * @return ImportProductSupplierResult 导入情况，包含导入成功与否以及相关的数据处理结果等信息
     */
    @ApiOperation(value = "Es竞价商品库excel", notes = "Es竞价商品库excel")
    @SysLog("导入Es竞价商品库excel操作")
    @PostMapping("/importProductSupplier")
    public ImportProductSupplierResult importProductSupplierExcel(@RequestParam("file") MultipartFile excelFile) {
        // 验证上传文件是否合法
        Optional<MultipartFile> validFileOptional = validateExcelFile(excelFile);
        if (!validFileOptional.isPresent()) {
            return createErrorResult("上传的文件不符合要求，请检查文件是否为空以及格式是否正确");
        }

        try {
            // 设置导入参数
            ImportParams importParams = createImportParams();
            // 从Excel文件中提取数据
            ExcelImportResult<ProductSupplierBiddingExcel> importResult = extractExcelData(validFileOptional.get().getInputStream(), importParams);

            // 执行导入操作并返回结果
            return performImport(importResult);
        } catch (IOException e) {
            logger.error("读取Excel文件流时出现异常", e);
            return createErrorResult("读取文件时出现内部错误，请稍后重试");
        } catch (Exception e) {
            logger.error("执行导入操作过程中出现异常", e);
            return createErrorResult("导入过程中出现未知错误，请联系管理员");
        }
    }

    /**
     * 验证上传的文件是否为合法的Excel文件，返回Optional包装的合法文件（如果存在）
     *
     * @param file 待验证的文件
     * @return Optional<MultipartFile>，存在则表示文件合法，不存在表示文件不合法
     */
    private Optional<MultipartFile> validateExcelFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            logger.error("上传的文件为空");
            return Optional.empty();
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty() ||
                !Arrays.stream(ALLOWED_EXCEL_EXTENSIONS).anyMatch(originalFilename::endsWith)) {
            logger.error("文件格式不正确，仅支持 {} 格式的Excel文件", Arrays.stream(ALLOWED_EXCEL_EXTENSIONS).collect(Collectors.joining(", ")));
            return Optional.empty();
        }

        return Optional.of(file);
    }

    /**
     * 创建导入参数对象，并可根据实际需求进一步设置参数
     *
     * @return ImportParams对象
     */
    private ImportParams createImportParams() {
        return new ImportParams();
    }

    /**
     * 从给定的输入流中提取Excel文件数据
     *
     * @param inputStream Excel文件的输入流
     * @param importParams 导入参数对象
     * @return ExcelImportResult对象，包含提取的数据及相关状态信息
     * @throws Exception 若提取数据过程中出现异常则抛出
     */
    private ExcelImportResult<ProductSupplierBiddingExcel> extractExcelData(InputStream inputStream, ImportParams importParams) throws Exception {
        ExcelImportResult<ProductSupplierBiddingExcel> result;
        try {
            result = ExcelImportUtil.importExcelMore(inputStream, ProductSupplierBiddingExcel.class, importParams);
        } catch (Exception e) {
            logger.error("从Excel文件中提取数据时出现异常", e);
            throw e;
        } finally {
            try {
                inputStream.close();
            } catch (IOException ex) {
                logger.warn("关闭文件输入流时出现异常", ex);
            }
        }
        return result;
    }

    /**
     * 执行实际的导入操作
     *
     * @param importResult 从Excel文件中提取的数据结果对象
     * @return ImportProductSupplierResult 导入的最终结果
     */
    private ImportProductSupplierResult performImport(ExcelImportResult<ProductSupplierBiddingExcel> importResult) {
        return productSupplierBiddingServer.importProductSupplier(importResult);
    }

    /**
     * 创建包含错误信息的导入结果对象
     * @param errorMessage 错误提示信息
     * @return ImportProductSupplierResult对象
     */
    private ImportProductSupplierResult createErrorResult(String errorMessage) {
        throw new ValidateCodeException(errorMessage);
    }


    /**
     * Es竞价商品库分页
     * @param query     查询条件
     * @return IPage<ProductSupplierVO> 分页结果
     */
    @ApiOperation(value = "Es竞价商品库分页", notes = "Es竞价商品库分页")
    @SysLog("Es竞价商品库分页")
    @GetMapping("/getProductSupplierPage")
    public R<SAPageInfo<CnpcProductSupplierBidding>> getProductSupplierPage(ProductSupplierQuery query) {
        return R.ok(productSupplierBiddingServer.getProductSupplierPage(query));
    }
}