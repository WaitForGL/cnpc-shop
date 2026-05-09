package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.dto.retrievemoney.AllocationRetrieveMoneyDTO;
import com.cnpc.shop.purchaseorder.dto.retrievemoney.RetrieveMoneyAddDTO;
import com.cnpc.shop.purchaseorder.dto.retrievemoney.SettlementRetrieveMapDTO;
import com.cnpc.shop.purchaseorder.entity.SeRetrieveMoney;
import com.cnpc.shop.purchaseorder.entity.SeSettlement;
import com.cnpc.shop.purchaseorder.entity.SeSettlementRetrieveMap;
import com.cnpc.shop.purchaseorder.enums.SettlementRetrieveEnum;
import com.cnpc.shop.purchaseorder.mapper.SeRetrieveMoneyMapper;
import com.cnpc.shop.purchaseorder.mapper.SeSettlementMapper;
import com.cnpc.shop.purchaseorder.mapper.SeSettlementRetrieveMapMapper;
import com.cnpc.shop.purchaseorder.query.retrievemoney.RetrieveMoneyQuery;
import com.cnpc.shop.purchaseorder.service.SeRetrieveMoneyService;
import com.cnpc.shop.purchaseorder.service.SeSettlementService;
import com.cnpc.shop.purchaseorder.util.NumUtil;
import com.cnpc.shop.purchaseorder.vo.retrievemoney.SettlementRetrieveMapVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Service
@RequiredArgsConstructor
public class SeRetrieveMoneyServiceImpl extends ServiceImpl<SeRetrieveMoneyMapper, SeRetrieveMoney> implements SeRetrieveMoneyService {

    private final SeRetrieveMoneyMapper seRetrieveMoneyMapper;
    private final SeSettlementRetrieveMapMapper seSettlementRetrieveMapMapper;
    private final SeSettlementMapper seSettlementMapper;
    private final SeSettlementService seSettlementService;
//    private final SeSettlementRetrieveMapMapper seSettlementRetrieveMapMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveRetrieveMoney(RetrieveMoneyAddDTO dto) {
        int count = baseMapper.selectCount(Wrappers.<SeRetrieveMoney>lambdaQuery().and(w -> {
            w.eq(SeRetrieveMoney::getRetrieveMoneyName, dto.getRetrieveMoneyName());
        }));
        if (count > 0) {
            throw new ValidateCodeException("回款单名称已存在，请重新填写！");
        }
        SeRetrieveMoney insert = new SeRetrieveMoney();
        BeanUtil.copyProperties(dto, insert);
        insert.setRetrieveMoneyCode(generateRetrieveMoneyCode());
        insert.setUsedReceivedAmount(BigDecimal.ZERO);
        insert.setNotUsedReceivedAmount(dto.getReceivedAmount());
        insert.setCreatedByFullName(SecurityUtils.getUser().getFullname());
        insert.setUpdatedByFullName(SecurityUtils.getUser().getFullname());
        baseMapper.insert(insert);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean allocationRetrieveMoney(AllocationRetrieveMoneyDTO dto) {
        //校验回款单
        List<SeRetrieveMoney> seRetrieveMoneyList = checkRetrieveMoney(dto);
        //校验结算单
        SeSettlement seSettlement = checkSettlement(dto);
        seSettlement.setRetrieveTime(seRetrieveMoneyList.get(0).getRetrieveTime());
        //更新结算单
        int num = seSettlementMapper.updateById(seSettlement);
        if (num == 0) {
            throw new ValidateCodeException("分配失败，请刷新后重试");
        }
        List<SeSettlementRetrieveMap> list = new ArrayList<>();
        for (SettlementRetrieveMapDTO mapDTO : dto.getList()) {
            //生成关联关系实体
            SeSettlementRetrieveMap settlementRetrieveMap = new SeSettlementRetrieveMap();
            BeanUtil.copyProperties(mapDTO, settlementRetrieveMap);
            settlementRetrieveMap.setSettlementId(dto.getSettlementId());
            settlementRetrieveMap.setRevision(0);
            settlementRetrieveMap.setDelFlag(0);
            settlementRetrieveMap.setCreatedByFullName(SecurityUtils.getUser().getFullname());
            settlementRetrieveMap.setUpdatedByFullName(SecurityUtils.getUser().getFullname());
            list.add(settlementRetrieveMap);
        }
        //插入分配关系
        seSettlementRetrieveMapMapper.insertBatchSomeColumn(list);
        for (SeRetrieveMoney seRetrieveMoney : seRetrieveMoneyList) {
            int row = baseMapper.updateById(seRetrieveMoney);
            if (row == 0) {
                throw new ValidateCodeException("数据过期，请刷新后重试");
            }
        }
        return Boolean.TRUE;
    }


