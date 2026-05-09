package com.cnpc.shop.mdgcode.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.StandardBrandDTO;
import com.cnpc.shop.mdgcode.dto.importparam.StandardBrandImport;
import com.cnpc.shop.mdgcode.entity.StandardBrand;
import com.cnpc.shop.mdgcode.query.StandardBrandExportQuery;
import com.cnpc.shop.mdgcode.query.StandardBrandQuery;
import com.cnpc.shop.mdgcode.vo.StandardBrandExportVO;
import com.cnpc.shop.mdgcode.vo.StandardBrandVO;

import java.util.List;

/**
 * 标准库品牌编码
 *
 * @author yangmingquan
 * @date 2024-12-28 17:42:47
 */
public interface StandardBrandService extends IService<StandardBrand> {

    /**
     * 品牌编码导入
     * @param newList 导入的品牌编码列表
     * @return R
     */
    Boolean importBrand(List<StandardBrandImport> newList);

    /**
     * 获取导出列表
     *
     * @param standardBrandExportQuery      导出条件
     * @return List<StandardBrandExportVO>
     */
    List<StandardBrandExportVO> getExportList(StandardBrandExportQuery standardBrandExportQuery);

    /**
     * 获取品牌列表
     *
     * @param standardBrandQuery 搜索条件
     * @return List<StandardBrandVO>
     */
    List<StandardBrandVO> getList(StandardBrandQuery standardBrandQuery);

    /**
     * 获取品牌分页
     * @param page 分页参数
     * @param standardBrandQuery 搜索条件
     * @return IPage<StandardBrandVO>
     */
    IPage<StandardBrandVO> pageList(Page<StandardBrand> page, StandardBrandQuery standardBrandQuery);

    /**
     * 通过id获取详情
     * @param id 主键id
     * @return StandardBrandVO
     */
    StandardBrandVO getStandardBrandById(Long id);

    /**
     * 新增品牌
     * @param standardBrandDTO 品牌对象
     * @return Boolean
     */
    Boolean saveStandardBrand(StandardBrandDTO standardBrandDTO);

    /**
     * 修改品牌
     * @param standardBrandDTO 品牌对象
     * @return Boolean
     */
    Boolean updateStandardBrandById(StandardBrandDTO standardBrandDTO);

    /**
     * 通过品牌名查询列表
     * @param brandName 品牌名称
     * @return List<StandardBrand>
     */
    List<StandardBrandVO> getListByName(String brandName);
}
