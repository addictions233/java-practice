package com.example.mqtt.config;

import com.example.mqtt.config.model.MqttClientOptions;
import com.example.mqtt.config.model.MqttProtocolEnum;
import com.example.mqtt.config.model.MqttUseEnum;
import lombok.Data;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.UUID;

@Configuration
@Data
@ConfigurationProperties
public class MqttConfiguration {

    private Map<MqttUseEnum, MqttClientOptions> mqtt;

    @PostConstruct
    public void validate() {
        MqttClientOptions options = getBasicClientOptions();
        if (!StringUtils.hasText(options.getHost()) || options.getPort() == null) {
            throw new IllegalStateException("mqtt.BASIC.host and mqtt.BASIC.port must be configured");
        }
        if (!StringUtils.hasText(options.getClientId())) {
            throw new IllegalStateException("mqtt.BASIC.client-id must be configured");
        }
        if (!StringUtils.hasText(options.getInboundTopic())) {
            throw new IllegalStateException("mqtt.BASIC.inbound-topic must be configured");
        }
        if (options.getDefaultQos() < 0 || options.getDefaultQos() > 2) {
            throw new IllegalStateException("mqtt.BASIC.default-qos must be between 0 and 2");
        }
        if (!StringUtils.hasText(options.getInstanceId())) {
            if (!options.isCleanSession()) {
                throw new IllegalStateException("mqtt.BASIC.instance-id must be configured when clean-session is false");
            }
            options.setInstanceId(UUID.randomUUID().toString().substring(0, 8));
        }
    }

    public MqttClientOptions getBasicClientOptions() {
        if (mqtt == null || !mqtt.containsKey(MqttUseEnum.BASIC)) {
            throw new IllegalStateException("Please configure mqtt.BASIC first");
        }
        return mqtt.get(MqttUseEnum.BASIC);
    }

    public String getBasicMqttAddress() {
        return getMqttAddress(getBasicClientOptions());
    }

    private String getMqttAddress(MqttClientOptions options) {
        StringBuilder address = new StringBuilder()
                .append(options.getProtocol().getProtocolAddr())
                .append(options.getHost().trim())
                .append(":")
                .append(options.getPort());
        if ((options.getProtocol() == MqttProtocolEnum.WS || options.getProtocol() == MqttProtocolEnum.WSS)
                && StringUtils.hasText(options.getPath())) {
            address.append(options.getPath());
        }
        return address.toString();
    }

    @Bean
    public MqttConnectOptions mqttConnectOptions() {
        MqttClientOptions options = getBasicClientOptions();
        MqttConnectOptions connectOptions = new MqttConnectOptions();
        connectOptions.setServerURIs(new String[]{getBasicMqttAddress()});
        if (StringUtils.hasText(options.getUsername())) {
            connectOptions.setUserName(options.getUsername());
        }
        if (StringUtils.hasText(options.getPassword())) {
            connectOptions.setPassword(options.getPassword().toCharArray());
        }
        connectOptions.setAutomaticReconnect(options.isAutomaticReconnect());
        connectOptions.setCleanSession(options.isCleanSession());
        connectOptions.setConnectionTimeout(options.getConnectionTimeout());
        connectOptions.setKeepAliveInterval(options.getKeepAliveInterval());
        connectOptions.setMaxInflight(options.getMaxInflight());
        return connectOptions;
    }

    @Bean
    public MqttPahoClientFactory mqttClientFactory(MqttConnectOptions mqttConnectOptions) {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        factory.setConnectionOptions(mqttConnectOptions);
        return factory;
    }
}
