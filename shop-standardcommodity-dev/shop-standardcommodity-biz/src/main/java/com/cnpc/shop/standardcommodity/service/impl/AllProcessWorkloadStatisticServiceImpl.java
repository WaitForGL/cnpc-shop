package com.cnpc.shop.standardcommodity.service.impl;

import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.mapper.ProcessAuditRecordMapper;
import com.cnpc.shop.standardcommodity.query.workload.WorkloadListQuery;
import com.cnpc.shop.standardcommodity.service.AllProcessWorkloadStatisticService;
import com.cnpc.shop.standardcommodity.vo.workload.AllProcessWorkloadListVO;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 获取用户角色
 *
 * @author yangmingquan
 * @date 2025-06-10 16:27:50
 */
@Service
@AllArgsConstructor
public class AllProcessWorkloadStatisticServiceImpl implements AllProcessWorkloadStatisticService {

    private final ProcessAuditRecordMapper processAuditRecordMapper;

    /**
     * 工作量统计
     *
     * @param query
     * @return
     */
    @Override
    public List<AllProcessWorkloadListVO> getWorkloadList(WorkloadListQuery query) {
        String[] eqStatuses = new String[]{};
        String[] passStatuses = new String[]{};
        String[] returnStatuses = new String[]{};
        //品类组主审阶段
        eqStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode()};
        passStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS.getCode()};
        returnStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode()};
        query.setEqStatuses(Arrays.asList(eqStatuses));
        query.setPassStatuses(Arrays.asList(passStatuses));
        query.setReturnStatuses(Arrays.asList(returnStatuses));
        List<AllProcessWorkloadListVO> result1 = processAuditRecordMapper.getAllWorkloadList(query);
        result1.forEach(vo->{vo.setPhaseTypeName("品类组主审阶段");});
        List<AllProcessWorkloadListVO> result = new ArrayList<>(result1);

        //品类组备审阶段
        eqStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode()};
        passStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_PASS.getCode()};
        returnStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode()};
        query.setEqStatuses(Arrays.asList(eqStatuses));
        query.setPassStatuses(Arrays.asList(passStatuses));
        query.setReturnStatuses(Arrays.asList(returnStatuses));
        List<AllProcessWorkloadListVO> result2 = processAuditRecordMapper.getAllWorkloadList(query);
        result2.forEach(vo->{vo.setPhaseTypeName("品类组备审阶段");});
        result.addAll(result2);

        //商品标准化阶段
        eqStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode()};
        passStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode()};
        returnStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode()};
        query.setEqStatuses(Arrays.asList(eqStatuses));
        query.setPassStatuses(Arrays.asList(passStatuses));
        query.setReturnStatuses(Arrays.asList(returnStatuses));
        List<AllProcessWorkloadListVO> result3 = processAuditRecordMapper.getAllWorkloadList(query);
        result3.forEach(vo->{vo.setPhaseTypeName("商品标准化阶段");});
        result.addAll(result3);

        // 组长单位审核阶段
        eqStatuses = new String[]{NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode()};
        passStatuses = new String[]{NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode()};
        returnStatuses = new String[]{NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode()};
        query.setEqStatuses(Arrays.asList(eqStatuses));
        query.setPassStatuses(Arrays.asList(passStatuses));
        query.setReturnStatuses(Arrays.asList(returnStatuses));
        List<AllProcessWorkloadListVO> result4 = processAuditRecordMapper.getAllWorkloadList(query);
        result4.forEach(vo->{vo.setPhaseTypeName("组长单位审核阶段");});
        result.addAll(result4);

        return result;
    }

}
