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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * @author wuzhenyong
 * ClassName:SysDeptControllerTest.java
 * date:2022-09-13 13:46
 * Description:
 */
@SpringBootTest
class SysDeptControllerTest {
    private MockMvc mvc;

    @Autowired
    private WebApplicationContext applicationContext; // 注入WebApplicationContext

    @BeforeEach
    public void setUp() {
        this.mvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin",password = "test@123456QQ")
    public void should_success_when_not_name_given_query() {
        MvcResult mvcResult = mvc.perform(get("/dept/organizationStructureTree").with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
        System.out.println(r);

    }

    @Test
    @SneakyThrows
    @WithMockOAuth2User(username = "admin",password = "test@123456QQ")
    public void should_success_when_name_given_query() {
        MvcResult mvcResult = mvc.perform(get("/dept/organizationStructureTree").queryParam("deptName", "公司领导").with(token())).andExpect(status().isOk()).andReturn();
        String body = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);
        //序列化json
        R r = JSONUtil.toBean(body, R.class);
        Assertions.assertEquals(CommonConstants.SUCCESS, r.getCode());
        System.out.println(r);

    }
}