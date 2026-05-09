package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMerge;
import com.cnpc.shop.standardcommodity.vo.MergeSumVO;
import com.cnpc.shop.standardcommodity.vo.OperationBatchDetailVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedRequestMergedVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
@Mapper
public interface NeedsRequestMergeMapper extends ShopBaseMapper<NeedsRequestMerge> {


    /**
     * 查询指定层级的合并列表
     * @param mainNeedRequestIdList
     * @param mergeLevel
     * @return
     */
    List<NeedsRequestMerge> selectAllMergedId(@Param("mainNeedRequestIdList")List<Long> mainNeedRequestIdList,@Param("mergeLevelList")List<Integer> mergeLevel);

    /**
     * 查询指定层级的合并列表
     * @param evaluationBatchCodes
     * @return
     */
    List<MergeSumVO> selectBatchMergedCount(@Param("evaluationBatchCodes")List<String> evaluationBatchCodes);

    /**
     * 根据id查询最终主数据
     * @param id 被合并id
     * @return
     */
    List<NeedsRequestMerge> getFinalMainById(@Param("id")Long id);

    /**
     * 根据3级主ID查询合并1级与2级原始商品Id
     * @param mainIds
     * @return
     */
    List<Long> selectMerageReuqestId(@Param("mainIds") List<Long> mainIds);
    /**
     * 根据最终提报id查询所有商品id(包含合并前)
     * @param mainNeedRequestIds    最终提报id集合
     * @return                      所有商品id包含被合并的
     */
    List<NeedRequestMergedVO> selectNeedRequestId(@Param("mainNeedRequestIds")List<Long> mainNeedRequestIds);

    /**
     * 获取被合并的单位集合
     * @param mainIds
     * @return
     */
    List<OperationBatchDetailVO> selectMergaeRequestDeptName(@Param("mainIds") List<Long> mainIds);
}
