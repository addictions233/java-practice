package com.example.mqtt.service.impl;

import com.example.mqtt.model.request.CommonTopicReceiver;
import com.example.mqtt.model.response.CommonTopicResponse;
import com.example.mqtt.model.response.ServiceReply;
import com.example.mqtt.model.TopicConst;
import com.example.mqtt.service.IMessageSenderService;
import com.example.mqtt.service.IMqttMessageGateway;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * @author sean.zhou
 * @date 2021/11/16
 * @version 0.1
 */
@Service
@Slf4j
public class MessageSenderServiceImpl implements IMessageSenderService {

    @Autowired
    private IMqttMessageGateway messageGateway;

    @Autowired
    private ObjectMapper mapper;

    @Value("${mqtt.BASIC.reply-timeout:10000}")
    private long replyTimeout;

    @Value("${mqtt.BASIC.default-qos:1}")
    private int defaultQos;

    private final ConcurrentHashMap<String, PendingReply> pendingReplies = new ConcurrentHashMap<>();

    public void publish(String topic, CommonTopicResponse response) {
        this.publish(topic, defaultQos, response);
    }

    public void publish(String topic, int qos, CommonTopicResponse response) {
        try {
            log.info("send topic: {}, payload: {}", topic, response);
            messageGateway.publish(topic, mapper.writeValueAsBytes(response), qos);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize MQTT message", e);
        }
    }

    @Override
    public boolean completePendingReply(CommonTopicReceiver<?> receiver) {
        if (receiver == null || !StringUtils.hasText(receiver.getTid())) {
            return false;
        }
        PendingReply pending = pendingReplies.get(receiver.getTid());
        if (pending == null || !Objects.equals(pending.bid, receiver.getBid())) {
            return false;
        }
        return pending.future.complete(receiver);
    }

    public <T> T publishWithReply(Class<T> clazz, String topic, CommonTopicResponse response) {
        return this.publishWithReply(clazz, topic, response, 2);
    }

    public <T> T publishWithReply(Class<T> clazz, String topic, CommonTopicResponse response, int retryTime) {
        if (!StringUtils.hasText(response.getTid())) {
            response.setTid(UUID.randomUUID().toString());
        }
        if (!StringUtils.hasText(response.getBid())) {
            response.setBid(UUID.randomUUID().toString());
        }

        String tid = response.getTid();
        PendingReply pending = new PendingReply(response.getBid());
        if (pendingReplies.putIfAbsent(tid, pending) != null) {
            throw new IllegalStateException("A request with tid " + tid + " is already pending");
        }

        try {
            for (int attempt = 0; attempt <= retryTime; attempt++) {
                this.publish(topic, response);
                try {
                    CommonTopicReceiver<?> receiver = pending.future.get(replyTimeout, TimeUnit.MILLISECONDS);
                    Object data = receiver.getData();
                    if (data == null) {
                        return null;
                    }
                    return mapper.convertValue(data, clazz);
                } catch (TimeoutException e) {
                    log.warn("No MQTT reply received, tid: {}, attempt: {}/{}", tid, attempt + 1, retryTime + 1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while waiting for MQTT reply", e);
                } catch (ExecutionException e) {
                    throw new IllegalStateException("Failed to wait for MQTT reply", e.getCause());
                }
            }
            throw new IllegalStateException("No message reply received, tid: " + tid);
        } finally {
            pendingReplies.remove(tid, pending);
        }
    }

    @Override
    public <T> ServiceReply<T> publishServicesTopic(TypeReference<T> clazz, String sn, String method, Object data, String bid) {
        String topic = TopicConst.THING_MODEL_PRE + TopicConst.PRODUCT + sn + TopicConst.SERVICES_SUF;
        ServiceReply reply = this.publishWithReply(ServiceReply.class, topic,
                CommonTopicResponse.builder()
                        .tid(UUID.randomUUID().toString())
                        .bid(StringUtils.hasText(bid) ? bid : UUID.randomUUID().toString())
                        .timestamp(System.currentTimeMillis())
                        .method(method)
                        .data(data)
                        .build());
        if (reply == null || Objects.isNull(clazz)) {
            return reply;
        }
        // put together in "output"
        if (Objects.nonNull(reply.getInfo())) {
            reply.setOutput(mapper.convertValue(reply.getInfo(), clazz));
        }
        if (Objects.nonNull(reply.getOutput())) {
            reply.setOutput(mapper.convertValue(reply.getOutput(), clazz));
        }
        return reply;
    }

    @Override
    public ServiceReply publishServicesTopic(String sn, String method, Object data, String bid) {
        return this.publishServicesTopic(null, sn, method, data, bid);
    }

    @Override
    public <T> ServiceReply<T> publishServicesTopic(TypeReference<T> clazz, String sn, String method, Object data) {
        return this.publishServicesTopic(clazz, sn, method, data, null);
    }

    @Override
    public ServiceReply publishServicesTopic(String sn, String method, Object data) {
        return this.publishServicesTopic(null, sn, method, data, null);
    }

    private static class PendingReply {

        private final String bid;

        private final CompletableFuture<CommonTopicReceiver<?>> future = new CompletableFuture<>();

        private PendingReply(String bid) {
            this.bid = bid;
        }
    }

}
