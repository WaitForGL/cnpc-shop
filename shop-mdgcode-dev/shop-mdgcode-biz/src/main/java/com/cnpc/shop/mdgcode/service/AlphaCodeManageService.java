package com.cnpc.shop.mdgcode.service;

import com.cnpc.shop.mdgcode.vo.alphacode.AlphaCodeImport;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/7/1 10:28
 * @description: A码管理业务
 */
public interface AlphaCodeManageService {

    /**
     * 导入rpa维护的A码数据
     * @param fileUrl 流
     */
    void importAlphaCodeRpa(String fileUrl);

    /**
     * 新增编辑A码信息
     * @param importList  导入列表
     * @return boolean
     */
    Boolean saveAlphaCodeRpa(List<AlphaCodeImport> importList);

    /**
     * A码冻结状态处理
     */
    void frozenStateHandler();
}
