package com.one.tomcat;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.List;

/**
 * 实现 NIO 同步非阻塞IO
 */
public class NioServer {

    public static void main(String[] args) {
        // 缓存所有的 客户端连接 socketChannel
        List<SocketChannel> socketChannelList = new ArrayList<>();
        // 使用 SocketChannel 来实现非阻塞
        try (ServerSocketChannel serverSocketChannel = ServerSocketChannel.open()) {
            serverSocketChannel.bind(new InetSocketAddress(8090));
            // 将 channel 设置为非阻塞, 执行下面的 accept()方法不会阻塞
            serverSocketChannel.configureBlocking(false);
            System.out.println("NioServer start...");
            while (true) {
                // 这里使用 socketChannel 的 accept() 方法不会阻塞, 会继续往下执行
                SocketChannel socketChannel = serverSocketChannel.accept();
                // 防止执行太快 刷屏控制台
                Thread.sleep(3000);
                if (socketChannel == null) {
                    System.out.println("没有新的客户端建立连接");
                } else {
                    System.out.println("新的客户端建立连接:" + socketChannel);
                    // 设置 SocketChannel 非阻塞, 执行下面的 read() 方法不会阻塞
                    socketChannel.configureBlocking(false);
                    // 将新的socket添加到 list
                    socketChannelList.add(socketChannel);
                }

                // 缓冲区的大小
                ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
                // 遍历所有的socket连接, 处理读写事件
                // 会循环空的没有消息的channel, 存在性能问题
                for (SocketChannel channel : socketChannelList) {
                    // read() 读事件 不会阻塞
                    int read = channel.read(byteBuffer);
                    if (read > 0) {
                        // 读模式
                        byteBuffer.flip();
                        System.out.println("读取到客户端发送的数据:" + new String(byteBuffer.array(), 0, read));
                        byteBuffer.clear();
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
