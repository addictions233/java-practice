package com.one.tomcat;


import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

/**
 * 使用 Selector IO多路复用选择器 来实现NIO
 */
public class NioServerBySelector {

    public static void main(String[] args) {
        try (ServerSocketChannel serverSocketChannel = ServerSocketChannel.open()) {
            serverSocketChannel.bind(new InetSocketAddress(8095));
            // 配置 serverSocketChannel 非阻塞
            serverSocketChannel.configureBlocking(false);
            System.out.println("NioServer2 start...");

            // 获取Selector, IO多路复用选择器
            Selector selector = Selector.open();
            // 将 selector 绑定到 serverSocketChannel, 并监听 accept 连接事件
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

            while (true) {
                // 返回就绪的 socketChannel
//                selector.select(); // 会阻塞, 直到至少有一个 socketChannel 就绪才会往下执行
                if (selector.select(3000) == 0) {
                    continue;
                }

                // 返回就绪的 socketChannel 集合 accept连接事件,read读事件,write写事件
                Set<SelectionKey> selectionKeys = selector.selectedKeys();
                Iterator<SelectionKey> iterator = selectionKeys.iterator();
                while (iterator.hasNext()) {
                    SelectionKey selectionKey = iterator.next();
                    // 删除 selectionKey
                    iterator.remove();
                    // 执行业务逻辑
                    handle(selectionKey);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void handle(SelectionKey selectionKey) throws IOException {
        // 服务端有三种事件: accept连接事件, read读事件, write写事件
        if (selectionKey.isAcceptable()) {
            System.out.println("有新的客户端建立连接:" + selectionKey);
            // 这里调用 accept() 方法是非阻塞的
            // accept() 连接事件是 ServerSocketChannel 处理的
            SocketChannel socketChannel = ((ServerSocketChannel)selectionKey.channel()).accept();
            // 将 socketChannel 配置为非阻塞, 这样执行 read() 方法才不会阻塞
            socketChannel.configureBlocking(false);
            // 注册读事件
            socketChannel.register(selectionKey.selector(), SelectionKey.OP_READ);
        } else if (selectionKey.isReadable()) {
            // read 读事件 是socketChannel处理的
            SocketChannel socketChannel = (SocketChannel) selectionKey.channel();
            // 创建缓冲区
            ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
            int read = socketChannel.read(byteBuffer);
            if (read > 0) {
                // 从写模式切换到读模式
                byteBuffer.flip();
                System.out.println("读取到客户端发送的数据:" + new String(byteBuffer.array(), 0, read));
                byteBuffer.clear();
            }

        }
    }
}
