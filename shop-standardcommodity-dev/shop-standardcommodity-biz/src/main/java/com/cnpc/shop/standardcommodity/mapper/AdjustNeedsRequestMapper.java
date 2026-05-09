package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequest;
import com.cnpc.shop.standardcommodity.query.AdjustProcessStateQuery;
import com.cnpc.shop.standardcommodity.query.adjust.AdjustOperationProductQuery;
import com.cnpc.shop.standardcommodity.vo.AdjustEncodingFlagCountVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustNeedsRequestListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 调价-采购申请表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Mapper
public interface AdjustNeedsRequestMapper extends ShopBaseMapper<AdjustNeedsRequest> {

    /**
     * 更新业务字段时，不校验空字段
     * @param needsRequest
     * @return
     */
    int updateUncheckBusinessFields(AdjustNeedsRequest needsRequest);

    /**
     * 查询当前是否在调价中
     * @param query
     * @return
     */
    List<AdjustNeedsRequest> selectAdjustProcessState(@Param("query") AdjustProcessStateQuery query);

    /**
     * 批量更新状态
     * @param state 状态
     * @param updateBy 更新人
     * @param ids 数据集
     * @return
     */
    int updateRequestState(@Param("state") String state, @Param("updateBy") String updateBy, @Param("ids") List<Long> ids, @Param("stateNow") String stateNow);

    /**
     * 获取待补充编码分页列表
     * @param page p
     * @param query q
     * @return page
     */
    Page<AdjustNeedsRequestListVO> getNeedsRequestEncodingPage(Page page, @Param("query") AdjustOperationProductQuery query);

    List<AdjustEncodingFlagCountVO> selectEncodingFlagCount(@Param("adjustBatchCodes") List<String> collect,@Param("evaluationState") String evaluationState);
}
