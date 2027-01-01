package com.one.mqtt.config.model;

import lombok.Getter;

/**
 * 传输协议
 *
 * @author one
 */
@Getter
public enum MqttProtocolEnum {

    MQTT("tcp"),

    MQTTS("ssl"),

    WS("ws"),

    WSS("wss");

    String protocol;

    MqttProtocolEnum(String protocol) {
        this.protocol = protocol;
    }

    public String getProtocolAddr() {
        return protocol + "://";
    }
}
