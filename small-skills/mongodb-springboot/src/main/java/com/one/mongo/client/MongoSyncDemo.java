package com.one.mongo.client;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

public class MongoSyncDemo {

    public static void main(String[] args) {
        // 1. 连接字符串（带账号密码及 authSource 示例）
        String uri = System.getenv().getOrDefault(
                "MONGODB_URI", "mongodb://127.0.0.1:27017/test_db");

        // 2. 配置连接池与超时参数（生产环境推荐显式配置）
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(uri))
                .applyToConnectionPoolSettings(builder -> builder
                        .maxSize(50)                        // 最大连接数
                        .minSize(5)                         // 最小空闲连接数
                        .maxWaitTime(3, TimeUnit.SECONDS))  // 获取连接最大等待时间
                .applyToSocketSettings(builder -> builder
                        .connectTimeout(3, TimeUnit.SECONDS)
                        .readTimeout(5, TimeUnit.SECONDS))
                .build();

        // 3. 创建 MongoClient（注意：实际项目中应作为全局单例复用，切勿每次请求新建）
        try (MongoClient mongoClient = MongoClients.create(settings)) {

            // 获取数据库和集合（不存在时会在首次写入数据自动创建）
            MongoDatabase database = mongoClient.getDatabase("test_db");
            MongoCollection<Document> userCollection = database.getCollection("users");

            // ==================== 新增 (Create) ====================
            Document newUser = new Document("name", "Alice")
                    .append("age", 28)
                    .append("role", "Developer")
                    .append("skills", Arrays.asList("Java", "MongoDB"));

            InsertOneResult insertResult = userCollection.insertOne(newUser);
            System.out.println("插入成功，文档 _id: " + insertResult.getInsertedId());

            // ==================== 查询 (Read) ====================
            // 使用 Filters 构建安全、可读的查询条件
            Document foundUser = userCollection.find(
                    Filters.and(
                            Filters.eq("name", "Alice"),
                            Filters.gte("age", 18)
                    )
            ).first();

            if (foundUser != null) {
                System.out.println("查询结果: " + foundUser.toJson());
            }

            // 遍历多条查询结果
            System.out.println("--- 所有 Developer 列表 ---");
            userCollection.find(Filters.eq("role", "Developer"))
                    .limit(10)
                    .forEach(doc -> System.out.println(doc.getString("name") + " - " + doc.getInteger("age")));

            // ==================== 更新 (Update) ====================
            UpdateResult updateResult = userCollection.updateOne(
                    Filters.eq("name", "Alice"),
                    Updates.combine(
                            Updates.set("age", 29),
                            Updates.push("skills", "Spring Boot")
                    )
            );
            System.out.println("更新匹配条数: " + updateResult.getMatchedCount() + ", 修改条数: " + updateResult.getModifiedCount());

            // ==================== 删除 (Delete) ====================
            DeleteResult deleteResult = userCollection.deleteOne(Filters.eq("name", "Alice"));
            System.out.println("删除条数: " + deleteResult.getDeletedCount());
        }
    }
}