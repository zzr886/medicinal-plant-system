package com.medicinal.plant.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.medicinal.plant.service.AiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class AiServiceImpl implements AiService {

    private static final Logger log = LoggerFactory.getLogger(AiServiceImpl.class);

    @Value("${aliyun.dashscope.api-key:}")
    private String apiKey;

    @Value("${aliyun.dashscope.model:qwen-plus}")
    private String model;

    @Value("${aliyun.dashscope.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}")
    private String baseUrl;

    @Value("${aliyun.dashscope.proxy.host:}")
    private String proxyHost;

    @Value("${aliyun.dashscope.proxy.port:0}")
    private int proxyPort;

    private static final String SYSTEM_PROMPT = "你是" +
            "一个专业的中药材和药用植物知识助手，隶属于中药材文化教育系统。" +
            "你的职责是帮助用户了解中药材的名称、功效、用法、禁忌、" +
            "药用部位、分布区域等知识。请用专业但通俗易懂的语言回答，" +
            "如果涉及药用请提醒用户咨询医生。";

    /**
     * 向阿里云百炼（DashScope）发送对话请求，获取 AI 回复。
     *
     * @param message 用户输入的问题
     * @return AI 返回的文本回复，异常时返回带说明的错误提示文本
     */
    @Override
    public String chat(String message) {
        HttpURLConnection conn = null;
        try {
            // 1. 拼接完整接口地址：baseUrl + OpenAI 兼容端点路径
            String endpoint = baseUrl + "/chat/completions";
            URL url = new URL(endpoint);

            // 2. 判断是否配置了 HTTP 代理（国内直连 dashscope 可能不通，需要代理）
            Proxy proxy = Proxy.NO_PROXY;
            if (proxyHost != null && !proxyHost.isBlank() && proxyPort > 0) {
                proxy = new Proxy(Proxy.Type.HTTP, new java.net.InetSocketAddress(proxyHost.trim(), proxyPort));
                log.info("使用代理连接 AI 服务: {}:{}", proxyHost, proxyPort);
            }

            // 3. 打开 HTTP 连接，设置请求方法和请求头
            conn = (HttpURLConnection) url.openConnection(proxy);
            conn.setRequestMethod("POST");
            // Authorization 头携带 Bearer Token 完成百炼 API 鉴权
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            // 允许向服务端写入数据（POST 请求体）和从服务端读取数据
            conn.setDoOutput(true);
            conn.setDoInput(true);
            // 连接超时 30 秒、读取超时 120 秒（AI 模型生成可能较慢）
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(120000);
            conn.setRequestProperty("User-Agent", "MedicinalPlantSystem/1.0");
            conn.setRequestProperty("Accept", "application/json");

            // 4. 构造消息列表，采用 OpenAI Chat Completion 格式
            //    system 消息定义 AI 角色（中药材知识助手）
            //    user 消息携带用户本次输入
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);
            messages.add(systemMsg);

            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", message);
            messages.add(userMsg);

            // 5. 构造请求体
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);            // 指定模型，如 qwen-plus
            body.put("messages", messages);      // 对话历史
            body.put("temperature", 0.7);        // 控制随机性，0.7 为适中（偏低更确定性）
            body.put("max_tokens", 2000);         // 单次回复最大 token 数上限
            body.put("stream", false);            // 非流式响应，一次性返回完整结果

            // 6. 将请求体序列化为 JSON 并写入输出流
            String jsonBody = JSON.toJSONString(body);
            log.debug("请求体: {}", jsonBody);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }

            // 7. 读取 HTTP 响应
            int responseCode = conn.getResponseCode();
            String responseBody;
            // 优先读取错误流：如果响应码非 200，说明请求失败，错误信息在 errorStream 中
            try (InputStream errorStream = conn.getErrorStream()) {
                if (errorStream != null && responseCode != 200) {
                    responseBody = readStream(errorStream, StandardCharsets.UTF_8);
                    log.error("AI API 错误响应 (code={}): {}", responseCode, responseBody);
                    return "调用AI服务失败，错误码：" + responseCode + "，错误信息：" + responseBody;
                }
            }

            // 正常响应则从输入流读取
            try (InputStream inputStream = conn.getInputStream()) {
                responseBody = readStream(inputStream, StandardCharsets.UTF_8);
            }

            log.debug("AI 响应: {}", responseBody);

            // 8. 解析 OpenAI 格式响应，提取 AI 回复内容
            JSONObject jsonResponse = JSON.parseObject(responseBody);

            // 业务层错误：响应体中包含 error 字段
            if (jsonResponse.containsKey("error")) {
                JSONObject error = jsonResponse.getJSONObject("error");
                String errMsg = error.getString("message");
                log.error("AI 返回错误: {}", errMsg);
                return "AI 服务错误：" + errMsg;
            }

            // 正常响应：choices 数组第一个元素的 message.content 即为 AI 回复
            JSONArray choices = jsonResponse.getJSONArray("choices");
            if (choices != null && !choices.isEmpty()) {
                JSONObject firstChoice = choices.getJSONObject(0);
                JSONObject messageObj = firstChoice.getJSONObject("message");
                if (messageObj != null) {
                    String content = messageObj.getString("content");
                    if (content != null && !content.isBlank()) {
                        return content.trim();
                    }
                }
            }

            // 兜底：AI 未返回有效内容（如 finish_reason 为 length 表示 token 达到上限）
            String finishReason = "";
            if (choices != null && !choices.isEmpty()) {
                finishReason = choices.getJSONObject(0).getString("finish_reason");
            }
            log.warn("AI 未返回有效内容，finish_reason: {}", finishReason);
            return "AI 暂时没有生成有效回复，请尝试换一种问法。";

        } catch (java.net.SocketTimeoutException e) {
            log.error("AI 服务连接超时: {}", e.getMessage());
            return "AI 服务连接超时，请检查网络或稍后重试。";
        } catch (java.net.UnknownHostException e) {
            log.error("无法解析 AI 服务域名: {}", e.getMessage());
            return "无法连接 AI 服务（DNS 解析失败），请检查网络或配置代理。";
        } catch (java.net.ConnectException e) {
            log.error("无法连接到 AI 服务: {}", e.getMessage());
            return "无法连接到 AI 服务，请检查网络或配置代理。";
        } catch (IOException e) {
            log.error("IO 错误: {}", e.getMessage());
            return "AI 服务通信异常：" + e.getMessage();
        } catch (Exception e) {
            log.error("未知错误: {}", e.getMessage(), e);
            return "AI 服务异常：" + e.getMessage();
        } finally {
            // 无论成功还是异常，都要关闭连接释放资源
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    /**
     * 从 InputStream 中读取全部内容为字符串。
     *
     * @param inputStream 输入流
     * @param charset     字符编码
     * @return 读取到的完整字符串
     * @throws IOException 读取过程发生 IO 异常
     */
    private String readStream(InputStream inputStream, java.nio.charset.Charset charset) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, charset))) {
            char[] buffer = new char[8192];
            int len;
            while ((len = reader.read(buffer)) != -1) {
                sb.append(buffer, 0, len);
            }
        }
        return sb.toString();
    }
}
