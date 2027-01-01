package com.one.mqtt.config;

import com.one.mqtt.config.model.MqttClientOptions;
import com.one.mqtt.config.model.MqttProtocolEnum;
import com.one.mqtt.config.model.MqttUseEnum;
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

/**
 * MQTT 基础配置：绑定 application.yml 中的 mqtt.BASIC/DRC，校验必填项，拼接 Broker 地址，
 * 并创建 MqttConnectOptions、MqttPahoClientFactory，负责认证、自动重连、心跳、超时等连接参数。
 */
@Configuration
@Data
@ConfigurationProperties // 不写 prefix”不是省略了必须属性，而是采用了根前缀 + mqtt 字段名的写法
public class MqttConfiguration {

    /**
     * 从前缀根节点开始绑定, 绑定过程是：
     * application.yml 中的 mqtt
     *         ↓
     * MqttConfiguration.mqtt
     *         ↓
     * Map 的 key：BASIC / DRC，转换为 MqttUseEnum
     *         ↓
     * Map 的 value：绑定为 MqttClientOptions
     */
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

    /**
     * 它封装客户端连接 服务端Broker 时使用的参数
     * @return MqttConnectOptions
     */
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

    /**
     * Paho 客户端工厂, 负责统一创建客户端
     * application.yml
     *       ↓
     * MqttClientOptions
     *       ↓
     * MqttConnectOptions（连接参数）
     *       ↓
     * MqttPahoClientFactory（客户端工厂）
     *       ↓
     * 入站 Adapter / 出站 MessageHandler
     *       ↓
     * 消费者客户端 / 生产者客户端
     *
     * @param mqttConnectOptions mqttConnectOptions
     * @return MqttPahoClientFactory
     */
    @Bean
    public MqttPahoClientFactory mqttClientFactory(MqttConnectOptions mqttConnectOptions) {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        factory.setConnectionOptions(mqttConnectOptions);
        return factory;
    }
}
