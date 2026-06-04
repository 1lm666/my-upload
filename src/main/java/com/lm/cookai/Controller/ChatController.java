package com.lm.cookai.Controller;

import com.lm.cookai.Pojo.ChatMessage;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@RestController
@RequestMapping("/ai")
public class ChatController {

    private final ChatClient chatClient;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String KEY = "chat:history:";

    // 普通对话
    @GetMapping("/chat")
    public String chat(@RequestParam String sessionId,
                       @RequestParam String prompt) {

        List<ChatMessage> history = (List<ChatMessage>) redisTemplate.opsForValue().get(KEY + sessionId);
        if (history == null) history = new ArrayList<>();

        history.add(new ChatMessage("user", prompt));

        String answer = chatClient.prompt()
                .messages(history.stream().map(msg ->
                        "user".equals(msg.getRole())
                                ? new UserMessage(msg.getContent())
                                : new AssistantMessage(msg.getContent())
                ).toArray(org.springframework.ai.chat.messages.Message[]::new))
                .call()
                .content();

        history.add(new ChatMessage("assistant", answer));
        redisTemplate.opsForValue().set(KEY + sessionId, history, 30, TimeUnit.MINUTES);

        return answer;
    }

    // ==============================
    // ✅ 纯文本流式 → 交给前端处理
    // 不会乱码！不会有data:！不会有格式问题！
    // ==============================
    @GetMapping(value= "/stream", produces = "text/event-stream;charset=UTF-8")
    public Flux<String> stream(@RequestParam String sessionId,
                               @RequestParam String prompt) {

        List<ChatMessage> history = (List<ChatMessage>) redisTemplate.opsForValue().get(KEY + sessionId);
        if (history == null) history = new ArrayList<>();
        history.add(new ChatMessage("user", prompt));

        List<ChatMessage> finalHistory = history;
        StringBuilder sb = new StringBuilder();

        return chatClient.prompt()
                .messages(history.stream().map(msg ->
                        "user".equals(msg.getRole())
                                ? new UserMessage(msg.getContent())
                                : new AssistantMessage(msg.getContent())
                ).toArray(org.springframework.ai.chat.messages.Message[]::new))
                .advisors(a -> {})
                .stream()
                .content()
                .doOnNext(chunk -> {
                    // 只累积内容，不修改内容
                    sb.append(chunk);
                })
                .doOnComplete(() -> {
                    // 对话完成 → 存入Redis
                    finalHistory.add(new ChatMessage("assistant", sb.toString()));
                    redisTemplate.opsForValue().set(KEY + sessionId, finalHistory, 30, TimeUnit.MINUTES);
                });
    }
}