package com.cnpc.shop.standardcommodity.service;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.cnpc.shop.standardcommodity.dto.CnpcMdmProductDTO;
import com.cnpc.shop.standardcommodity.dto.CnpcMdmProductUpdateDTO;
import com.cnpc.shop.standardcommodity.dto.mdmproduct.CnpcMdmProductImport;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestEsCheckDTO;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import com.cnpc.shop.standardcommodity.query.MdmProductEsQuery;
import com.cnpc.shop.standardcommodity.vo.CnpcMdmProductErrorImportVO;
import com.cnpc.shop.standardcommodity.vo.CnpcMdmProductExcelVO;
import com.cnpc.shop.standardcommodity.vo.MdmProductImportResult;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author Created by liu2Yuan
 * @description  中石油mdm商品库业务
 * @date Created in 2024/12/26 15:18
 * @modified by ***
 */
public interface CnpcMdmProductService {

    Boolean saveMdmProduct(CnpcMdmProductDTO cnpcMdmProduct);

    Boolean editMdmProduct(CnpcMdmProductDTO cnpcMdmProduct);

    Boolean removeMdmProduct(String id);

    /**
     * mdm分页查询
     * @param query  mdm查询条件
     * @return saPageInfo
     */
    SAPageInfo<CnpcMdmProduct> getCnpcMdmProductPage(MdmProductEsQuery query);

    /**
     * 导出mdm商品信息
     * @param query mdm查询条件
     * @return list
     */
    List<CnpcMdmProductExcelVO> exportExcelList(MdmProductEsQuery query);

    /**
     * 导入mdm商品excel
     * @param importBatchCode 导入批次号
     * @param importBatchName 导入批次名称
     * @param result 导入解析的列表
     * @return 导入结果
     */
    MdmProductImportResult importMdmProduct(String importBatchCode,String importBatchName,String fileUrl,String fileName,ExcelImportResult<CnpcMdmProductImport> result);

    void importMdmProductAsync(MultipartFile upload, String importBatchCode, String importBatchName, String fileUrl, String fileName);

    List<CnpcMdmProductErrorImportVO> getErrorImportByBatchCode(String importBatchCode);

    /**
     * 根据商品属性查询mdm标准商品库中匹配的商品数据，并以提报单号（purchaseRecord）进行分组后返回
     * @param needsRequestEsCheckDTOS 商品属性
     * @return key:提报单号，value:mdm标准商品库中商品信息
     */
    Map<String, List<CnpcMdmProduct>> queryMatchedDataByProperty(List<NeedsRequestEsCheckDTO> needsRequestEsCheckDTOS);

    /**
     * 批量更新上架下架
     * @param updates
     * @return
     */
    Boolean batchCnpcMdmProduct(CnpcMdmProductUpdateDTO cnpcMdmProductUpdateDTO);

}