    public SeSettlement checkSettlement(AllocationRetrieveMoneyDTO dto) {
        //回款记录
        SeSettlement seSettlement = seSettlementMapper.selectById(dto.getSettlementId());
        //校验结算单是否存在
        if (null == seSettlement) {
            throw new ValidateCodeException("结算单不存在");
        }
        //校验结算单是否回款
        if (SettlementRetrieveEnum.RETRIEVED.getCode().equals(seSettlement.getRetrieveMoneyStatus())) {
            throw new ValidateCodeException("结算单已回款");
        }
        //未回款金额=应收金额-回款金额-尾差金额
        BigDecimal tailDifference = seSettlement.getTailDifference() == null ? BigDecimal.ZERO : seSettlement.getTailDifference();
        BigDecimal notRetrieveMoneyTotal = seSettlement.getAmountReceivable().subtract(seSettlement.getRetrieveMoneyTotal()).subtract(tailDifference);
        //总使用金额
        BigDecimal total = dto.getList().stream()
                // 提取price属性
                .map(SettlementRetrieveMapDTO::getRetrieveMoneyNum)
                // 求和，初始值为0，累加器将两个BigDecimal相加
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (total.compareTo(notRetrieveMoneyTotal) > 0) {
            throw new ValidateCodeException("回款金额已超出未回款金额，请重新设置");
        } else if (total.compareTo(notRetrieveMoneyTotal) == 0) {
            seSettlement.setRetrieveMoneyStatus(SettlementRetrieveEnum.RETRIEVED.getCode());
        } else {
            seSettlement.setRetrieveMoneyStatus(SettlementRetrieveEnum.PART_RETRIEVED.getCode());
        }
        seSettlement.setRetrieveMoneyTotal(total.add(seSettlement.getRetrieveMoneyTotal()).setScale(2, RoundingMode.HALF_UP));
        return seSettlement;
    }

    public List<SeRetrieveMoney> checkRetrieveMoney(AllocationRetrieveMoneyDTO dto) {
        List<Long> moneyIds = dto.getList().stream().map(SettlementRetrieveMapDTO::getRetrieveMoneyId).collect(Collectors.toList());
        //对数据进行分组
        Map<Long, SettlementRetrieveMapDTO> moneyMap = dto.getList().stream().collect(Collectors.toMap(SettlementRetrieveMapDTO::getRetrieveMoneyId, Function.identity()));
        List<SeRetrieveMoney> seRetrieveMoneyList = baseMapper.selectList(Wrappers.<SeRetrieveMoney>lambdaQuery()
                .in(SeRetrieveMoney::getId, moneyIds)
                .orderByDesc(SeRetrieveMoney::getRetrieveTime)
        );
        if (seRetrieveMoneyList.size() < moneyIds.size()) {
            throw new ValidateCodeException("回款单数据有误，请刷新后重试");
        }
        //判断使用金额是否超过回款单余额
        for (SeRetrieveMoney seRetrieveMoney : seRetrieveMoneyList) {
            //未使用金额
            BigDecimal notUsedReceivedAmount = seRetrieveMoney.getNotUsedReceivedAmount();
            //预计使用金额
            SettlementRetrieveMapDTO mapDTO = moneyMap.get(seRetrieveMoney.getId());
            BigDecimal retrieveMoneyNum = mapDTO.getRetrieveMoneyNum();
            //比较金额
            if (retrieveMoneyNum.compareTo(notUsedReceivedAmount) > 0) {
                throw new ValidateCodeException("使用金额超过回款单剩余金额，请刷新后重试！");
            }
            seRetrieveMoney.setNotUsedReceivedAmount(notUsedReceivedAmount.subtract(retrieveMoneyNum).setScale(2, RoundingMode.HALF_UP));
            seRetrieveMoney.setUsedReceivedAmount(seRetrieveMoney.getUsedReceivedAmount().add(retrieveMoneyNum).setScale(2, RoundingMode.HALF_UP));
        }
        return seRetrieveMoneyList;
    }

