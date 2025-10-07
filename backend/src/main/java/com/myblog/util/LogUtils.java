package com.myblog.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class LogUtils {
    private final ObjectMapper objectMapper;

    public LogUtils(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void logError(Exception ex, HttpServletRequest request) {
        try {
            Map<String, Object> errorDetails = new HashMap<>();
            errorDetails.put("error", ex.getClass().getName());
            errorDetails.put("message", ex.getMessage());
            errorDetails.put("path", request.getRequestURI());
            errorDetails.put("method", request.getMethod());
            errorDetails.put("remoteAddr", request.getRemoteAddr());
            errorDetails.put("userAgent", request.getHeader("User-Agent"));
            errorDetails.put("timestamp", System.currentTimeMillis());

            // 添加请求参数
            Map<String, String[]> parameters = request.getParameterMap();
            if (!parameters.isEmpty()) {
                errorDetails.put("parameters", parameters);
            }

            // 添加堆栈跟踪
            StringBuilder stackTrace = new StringBuilder();
            for (StackTraceElement element : ex.getStackTrace()) {
                stackTrace.append(element.toString()).append("\n");
            }
            errorDetails.put("stackTrace", stackTrace.toString());

            // 转换为JSON并记录
            String errorJson = objectMapper.writeValueAsString(errorDetails);
            log.error("Exception details: {}", errorJson);
        } catch (Exception e) {
            log.error("Error while logging exception", e);
        }
    }

    public void logSecurityEvent(String event, String username, HttpServletRequest request) {
        try {
            Map<String, Object> securityDetails = new HashMap<>();
            securityDetails.put("event", event);
            securityDetails.put("username", username);
            securityDetails.put("path", request.getRequestURI());
            securityDetails.put("method", request.getMethod());
            securityDetails.put("remoteAddr", request.getRemoteAddr());
            securityDetails.put("userAgent", request.getHeader("User-Agent"));
            securityDetails.put("timestamp", System.currentTimeMillis());

            String securityJson = objectMapper.writeValueAsString(securityDetails);
            log.info("Security event: {}", securityJson);
        } catch (Exception e) {
            log.error("Error while logging security event", e);
        }
    }

    public void logOperation(String operation, String username, String details) {
        try {
            Map<String, Object> operationDetails = new HashMap<>();
            operationDetails.put("operation", operation);
            operationDetails.put("username", username);
            operationDetails.put("details", details);
            operationDetails.put("timestamp", System.currentTimeMillis());

            String operationJson = objectMapper.writeValueAsString(operationDetails);
            log.info("Operation: {}", operationJson);
        } catch (Exception e) {
            log.error("Error while logging operation", e);
        }
    }
}