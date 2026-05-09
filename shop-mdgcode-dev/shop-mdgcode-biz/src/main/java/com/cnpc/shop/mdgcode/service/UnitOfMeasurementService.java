package com.cnpc.shop.mdgcode.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.UnitOfMeasurementDTO;
import com.cnpc.shop.mdgcode.dto.importparam.UnitOfMeasurementImport;
import com.cnpc.shop.mdgcode.entity.UnitOfMeasurement;
import com.cnpc.shop.mdgcode.query.UnitOfMeasurementQuery;
import com.cnpc.shop.mdgcode.vo.UnitOfMeasurementVO;

import java.util.List;

/**
 * 计量单位信息表
 *
 * @author yangmingquan
 * @date 2024-12-26 15:13:45
 */
public interface UnitOfMeasurementService extends IService<UnitOfMeasurement> {

    /**
     * 分页查询
     * @param page 分页对象
     * @param unitOfMeasurementQuery 查询条件
     * @return IPage<UnitOfMeasurementVO>
     */
    IPage<UnitOfMeasurementVO> pageList(Page<UnitOfMeasurement> page, UnitOfMeasurementQuery unitOfMeasurementQuery);

    /**
     * 通过id查询计量单位信息表
     * @param id id
     * @return UnitOfMeasurementVO
     */
    UnitOfMeasurementVO getUnitById(Long id);

    /**
     * 获取计量单位列表
     * @param unitOfMeasurementQuery 查询条件
     * @return List<UnitOfMeasurementVO>
     */
    List<UnitOfMeasurementVO> getList(UnitOfMeasurementQuery unitOfMeasurementQuery);

    /**
     * 通过描述获取计量单位列表
     * @param description 计量单位描述
     * @return List<UnitOfMeasurementVO>
     */
    List<UnitOfMeasurementVO> getListByName(String description);

    /**
     * 新增计量单位信息表
     * @param unitOfMeasurementDTO 计量单位信息表
     * @return Boolean
     */
    Boolean saveUnitOfMeasurement(UnitOfMeasurementDTO unitOfMeasurementDTO);

    /**
     * 修改计量单位信息表
     * @param unitOfMeasurementDTO 计量单位信息表
     * @return R
     */
    Boolean updateUnitOfMeasurement(UnitOfMeasurementDTO unitOfMeasurementDTO);

    /**
     * 通过id删除计量单位信息表
     * @param unitOfMeasurementDTO id
     * @return Boolean
     */
    Boolean removeUnitOfMeasurement(UnitOfMeasurementDTO unitOfMeasurementDTO);

    /**
     * 计量单位导入
     * @param newList 导入的计量单位列表
     * @return R
     */
    Boolean importUnit(List<UnitOfMeasurementImport> newList);
}
