package com.one.mqtt.service;

import com.one.mqtt.channal.ChannelName;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * IMqttMessageGateway：业务代码通过它向 outbound 通道发送 MQTT 消息。
 * 业务代码 → IMqttMessageGateway → outbound → Outbound Handler → MQTT Broker
 *
 * IMqttMessageGateway 是 Spring Integration 的消息网关接口，不需要手写实现类。框架识别 @MessagingGateway 后，
 * 会通过 JDK 动态代理生成实现该接口的 Bean，因此可以直接注入；关键不是 @Component，普通接口只加 @Component 并不能被实例化
 *
 * @author one
 */
@Component
// 接口定义方法契约，框架生成代理实现，业务代码面向接口发送 MQTT 消息。
@MessagingGateway(defaultRequestChannel = ChannelName.OUTBOUND)
public interface IMqttMessageGateway {

    /**
     * Publish a message to a specific topic.
     * @param topic target
     * @param payload   message
     */
    void publish(@Header(MqttHeaders.TOPIC) String topic, byte[] payload);

    /**
     * Use a specific qos to push messages to a specific topic.
     * @param topic     target
     * @param payload   message
     * @param qos   qos
     */
    void publish(@Header(MqttHeaders.TOPIC) String topic, byte[] payload, @Header(MqttHeaders.QOS) int qos);
}
