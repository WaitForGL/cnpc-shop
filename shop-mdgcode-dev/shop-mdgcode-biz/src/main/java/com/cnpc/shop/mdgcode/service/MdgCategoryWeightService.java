package com.cnpc.shop.mdgcode.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.MdgCategoryWeightDTO;
import com.cnpc.shop.mdgcode.dto.MdmCategoryWeightDTO;
import com.cnpc.shop.mdgcode.entity.MdgCategoryWeight;
import com.cnpc.shop.mdgcode.entity.MdmCategoryWeight;
import com.cnpc.shop.mdgcode.vo.MdgCategoryWeightVO;
import com.cnpc.shop.mdgcode.vo.MdmCategoryWeightVO;

import java.util.List;
import java.util.Map;

/**
 * mdg品类关联计算模型权重
 *
 * @author yangmingquan
 * @date 2024-12-13 13:39:56
 */
public interface MdgCategoryWeightService extends IService<MdgCategoryWeight> {

    /**
     * 查询mdg加权参数map
     * @param catCodes 品类编码列表
     * @return Map<></>
     */
    Map<String, List<MdgCategoryWeight>> getMdgWeightMap(List<String> catCodes);

    /**
     * 查询mdm加权参数map
     * @param catCodes 品类编码列表
     * @return Map<></>
     */
    Map<String, List<MdmCategoryWeight>> getMdmWeightMap(List<String> catCodes);

    /**
     * 编辑mdg品类权重
     * @param mdgCategoryWeightDto dto
     * @return boolean
     */
    Boolean editMdgCategoryWeight(MdgCategoryWeightDTO mdgCategoryWeightDto);

    /**
     * 编辑mdm品类权重
     * @param mdmCategoryWeightDto dto
     * @return boolean
     */
    Boolean editMdmCategoryWeight(MdmCategoryWeightDTO mdmCategoryWeightDto);

    /**
     * 获取mdg权重详情
     * @param catCode 品类编码
     * @return vo
     */
    MdgCategoryWeightVO getMdgCategoryWeightVO(String catCode);

    /**
     * 获取mdm权重详情
     * @param catCode 品类编码
     * @return vo
     */
    MdmCategoryWeightVO getMdmCategoryWeightVO(String catCode);
}
