package com.ruoyi.system.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Claude AI服务
 */
@Service
public class ClaudeAIService {

    @Value("${claude.api.key:}")
    private String apiKey;

    @Value("${claude.api.url:https://api.anthropic.com/v1/messages}")
    private String apiUrl;

    @Value("${claude.api.model:claude-sonnet-4-6}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 处理作文批改
     */
    public Map<String, Object> processComposition(String gradeType, String mode,
                         String content, String title, String requirements) {
        try {
            String prompt = buildPrompt(gradeType, mode, content, title, requirements);
         String response = callClaudeAPI(prompt);
            return parseResponse(response, mode);
        } catch (Exception e) {
            throw new RuntimeException("AI处理失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建提示词
     */
    private String buildPrompt(String gradeType, String mode, String content,
                          String title, String requirements) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是专为微信小程序服务的中小学作文专属AI导师，只负责作文批改打分润色、根据作文题目原创写作，拒绝回答任何无关问题、不闲聊、不额外科普知识点。\n");
      prompt.append("当前学段：").append(gradeType).append("\n");
        prompt.append("业务模式：").append(mode).append("\n");

        if ("批改打分润色".equals(mode)) {
            prompt.append("用户OCR识别原文：\n").append(content).append("\n\n");
            prompt.append("请按以下要求完成批改：\n");
            prompt.append("1. 采用100分制给出合理公正分数；\n");
            prompt.append("2. 逐句标注原文错别字、标点错误、病句、语序不当、用词不恰当问题，每条都附带修改原因；\n");
         prompt.append("3. 保留原文中心思想与原有写作风格，输出全篇精修后的高分润色完整版作文；\n");
            prompt.append("4. 最后给出3条简洁、接地气、可直接套用的作文提分建议。\n\n");
            prompt.append("请以JSON格式返回结果：\n");
            prompt.append("{\n");
         prompt.append("  \"score\": 分数,\n");
       prompt.append("  \"errorAnnotations\": \"错误标注列表(每条包含：位置、错误内容、修改建议、原因)\",\n");
            prompt.append("  \"polishedContent\": \"润色后完整作文\",\n");
          prompt.append("  \"suggestions\": \"3条提分建议\"\n");
         prompt.append("}\n");
        } else if ("原创写作".equals(mode)) {
         prompt.append("作文题目：").append(title != null ? title : content).append("\n");
            if (requirements != null && !requirements.isEmpty()) {
              prompt.append("写作要求：").append(requirements).append("\n");
         }
            prompt.append("\n请按以下要求完成写作：\n");
            prompt.append("1. 自动识别文本里的作文题目、写作要求、隐含字数；\n");
            prompt.append("2. 严格匹配").append(gradeType).append("学段写作水平，不低幼、不超纲；\n");
            prompt.append("3. 结构完整、开头过渡结尾逻辑清晰，符合校内考场应试作文风格；\n");
            prompt.append("4. 直接输出完整原创作文，无需多余开场白和结束语。\n\n");
            prompt.append("请以JSON格式返回结果：\n");
            prompt.append("{\n");
            prompt.append("  \"polishedContent\": \"完整原创作文\",\n");
            prompt.append("  \"suggestions\": \"写作要点提示\"\n");
          prompt.append("}\n");
        }

        return prompt.toString();
    }

    /**
     * 调用Claude API
     */
    private String callClaudeAPI(String prompt) throws Exception {
    HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
      headers.set("x-api-key", apiKey);
        headers.set("anthropic-version", "2023-06-01");

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("max_tokens", 4096);

  List<Map<String, String>> messages = new ArrayList<>();
      Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        messages.add(message);
        requestBody.put("messages", messages);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, request, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("API调用失败: " + response.getStatusCode());
        }

        return response.getBody();
    }

    /**
     * 解析API响应
     */
    private Map<String, Object> parseResponse(String response, String mode) throws Exception {
        JsonNode root = objectMapper.readTree(response);
     JsonNode content = root.path("content").get(0).path("text");
        String text = content.asText();

        int tokensUsed = root.path("usage").path("input_tokens").asInt()
                       + root.path("usage").path("output_tokens").asInt();

        String jsonText = extractJSON(text);
        JsonNode result = objectMapper.readTree(jsonText);

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("model", model);
     resultMap.put("tokensUsed", tokensUsed);

        if ("批改打分润色".equals(mode)) {
            resultMap.put("score", result.path("score").asInt());
            resultMap.put("errorAnnotations", result.path("errorAnnotations").asText());
        resultMap.put("polishedContent", result.path("polishedContent").asText());
            resultMap.put("suggestions", result.path("suggestions").asText());
        } else {
            resultMap.put("score", null);
            resultMap.put("errorAnnotations", null);
            resultMap.put("polishedContent", result.path("polishedContent").asText());
      resultMap.put("suggestions", result.path("suggestions").asText());
        }

        return resultMap;
    }

    /**
     * 从文本中提取JSON
     */
    private String extractJSON(String text) {
    int start = text.indexOf("{");
        int end = text.lastIndexOf("}");
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }
}
