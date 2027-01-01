package com.one.mqtt.config;

import com.one.mqtt.channal.ChannelName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.channel.ExecutorChannel;
import org.springframework.messaging.MessageChannel;

import java.util.concurrent.Executor;

/**
 * 定义 Spring Integration 消息通道：inbound 使用线程池异步处理，
 * eventsInboundTest、inboundTaskTest1/2/3使用 DirectChannel 同步分发。
 *
 * @author one
 */
@Configuration
public class MqttMessageChannel {

    @Autowired
    private Executor threadPool;

    @Bean(name = ChannelName.INBOUND)
    public MessageChannel inboundChannel() {
        return new ExecutorChannel(threadPool);
    }

    @Bean(name = ChannelName.EVENTS_INBOUND_TEST)
    public MessageChannel eventsInboundTest() {
        return new DirectChannel();
    }

    @Bean(name = ChannelName.INBOUND_TASK_TEST1)
    public MessageChannel inboundTaskTest1() {
        return new DirectChannel();
    }

    @Bean(name = ChannelName.INBOUND_TASK_TEST2)
    public MessageChannel inboundTaskTest2() {
        return new DirectChannel();
    }

    @Bean(name = ChannelName.INBOUND_TASK_TEST3)
    public MessageChannel inboundTaskTest3() {
        return new DirectChannel();
    }
}
