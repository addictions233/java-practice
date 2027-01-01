package com.one.mqtt.controller;

import com.one.mqtt.model.response.CommonTopicResponse;
import com.one.mqtt.model.request.RequestsReply;
import com.one.mqtt.service.IMessageSenderService;
import com.one.mqtt.service.IMqttTopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * @author yihui wang
 * @version 1.0
 * @description: TODO
 * @date 2023/7/26 16:05
 */
@RestController
@RequestMapping("/topic")
public class MqttTopicController {

    @Autowired
    private IMqttTopicService mqttTopicService;

    @Autowired
    private IMessageSenderService messageSenderService;

    @GetMapping("/subscribe")
    public String subscribe(String topic) {
        mqttTopicService.subscribe(topic);
        return topic + "添加成功";
    }

    @GetMapping("/publish")
    public String publish(String topic) {
        CommonTopicResponse<Object> build = CommonTopicResponse.builder()
                .tid(UUID.randomUUID().toString())
                .bid(UUID.randomUUID().toString())
                .method("reply")
                .timestamp(System.currentTimeMillis())
                .data(RequestsReply.success())
                .build();
        messageSenderService.publish(topic, build);
        return "向" + topic + "发送消息";
    }

    @GetMapping("/reply")
    public CommonTopicResponse<Object> reply() {
        CommonTopicResponse<Object> build = CommonTopicResponse.builder()
                .tid(UUID.randomUUID().toString())
                .bid(UUID.randomUUID().toString())
                .method("reply")
                .timestamp(System.currentTimeMillis())
                .data(RequestsReply.success())
                .build();
        messageSenderService.publish("test/9876", build);
        return build;
    }
}
