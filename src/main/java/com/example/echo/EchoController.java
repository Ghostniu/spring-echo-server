package com.example.echo;

import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/echo")
public class EchoController {

    /**
     * 处理 GET 请求
     */
    @GetMapping
    public Map<String, Object> echoGet(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        response.put("method", "GET");
        response.put("url", request.getRequestURL().toString());
        response.put("uri", request.getRequestURI());
        response.put("queryString", request.getQueryString());
        response.put("parameters", getParameters(request));
        response.put("headers", getHeaders(request));
        return response;
    }

    /**
     * 处理 GET 请求（带路径参数）
     */
    @GetMapping("/{path}")
    public Map<String, Object> echoGetWithPath(@PathVariable String path, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        response.put("method", "GET");
        response.put("url", request.getRequestURL().toString());
        response.put("uri", request.getRequestURI());
        response.put("pathVariable", path);
        response.put("queryString", request.getQueryString());
        response.put("parameters", getParameters(request));
        response.put("headers", getHeaders(request));
        return response;
    }

    /**
     * 处理 POST 请求
     */
    @PostMapping
    public Map<String, Object> echoPost(@RequestBody(required = false) Map<String, Object> body, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        response.put("method", "POST");
        response.put("url", request.getRequestURL().toString());
        response.put("uri", request.getRequestURI());
        response.put("queryString", request.getQueryString());
        response.put("parameters", getParameters(request));
        response.put("headers", getHeaders(request));
        response.put("body", body);
        return response;
    }

    /**
     * 处理 POST 请求（带路径参数）
     */
    @PostMapping("/{path}")
    public Map<String, Object> echoPostWithPath(@PathVariable String path,
                                                @RequestBody(required = false) Map<String, Object> body,
                                                HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        response.put("method", "POST");
        response.put("url", request.getRequestURL().toString());
        response.put("uri", request.getRequestURI());
        response.put("pathVariable", path);
        response.put("queryString", request.getQueryString());
        response.put("parameters", getParameters(request));
        response.put("headers", getHeaders(request));
        response.put("body", body);
        return response;
    }

    /**
     * 处理 PUT 请求
     */
    @PutMapping
    public Map<String, Object> echoPut(@RequestBody(required = false) Map<String, Object> body, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        response.put("method", "PUT");
        response.put("url", request.getRequestURL().toString());
        response.put("uri", request.getRequestURI());
        response.put("queryString", request.getQueryString());
        response.put("parameters", getParameters(request));
        response.put("headers", getHeaders(request));
        response.put("body", body);
        return response;
    }

    /**
     * 处理 PUT 请求（带路径参数）
     */
    @PutMapping("/{path}")
    public Map<String, Object> echoPutWithPath(@PathVariable String path,
                                               @RequestBody(required = false) Map<String, Object> body,
                                               HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        response.put("method", "PUT");
        response.put("url", request.getRequestURL().toString());
        response.put("uri", request.getRequestURI());
        response.put("pathVariable", path);
        response.put("queryString", request.getQueryString());
        response.put("parameters", getParameters(request));
        response.put("headers", getHeaders(request));
        response.put("body", body);
        return response;
    }

    /**
     * 处理 DELETE 请求
     */
    @DeleteMapping
    public Map<String, Object> echoDelete(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        response.put("method", "DELETE");
        response.put("url", request.getRequestURL().toString());
        response.put("uri", request.getRequestURI());
        response.put("queryString", request.getQueryString());
        response.put("parameters", getParameters(request));
        response.put("headers", getHeaders(request));
        return response;
    }

    /**
     * 处理 DELETE 请求（带路径参数）
     */
    @DeleteMapping("/{path}")
    public Map<String, Object> echoDeleteWithPath(@PathVariable String path, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        response.put("method", "DELETE");
        response.put("url", request.getRequestURL().toString());
        response.put("uri", request.getRequestURI());
        response.put("pathVariable", path);
        response.put("queryString", request.getQueryString());
        response.put("parameters", getParameters(request));
        response.put("headers", getHeaders(request));
        return response;
    }

    /**
     * 获取所有请求头
     */
    private Map<String, String> getHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        java.util.Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            headers.put(headerName, request.getHeader(headerName));
        }
        return headers;
    }

    /**
     * 获取所有请求参数
     */
    private Map<String, String[]> getParameters(HttpServletRequest request) {
        Map<String, String[]> parameters = new HashMap<>();
        request.getParameterMap().forEach((key, value) -> {
            parameters.put(key, value);
        });
        return parameters;
    }
}
