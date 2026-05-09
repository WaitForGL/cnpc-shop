package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeam;
import com.cnpc.shop.standardcommodity.mapper.CategoryReviewTeamMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.query.ReviewProductionQuery;
import com.cnpc.shop.standardcommodity.service.CategoryGroupStatisticsService;
import com.cnpc.shop.standardcommodity.vo.ReviewProductionSingleVO;
import com.cnpc.shop.standardcommodity.vo.ReviewProductionVO;
import groovy.util.logging.Slf4j;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author gongzhenhuan
 */
@lombok.extern.slf4j.Slf4j
@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryGroupStatisticsServiceImpl implements CategoryGroupStatisticsService {

    private final NeedsRequestMapper needsRequestMapper;
    private final CategoryReviewTeamMapper categoryReviewTeamMapper;

    private List<QueryType> queryTypes;

    private List<QueryType> getQueryTypes() {
        if (queryTypes == null) {
            queryTypes = Arrays.asList(
                    new QueryType("reviewedPreliminaryReview", needsRequestMapper::getReviewedPreliminaryReview, ReviewProductionVO::setReviewedPreliminaryReview),
                    new QueryType("reviewedReEvaluation", needsRequestMapper::getReviewedReEvaluation, ReviewProductionVO::setReviewedReEvaluation),
                    new QueryType("reviewedPendingReview", needsRequestMapper::getReviewedPendingReview, ReviewProductionVO::setReviewedPendingReview),
                    new QueryType("reviewedSpecialist", needsRequestMapper::getReviewedSpecialist, ReviewProductionVO::setReviewedSpecialist),
                    new QueryType("reviewedReCheck", needsRequestMapper::getReviewedReCheck, ReviewProductionVO::setReviewedReCheck),
                    new QueryType("reviewedGroupLeadUnit", needsRequestMapper::getReviewedGroupLeadUnit, ReviewProductionVO::setReviewedGroupLeadUnit),
                    new QueryType("unreviewedPreliminaryReview", needsRequestMapper::getUnreviewedPreliminaryReview, ReviewProductionVO::setUnreviewedPreliminaryReview),
                    new QueryType("unreviewedReEvaluation", needsRequestMapper::getUnreviewedReEvaluation, ReviewProductionVO::setUnreviewedReEvaluation),
                    new QueryType("unreviewedPendingReview", needsRequestMapper::getUnreviewedPendingReview, ReviewProductionVO::setUnreviewedPendingReview),
                    new QueryType("unreviewedSpecialist", needsRequestMapper::getUnreviewedSpecialist, ReviewProductionVO::setUnreviewedSpecialist),
                    new QueryType("unreviewedReCheck", needsRequestMapper::getUnreviewedReCheck, ReviewProductionVO::setUnreviewedReCheck),
                    new QueryType("unreviewedGroupLeadUnit", needsRequestMapper::getUnreviewedGroupLeadUnit, ReviewProductionVO::setUnreviewedGroupLeadUnit)
            );
        }
        return queryTypes;
    }

    @Override
    public List<ReviewProductionVO> reviewProductionList(ReviewProductionQuery query) {
        // 1. 获取要统计的行对象
        List<CategoryReviewTeam> categoryReviewTeamList = getCategoryReviewTeams(query);
        if (ObjectUtil.isEmpty(categoryReviewTeamList)) {
            return Collections.emptyList();
        }
        List<Long> teamIds = categoryReviewTeamList.stream()
                .map(CategoryReviewTeam::getId)
                .collect(Collectors.toList());

        // 2. 批量查询数据并构建映射
        Map<String, Map<Long, ReviewProductionSingleVO>> dataMaps = fetchAndMapData(teamIds);

        // 3. 构建结果列表
        return buildResultList(categoryReviewTeamList, dataMaps);
    }

    @Override
    @SneakyThrows
    public void reviewProductionExport(HttpServletResponse response, ReviewProductionQuery query) {
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("品类组审核统计.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

        List<ReviewProductionVO> reviewProductionList = reviewProductionList(query);

        EasyExcel.write(response.getOutputStream(), ReviewProductionVO.class).sheet("品类组审核统计").doWrite(reviewProductionList);
    }

    /**
     * 获取品类组列表
     * @param query 查询条件
     * @return 品类组列表
     */
    private List<CategoryReviewTeam> getCategoryReviewTeams(ReviewProductionQuery query) {
        if (ObjectUtil.isEmpty(query.getCategoryReviewTeamIdList())) {
            return categoryReviewTeamMapper.selectList(null);
        } else {
            return categoryReviewTeamMapper.selectBatchIds(query.getCategoryReviewTeamIdList());
        }
    }

    /**
     * 批量查询数据并构建映射
     * @param teamIds 品列组id列表
     * @return 数据映射
     */
    private Map<String, Map<Long, ReviewProductionSingleVO>> fetchAndMapData(List<Long> teamIds) {
        Map<String, Map<Long, ReviewProductionSingleVO>> dataMaps = new HashMap<>(12);

        for (QueryType queryType : getQueryTypes()) {
            try {
                List<ReviewProductionSingleVO> result = queryType.getMethod.apply(teamIds);
                Map<Long, ReviewProductionSingleVO> map = result.stream()
                        .collect(Collectors.toMap(ReviewProductionSingleVO::getTeamId, vo -> vo));
                dataMaps.put(queryType.key, map);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                dataMaps.put(queryType.key, new HashMap<>(12));
            }
        }
        return dataMaps;
    }

    /**
     * 构建结果列表
     * @param teams 品类组列表
     * @param dataMaps 数据
     * @return 统计结果
     */
    private List<ReviewProductionVO> buildResultList(List<CategoryReviewTeam> teams,
                                                     Map<String, Map<Long, ReviewProductionSingleVO>> dataMaps) {
        List<ReviewProductionVO> resultList = new ArrayList<>();

        for (CategoryReviewTeam team : teams) {
            ReviewProductionVO vo = new ReviewProductionVO();
            vo.setCategoryReviewTeamId(team.getId());
            vo.setCategoryReviewTeamName(team.getTeamName());

            // 设置已审核和未审核的数量
            setReviewCounts(vo, team.getId(), dataMaps);

            // 计算总数
            calculateTotalCounts(vo);

            resultList.add(vo);
        }

        return resultList;
    }

    /**
     * 设置审核数量
     * @param vo 统计对象
     * @param teamId 品类组id
     * @param dataMaps 数据
     */
    private void setReviewCounts(ReviewProductionVO vo, Long teamId,
                                 Map<String, Map<Long, ReviewProductionSingleVO>> dataMaps) {
        // 已审核部分
        for (QueryType queryType : getQueryTypes()) {
            Integer count = getCount(dataMaps, queryType.key, teamId);
            queryType.setMethod.accept(vo, count);
        }
    }

    /**
     * 获取数量
     * @param dataMaps 数据列表
     * @param key 字典名
     * @param teamId 品类组id
     * @return 计数
     */
    private Integer getCount(Map<String, Map<Long, ReviewProductionSingleVO>> dataMaps,
                             String key, Long teamId) {
        Map<Long, ReviewProductionSingleVO> map = dataMaps.get(key);
        if (map == null || !map.containsKey(teamId)) {
            return 0;
        }
        return map.get(teamId).getCount();
    }

    /**
     * 计算总数
     * @param vo 统计对象
     */
    private void calculateTotalCounts(ReviewProductionVO vo) {
        vo.setAllPreliminaryReview(vo.getReviewedPreliminaryReview() + vo.getUnreviewedPreliminaryReview());
        vo.setAllReEvaluation(vo.getReviewedReEvaluation() + vo.getUnreviewedReEvaluation());
        vo.setAllPendingReview(vo.getReviewedPendingReview() + vo.getUnreviewedPendingReview());
        vo.setAllSpecialist(vo.getReviewedSpecialist() + vo.getUnreviewedSpecialist());
        vo.setAllReCheck(vo.getReviewedReCheck() + vo.getUnreviewedReCheck());
        vo.setAllGroupLeadUnit(vo.getReviewedGroupLeadUnit() + vo.getUnreviewedGroupLeadUnit());
    }

    /**
     * 辅助类，定义查询类型
     */
    private static class QueryType {
        /**
         * 名称
         */
        String key;

        /**
         * 从数据库中取数方法
         */
        Function<List<Long>, List<ReviewProductionSingleVO>> getMethod;

        /**
         * 向对象中增加数据方法
         */
        BiConsumer<ReviewProductionVO, Integer> setMethod;

        QueryType(String key, Function<List<Long>, List<ReviewProductionSingleVO>> getMethod, BiConsumer<ReviewProductionVO, Integer> setMethod) {
            this.key = key;
            this.getMethod = getMethod;
            this.setMethod = setMethod;
        }
    }

}
