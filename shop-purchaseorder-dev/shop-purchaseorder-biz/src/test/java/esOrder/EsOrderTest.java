package esOrder;

import cn.hutool.core.codec.Base64;
import com.cnpc.shop.purchaseorder.ShopPurchaseOrderApplication;
import com.cnpc.shop.purchaseorder.entity.EsOverduePurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.EsOverduePurchaseOrderBak;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.mapper.es.EsOverduePurchaseOrderBakMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsOverduePurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsPurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.service.PurchaseOrderService;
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

import java.time.LocalDate;
import java.util.List;

/**
 * @ClassName OrderInfoTest
 * @Description TODO
 * @Author liu2Yuan
 * @Date 2025/4/11 14:50
 */
@AutoConfigureMockMvc
@SpringBootTest(classes = {ShopPurchaseOrderApplication.class})
@RequiredArgsConstructor
public class EsOrderTest {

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
    private EsOverduePurchaseOrderBakMapper esOverduePurchaseOrderBakMapper;

    @Autowired
    private EsOverduePurchaseOrderMapper esOverduePurchaseOrderMapper;

    @Autowired
    private EsPurchaseOrderMapper esPurchaseOrderMapper;

    @Test
    @SneakyThrows
    public void testCreateIndex() {
//        esOverduePurchaseOrderBakMapper.createIndex();
//        esOverduePurchaseOrderMapper.createIndex();
//        esPurchaseOrderMapper.createIndex();
        List<EsOverduePurchaseOrder> orders = esOverduePurchaseOrderMapper.selectList(EsWrappers.lambdaQuery(EsOverduePurchaseOrder.class)
                .in(EsOverduePurchaseOrder::getId, "EC10019031_10", "EC10019017_10")
        );
        orders.forEach(esOverduePurchaseOrder -> {esOverduePurchaseOrder.setDeliveryDate(LocalDate.now().minusDays(0));});
        esOverduePurchaseOrderMapper.insertBatch(orders);
    }
}