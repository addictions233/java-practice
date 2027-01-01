package com.one.websocket.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 *
 * Spring支持STOMP协议的WebSocket通信，可以实现订阅和广播，采用STOMP格式协议
 *
 * STOMP代表简单文本导向的消息协议（Simple Text Oriented Messaging Protocol）。
 * 由于WebSockets是一种低级协议，使用帧（frames）来传输数据，而STOMP是一种高级协议，定义了如何解释某些帧类型中的数据。
 * 这些帧类型包括CONNECT、SEND、ACK等。因此，使用STOMP能够更加简化使用WebSockets进行数据的发送、接收和解析过程。
 *
 * WebSocket 是底层的全双工通信通道，STOMP 是跑在它上面的子协议（消息语义层）——就像 TCP 与 HTTP 的关系一样，
 * WebSocket 负责“把数据发过去/收回来”，STOMP 负责规定“发的是什么指令、往哪路由、怎么确认
 * WebSocket（RFC 6455）只管建连、保活和收发文本/二进制帧，不规定业务消息格式。
 * STOMP（Simple Text Oriented Messaging Protocol）是面向帧的消息协议，不绑定 WebSocket（也能跑在普通 TCP 上），
 * 但在浏览器实时场景里最常承载在 WebSocket 之上
 *
 * @author: one
 */
@Configuration
@EnableWebSocketMessageBroker //开启webSocket over stomp, 这样才能在Controller中使用MessageMapping和template这些
public class WebSocketStompConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * 注册stomp服务端口
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 设置websocket的访问地址, 允许跨域访问, 支持 socketJs
        registry.addEndpoint("/websocket")
                // websocket是支持跨域访问的,如果降级为长轮询就得支持跨域访问
                .setAllowedOriginPatterns("*")
                // 允许使用SocketJs使用, 可降级为轮询方式, 防止某些浏览器客户端不支持websocket协议的降级策略
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 只支持特定主题的消息, 这里只支持 topic 和 queue 两个主题
        registry.enableSimpleBroker("/topic", "/queue");
        // 客户端访问必须带 /app 前缀
        registry.setApplicationDestinationPrefixes("/app");
    }
}
