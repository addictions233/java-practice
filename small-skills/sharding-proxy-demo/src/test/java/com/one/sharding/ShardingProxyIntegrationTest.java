package com.one.sharding;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ShardingProxyIntegrationTest {

    private static final String HOST = getSetting("proxy.host", "PROXY_HOST", "127.0.0.1");
    private static final int PORT = Integer.parseInt(getSetting("proxy.port", "PROXY_PORT", "3307"));
    private static final String USER = getSetting("proxy.user", "PROXY_USER", "root");
    private static final String PASSWORD = getSetting("proxy.password", "PROXY_PASSWORD", "root");

    @BeforeEach
    void checkProxyAvailable() {
        assumeTrue(isProxyAvailable(), "ShardingSphere-Proxy 未启动，跳过集成测试");
    }

    @Test
    void queryShardingTableAndStorageUnits() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet storageUnits = statement.executeQuery("SHOW STORAGE UNITS")) {
            int count = 0;
            while (storageUnits.next()) {
                System.out.println("存储单元: " + storageUnits.getString("name"));
                count++;
            }
            assertEquals(2, count);
        }

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT cid, cname FROM course ORDER BY cid LIMIT 5")) {
            while (resultSet.next()) {
                System.out.println("course: cid=" + resultSet.getLong("cid") + ", cname=" + resultSet.getString("cname"));
            }
        }
    }

    @Test
    void previewShardingRoute() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            boolean hasResult = false;
            if (statement.execute("PREVIEW SELECT * FROM course WHERE cid = 2")) {
                try (ResultSet preview = statement.getResultSet()) {
                    ResultSetMetaData metaData = preview.getMetaData();
                    while (preview.next()) {
                        hasResult = true;
                        StringBuilder row = new StringBuilder("路由预览: ");
                        for (int i = 1; i <= metaData.getColumnCount(); i++) {
                            row.append(metaData.getColumnLabel(i)).append('=')
                                    .append(preview.getString(i)).append("; ");
                        }
                        System.out.println(row);
                    }
                }
            }
            assertTrue(hasResult, "PREVIEW 未返回路由结果");
        }
    }

    @Test
    void insertQueryUpdateAndDelete() throws SQLException {
        long cid = System.currentTimeMillis() * 100 + ThreadLocalRandom.current().nextInt(100);
        try (Connection connection = getConnection()) {
            try {
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO course (cid, cname, user_id, cstatus) VALUES (?, ?, ?, ?)")) {
                    insert.setLong(1, cid);
                    insert.setString(2, "proxy-test");
                    insert.setLong(3, 10001);
                    insert.setString(4, "INIT");
                    assertEquals(1, insert.executeUpdate());
                }

                try (PreparedStatement select = connection.prepareStatement(
                        "SELECT cname, cstatus FROM course WHERE cid = ?")) {
                    select.setLong(1, cid);
                    try (ResultSet resultSet = select.executeQuery()) {
                        assertTrue(resultSet.next());
                        assertEquals("proxy-test", resultSet.getString("cname"));
                        assertEquals("INIT", resultSet.getString("cstatus"));
                    }
                }

                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE course SET cstatus = ? WHERE cid = ?")) {
                    update.setString(1, "UPDATED");
                    update.setLong(2, cid);
                    assertEquals(1, update.executeUpdate());
                }

                try (PreparedStatement select = connection.prepareStatement(
                        "SELECT cstatus FROM course WHERE cid = ?")) {
                    select.setLong(1, cid);
                    try (ResultSet resultSet = select.executeQuery()) {
                        assertTrue(resultSet.next());
                        assertEquals("UPDATED", resultSet.getString("cstatus"));
                    }
                }
            } finally {
                try (PreparedStatement delete = connection.prepareStatement("DELETE FROM course WHERE cid = ?")) {
                    delete.setLong(1, cid);
                    delete.executeUpdate();
                }
            }
        }
    }

    private static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://" + HOST + ":" + PORT + "/sharding_db"
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai"
                + "&characterEncoding=utf8&connectTimeout=3000&socketTimeout=10000";
        return DriverManager.getConnection(url, USER, PASSWORD);
    }

    private static boolean isProxyAvailable() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(HOST, PORT), 1000);
            return true;
        } catch (IOException ignored) {
            return false;
        }
    }

    private static String getSetting(String propertyName, String environmentName, String defaultValue) {
        String property = System.getProperty(propertyName);
        if (property != null && !property.trim().isEmpty()) {
            return property;
        }
        String environment = System.getenv(environmentName);
        return environment == null || environment.trim().isEmpty() ? defaultValue : environment;
    }
}
