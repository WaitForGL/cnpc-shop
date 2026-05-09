package com.cnpc.shop.standardcommodity.util;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.standardcommodity.anno.NotCompareField;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestEditLog;
import com.cnpc.shop.standardcommodity.entity.ReferencePriceEditLog;
import com.cnpc.shop.standardcommodity.enums.NeedsRequestEditUserType;
import com.cnpc.shop.standardcommodity.service.ReferencePriceEditLogService;
import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditInfoVO;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditListVO;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LXT
 */
public class CompareEdit {
    private CompareEdit() {}

    public static final String COLUMN_MDG_CATEGORY_ATTRIBUTIVE_JSON = "mdgCategoryAttributiveJson";
    public static final String COLUMN_MDG_CAT_CODE = "mdgCatCode";
    private static ReferencePriceEditLogService referencePriceEditLogService = SpringContextHolder.getBean(ReferencePriceEditLogService.class);

    /**
     * 比对多条变更记录，找出各条记录之间变更的字段及其前后值
     *
     * @param changeRecords 变更记录列表
     * @return 包含变更字段信息的二维列表，每个子列表元素是一个包含字段名、变更前值、变更后值的数组
     */
    public static List<RequestEditInfoVO> compareMultipleChangeRecords(List<NeedsRequestEditLog> changeRecords) throws IllegalAccessException {
        List<RequestEditInfoVO> list = new ArrayList<>();
        if (changeRecords == null || changeRecords.size() <= 1) {
            return Collections.emptyList();
        }
        //查询关联价格链接
        LambdaQueryWrapper<ReferencePriceEditLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ReferencePriceEditLog::getRequestEditLogId, changeRecords.stream().map(NeedsRequestEditLog::getId).collect(Collectors.toList()))
                .orderByDesc(ReferencePriceEditLog::getId);
        List<ReferencePriceEditLog> priceEditLogs = referencePriceEditLogService.getList(wrapper);
        //遍历组装
        for (int i = 0; i < changeRecords.size() - 1; i++) {
            NeedsRequestEditLog editBefore = changeRecords.get(i + 1);
            NeedsRequestEditLog editAfter = changeRecords.get(i);
            List<RequestEditListVO> row = compareChangeRecords(editBefore, editAfter);
            //比较价格链接字段
            List<ReferencePriceEditLog> priceEditLogsBefore = priceEditLogs.stream().filter(p -> editBefore.getId().equals(p.getRequestEditLogId())).collect(Collectors.toList());
            List<ReferencePriceEditLog> priceEditLogsAfter = priceEditLogs.stream().filter(p -> editAfter.getId().equals(p.getRequestEditLogId())).collect(Collectors.toList());
            //遍历
            List<RequestEditListVO> priceRows = new ArrayList<>();
            for (ReferencePriceEditLog editLogAfter : priceEditLogsAfter) {
                Optional<ReferencePriceEditLog> op = priceEditLogsBefore.stream().filter(p -> editLogAfter.getReferencePriceId().equals(p.getReferencePriceId())).findFirst();
                if (op.isPresent()) {
                    ReferencePriceEditLog editLogBefore = op.get();
                    List<RequestEditListVO> priceRowsEach = compareChangeRecords(editLogBefore, editLogAfter);
                    priceRows.addAll(priceRowsEach);
                    editLogAfter.setPriceEditInfoList(priceRowsEach);
                }
            }
            RequestEditInfoVO infoVO = new RequestEditInfoVO();
            if (!row.isEmpty()|| !priceRows.isEmpty()) {
                RequestEditListVO requestEditList = getMdgJsonList(row);
                if (null != requestEditList && StringUtils.isNotBlank(requestEditList.getBeforeValue()) && StringUtils.isNotBlank(requestEditList.getAfterValue())) {
                    getMdgChangeJson(requestEditList);
                }
                //设置修改日期
                infoVO.setEditDate(editAfter.getEditDate());
                //设置 变更类型
                infoVO.setEditType(NeedsRequestEditUserType.fromCode(editAfter.getEditType()).getDesc());
                //设置修改人名字
                infoVO.setEditUserFullName(editAfter.getEditUserFullName());
                infoVO.setRequestEditList(row);
                //添加修改过的定价链接
                Optional<ReferencePriceEditLog> op = priceEditLogsAfter.stream().filter( p -> CollUtil.isNotEmpty(p.getPriceEditInfoList())).findFirst();
                if(op.isPresent()){
                    infoVO.setAuditReferencePrices(priceEditLogsAfter.stream().sorted(Comparator.comparing(ReferencePriceEditLog::getId)).collect(Collectors.toList()));
                }
                list.add(infoVO);
            }
        }
        return list;
    }

    /**
     * 获取变更的mdg特性列表
     *
     * @param row
     * @return
     */
    public static RequestEditListVO getMdgJsonList(List<RequestEditListVO> row) {
        RequestEditListVO requestEditList = null;
        for (RequestEditListVO requestEditListVO : row) {
            if (requestEditListVO.getColumn().equals(COLUMN_MDG_CAT_CODE)) {
                break;
            }
            if (requestEditListVO.getColumn().equals(COLUMN_MDG_CATEGORY_ATTRIBUTIVE_JSON)) {
                requestEditList = requestEditListVO;
            }
        }
        return requestEditList;
    }

    /**
     * 保留变更的mdg特性列表
     *
     * @param requestEditList
     * @return
     */
    public static void getMdgChangeJson(RequestEditListVO requestEditList) {
        List<AttributiveValueMember> memberBefore = JSON.parseArray(requestEditList.getBeforeValue(), AttributiveValueMember.class);
        memberBefore.forEach(before -> {
            if (before.getAttrValue() == null) {
                before.setAttrValue("");
            }
        });
        List<AttributiveValueMember> memberAfter = JSON.parseArray(requestEditList.getAfterValue(), AttributiveValueMember.class);
        memberAfter.forEach(after -> {
            if (after.getAttrValue() == null) {
                after.setAttrValue("");
            }
        });
        Map<String, AttributiveValueMember> beforeMap = memberBefore.stream().collect(Collectors.toMap(AttributiveValueMember::getAttrCode, Function.identity()));
        Map<String, AttributiveValueMember> afterMap = memberAfter.stream().collect(Collectors.toMap(AttributiveValueMember::getAttrCode, Function.identity()));
        Iterator<Map.Entry<String, AttributiveValueMember>> iterator = afterMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, AttributiveValueMember> entry = iterator.next();
            AttributiveValueMember member = beforeMap.get(entry.getKey());
            if (member != null && entry.getValue().getAttrValue().equals(member.getAttrValue())) {
                iterator.remove();
                beforeMap.remove(entry.getKey());
            }
        }
        List<AttributiveValueMember> memberBeforeList = new ArrayList<>(beforeMap.values());
        List<AttributiveValueMember> memberAfterList = new ArrayList<>(afterMap.values());
        requestEditList.setBeforeValue(JSON.toJSONString(memberBeforeList));
        requestEditList.setAfterValue(JSON.toJSONString(memberAfterList));
    }


    /**
     * 使用反射机制比对两条变更记录，找出变更的字段及其前后值
     *
     * @param editBefore 第一条变更记录
     * @param editAfter  第二条变更记录
     * @return 包含变更字段信息的列表，每个元素是一个包含字段名、变更前值、变更后值的数组
     */
    public static <T> List<RequestEditListVO> compareChangeRecords(T editBefore, T editAfter) throws IllegalAccessException {
        List<RequestEditListVO> list = new ArrayList<>();
        // 两个对象有一个null时，结束方法
        if (editBefore == null || editAfter == null) {
            return list;
        }
        // 获取ChangeRecord类的所有字段（包括私有字段）
        Field[] fields = editBefore.getClass().getDeclaredFields();
        for (Field field : fields) {
            ReflectionUtils.makeAccessible(field);
            Object before = field.get(editBefore);
            Object after = field.get(editAfter);
            String fieldDesc = "";
            if (field.isAnnotationPresent(NotCompareField.class)) {
                continue;
            }
            // 获取字段描述
            if (field.isAnnotationPresent(ApiModelProperty.class)) {
                fieldDesc = field.getAnnotation(ApiModelProperty.class).value();
            }
            addList(before, after, field.getName(), fieldDesc, list);
        }
        return list;
    }

    public static void addList(Object before, Object after, String filedName, String fieldDesc, List<RequestEditListVO> list) {
        if (before == null && after == null) {
            return;
        }
        // 处理null和空白字符串的特殊情况判断
        String beforeStr = before != null ? before.toString().trim() : "";
        String afterStr = after != null ? after.toString().trim() : "";
        if (!beforeStr.equals(afterStr)) {
            //组装信息
            RequestEditListVO vo = new RequestEditListVO();
            vo.setName(fieldDesc);
            vo.setColumn(filedName);
            vo.setBeforeValue(beforeStr);
            vo.setAfterValue(afterStr);
            list.add(vo);
        }
    }
}