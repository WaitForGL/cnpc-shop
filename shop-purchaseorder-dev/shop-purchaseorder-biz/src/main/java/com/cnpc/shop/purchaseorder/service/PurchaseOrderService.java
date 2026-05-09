package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.dto.orderimport.PurchaseOrderImport;
import com.cnpc.shop.purchaseorder.entity.OfflineDownloadTask;
import com.cnpc.shop.purchaseorder.query.OrderTimeoutWarningPageQuery;
import com.cnpc.shop.purchaseorder.query.OverdueOrderQuery;
import com.cnpc.shop.purchaseorder.query.PurchaseOrderListQuery;
import com.cnpc.shop.purchaseorder.query.PurchaseOrderPageQuery;
import com.cnpc.shop.purchaseorder.vo.EsPurchaseOrderVO;
import com.cnpc.shop.purchaseorder.vo.OverdueStatisticVO;
import org.dromara.easyes.core.biz.SAPageInfo;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 *
 *
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
public interface PurchaseOrderService {

    /**
     * 订单excel导入
     * @param fileUrl 文件地址
     */
    void importThirdPartyOrder(String dataSource,String fileUrl);

    String getCookie();

    /**
     * 清空文件
     * @param fileUrl 文件地址
     * @return boolean
     */
    boolean clearFile(String fileUrl);

    /**
     * 保存、更新订单数据
     * @param importList 订单列表
     * @return boolean
     */
    boolean saveData(String dataSource, List<PurchaseOrderImport> importList);

    /**
     * 分页查询
     * @param query 查询条件
     * @return page
     */
    SAPageInfo<EsPurchaseOrder> getEsPurchaseOrderPage(PurchaseOrderPageQuery query);

    /**
     * 订单总数
     * @param query q
     * @return int
     */
    Integer getEsOrderCount(PurchaseOrderPageQuery query);

    /**
     * 导出三方商品信息
     * @param query 查询条件
     * @return list
     */
    List<PurchaseOrderImport> exportExcelList(PurchaseOrderPageQuery query);

    /**
     * 索引创建
     * @return boolean
     */
    Boolean createPurchaseOrderIndex();

    /**
     * 获取订单列表
     * @param query 搜索条件
     * @return 订单列表
     */
    List<EsPurchaseOrder> getOrderList(PurchaseOrderListQuery query);

    /**
     * 用id列表获取订单列表
     * @param idList id列表
     * @return List<EsPurchaseOrder>
     */
    List<EsPurchaseOrder> getOrderListByIds(List<String> idList);

    /**
     * 采购用户统计
     * @param query  查询条件
     * @return list
     */
    OverdueStatisticVO getOverdueOrderGroupByUser(OverdueOrderQuery query);

    /**
     * 供应商统计
     * @param query  查询条件
     * @return list
     */
    OverdueStatisticVO getOverdueOrderGroupBySupplier(OverdueOrderQuery query);

    /**
     * 集团超时订单统计
     * @param query 查询条件
     * @return list
     */
    OverdueStatisticVO getOverdueOrderGroupCenter(OverdueOrderQuery query);

    /**
     * 超时订单-分页查询
     * @param query 查询条件
     * @return page
     */
    SAPageInfo<EsPurchaseOrder> getEsOverdueOrderPage(OverdueOrderQuery query);

    /**
     * 超时订单预警分页查询
     * @param query 查询条件
     * @return page
     */
    SAPageInfo<EsPurchaseOrder> getTimeoutWarningOrderPage(OrderTimeoutWarningPageQuery query);

    /**
     * 超时订单预警-订单总数
     * @param query q
     * @return int
     */
    Integer getTimeoutWarningOrderCount(OrderTimeoutWarningPageQuery query);

    void export(OrderTimeoutWarningPageQuery query, HttpServletRequest req, HttpServletResponse resp);

    List<EsPurchaseOrderVO> queryOrderCount(PurchaseOrderPageQuery query);

    /**
     * 生成订单excel
     * @param query
     */
    void generateOrderExcel(PurchaseOrderPageQuery query) throws IOException;

    Page<OfflineDownloadTask> queryDownloadTask(Page<OfflineDownloadTask> page);
}
