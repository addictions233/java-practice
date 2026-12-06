package com.one.tomcat;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 实现 BIO 同步阻塞IO
 */
public class BioServer {

    static ExecutorService executorService = Executors.newCachedThreadPool();

    public static void main(String[] args) {
        // 启动服务, 绑定8080端口
        try (ServerSocket serverSocket = new ServerSocket()) {
            serverSocket.bind(new InetSocketAddress(8080));
            System.out.println("开启服务...");
            while (true) {
                System.out.println("等待客户端建立连接");
                // 获取客户端连接
                // accept 方法会阻塞
                // 同样的,如果服务端单线程阻塞在等待客户端连接,是没法读取客户端发送的数据的
                Socket socket = serverSocket.accept();
                System.out.println("客户端建立连接:" + socket);

                // 实现线程池来处理业务请求, 这样就能避免服务端只能在单线程里处理一个客户端连接了
                executorService.submit(() -> {
                    try {
                        // 业务处理
                        handler(socket);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void handler(Socket socket) throws IOException {
        byte[] bytes = new byte[1024];
        System.out.println("等待读取数据");
        // read 方法会阻塞
        // 如果服务端使用单线程, 阻塞在读取数据这里, 是没法执行上面的建立客户端连接的
        int read = socket.getInputStream().read(bytes);
        if (read != -1) {
            System.out.println("读取客户端发送的数据:" + new String(bytes, 0, read));
        }
    }
}
