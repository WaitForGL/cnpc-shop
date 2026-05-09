package com.cnpc.shop.gateway.filter;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * @author office
 * @date 2024/11/13 swagger文档生产环境安全防护
 * <p>
 * 参考 ModifyRequestBodyGatewayFilterFactory 实现
 */
@Component
public class PathRestrictionFilter implements WebFilter {

    /**
     * 生产环境过滤swagger资源(仅生产环境使用)
     * @param exchange      包含了当前HTTP请求和响应的详细信息
     * @param chain         过滤器链
     * @return              校验通过继续执行过滤器链
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        // 提取请求路径
        String path = exchange.getRequest().getURI().getPath();

        // 使用Collections.unmodifiableSet创建一个不可变的Set
        Set<String> forbiddenPaths = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
                "/swagger-resources/**",
                "/v2/api-docs/**",
                "/swagger-ui/**"
        )));

        // 使用AntPathMatcher来判断路径是否匹配（支持通配符）
        AntPathMatcher matcher = new AntPathMatcher();
        boolean isForbidden = forbiddenPaths.stream()
                .anyMatch(pattern -> matcher.match(pattern, path));

        if (isForbidden) {
            // 禁止访问时返回错误响应（可以使用更具体的异常类型或状态码）
            return Mono.error(new ResponseStatusException(HttpStatus.FORBIDDEN, "禁止访问Swagger资源"));
        }

        // 继续过滤器链
        return chain.filter(exchange);
    }
}