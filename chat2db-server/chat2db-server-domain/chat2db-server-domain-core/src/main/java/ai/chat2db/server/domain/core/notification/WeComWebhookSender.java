package ai.chat2db.server.domain.core.notification;

import ai.chat2db.server.domain.api.param.message.MessageCreateParam;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;

/**
 * @author Juechen
 * @version : WeComWebhookSender.java
 */
@Service
@Slf4j
public class WeComWebhookSender extends BaseWebhookSender {

    @Override
    public void sendMessage(MessageCreateParam param) {
        try {
            OkHttpClient client = new OkHttpClient();
            String webhookUrl = param.getServiceUrl();
            String text = String.valueOf(param.getTextTemplate());

            String payload = JSON.toJSONString(Map.of(
                    "msgtype", "text",
                    "text", Map.of("content", text)
            ));

            RequestBody requestBody = RequestBody.create(payload, MediaType.parse("application/json; charset=utf-8"));

            Request request = new Request.Builder()
                    .url(webhookUrl)
                    .post(requestBody)
                    .addHeader("Content-Type", "application/json")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                String responseBody = response.body() == null ? "" : response.body().string();
                if (!response.isSuccessful()) {
                    throw new RuntimeException("Failed to send message: " + response.code() + ", body: " + responseBody);
                }
                log.debug("WeCom webhook response: {}", responseBody);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
