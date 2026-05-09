package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.OperationBatchDetailDTO;
import com.cnpc.shop.standardcommodity.dto.operationbatch.OperationBatchSuggestionDTO;
import com.cnpc.shop.standardcommodity.entity.OperationAudit;
import com.cnpc.shop.standardcommodity.entity.OperationBatch;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationBatchQuery;
import com.cnpc.shop.standardcommodity.query.StartPublicityExportQuery;
import com.cnpc.shop.standardcommodity.vo.ImportStartPublicityResultVO;
import com.cnpc.shop.standardcommodity.vo.OperationBatchDetailVO;
import com.cnpc.shop.standardcommodity.vo.OperationBatchVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 操作批次
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
public interface OperationBatchService extends IService<OperationBatch> {

    /**
     * 查询批次分页
     * @param page 分页信息
     * @param operationBatchQuery 查询条件
     * @return IPage<OperationBatchVO>
     */
    IPage<OperationBatchVO> pageList(Page<OperationBatch> page, OperationBatchQuery operationBatchQuery);

    /**
     * 分页查询批次详情
     * @param page  分页信息
     * @param operationBatchDetailQuery 查询条件
     * @return
     */
    IPage<OperationBatchDetailVO> operationBatchDetailPage(Page<OperationBatchDetailVO> page, OperationBatchDetailQuery operationBatchDetailQuery);

    /**
     * 商品存疑
     * @param operationBatchDetailDTO   请求数据
     */
    void review(OperationBatchDetailDTO operationBatchDetailDTO);

    /**
     * 商品最终提交
     * @param operationBatchDetailDTO   请求数据
     */
    void confirm(OperationBatchDetailDTO operationBatchDetailDTO);

    /**
     * 工装部审核结果导出
     * @param operationBatchDetailQuery
     * @param req
     * @param resp
     */
    void export(OperationBatchDetailQuery operationBatchDetailQuery, HttpServletRequest req, HttpServletResponse resp) throws IOException;

    Boolean setBatchSuggestion(OperationBatchSuggestionDTO operationBatchSuggestionDTO);

     /**
     * 开始公示
     * @param operationBatchDetailDTO   请求数据
     */
    void startPublicity(OperationBatchDetailDTO operationBatchDetailDTO);


    /**
     * 开始公示导出
     * @param startPublicityExportQuery 查询请求数据
     * @param req 请求对象
     * @param resp 响应对象
     * @throws IOException
     */
    void exportStartPublicity(StartPublicityExportQuery startPublicityExportQuery, HttpServletRequest req, HttpServletResponse resp) throws IOException;

    /**
     * 开始公示导入
     * @param file 上传文件
     * @throws IOException
     */
     ImportStartPublicityResultVO importStartPublicity(MultipartFile file) throws Exception;


    /**
     * 上传公示证明材料
     * @param operationBatch
     */
    void uploadPublicityProve(OperationBatch operationBatch);
}
