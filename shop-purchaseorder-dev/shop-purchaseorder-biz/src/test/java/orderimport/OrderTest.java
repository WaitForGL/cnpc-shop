package orderimport;

import cn.hutool.core.codec.Base64;
import com.cnpc.shop.purchaseorder.ShopPurchaseOrderApplication;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.mapper.es.EsPurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.service.PurchaseOrderService;
import com.cnpc.shop.purchaseorder.task.OrderImportTaskService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * @ClassName OrderInfoTest
 * @Description TODO
 * @Author liu2Yuan
 * @Date 2025/4/11 14:50
 */
@AutoConfigureMockMvc
@SpringBootTest(classes = {ShopPurchaseOrderApplication.class})
@RequiredArgsConstructor
public class OrderTest {

    /**
     * Spring MVC 测试支持的主要入口点
     */
    private MockMvc mockMvc;

    /**
     * web应用上下文
     */
    @Autowired
    private WebApplicationContext applicationContext;

    /**
     * 表示应在当前类中的每个@Test方法之前执行
     */
    @BeforeEach
    public void setUp() {
        //初始化,从应用上下文中构建MockMvc
        this.mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @Autowired
    private EsPurchaseOrderMapper esPurchaseOrderMapper;

    //物采平台
    private final String fileUrlBiddingPrefix = "/admin/sys-file/shop-devops/";
    private final String fileUrlBiddingSuffix = "-招采2.0第三方订单全量.xlsx";
    //云梦泽
    private final String fileUrlCloudPrefix = "/admin/sys-file/shop-devops/";
    private final String fileUrlCloudSuffix = "-云梦泽第三方订单全量.xlsx";

    //物采平台
    private final String fileUrlBidding = "/admin/sys-file/shop-devops/20250420-招采2.0第三方订单全量.xlsx";
    //云梦泽平台
    private final String fileUrlCloud = "/admin/sys-file/shop-devops/20250420-云梦泽第三方订单全量.xlsx";

    /**
     * 保存订单信息
     */
    @Test
    @SneakyThrows
//    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void testSavePurchaseOrder(){
//        purchaseOrderService.importThirdPartyOrder(fileUrlBidding);
        purchaseOrderService.importThirdPartyOrder("wc","/admin/sys-file/shop-devops/物资采购订单示例.xlsx");
    }

    /**
     * 清空索引
     */
    @Test
    @SneakyThrows
    public void testClearEsIndex(){
        esPurchaseOrderMapper.delete(EsWrappers.lambdaQuery(EsPurchaseOrder.class));
    }

    /**
     * 创建索引
     */
    @Test
    @SneakyThrows
    public void testCreateEsIndex(){
        esPurchaseOrderMapper.createIndex();
    }

    /**
     * 查询结果
     */
    @Test
    @SneakyThrows
    public void testEsQuery(){
        long count = esPurchaseOrderMapper.selectCount(EsWrappers.lambdaQuery(EsPurchaseOrder.class)
                .isNotNull(EsPurchaseOrder::getProcurementResultNumber)
        );
        System.out.println(String.format("查询结果条数：%s",count));
    }

    @Test
    @SneakyThrows
    public void testPrintln(){
        System.out.println(String.format("base64加密结果：%s", Base64.encode("amb-yaml.txt")));
//        System.out.println(thirdPartyOrderService.getCookie());
        purchaseOrderService.clearFile("/admin/sys-file/shop-devops/20250417-招采2.0第三方订单全量.xlsx");
        purchaseOrderService.clearFile("/admin/sys-file/shop-devops/20250417-云梦泽第三方订单全量.xlsx");
    }


}