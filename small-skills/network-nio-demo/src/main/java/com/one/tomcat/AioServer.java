package com.one.tomcat;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousChannelGroup;
import java.nio.channels.AsynchronousServerSocketChannel;
import java.nio.channels.AsynchronousSocketChannel;
import java.nio.channels.CompletionHandler;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 实现 Aio 异步非阻塞IO
 */
public class AioServer {

    private AsynchronousServerSocketChannel serverSocketChannel;

    public static void main(String[] args) throws IOException {
        // 启动 Aio 服务
        new AioServer().start();

        // 阻塞,防止主线程结束
        System.in.read();
    }

    private void start() {
        try {
            // 1. 创建线程池
            ExecutorService executorService = Executors.newCachedThreadPool();
            // 2. 创建异步通过群组
            AsynchronousChannelGroup asynchronousChannelGroup = AsynchronousChannelGroup.withCachedThreadPool(executorService, 1);
            // 3. 创建服务端异步通道
            this.serverSocketChannel = AsynchronousServerSocketChannel.open(asynchronousChannelGroup);
            // 4. 绑定端口
            this.serverSocketChannel.bind(new InetSocketAddress(8099));
            System.out.println("AioServer start...");

            // 5. 监听连接, 传入回调函数来处理连接请求
            serverSocketChannel.accept(this, new CompletionHandler<AsynchronousSocketChannel, AioServer>() {
                @Override
                public void completed(AsynchronousSocketChannel socketChannel, AioServer attachment) {
                    try {
                        if (socketChannel.isOpen()) {
                            System.out.println("接收到新的客户端连接:" + socketChannel);
                            ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
                            // 调用 read() 函数来读取客户端发送的数据
                            socketChannel.read(byteBuffer, socketChannel, new CompletionHandler<Integer, AsynchronousSocketChannel>() {
                                @Override
                                public void completed(Integer result, AsynchronousSocketChannel attachment) {
                                    try {
                                        //读取请求，处理客户端发送的数据
                                        byteBuffer.flip();
                                        String content = Charset.defaultCharset().newDecoder().decode(byteBuffer).toString();
                                        System.out.println("服务端接受到客户端发来的数据：" + content);
                                    } catch (CharacterCodingException e) {
                                        throw new RuntimeException(e);
                                    }
                                }

                                @Override
                                public void failed(Throwable exc, AsynchronousSocketChannel attachment) {
                                    try {
                                        attachment.close();
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                    throw new RuntimeException(exc);
                                }
                            });
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    } finally {
                        // 当有新的客户端接入的时候, 直接调用 accept 方法接收连接
                        attachment.serverSocketChannel.accept(attachment, this);
                    }
                }

                @Override
                public void failed(Throwable exc, AioServer attachment) {
                    throw new RuntimeException(exc);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
