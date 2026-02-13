package com.wyh.myaiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveAppTest {

    @Resource
    private LoveApp loveApp;

    @Test
    void doChat() {
        String chatId = UUID.randomUUID().toString();
        // 第一轮
        String message = "我与另一半约定在2026年2月15日约会";
        String answer = loveApp.doChat(message, chatId);
        // 第二轮
        message = "请给我约会建议";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        // 第三轮
        message = "我约会的日期能赋予什么意义";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);

    }

    @Test
    void doChatWithRAG() {
        String chatId = UUID.randomUUID().toString();
        String message = "我已经结婚了，但是婚后关系不太亲密，怎么办？";
        String response = loveApp.doChatWithRAG(message, chatId);
        System.out.println("response = " + response);
        Assertions.assertNotNull(response);
    }

    @Test
    void doChatWithCloudRAG() {
        String chatId = UUID.randomUUID().toString();
        String message = "我已经结婚了，但是婚后关系不太亲密，怎么办？";
        String response = loveApp.doChatWithCloudRAG(message, chatId);
        System.out.println("response = " + response);
        Assertions.assertNotNull(response);
    }
}