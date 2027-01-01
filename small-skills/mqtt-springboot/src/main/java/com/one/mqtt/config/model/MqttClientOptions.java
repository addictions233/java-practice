package com.one.mqtt.config.model;

import lombok.Data;

/**
 * 配置参数模型，对应 mqtt.BASIC 下的 host、port、client-id、订阅主题、QoS、重连、会话等属性。
 *
 * @author one 
 */
@Data
public class MqttClientOptions {

    private MqttProtocolEnum protocol = MqttProtocolEnum.MQTT;

    private String host;

    private Integer port;

    private String username;

    private String password;

    private String clientId;

    private String path;

    private String instanceId;

    private String inboundTopic;

    private int defaultQos = 1;

    private boolean automaticReconnect = true;

    private boolean cleanSession = true;

    private int connectionTimeout = 30;

    private int keepAliveInterval = 20;

    private int maxInflight = 1000;

    private long replyTimeout = 10000;
}
