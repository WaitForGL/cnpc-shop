package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.standardcommodity.dto.EquipmentApprovedDTO;
import com.cnpc.shop.standardcommodity.query.EquipmentApprovedQuery;
import com.cnpc.shop.standardcommodity.vo.EquipmentApprovedExportVO;
import com.cnpc.shop.standardcommodity.vo.EquipmentApprovedVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author gongzhenhuan
 */
public interface EquipmentApprovedService {

    /**
     * 分页查询
     * @param page 分页参数
     * @param equipmentApprovedQuery 查询条件
     * @return 分页对象
     */
    IPage<EquipmentApprovedVO> pageList(Page<EquipmentApprovedVO> page, EquipmentApprovedQuery equipmentApprovedQuery);

    /**
     * 批量通过
     * @param equipmentApprovedDTO 数据对象
     * @return 成功标识
     */
    Boolean approveBatch(EquipmentApprovedDTO equipmentApprovedDTO);

    /**
     * 导出
     * @param query 查询条件
     * @param resp response
     */
    void export(EquipmentApprovedQuery query, HttpServletResponse resp);

    /**
     * 导入
     * @param list 导入列表
     * @return 成功标识
     */
    Boolean importFile(List<EquipmentApprovedExportVO> list);
}
