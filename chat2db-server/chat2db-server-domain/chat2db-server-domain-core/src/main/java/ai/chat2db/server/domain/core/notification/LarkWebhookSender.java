package ai.chat2db.server.domain.core.notification;

import ai.chat2db.server.domain.api.param.message.MessageCreateParam;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Service;

/**
 * @author Juechen
 * @version : LarkWebhookSender.java
 */
@Service
@Slf4j
public class LarkWebhookSender extends BaseWebhookSender {

    private static final String HMAC_SHA256_ALGORITHM = "HmacSHA256";

    @Override
    public void sendMessage(MessageCreateParam param) {
        try {
            OkHttpClient client = new OkHttpClient();
            String webhookUrl = param.getServiceUrl();
            String secret = param.getSecretKey();
            int timestamp = (int) (System.currentTimeMillis() / 1000);

            String signature = GenSign(secret, timestamp);

            String payload = JSON.toJSONString(Map.of(
                    "timestamp", String.valueOf(timestamp),
                    "sign", signature,
                    "msg_type", "text",
                    "content", Map.of("text", String.valueOf(param.getTextTemplate()))
            ));
            RequestBody body = RequestBody.create(payload, MediaType.parse("application/json; charset=utf-8"));


            Request request = new Request.Builder()
                    .url(webhookUrl)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                String responseBody = response.body() == null ? "" : response.body().string();
                if (!response.isSuccessful()) {
                    throw new RuntimeException("Failed to send message: " + response.code() + ", body: " + responseBody);
                }
                log.debug("Lark webhook response: {}", responseBody);
            }
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (InvalidKeyException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private static String GenSign(String secret, int timestamp) throws NoSuchAlgorithmException, InvalidKeyException {
        String stringToSign = timestamp + "\n" + secret;
        Mac mac = Mac.getInstance(HMAC_SHA256_ALGORITHM);
        mac.init(new SecretKeySpec(stringToSign.getBytes(StandardCharsets.UTF_8), HMAC_SHA256_ALGORITHM));
        byte[] signData = mac.doFinal(new byte[]{});
        return new String(Base64.encodeBase64(signData));
    }
}
