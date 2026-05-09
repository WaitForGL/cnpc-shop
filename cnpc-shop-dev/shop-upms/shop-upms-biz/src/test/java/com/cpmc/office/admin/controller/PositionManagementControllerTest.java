package com.cnpc.shop.admin.controller;

import cn.hutool.json.JSONUtil;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.test.annotation.WithMockOAuth2User;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;

import static com.cnpc.shop.test.kit.OAuthKit.token;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author shichaochao
 * ClassName:PositionManagementControllerTest.java
 * date:2022-12-06 19:49
 * Description: 职位管理单元测试
 */
@SpringBootTest
public class PositionManagementControllerTest {
    /**
     * mvc
     */
    private MockMvc mvc;

    /**
     * 上下文
     */
    @Autowired
    private WebApplicationContext applicationContext;

    /**
     * 构建mock环境
     */
    @BeforeEach
    public void setUp() {
        this.mvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_given_save() {
        MvcResult mvcResult = mvc.perform(post("/positionManagement")
                .param("postName", "测试职位名称")
                .param("level", "1")
                .param("postDetails", "测试描述")
                .param("postIdentification", "0")
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println(body);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_given_update() {
        MvcResult mvcResult = mvc.perform(put("/positionManagement")
                .param("id", "1600096055263383553")
                .param("postName", "测试职位名称1111")
                .param("level", "1")
                .param("postDetails", "测试描述")
                .param("postIdentification", "0")
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println(body);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_given_delete() {
        MvcResult mvcResult = mvc.perform(delete("/positionManagement/1600096055263383553")
                .with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println(body);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    public void should_success_when_full_name_given_page() {
        MvcResult mvcResult = mvc.perform(get("/positionManagement/page")
//                .queryParam("postCode", "2212060100")
//                .queryParam("postName", "测试")
//                .queryParam("level", "1")
                .queryParam("size", "10")
                .queryParam("current", "1").with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        System.out.println(body);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
    }
}