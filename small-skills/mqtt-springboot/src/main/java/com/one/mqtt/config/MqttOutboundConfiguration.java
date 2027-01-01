package com.one.mqtt.config;

import com.one.mqtt.channal.ChannelName;
import com.one.mqtt.config.model.MqttClientOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.MessageHandler;

/**
 * 出站消息配置：创建 MqttPahoMessageHandler，监听 outbound 通道，
 * 将消息发布到 MQTT Broker，设置默认 QoS、同步发送和字节消息转换。
 *
 * @author one
 */
@Configuration
public class MqttOutboundConfiguration {

    @Autowired
    private MqttPahoClientFactory mqttClientFactory;

    @Autowired
    private MqttConfiguration mqttConfiguration;

    /**
     * Clients of outbound message channels.
     * @return 出站 MessageHandler
     */
    @Bean
    @ServiceActivator(inputChannel = ChannelName.OUTBOUND)
    public MessageHandler mqttOutbound() {
        MqttClientOptions options = mqttConfiguration.getBasicClientOptions();
        MqttPahoMessageHandler messageHandler = new MqttPahoMessageHandler(
                options.getClientId() + "_producer_" + options.getInstanceId(),
                mqttClientFactory);
        DefaultPahoMessageConverter converter = new DefaultPahoMessageConverter();
        // use byte types uniformly
        converter.setPayloadAsBytes(true);

        messageHandler.setAsync(false);
        messageHandler.setDefaultQos(options.getDefaultQos());
        messageHandler.setConverter(converter);
        return messageHandler;
    }
}
