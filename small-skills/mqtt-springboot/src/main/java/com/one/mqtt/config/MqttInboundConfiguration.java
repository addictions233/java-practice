package com.one.mqtt.config;

import com.one.mqtt.channal.ChannelName;
import com.one.mqtt.config.model.MqttClientOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.endpoint.MessageProducerSupport;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

import javax.annotation.Resource;

/**
 * 入站消息配置：创建 MqttPahoMessageDrivenChannelAdapter，
 * 启动时订阅 inbound-topic 中的主题，统一按 byte[] 接收消息、设置 QoS，
 * 并投递到 inbound 通道；同时配置未匹配消息的默认处理器。
 *
 * @author one
 */
@Slf4j
@Configuration
@IntegrationComponentScan
public class MqttInboundConfiguration {

    @Autowired
    private MqttPahoClientFactory mqttClientFactory;

    @Autowired
    private MqttConfiguration mqttConfiguration;

    @Resource(name = ChannelName.INBOUND)
    private MessageChannel inboundChannel;

    /**
     * Clients of inbound message channels.
     *
     * @return 入站 Adapter
     */
    @Bean(name = "adapter")
    public MessageProducerSupport mqttInbound() {
        MqttClientOptions options = mqttConfiguration.getBasicClientOptions();
        // 此处在初始化的时候，初始化时，默认订阅了配置文件中的已经写定的 topic
        // 如果后期有需要再增加的订阅主题，调用 addTopic() 即可
        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(
                        options.getClientId() + "_consumer_" + options.getInstanceId(),
                        mqttClientFactory, options.getInboundTopic().split(","));

        DefaultPahoMessageConverter converter = new DefaultPahoMessageConverter();
        // use byte types uniformly
        converter.setPayloadAsBytes(true);
        // 设置消息转换器
        adapter.setConverter(converter);
        adapter.setQos(options.getDefaultQos());
        // 设置在接收已经订阅的主题信息后，发送给那个通道，具体的发送方法需要翻上层的抽象类
        adapter.setOutputChannel(inboundChannel);
        return adapter;
    }

    /**
     * 当消息没有匹配到具体业务 Topic 时，会被路由到 default
     *
     * 消息流转过程
     * MQTT Broker
     *    ↓
     * MqttPahoMessageDrivenChannelAdapter
     *    ↓
     * inbound 通道
     *    ↓
     * InboundMessageRouter 根据 Topic 匹配 TopicEnum
     *    ├── 已知 Topic → 对应业务 Channel
     *    └── 未知 Topic → default 通道
     *                         ↓
     *                   defaultInboundHandler 记录日志
     *
     * @return 出站 MessageHandler
     */
    @Bean
    @ServiceActivator(inputChannel = ChannelName.DEFAULT)
    public MessageHandler defaultInboundHandler() {
        // 当消息没有匹配到具体业务 Topic 时，会被路由到 default，
        // 最后由这个 @ServiceActivator 消费，仅打印 Topic 和 payload，不做业务处理
        return message -> {
            log.info("The default channel does not handle messages." +
                    "\nTopic: " + message.getHeaders().get(MqttHeaders.RECEIVED_TOPIC) +
                    "\nPayload: " + message.getPayload());
        };
    }
}
