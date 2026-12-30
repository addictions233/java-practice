package com.one.mongo.client;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

import java.util.concurrent.TimeUnit;

/**
 * 构造 mongo 客户端的工具类
 */
public final class MongoClientUtil {

    // 实际项目中建议从配置文件或环境变量读取
    private static final String DEFAULT_URI = System.getenv().getOrDefault(
            "MONGODB_URI", "mongodb://127.0.0.1:27017/test_db");
    private static final String DEFAULT_DATABASE = "test_db";

    private MongoClientUtil() {
    }

    /**
     * 静态内部类实现线程安全的懒加载单例
     */
    private static class Holder {
        private static final MongoClient INSTANCE = createClient(DEFAULT_URI);
    }

    /**
     * 初始化 MongoClient 核心逻辑
     */
    private static MongoClient createClient(String uri) {
        // 1. 注册 POJO 编解码器，使集合支持直接序列化/反序列化 Java 实体类
        CodecRegistry pojoCodecRegistry = CodecRegistries.fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                CodecRegistries.fromProviders(PojoCodecProvider.builder().automatic(true).build())
        );

        // 2. 构建连接池、超时与编解码配置
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(uri))
                .codecRegistry(pojoCodecRegistry)
                .applyToConnectionPoolSettings(builder -> builder
                        .maxSize(50)                          // 最大连接数
                        .minSize(5)                           // 最小空闲连接数
                        .maxWaitTime(3, TimeUnit.SECONDS)     // 获取连接最大等待时间
                        .maxConnectionIdleTime(60, TimeUnit.SECONDS)) // 空闲连接回收时间
                .applyToSocketSettings(builder -> builder
                        .connectTimeout(3, TimeUnit.SECONDS)  // 建立连接超时
                        .readTimeout(5, TimeUnit.SECONDS))    // 读写操作超时
                .build();

        MongoClient client = MongoClients.create(settings);

        // 3. 注册 JVM 关闭钩子，确保进程退出时优雅释放连接池资源
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (client != null) {
                client.close();
            }
        }, "mongo-client-shutdown-hook"));

        return client;
    }

    /**
     * 获取全局唯一的 MongoClient 实例
     */
    public static MongoClient getClient() {
        return Holder.INSTANCE;
    }

    /**
     * 获取默认数据库实例
     */
    public static MongoDatabase getDatabase() {
        return getClient().getDatabase(DEFAULT_DATABASE);
    }

    /**
     * 获取指定名称的数据库实例
     */
    public static MongoDatabase getDatabase(String databaseName) {
        return getClient().getDatabase(databaseName);
    }

    /**
     * 获取默认数据库下的 Document 集合
     */
    public static MongoCollection<Document> getCollection(String collectionName) {
        return getDatabase().getCollection(collectionName);
    }

    /**
     * 获取默认数据库下的 POJO 映射集合（支持直接读写 Java Bean）
     */
    public static <T> MongoCollection<T> getCollection(String collectionName, Class<T> clazz) {
        return getDatabase().getCollection(collectionName, clazz);
    }
}
