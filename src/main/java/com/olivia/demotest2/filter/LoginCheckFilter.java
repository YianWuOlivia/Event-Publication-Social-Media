package com.olivia.demotest2.filter;

import com.olivia.demotest2.common.BaseContext;
import com.olivia.demotest2.utils.JwtTokenProvider;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.IOException;

@Slf4j
@WebFilter(urlPatterns = "/*")
public class LoginCheckFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String url = req.getRequestURI();
        log.info("Request url:{}", url);

        if (url.contains("login") || url.contains("register") || url.contains("verifyCode") || url.contains("sendCode") ||
                url.contains("doc.html") || url.contains("webjars") || url.contains("swagger-ui") || url.contains("swagger-resources") || url.contains("v3/api-docs") || url.contains("favicon.ico")|| url.contains("service-worker.js")) {
            log.info("Login request, 放行!");
            chain.doFilter(request,response);
            return;
        }

        String jwt = req.getHeader("token");

        if(!StringUtils.hasLength(jwt)){
            log.info("token为空，未登录!");
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("JWT token is missing or invalid!");
            return;
        }

        JwtTokenProvider jwtTokenProvider = new JwtTokenProvider();
        Boolean valid = jwtTokenProvider.isTokenValid(jwt);
        if(!valid){
            log.info("token解析失败，未登录!");
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("JWT token is missing or invalid!");
            return;
        }
        BaseContext.setCurrentId(jwtTokenProvider.getUserIdFromToken(jwt));
        log.info("token is valid, 放行！");
        chain.doFilter(request,response);
    }
}
