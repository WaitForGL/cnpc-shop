package com.cnpc.shop.mdgcode.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.MdgDiscountRateDTO;
import com.cnpc.shop.mdgcode.entity.MdgDiscountRate;
import com.cnpc.shop.mdgcode.query.MdgDiscountRateQuery;
import com.cnpc.shop.mdgcode.vo.MdgDiscountRateVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * mdg分类折扣率映射表
 *
 * @author yangmingquan
 * @date 2025-12-25 11:18:03
 */
public interface MdgDiscountRateService extends IService<MdgDiscountRate> {

    /**
     * 分页查询
     * @param page 分页对象
     * @param query mdg分类折扣率映射表
     * @return 数据分页
     */
    IPage<MdgDiscountRateVO> pageList(Page<MdgDiscountRate> page, MdgDiscountRateQuery query);

    /**
     * 通过id查询mdg分类折扣率映射表
     * @param id id
     * @return 数据对象
     */
    MdgDiscountRateVO getDataById(Long id);

    /**
     * 新增mdg分类折扣率映射表
     * @param discountRateDTO mdg分类折扣率映射表
     * @return 成功标识
     */
    Boolean saveData(MdgDiscountRateDTO discountRateDTO);

    /**
     * 修改mdg分类折扣率映射表
     * @param discountRateDTO mdg分类折扣率映射表
     * @return 成功标识
     */
    Boolean updateData(MdgDiscountRateDTO discountRateDTO);

    /**
     * 通过id删除mdg分类折扣率映射表
     * @param discountRateDTO id
     * @return 成功标识
     */
    Boolean removeData(MdgDiscountRateDTO discountRateDTO);

    /**
     * 导出mdg分类折扣率映射表
     * @param response response
     */
    void export(HttpServletResponse response);

    /**
     * 导入折扣率
     * @param upload 文件
     * @return 成功标识
     */
    Boolean importDiscountRateImport(MultipartFile upload);

    /**
     * 检查是否有折扣率
     * @param query 查询条件
     * @return 是否有折扣率
     */
    Boolean check(MdgDiscountRateQuery query);
}
