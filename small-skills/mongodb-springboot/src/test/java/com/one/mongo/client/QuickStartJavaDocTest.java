package com.one.mongo.client;

import com.mongodb.client.*;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.one.mongo.client.MongoClientUtil;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 使用 java 客户端操作 mongodb
 */
public class QuickStartJavaDocTest {
    /**
     * 连接客户端（内置连接池）
     */
    private MongoClient client;

    /**
     * 数据库
     */
    private MongoDatabase db;

    /**
     * 文档集合: 集合相当于表, 文档相当于一条数据
     */
    private MongoCollection<Document> doc;

    @Before
    public void init() {
        client = MongoClientUtil.getClient();
        db = client.getDatabase("test_db");
        doc = db.getCollection("users");
    }

    /**
     * 插入三条数据
     */
    @Test
    public void insertDemo() {
        Document doc1 = new Document();
        doc1.append("username", "lijin");
        doc1.append("country", "China");
        doc1.append("age", 36);
        doc1.append("length", 178.75f);
        //存金额，使用BigDecimal这个数据类型
        doc1.append("salary", new BigDecimal("16565.22"));
        //添加“address”子文档
        Map<String, String> address1 = new HashMap<String, String>();
        address1.put("aCode", "0000");
        address1.put("add", "xxx000");
        doc1.append("address", address1);
        //添加“favorites”子文档，其中两个属性是数组
        Map<String, Object> favorites1 = new HashMap<String, Object>();
        favorites1.put("movies", Arrays.asList("爱死机", "光环"));
        favorites1.put("cites", Arrays.asList("北京", "南京"));
        doc1.append("favorites", favorites1);

        Document doc2 = new Document();
        doc2.append("username", "yan");
        doc2.append("country", "China");
        doc2.append("age", 30);
        doc2.append("length", 185.75f);
        doc2.append("salary", new BigDecimal("38888.22"));
        Map<String, String> address2 = new HashMap<>();
        address2.put("aCode", "411000");
        address2.put("add", "我的地址2");
        doc2.append("address", address2);
        Map<String, Object> favorites2 = new HashMap<>();
        favorites2.put("movies", Arrays.asList("西游记", "东游记"));
        favorites2.put("cites", Arrays.asList("西藏", "三亚"));
        doc2.append("favorites", favorites2);

        Document doc3 = new Document();
        doc3.append("username", "mic");
        doc3.append("country", "USA");
        doc3.append("age", 60);
        doc3.append("length", 180.75f);
        doc3.append("salary", new BigDecimal("3008888.22"));
        Map<String, String> address3 = new HashMap<>();
        address3.put("aCode", "411000");
        address3.put("add", "我的地址2");
        doc3.append("address", address3);
        Map<String, Object> favorites3 = new HashMap<>();
        favorites3.put("movies", Arrays.asList("卓别林", "牛顿的棺材板"));
        favorites3.put("cites", Arrays.asList("纽约", "洛杉矶"));
        doc3.append("favorites", favorites3);

        // 使用insertMany插入多条数据
        doc.insertMany(Arrays.asList(doc1, doc2, doc3));
    }

    /**
     * 查询出文档集合中所有记录  select * from  table
     */
    @Test
    public void testFindAll() {
        // 使用 find 方法查询所有记录
        FindIterable<Document> find = doc.find();
        find.forEach(document -> {
            System.out.println("id:" + document.getObjectId("_id"));
            System.out.println(document);
        });
    }

    //查
    @Test
    public void testFindAll222() {
        String userId = "1001";

        List<Bson> pipeline = Arrays.asList(
                Aggregates.project(Projections.include("begin", "end", "userId", "distance")),
                Aggregates.match(Filters.eq("userId", userId)),
                Aggregates.group("$userId", Accumulators.sum("distance", "$distance")),
                Aggregates.sort(Sorts.descending("distance")),
                Aggregates.project(Projections.fields(
                        Projections.excludeId(),
                        Projections.computed("userId", "$_id"),
                        Projections.include("distance")
                ))
        );

        doc.aggregate(pipeline).forEach(System.out::println);
    }

    /**
     * 查询出文档集合中的记录（过滤1）
     */
    @Test
    public void testFindFilter1() {
        // 定义数据过滤器，喜欢的城市中要包含"北京"、"南京"
        // mongo中的数据格式就是 Bson
        Bson all = Filters.all("favorites.cites", Arrays.asList("北京", "南京"));
        FindIterable<Document> find = doc.find(all);
        find.forEach(document -> {
            System.out.println("id:" + document.getObjectId("_id"));
            System.out.println(document);
        });
    }

    /**
     * 查询出文档集合中的记录（过滤2）
     */
    @Test
    public void testFindFilter2() {
        // 定义数据过滤器，country like '%ina%'  and ( country= 北京 or country = USA)
        String regexStr = ".*ina.*";
        Bson regex = Filters.regex("country", regexStr);
        Bson or = Filters.or(Filters.eq("favorites.cites", "北京"),
                Filters.eq("favorites.cites", "纽约"));
        Bson and = Filters.and(regex, or);
        FindIterable<Document> find = doc.find(and);
        find.forEach(document -> {
            System.out.println("id:" + document.getObjectId("_id"));
            System.out.println(document);
        });
    }

    @Test
    public void testUpdate1() {
        // 定义数据过滤器，username = 'cang'
        Bson eq = Filters.eq("username", "lijin");
        Bson set = Updates.set("age", 18);
        // 更新的字段.来自于Updates包的静态导入
        UpdateResult updateMany = doc.updateMany(eq, set);
        // 打印受影响的行数
        System.out.println("------------------>" + updateMany.getModifiedCount());

        //定义数据过滤器，favorites.cites  has "东莞"
        Bson eq2 = Filters.eq("username", "yan");

        Bson addEachToSet = Updates.addEachToSet("favorites.movies", Arrays.asList("小电影1 ", "小电影2"));
        UpdateResult updateMany2 = doc.updateMany(eq2, addEachToSet);
        System.out.println("------------------>" + updateMany2.getModifiedCount());
    }

    @Test
    public void testDelete() {

        Bson eq = Filters.eq("username", "yan");//定义数据过滤器，username='yan'
        DeleteResult deleteMany = doc.deleteMany(eq);
        System.out.println("------------------>" + deleteMany.getDeletedCount());//打印受影响的行数

        //定义数据过滤器，age > 50，所有过滤器的定义来自于Filter这个包的静态方法，需要频繁使用所以静态导入
        Bson gt = Filters.gt("age", 50);
        //定义数据过滤器，age < 100
        Bson lt = Filters.lt("age", 100);
        Bson and = Filters.and(gt, lt);//定义数据过滤器，将条件用and拼接
        DeleteResult deleteMany2 = doc.deleteMany(and);
        System.out.println("------------------>" + deleteMany2.getDeletedCount());//打印受影响的行数
    }


    @Test
    public void testTransaction() {
//		begin
//		update  users  set length= length-1  where username = ‘james’
//		update  users  set length= length+1  where username = ‘lison’
//		commit
        ClientSession clientSession = client.startSession();
        clientSession.startTransaction();
        Bson eq = Filters.eq("username", "james");
        Bson inc = Updates.inc("length", -1);
        doc.updateOne(clientSession, eq, inc);

        Bson eq2 = Filters.eq("username", "lison");
        Bson inc2 = Updates.inc("length", 1);

        doc.updateOne(clientSession, eq2, inc2);

        clientSession.commitTransaction();
        // clientSession.abortTransaction();

    }

}
