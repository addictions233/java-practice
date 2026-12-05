package com.one;

import com.one.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.Test;

/**
 * 测试 hibernate 的使用, 用的都是 hibernate 的api
 * spring data jpa 底层依赖 hibernate
 */
public class HibernateTest {

    /**
     * Hibernate操作案例演示
     */
    @Test
    public void hibernateTest() {
        Configuration configuration = new Configuration();
        // 默认使用hibernate.cfg.xml
        configuration.configure();
        // 创建Session工厂
        SessionFactory factory = configuration.buildSessionFactory();
        // 创建Session
        Session session = factory.openSession();
        // 获取事务对象
        Transaction transaction = session.getTransaction();
        // 开启事务
        transaction.begin();
        // 把对象添加到数据库中
        User user = new User();
        user.setId(666);
        user.setName("test1");
        user.setAge(18);
        user.setUserName("hibernate-1");
        user.setRealName("持久层框架");
        session.save(user);
        transaction.commit();
        session.close();
    }

    @Test
    public void hibernateTest2() {
        // 使用的都是 hibernate 的接口
        StandardServiceRegistry standardServiceRegistry = new StandardServiceRegistryBuilder()
                .configure("hibernate.cfg.xml")
                .build();

        Metadata metadata = new MetadataSources(standardServiceRegistry)
                .getMetadataBuilder()
                .build();

        SessionFactory sessionFactory = metadata.getSessionFactoryBuilder().build();
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        // 把对象添加到数据库中
        User user = new User();
        user.setId(667);
        user.setName("test2");
        user.setAge(19);
        user.setUserName("hibernate-2");
        user.setRealName("持久层框架");
        session.persist(user);
        transaction.commit();
        session.close();
    }
}
