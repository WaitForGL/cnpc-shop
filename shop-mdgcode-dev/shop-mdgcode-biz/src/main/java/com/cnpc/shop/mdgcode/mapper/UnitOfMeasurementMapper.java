package com.cnpc.shop.mdgcode.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.mdgcode.entity.UnitOfMeasurement;
import com.cnpc.shop.mdgcode.query.UnitOfMeasurementQuery;
import com.cnpc.shop.mdgcode.vo.UnitOfMeasurementVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 计量单位信息表
 *
 * @author yangmingquan
 * @date 2024-12-26 15:13:45
 */
@Mapper
public interface UnitOfMeasurementMapper extends ShopBaseMapper<UnitOfMeasurement> {

    /**
     * 按照搜索条件获取列表
     * @param unitOfMeasurementQuery 搜索条件
     * @return List<UnitOfMeasurementVO>
     */
    List<UnitOfMeasurementVO> getList(@Param("query") UnitOfMeasurementQuery unitOfMeasurementQuery);

    /**
     * 按照搜索条件获取指定数量的列表列表
     * @param unitOfMeasurementQuery 搜索条件
     * @param defaultListNumber 默认列表数量
     * @return List<UnitOfMeasurementVO>
     */
    List<UnitOfMeasurementVO> getListByNumber(@Param("query") UnitOfMeasurementQuery unitOfMeasurementQuery, @Param("number") Integer defaultListNumber);
}
