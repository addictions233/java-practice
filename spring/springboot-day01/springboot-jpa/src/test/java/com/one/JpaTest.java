package com.one;

import com.one.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.persistence.*;
import javax.persistence.criteria.*;

@SpringBootTest
public class JpaTest {

    @Test
    public void jpaTest() {
        // 与 persistence.xml 配置文件中的 name="jpa-demo" 对应
        EntityManagerFactory entityManagerFactory = Persistence.createEntityManagerFactory("jpa-demo");
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        // 把对象添加到数据库中
        User user = new User();
        user.setId(668);
        user.setName("test4");
        user.setAge(19);
        user.setUsername("jpa-1");
        user.setRealName("jpa持久层规范");
        // 保存数据
        entityManager.persist(user);
        // 提交事务
        transaction.commit();
        entityManager.close();
    }

    @Test
    public void createQueryTest() {
        EntityManagerFactory entityManagerFactory = Persistence.createEntityManagerFactory("jpa-demo");
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        // 这种不是写的原生的sql, 而是写 qlString (jpql)
        Query query = entityManager.createQuery("select u from User u where u.id = ?1");
        query.setParameter(1, 4);

        User user = (User) query.getSingleResult();
        System.out.println(user);
    }

    @Test
    public void criteriaQueryTest() {
        EntityManagerFactory entityManagerFactory = Persistence.createEntityManagerFactory("jpa-demo");
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

        CriteriaQuery<User> criteriaQuery = criteriaBuilder.createQuery(User.class);
        Root<User> root = criteriaQuery.from(User.class);
        Predicate idPredicate = criteriaBuilder.equal(root.get("id"), 4);
        criteriaQuery.where(idPredicate);

        TypedQuery<User> query = entityManager.createQuery(criteriaQuery);
        User user = query.getSingleResult();
        System.out.println(user);
    }

    @Test
    public void criteriaUpdateTest() {
        EntityManagerFactory entityManagerFactory = Persistence.createEntityManagerFactory("jpa-demo");
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaUpdate<User> criteriaUpdate = criteriaBuilder.createCriteriaUpdate(User.class);
        Root<User> root = criteriaUpdate.from(User.class);

        criteriaUpdate.set(root.get("username"), "haha");

        Predicate idPredicate = criteriaBuilder.equal(root.get("id"), 4);
        criteriaUpdate.where(idPredicate);

        entityManager.getTransaction().begin();
        Query query = entityManager.createQuery(criteriaUpdate);
        int i = query.executeUpdate();
        entityManager.getTransaction().commit();

        System.out.println("更新了多少条记录：" + i);

        entityManager.close();
    }

    @Test
    public void criteriaDeleteTest() {
        EntityManagerFactory entityManagerFactory = Persistence.createEntityManagerFactory("jpa-demo");
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaDelete<User> criteriaDelete = criteriaBuilder.createCriteriaDelete(User.class);
        Root<User> root = criteriaDelete.from(User.class);

        Predicate idPredicate = criteriaBuilder.equal(root.get("id"), 4);
        criteriaDelete.where(idPredicate);

        entityManager.getTransaction().begin();
        Query query = entityManager.createQuery(criteriaDelete);
        int i = query.executeUpdate();
        entityManager.getTransaction().commit();

        System.out.println("删除了多少条记录：" + i);

        entityManager.close();
    }
}
