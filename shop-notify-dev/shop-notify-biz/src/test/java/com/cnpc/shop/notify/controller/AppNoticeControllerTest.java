package com.cnpc.shop.notify.controller;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.cnpc.shop.notify.ShopNotifyApplication;
import com.cnpc.shop.test.annotation.WithMockOAuth2User;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;

import static com.cnpc.shop.test.kit.OAuthKit.token;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @Author Created By JingWen.Zhang
 * @Description
 * @Date Created in 2022/9/28 9:14
 * @Modified By
 */
@AutoConfigureMockMvc
@SpringBootTest(classes = ShopNotifyApplication.class)
public class AppNoticeControllerTest {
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
    /**
     * 公告列表测试
     */
    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_list_given_query() {
        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/appNotice/appNoticeList")
                        .with(token()))
                .andExpect(status().isOk()).andReturn();
        JSONObject jsonObject = JSONUtil.parseObj(mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8));
        System.out.println(jsonObject.toStringPretty());
    }

    /**
     * 详情测试
     */
    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_info_given_query() {
        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/notice/getNoticeInfo/1574927424565927938")
                        .with(token()))
                .andExpect(status().isOk()).andReturn();
        JSONObject jsonObject = JSONUtil.parseObj(mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8));
        System.out.println(jsonObject.toStringPretty());
    }

}
