package com.example.echo.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Order(1)
public class PerformanceFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceFilter.class);
    private static final String START_TIME_ATTR = "startTime";

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper((HttpServletResponse) response);

        // 记录开始时间（如果拦截器没有记录）
        if (httpRequest.getAttribute(START_TIME_ATTR) == null) {
            httpRequest.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        }

        try {
            // 继续处理请求
            chain.doFilter(request, responseWrapper);

            // 计算耗时
            Long startTime = (Long) httpRequest.getAttribute(START_TIME_ATTR);
            long duration = System.currentTimeMillis() - startTime;

            // 获取响应内容
            byte[] content = responseWrapper.getContentAsByteArray();

            if (content.length > 0) {
                // 解析响应 JSON
                String responseBody = new String(content, "UTF-8");

                try {
                    // 尝试解析为 JSON 并添加耗时字段
                    Map<String, Object> responseData = objectMapper.readValue(responseBody, Map.class);
                    responseData.put("duration", duration + "ms");

                    // 修改后的响应
                    String modifiedResponse = objectMapper.writeValueAsString(responseData);

                    // 设置响应长度
                    response.setContentLength(modifiedResponse.getBytes("UTF-8").length);

                    // 写入修改后的响应
                    response.getWriter().write(modifiedResponse);
                    response.getWriter().flush();

                    logger.debug("Request to {} took {}ms", httpRequest.getRequestURI(), duration);
                } catch (Exception e) {
                    // 如果解析失败，直接写入原始响应
                    response.getWriter().write(responseBody);
                    logger.warn("Failed to parse response as JSON, writing original response");
                }
            } else {
                // 如果没有内容，直接提交响应
                responseWrapper.copyBodyToResponse();
            }

        } finally {
            // 确保响应被刷新
            response.flushBuffer();
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void destroy() {
    }
}
