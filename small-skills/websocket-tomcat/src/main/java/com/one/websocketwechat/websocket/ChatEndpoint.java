package com.one.websocketwechat.websocket;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.one.websocketwechat.utils.MessageUtil;
import com.one.websocketwechat.vo.Message;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpSession;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 使用tomcat提供的websocket用两种方式:
 *     第一种: 继承javax.websocket.Endpoint抽象类, 并重新其方法
 *     第二种: 基于注解的方式 (更加简单) @ServerEndpoint @OnOpen等注解
 *
 * @author one
 */
@Component
// 使用标准 JSR-356 注解
// 注解@ServerEndpoint: 用于自动websocket请求的服务端的请求路径, 等同于http请求中的 @WebServlet("/chat")注解
// 每次客户端和服务端建立websocket连接,服务端都会创建一个ChatEndpoint对象,所以并不是单例的
@ServerEndpoint(value = "/chat", configurator = GetHttpSessionConfigurator.class)
public class ChatEndpoint { // 或者继承 Endpoint 接口
    /**
     * 静态成员变量是所有对象共享的,一个类所有的对象公用一个静态成员变量,而普通成员变量是每个对象独有的
     * 每一个客户端连接都会创建一个ChatEndpoint对象, 本map集合用来存储每一个客户端对象对应的ChatEndpoint对象
     * key=每个客户端的用户名  value=每个客户端的ChatEndpoint对象
     */
    private static final Map<String,ChatEndpoint> ONLINE_USERS = new ConcurrentHashMap<>();

    /**
     * 声明session对象, 通过Session对象可以发送消息给指定的用户(客户端),
     * 该对象不能定义为静态,因为每个客户端都会创建一个新的Session对象
     */
    private Session session;

    /**
     * 就是在javaEE中定义的HttpSession对象,与Websocket无关,但是我们需要在HttpSession对象中获取之前存储的数据内容
     * 用来获取之前在HttpSession中存储的用户名等内容, 如何在本类中获取HttpSession对象?
     * 我们的解决方法是: 在自定义配置类GetHttpSessionConfigurator对象中,我们将HttpSession对象存储到
     * EndpointConfig对象的UserProperties属性这个map集合中,然后在onOpen()方法中获取HttpSession对象
     */
    private HttpSession httpSession;

    /**
     * 创建连接时被调用本方法
     * @param session websocket建立连接时就会自动创建Session对象
     */
    @OnOpen
//    @Override
    public void onOpen(Session session, EndpointConfig config)  {
        try {
            this.session = session;
            this.httpSession = (HttpSession) config.getUserProperties().get(HttpSession.class.getName());
            if (httpSession == null || httpSession.getAttribute("user") == null) {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "请先登录"));
                return;
            }

            String username = (String) httpSession.getAttribute("user");
            ChatEndpoint oldEndpoint = ONLINE_USERS.put(username, this);
            if (oldEndpoint != null && oldEndpoint != this && oldEndpoint.session.isOpen()) {
                oldEndpoint.session.close(new CloseReason(CloseReason.CloseCodes.NORMAL_CLOSURE, "该账号已在其他页面登录"));
            }

            String message = MessageUtil.getMessage(true, null, getNames());
            broadcastAllUsers(message);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取所有的在线用户的用户名
     */
    private Set<String> getNames() {
        return ONLINE_USERS.keySet();
    }

    /**
     * 将在线的用户的用户名称广播给所有的用户
     */
    private void broadcastAllUsers(String message){
        for (Map.Entry<String, ChatEndpoint> entry : ONLINE_USERS.entrySet()) {
            ChatEndpoint chatEndpoint = entry.getValue();
            if (chatEndpoint == null || chatEndpoint.session == null || !chatEndpoint.session.isOpen()) {
                continue;
            }
            try {
                chatEndpoint.session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 接收到客户端发送的数据时被调用
     */
    @OnMessage
    public void onMessage(String message, Session session){
        try {
            ObjectMapper mapper = new ObjectMapper();
            Message mess = mapper.readValue(message, Message.class);
            String sendMessage = mess.getMessage();
            String sendTarget = mess.getToName();
            String username = (String) this.httpSession.getAttribute("user");
            if (username == null || sendTarget == null || sendTarget.trim().isEmpty()) {
                return;
            }

            ChatEndpoint chatEndpoint = ONLINE_USERS.get(sendTarget);
            if (chatEndpoint == null || chatEndpoint.session == null || !chatEndpoint.session.isOpen()) {
                session.getBasicRemote().sendText(MessageUtil.getMessage(true, null, "目标用户不在线"));
                return;
            }

            String resultMessage = MessageUtil.getMessage(false, username, sendMessage);
            chatEndpoint.session.getBasicRemote().sendText(resultMessage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 连接关闭时被调用
     */
    @OnClose
//    @Override
    public void onClose(Session session, CloseReason closeReason){
        if (httpSession == null || httpSession.getAttribute("user") == null) {
            return;
        }
        String username = (String) httpSession.getAttribute("user");
        if (ONLINE_USERS.remove(username, this)) {
            String message = MessageUtil.getMessage(true, null, getNames());
            broadcastAllUsers(message);
        }
    }

    @OnError
//    @Override
    public void onError(Session session, Throwable throwable) {
        throw new RuntimeException(throwable);
    }
}
