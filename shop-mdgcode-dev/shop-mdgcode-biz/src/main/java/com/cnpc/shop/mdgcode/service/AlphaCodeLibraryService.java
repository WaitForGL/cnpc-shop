package com.cnpc.shop.mdgcode.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.alphacode.AlphaCodeLibraryAddDTO;
import com.cnpc.shop.mdgcode.entity.AlphaCodeLibrary;
import com.cnpc.shop.mdgcode.query.alphacode.AlphaCodeLibraryExportQuery;
import com.cnpc.shop.mdgcode.query.alphacode.AlphaCodeLibraryQuery;
import com.cnpc.shop.mdgcode.vo.alphacode.AlphaCodeAttrValueVO;
import com.cnpc.shop.mdgcode.vo.alphacode.AlphaCodeLibraryExportVO;
import com.cnpc.shop.mdgcode.vo.alphacode.ImportAlphaCodeLibraryResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * A码库
 *
 * @author yangmingquan
 * @date 2025-06-23 11:17:15
 */
public interface AlphaCodeLibraryService extends IService<AlphaCodeLibrary> {

    Page<AlphaCodeLibrary> getAlphaCodePage(Page <AlphaCodeLibrary>page, AlphaCodeLibraryQuery query);

    List<AlphaCodeLibraryExportVO> getAlphaCodeSimpleMdg(AlphaCodeLibraryExportQuery query);

    ImportAlphaCodeLibraryResult importAlphaCodeLibrary(MultipartFile upload, String fileName) throws Exception;

    Boolean add(AlphaCodeLibraryAddDTO dto);

    /**
     * 根据A码获取 特性描述
     * @param alphaCode a码
     * @return vo
     */
    AlphaCodeAttrValueVO getAlphaCodeAttrValue(String alphaCode);
}
