package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.service.AiConsultationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class AiConsultationController {

    @Autowired
    private AiConsultationService aiConsultationService;

    @PostMapping("/consult")
    public Result<Map<String, String>> aiConsult(@RequestBody Map<String, Object> params) {
        try {
            String message = (String) params.get("message");
            if (message == null || message.trim().isEmpty()) {
                return Result.error("消息不能为空");
            }

            List<Map<String, String>> history = null;
            if (params.get("history") instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, String>> tempHistory = (List<Map<String, String>>) params.get("history");
                history = tempHistory;
            }

            String response = aiConsultationService.getAiResponse(message, history);
            return Result.success(Map.of("content", response));
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("AI服务调用失败: " + e.getMessage());
        }
    }

    @GetMapping("/models")
    public Result<List<String>> getAvailableModels() {
        try {
            List<String> models = aiConsultationService.getAvailableModels();
            return Result.success(models);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/config")
    public Result<Map<String, Object>> getAiConfig() {
        try {
            Map<String, Object> config = aiConsultationService.getAiConfig();
            return Result.success(config);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/config")
    public Result<?> updateAiConfig(@RequestBody Map<String, Object> config) {
        try {
            aiConsultationService.updateAiConfig(config);
            return Result.success("配置更新成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/test")
    public Result<String> testAiConnection() {
        try {
            String response = aiConsultationService.testConnection();
            return Result.success(response);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("连接测试失败: " + e.getMessage());
        }
    }
}
