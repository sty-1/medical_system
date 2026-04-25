package com.ez.medical.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiConsultationService {

    @Value("${ai.provider:openai}")
    private String provider;

    @Value("${ai.api-key:}")
    private String apiKey;

    @Value("${ai.api-url:}")
    private String apiUrl;

    @Value("${ai.model:gpt-3.5-turbo}")
    private String model;

    @Value("${ai.temperature:0.7}")
    private Double temperature;

    @Value("${ai.max-tokens:1000}")
    private Integer maxTokens;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String MEDICAL_SYSTEM_PROMPT = "您是一位专业的AI医疗助手，请遵循以下原则：\n" +
            "1. 只提供健康咨询和疾病预防建议，不提供具体诊断\n" +
            "2. 建议用户前往正规医疗机构进行详细检查\n" +
            "3. 对于紧急症状（如胸痛、呼吸困难、严重出血等），立即建议就医\n" +
            "4. 不提供具体用药建议，不开具处方\n" +
            "5. 回答要专业、友好、通俗易懂\n" +
            "6. 如果不确定某问题，请明确告知用户咨询专业医生";

    public String getAiResponse(String message, List<Map<String, String>> history) throws Exception {
        List<Map<String, String>> messages = new ArrayList<>();

        messages.add(Map.of("role", "system", "content", MEDICAL_SYSTEM_PROMPT));

        if (history != null && !history.isEmpty()) {
            for (Map<String, String> hist : history) {
                String role = hist.get("role");
                String content = hist.get("content");
                if (role != null && content != null) {
                    messages.add(Map.of("role", role, "content", content));
                }
            }
        }

        messages.add(Map.of("role", "user", "content", message));

        return callAiApi(messages);
    }

    private String callAiApi(List<Map<String, String>> messages) throws Exception {
        switch (provider.toLowerCase()) {
            case "openai":
                return callOpenAiApi(messages);
            case "azure":
                return callAzureApi(messages);
            case "anthropic":
                return callAnthropicApi(messages);
            case "qwen":
                return callXunFeiQwenApi(messages);
            case "qianwen":
                return callQianWenApi(messages);
            case "xunfei":
            case "spark":
                return callXunFeiApi(messages);
            case "ernie":
                return callErnieApi(messages);
            case "zhipu":
                return callZhipuApi(messages);
            default:
                return getFallbackResponse(messages);
        }
    }

    private String callOpenAiApi(List<Map<String, String>> messages) throws Exception {
        String url = apiUrl.isEmpty() ? "https://api.openai.com/v1/chat/completions" : apiUrl;

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + apiKey);
        headers.put("Content-Type", "application/json");

        String response = restTemplate.postForObject(url, createHttpEntity(requestBody, headers), String.class);

        JSONObject responseJson = JSON.parseObject(response);
        JSONArray choices = responseJson.getJSONArray("choices");
        if (choices != null && !choices.isEmpty()) {
            return choices.getJSONObject(0).getJSONObject("message").getString("content");
        }
        return "抱歉，暂时无法获取回答";
    }

    private String callAzureApi(List<Map<String, String>> messages) throws Exception {
        String url = apiUrl;
        if (url.isEmpty()) {
            url = "https://{your-resource-name}.openai.azure.com/openai/deployments/{deployment-name}/chat/completions?api-version=2023-05-15";
        }

        JSONObject requestBody = new JSONObject();
        requestBody.put("messages", messages);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);

        Map<String, String> headers = new HashMap<>();
        headers.put("api-key", apiKey);
        headers.put("Content-Type", "application/json");

        String response = restTemplate.postForObject(url, createHttpEntity(requestBody, headers), String.class);

        JSONObject responseJson = JSON.parseObject(response);
        JSONArray choices = responseJson.getJSONArray("choices");
        if (choices != null && !choices.isEmpty()) {
            return choices.getJSONObject(0).getJSONObject("message").getString("content");
        }
        return "抱歉，暂时无法获取回答";
    }

    private String callAnthropicApi(List<Map<String, String>> messages) throws Exception {
        String url = apiUrl.isEmpty() ? "https://api.anthropic.com/v1/messages" : apiUrl;

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", model);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        StringBuilder combinedContent = new StringBuilder();
        for (Map<String, String> msg : messages) {
            combinedContent.append(msg.get("role")).append(": ").append(msg.get("content")).append("\n\n");
        }
        requestBody.put("messages", JSON.parseArray("[{\"role\": \"user\", \"content\": " + JSON.toJSONString(combinedContent.toString()) + "}]"));

        Map<String, String> headers = new HashMap<>();
        headers.put("x-api-key", apiKey);
        headers.put("anthropic-version", "2023-06-01");
        headers.put("Content-Type", "application/json");

        String response = restTemplate.postForObject(url, createHttpEntity(requestBody, headers), String.class);

        JSONObject responseJson = JSON.parseObject(response);
        return responseJson.getString("content");
    }

    private String callQianWenApi(List<Map<String, String>> messages) throws Exception {
        String baseUrl = apiUrl.isEmpty() ? "https://dashscope.aliyuncs.com" : apiUrl;
        String url = baseUrl + "/api/v1/services/aigc/text-generation/generation";

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", model);
        JSONObject input = new JSONObject();
        JSONArray msgArray = new JSONArray();
        for (Map<String, String> msg : messages) {
            JSONObject msgObj = new JSONObject();
            msgObj.put("role", msg.get("role"));
            msgObj.put("content", msg.get("content"));
            msgArray.add(msgObj);
        }
        input.put("messages", msgArray);
        requestBody.put("input", input);

        JSONObject parameters = new JSONObject();
        parameters.put("temperature", temperature);
        parameters.put("max_tokens", maxTokens);
        parameters.put("result_format", "message");
        requestBody.put("parameters", parameters);

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + apiKey);
        headers.put("Content-Type", "application/json");

        String response = restTemplate.postForObject(url, createHttpEntity(requestBody, headers), String.class);

        if (response == null || response.trim().isEmpty()) {
            return "抱歉，AI服务返回为空";
        }

        if (response.trim().startsWith("<") || response.contains("Unauthorized")) {
            return "抱歉，AI服务认证失败，请检查API密钥是否正确。错误信息: " + response.substring(0, Math.min(200, response.length()));
        }

        try {
            JSONObject responseJson = JSON.parseObject(response);
            
            if (responseJson.containsKey("code")) {
                Integer code = responseJson.getInteger("code");
                if (code != null && code != 0) {
                    String errMsg = responseJson.getString("message");
                    return "抱歉，AI服务返回错误(代码:" + code + "): " + errMsg;
                }
            }
            
            JSONObject output = responseJson.getJSONObject("output");
            if (output != null) {
                JSONArray choices = output.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject msgObj = choices.getJSONObject(0).getJSONObject("message");
                    if (msgObj != null) {
                        String content = msgObj.getString("content");
                        if (content != null && !content.isEmpty()) {
                            return content;
                        }
                    }
                }
            }
            
            return "抱歉，AI服务返回格式异常";
        } catch (Exception e) {
            return "抱歉，AI服务解析失败: " + response.substring(0, Math.min(200, response.length()));
        }
    }

    private String callXunFeiQwenApi(List<Map<String, String>> messages) throws Exception {
        String apiUrl = this.apiUrl.isEmpty() ? "https://maas-api.cn-huabei-1.xf-yun.com" : this.apiUrl;
        
        String host = new java.net.URL(apiUrl).getHost();
        String date = getGmtTime();
        
        String fullUrl = apiUrl + "/v2/chat/completion" + "?authorization=" + apiKey + "&date=" + date + "&host=" + host;

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", model);
        
        JSONArray msgArray = new JSONArray();
        for (Map<String, String> msg : messages) {
            JSONObject msgObj = new JSONObject();
            msgObj.put("role", msg.get("role"));
            msgObj.put("content", msg.get("content"));
            msgArray.add(msgObj);
        }
        requestBody.put("messages", msgArray);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Host", host);
        headers.put("Date", date);

        String response = restTemplate.postForObject(
            fullUrl,
            createHttpEntity(requestBody, headers), 
            String.class
        );

        if (response == null || response.trim().isEmpty()) {
            return "抱歉，AI服务返回为空";
        }

        if (response.trim().startsWith("<")) {
            return "抱歉，AI服务连接失败: " + response.substring(0, Math.min(200, response.length()));
        }

        if (response.contains("Unauthorized") || response.contains("401")) {
            return "抱歉，AI服务认证失败，请检查API密钥是否正确。响应: " + response.substring(0, Math.min(200, response.length()));
        }

        try {
            JSONObject responseJson = JSON.parseObject(response);
            
            if (responseJson.containsKey("code")) {
                Integer code = responseJson.getInteger("code");
                if (code != null && code != 0) {
                    String errMsg = responseJson.getString("message");
                    return "抱歉，AI服务返回错误(代码:" + code + "): " + errMsg;
                }
            }
            
            if (responseJson.containsKey("error")) {
                JSONObject error = responseJson.getJSONObject("error");
                String errMsg = error.getString("message");
                return "抱歉，AI服务错误: " + errMsg;
            }
            
            JSONObject choicesJson = responseJson.getJSONObject("choices");
            if (choicesJson != null) {
                JSONArray choices = choicesJson.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject messageObj = choices.getJSONObject(0).getJSONObject("message");
                    if (messageObj != null) {
                        String content = messageObj.getString("content");
                        if (content != null && !content.isEmpty()) {
                            return content;
                        }
                    }
                }
            }
            
            return "抱歉，AI服务返回格式异常: " + response.substring(0, Math.min(200, response.length()));
        } catch (Exception e) {
            return "抱歉，AI服务解析失败: " + response.substring(0, Math.min(200, response.length()));
        }
    }

    private String callErnieApi(List<Map<String, String>> messages) throws Exception {
        String url = apiUrl.isEmpty() ? "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/" + model : apiUrl;

        JSONObject requestBody = new JSONObject();
        JSONArray msgArray = new JSONArray();
        for (Map<String, String> msg : messages) {
            JSONObject msgObj = new JSONObject();
            msgObj.put("role", msg.get("role"));
            msgObj.put("content", msg.get("content"));
            msgArray.add(msgObj);
        }
        requestBody.put("messages", msgArray);
        requestBody.put("temperature", temperature);
        requestBody.put("max_output_tokens", maxTokens);

        String response = restTemplate.postForObject(url + "?access_token=" + apiKey, requestBody, String.class);

        JSONObject responseJson = JSON.parseObject(response);
        String result = responseJson.getString("result");
        if (result != null) {
            return result;
        }
        return "抱歉，暂时无法获取回答";
    }

    private String callZhipuApi(List<Map<String, String>> messages) throws Exception {
        if (apiKey == null || apiKey.isEmpty()) {
            return "抱歉，AI服务API密钥未配置，请联系管理员。";
        }

        try {
            String url = "https://open.bigmodel.cn/api/paas/v4/chat/completions";

            JSONArray msgArray = new JSONArray();
            for (Map<String, String> msg : messages) {
                JSONObject msgObj = new JSONObject();
                msgObj.put("role", msg.get("role"));
                msgObj.put("content", msg.get("content"));
                msgArray.add(msgObj);
            }

            JSONObject requestBody = new JSONObject();
            requestBody.put("model", model);
            requestBody.put("messages", msgArray);
            requestBody.put("temperature", temperature);
            requestBody.put("max_tokens", maxTokens);

            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + apiKey);
            headers.put("Content-Type", "application/json");

            String response = restTemplate.postForObject(url, createHttpEntity(requestBody, headers), String.class);

            if (response == null || response.trim().isEmpty()) {
                return "抱歉，AI服务返回为空";
            }

            if (response.contains("error") || response.contains("Invalid")) {
                return "抱歉，AI服务认证失败: " + response.substring(0, Math.min(200, response.length()));
            }

            JSONObject responseJson = JSON.parseObject(response);
            
            if (responseJson.containsKey("error")) {
                JSONObject error = responseJson.getJSONObject("error");
                String errMsg = error.getString("message");
                return "抱歉，AI服务返回错误: " + errMsg;
            }
            
            JSONArray choices = responseJson.getJSONArray("choices");
            if (choices != null && !choices.isEmpty()) {
                JSONObject messageObj = choices.getJSONObject(0).getJSONObject("message");
                if (messageObj != null) {
                    String content = messageObj.getString("content");
                    if (content != null && !content.isEmpty()) {
                        return content;
                    }
                }
            }
            
            return "抱歉，AI服务返回格式异常";
        } catch (Exception e) {
            return "抱歉，AI服务调用异常: " + e.getMessage();
        }
    }

    private String callXunFeiApi(List<Map<String, String>> messages) throws Exception {
        String modelUrl = getXunFeiModelUrl(model);
        String host = new java.net.URL(modelUrl).getHost();
        String date = getGmtTime();
        
        String url = modelUrl + "?authorization=" + apiKey + "&date=" + date + "&host=" + host;

        JSONObject requestBody = new JSONObject();
        JSONArray msgArray = new JSONArray();
        for (Map<String, String> msg : messages) {
            JSONObject msgObj = new JSONObject();
            msgObj.put("role", msg.get("role"));
            msgObj.put("content", msg.get("content"));
            msgArray.add(msgObj);
        }
        requestBody.put("messages", msgArray);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        String response = restTemplate.postForObject(url, createHttpEntity(requestBody, headers), String.class);

        if (response == null || response.trim().isEmpty()) {
            return "抱歉，AI服务返回为空";
        }

        if (response.trim().startsWith("<")) {
            return "抱歉，AI服务连接失败，请检查API配置是否正确。错误信息: " + response.substring(0, Math.min(200, response.length()));
        }

        try {
            JSONObject responseJson = JSON.parseObject(response);
            
            if (responseJson.containsKey("code")) {
                Integer code = responseJson.getInteger("code");
                if (code != null && code != 0) {
                    String errMsg = responseJson.getString("message");
                    return "抱歉，AI服务返回错误(代码:" + code + "): " + errMsg;
                }
            }
            
            if (responseJson.containsKey("error")) {
                JSONObject error = responseJson.getJSONObject("error");
                String message = error.getString("message");
                return "抱歉，AI服务错误: " + message;
            }
            
            JSONObject choicesJson = responseJson.getJSONObject("choices");
            if (choicesJson != null) {
                JSONArray choices = choicesJson.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject messageObj = choices.getJSONObject(0).getJSONObject("message");
                    if (messageObj != null) {
                        String content = messageObj.getString("content");
                        if (content != null && !content.isEmpty()) {
                            return content;
                        }
                    }
                }
            }
            
            return "抱歉，AI服务返回格式异常";
        } catch (Exception e) {
            return "抱歉，AI服务解析失败: " + response.substring(0, Math.min(200, response.length()));
        }
    }

    private String getXunFeiModelUrl(String model) {
        if (model == null || model.isEmpty()) {
            return "https://spark-api.xf-yun.com/v3.5/chat";
        }
        model = model.toLowerCase();
        if (model.contains("4") || model.contains("v4")) {
            return "https://spark-api.xf-yun.com/v4.0/chat";
        } else if (model.contains("3.5") || model.contains("35")) {
            return "https://spark-api.xf-yun.com/v3.5/chat";
        } else {
            return "https://spark-api.xf-yun.com/v3.5/chat";
        }
    }

    private String getGmtTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", java.util.Locale.US);
        sdf.setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
        return sdf.format(new java.util.Date());
    }

    private String getFallbackResponse(List<Map<String, String>> messages) {
        String lastUserMessage = "";
        for (int i = messages.size() - 1; i >= 0; i--) {
            if ("user".equals(messages.get(i).get("role"))) {
                lastUserMessage = messages.get(i).get("content");
                break;
            }
        }

        String lowerMessage = lastUserMessage.toLowerCase();

        if (containsAny(lowerMessage, "头痛", "头疼", "headache")) {
            return "头痛可能由多种原因引起，如：\n\n**常见原因：**\n- 睡眠不足或睡眠质量差\n- 压力过大\n- 近视或视力问题\n- 感冒或流感\n- 血压异常\n\n**建议：**\n1. 保证充足睡眠，规律作息\n2. 适当放松，减少压力\n3. 如持续疼痛或伴有发热、呕吐等症状，建议就医检查\n\n⚠️ 如头痛剧烈或突然出现，请立即就医。";
        }

        if (containsAny(lowerMessage, "感冒", "咳嗽", "发烧", "发热", "flu", "cold", "fever")) {
            return "感冒是一种常见的呼吸道感染，通常表现为：\n\n**常见症状：**\n- 咳嗽、流鼻涕\n- 喉咙痛\n- 发热或低烧\n- 乏力\n\n**建议：**\n1. 多休息，保证充足睡眠\n2. 多喝温水或淡盐水\n3. 注意保暖，避免受凉\n4. 如症状严重或持续超过一周，建议就医\n\n⚠️ 如出现高烧（超过39℃）持续不退，请及时就医。";
        }

        if (containsAny(lowerMessage, "胃痛", "肚子痛", "腹痛", "stomach", "胃部")) {
            return "胃痛/腹痛可能由多种原因引起：\n\n**常见原因：**\n- 饮食不规律\n- 消化不良\n- 胃炎或胃溃疡\n- 食物中毒\n- 压力过大\n\n**建议：**\n1. 规律饮食，避免暴饮暴食\n2. 少吃刺激性食物（如辛辣、油腻）\n3. 注意饮食卫生\n4. 如疼痛持续或伴有呕血、黑便等症状，请立即就医\n\n⚠️ 剧烈腹痛或伴有发热、呕吐等症状，建议及时就医。";
        }

        if (containsAny(lowerMessage, "高血压", "血压高", "blood pressure")) {
            return "关于高血压的建议：\n\n**饮食注意：**\n- 减少盐分摄入（每天不超过6克）\n- 多吃蔬菜水果\n- 控制油脂摄入\n- 限制饮酒\n\n**生活方式：**\n1. 规律作息，保证睡眠\n2. 适度运动（如散步、太极拳）\n3. 控制体重\n4. 戒烟\n5. 保持心情愉悦，避免情绪激动\n\n⚠️ 高血压需要长期管理，请定期监测血压并遵医嘱服药。";
        }

        if (containsAny(lowerMessage, "儿童", "小孩", "孩子", "baby", "child")) {
            return "儿童健康建议：\n\n**发烧处理：**\n- 体温超过38.5℃可考虑使用退烧药\n- 物理降温（温水擦浴）\n- 多补充水分\n\n**注意：**\n1. 不要自行给儿童使用成人药物\n2. 如持续高烧、出现皮疹或精神状态差，及时就医\n3. 按时接种疫苗\n\n⚠️ 儿童病情变化快，建议及时就医。";
        }

        return "感谢您的咨询。根据您描述的症状，我提供以下建议：\n\n**一般建议：**\n1. 注意休息，保持充足睡眠\n2. 多喝温水\n3. 均衡饮食，补充维生素\n4. 如症状持续或加重，建议就医检查\n\n⚠️ 本回答仅供参考，不能替代专业医疗诊断。如症状严重，请立即前往医院就诊。\n\n如需更详细的健康咨询，您可以：\n- 描述更多症状细节\n- 说明症状持续时间\n- 告知是否有既往病史";
    }

    private boolean containsAny(String str, String... keywords) {
        for (String keyword : keywords) {
            if (str.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private Object createHttpEntity(JSONObject body, Map<String, String> headers) {
        org.springframework.http.HttpHeaders httpHeaders = new org.springframework.http.HttpHeaders();
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            httpHeaders.set(entry.getKey(), entry.getValue());
        }
        return new org.springframework.http.HttpEntity<>(body.toString(), httpHeaders);
    }

    public List<String> getAvailableModels() {
        List<String> models = new ArrayList<>();
        
        switch (provider.toLowerCase()) {
            case "openai":
                models.addAll(Arrays.asList("gpt-4", "gpt-4-turbo", "gpt-3.5-turbo"));
                break;
            case "azure":
                models.addAll(Arrays.asList("gpt-4", "gpt-35-turbo"));
                break;
            case "anthropic":
                models.addAll(Arrays.asList("claude-3-opus", "claude-3-sonnet", "claude-3-haiku"));
                break;
            case "qwen":
                models.addAll(Arrays.asList("xop35qwen2b"));
                break;
            case "qianwen":
                models.addAll(Arrays.asList("qwen-turbo", "qwen-plus", "qwen-max"));
                break;
            case "xunfei":
            case "spark":
                models.addAll(Arrays.asList("4.0Ultra", "3.5", "generalv2", "general"));
                break;
            case "ernie":
                models.addAll(Arrays.asList("ernie-bot", "ernie-bot-turbo"));
                break;
            case "zhipu":
                models.addAll(Arrays.asList("glm-5.1", "glm-4", "glm-4-flash", "glm-4-plus", "glm-3-turbo"));
                break;
            default:
                models.add("default-model");
        }
        
        return models;
    }

    public Map<String, Object> getAiConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("provider", provider);
        config.put("model", model);
        config.put("temperature", temperature);
        config.put("maxTokens", maxTokens);
        config.put("apiUrlConfigured", !apiUrl.isEmpty());
        config.put("apiKeyConfigured", !apiKey.isEmpty());
        return config;
    }

    public void updateAiConfig(Map<String, Object> config) {
        if (config.containsKey("provider")) {
            provider = (String) config.get("provider");
        }
        if (config.containsKey("model")) {
            model = (String) config.get("model");
        }
        if (config.containsKey("temperature")) {
            temperature = ((Number) config.get("temperature")).doubleValue();
        }
        if (config.containsKey("maxTokens")) {
            maxTokens = ((Number) config.get("maxTokens")).intValue();
        }
    }

    public String testConnection() throws Exception {
        List<Map<String, String>> testMessages = new ArrayList<>();
        testMessages.add(Map.of("role", "system", "content", "你是一个测试助手"));
        testMessages.add(Map.of("role", "user", "content", "请回复'连接成功'"));

        String response = callAiApi(testMessages);
        return "AI服务连接成功！测试回复: " + response;
    }
}