    @Override
    public IPage<SeRetrieveMoney> getSeRetrieveMoneyPage(Page<SeRetrieveMoney> page, RetrieveMoneyQuery query) {
        Page<SeRetrieveMoney> resultPage = baseMapper.getSeRetrieveMoneyPage(page, query);
        //回款问题
        Map<Long, List<SettlementRetrieveMapVO>> retrieveMap = new HashMap<>();
        if (!resultPage.getRecords().isEmpty()) {
            List<Long> ids = resultPage.getRecords().stream().map(SeRetrieveMoney::getId).collect(Collectors.toList());
            List<SettlementRetrieveMapVO> retrieveMapVOList = seSettlementMapper.getRetrieveSettlementList(ids);
            retrieveMap = retrieveMapVOList.stream().collect(Collectors.groupingBy(SettlementRetrieveMapVO::getRetrieveMoneyId));
        }
        Map<Long, List<SettlementRetrieveMapVO>> finalRetrieveMap = retrieveMap;
        return resultPage.convert(seRetrieveMoney -> {
            //设置回款明细
            List<SettlementRetrieveMapVO> retrieveMapVOList = finalRetrieveMap.get(seRetrieveMoney.getId());
            if (retrieveMapVOList != null) {
                seRetrieveMoney.setRetrieveMapList(retrieveMapVOList);
            }
            return seRetrieveMoney;

        });
    }

    @Override
    public Boolean deleteById(Long id) {
        int count = seSettlementRetrieveMapMapper.selectCount(Wrappers.lambdaQuery(SeSettlementRetrieveMap.class)
                .eq(SeSettlementRetrieveMap::getRetrieveMoneyId, id)
        );
        if (count > 0) {
            throw new ValidateCodeException("回款单已使用，无法删除");
        }
        int deleteNum = baseMapper.deleteById(id);
        if (deleteNum <= 0) {
            throw new ValidateCodeException("数据已过期，请刷新后重试！");
        }
        return Boolean.TRUE;
    }

    @Override
    public Boolean updateRetrieveById(SeRetrieveMoney seRetrieveMoney) {
        if (seRetrieveMoney.getId() == null) {
            throw new ValidateCodeException("回款单Id不能为空！");
        }
        SeRetrieveMoney current = baseMapper.selectById(seRetrieveMoney.getId());
        if (current == null) {
            throw new ValidateCodeException("回款单不能存在！");
        }
        int count = seSettlementRetrieveMapMapper.selectCount(Wrappers.lambdaQuery(SeSettlementRetrieveMap.class)
                .eq(SeSettlementRetrieveMap::getRetrieveMoneyId, seRetrieveMoney.getId())
        );
        if (count > 0) {
            throw new ValidateCodeException("回款单已使用，无法修改");
        }
        seRetrieveMoney.setRetrieveMoneyCode(null);
        seRetrieveMoney.setRetrieveMoneyName(null);
        seRetrieveMoney.setRevision(current.getRevision());
        int updateNum = baseMapper.updateById(seRetrieveMoney);
        if (updateNum <= 0) {
            throw new ValidateCodeException("数据已过期，请刷新后重试");
        }
        return Boolean.TRUE;
    }

    @Override
    public SeRetrieveMoney getRetrieveById(Long id) {
        SeRetrieveMoney retrieveMoney = baseMapper.selectById(id);
        if (retrieveMoney != null) {
            List<SettlementRetrieveMapVO> retrieveMapVOList = seSettlementMapper.getRetrieveSettlementList(Collections.singletonList(id));
            retrieveMoney.setRetrieveMapList(retrieveMapVOList);
        }
        return retrieveMoney;
    }

    public String generateRetrieveMoneyCode() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        String pre = OrderConstant.RETRIEVE_CODE_PRE + dateStr;
        Integer maxRecord = baseMapper.selectMaxRetrieveMoneyCodeNum(pre);
        if (null == maxRecord) {
            maxRecord = 0;
        }
        return pre + NumUtil.getIntCode(4, maxRecord + 1);
    }
}
