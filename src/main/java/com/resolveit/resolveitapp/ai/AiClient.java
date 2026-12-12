package com.resolveit.resolveitapp.ai;

import com.resolveit.resolveitapp.exception.AiException;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeType;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Talks to the local Ollama model through Spring AI. */
@Component
public class AiClient {

    private final ChatModel chatModel;
    private final String visionModel;

    public AiClient(ChatModel chatModel,
                    @Value("${ai.vision-model:llava}") String visionModel) {
        this.chatModel = chatModel;
        this.visionModel = visionModel;
    }

    public static Map<String, Object> text(String t) {
        Map<String, Object> m = new HashMap<>();
        m.put("type", "text");
        m.put("text", t);
        return m;
    }

    public static Map<String, Object> image(String mediaType, String base64) {
        Map<String, Object> src = new HashMap<>();
        src.put("media_type", mediaType);
        src.put("data", base64);
        Map<String, Object> m = new HashMap<>();
        m.put("type", "image");
        m.put("source", src);
        return m;
    }

    public String ask(String system, String userText) {
        return ask(system, List.of(text(userText)));
    }

    public String ask(String system, List<Map<String, Object>> content) {
        StringBuilder text = new StringBuilder();
        List<Media> media = new ArrayList<>();

        for (Map<String, Object> part : content) {
            if ("image".equals(part.get("type"))) {
                Map<?, ?> src = (Map<?, ?>) part.get("source");
                byte[] bytes = Base64.getDecoder().decode(String.valueOf(src.get("data")));
                media.add(new Media(MimeType.valueOf(String.valueOf(src.get("media_type"))),
                        new ByteArrayResource(bytes)));
            } else {
                text.append(part.get("text")).append('\n');
            }
        }

        UserMessage user = UserMessage.builder().text(text.toString()).media(media).build();
        List<Message> messages = List.of(new SystemMessage(system), user);
        Prompt prompt = media.isEmpty()
                ? new Prompt(messages)
                : new Prompt(messages, ChatOptions.builder().model(visionModel).build());

        try {
            String out = chatModel.call(prompt).getResult().getOutput().getText();
            if (out == null || out.isBlank()) {
                throw new AiException("The AI model returned an empty answer.");
            }
            return out.trim();
        } catch (AiException e) {
            throw e;
        } catch (Exception e) {
            throw new AiException("The local AI model is not available. ");
        }
    }
}
