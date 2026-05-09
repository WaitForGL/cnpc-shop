import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.mdgcode.ShopMdgcodeApplication;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.constant.MqConstant;
import com.cnpc.shop.mdgcode.entity.Attributive;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.mdgcode.service.AttributiveService;
import com.cnpc.shop.mdgcode.service.AttributiveValueService;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import javax.cache.Cache;
import javax.cache.CacheManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liu2Yuan
 * @date 2025/6/23 14:29
 * @description: mdg测试类
 */
@AutoConfigureMockMvc
@SpringBootTest(classes = {ShopMdgcodeApplication.class})
public class MdgCodeTest {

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
    private AttributiveService attributiveService;

    @Autowired
    private AttributiveValueService attributiveValueService;

    @Test
    @SneakyThrows
    void testClearCache() {
        //清除mdg缓存
        attributiveService.clearAllMdgCodeDetailsCache();
    }

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    @SneakyThrows
    void testAttrValueStop() {
        //筛选停用特征值
        List<AttributiveValue> deprecatedList = attributiveValueService.list(Wrappers.<AttributiveValue>lambdaQuery()
                .in(AttributiveValue::getAttrValue, "A18040401-02-0000020","A18040401-02-0000090")
        );
        if(CollUtil.isNotEmpty(deprecatedList)){
            //将停用特性值发送至消息
            rabbitTemplate.convertAndSend(MqConstant.MDG_EXCHANGE,MqConstant.STOP_ROUTING_KEY, JSON.toJSONString(deprecatedList));
        }
    }
}
