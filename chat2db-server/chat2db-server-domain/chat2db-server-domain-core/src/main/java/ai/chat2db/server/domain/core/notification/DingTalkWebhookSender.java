package ai.chat2db.server.domain.core.notification;

import ai.chat2db.server.domain.api.param.message.MessageCreateParam;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Service;

/**
 * @author Juechen
 * @version : DingTalkWebhookSender.java
 */
@Service
@Slf4j
public class DingTalkWebhookSender extends BaseWebhookSender {

    private static final String HMAC_SHA256_ALGORITHM = "HmacSHA256";

    @Override
    public void sendMessage(MessageCreateParam param) {
        try {
            OkHttpClient client = new OkHttpClient();
            String secret = param.getSecretKey();
            Long timestamp = System.currentTimeMillis();

            String sign = generateSign(secret, timestamp);

            String webhookUrl = param.getServiceUrl() + "&sign=" + sign + "&timestamp=" + timestamp;


            String payload = JSON.toJSONString(Map.of(
                    "msgtype", "text",
                    "text", Map.of("content", String.valueOf(param.getTextTemplate()))
            ));
            RequestBody requestBody = RequestBody.create(payload, MediaType.parse("application/json; charset=utf-8"));

            Request request = new Request.Builder()
                    .url(webhookUrl)
                    .post(requestBody)
                    .header("Content-Type", "application/json")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                String responseBody = response.body() == null ? "" : response.body().string();
                if (!response.isSuccessful()) {
                    throw new RuntimeException("Failed to send message: " + response.code() + ", body: " + responseBody);
                }
                log.debug("DingTalk webhook response: {}", responseBody);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (InvalidKeyException e) {
            throw new RuntimeException(e);
        }

    }

    private static String generateSign(String secret, Long timestamp) throws NoSuchAlgorithmException, UnsupportedEncodingException, InvalidKeyException {
        String stringToSign = timestamp + "\n" + secret;
        Mac mac = Mac.getInstance(HMAC_SHA256_ALGORITHM);
        mac.init(new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256"));
        byte[] signData = mac.doFinal(stringToSign.getBytes("UTF-8"));
        return URLEncoder.encode(new String(Base64.encodeBase64(signData)), "UTF-8");
    }
}
