package com.example.mqtt.config;

import com.example.mqtt.channal.ChannelName;
import com.example.mqtt.config.model.MqttClientOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.MessageHandler;

/**
 * Client configuration for outbound messages.
 * @author sean.zhou
 * @date 2021/11/10
 * @version 0.1
 */
@Configuration
public class MqttOutboundConfiguration {

    @Autowired
    private MqttPahoClientFactory mqttClientFactory;

    @Autowired
    private MqttConfiguration mqttConfiguration;

    /**
     * Clients of outbound message channels.
     * @return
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
