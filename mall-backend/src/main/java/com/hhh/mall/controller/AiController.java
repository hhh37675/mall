package com.hhh.mall.controller;

import com.hhh.mall.common.Result;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * AI 智能客服控制器
 * 集成 DeepSeek AI 接口，为用户提供在线客服咨询服务
 */
@RestController
@RequestMapping("/ai")
@CrossOrigin
public class AiController {

    private static final String API_KEY = "";

    private static final String API_URL = "https://api.deepseek.com/chat/completions";

    /**
     * AI 聊天接口
     * 接收用户消息并调用 DeepSeek AI 接口生成回复
     * @param request 请求体，包含 message 字段为用户输入的消息
     * @return Result<String> 包含 AI 回复内容的返回结果
     */
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, String> request) {
        String userMessage = request.get("message");
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return Result.error("消息不能为空");
        }

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(API_KEY);

        Map<String, Object> body = new HashMap<>();
        body.put("model", "deepseek-chat");

        List<Map<String, String>> messages = new ArrayList<>();

        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", "你是一个在线商城的 AI 智能客服。请用友好、专业的语气回答用户关于购物、商品推荐等问题。回答尽量简短精炼。");

        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);

        messages.add(systemMsg);
        messages.add(userMsg);
        body.put("messages", messages);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(API_URL, entity, Map.class);
            Map<String, Object> resBody = response.getBody();

            if (resBody != null && resBody.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) resBody.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) firstChoice.get("message");
                    String replyText = (String) message.get("content");
                    return Result.success(replyText);
                }
            }
            return Result.error("AI 服务未返回有效内容");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("调用 AI 失败，请检查网络或 API_KEY");
        }
    }
}