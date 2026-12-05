package com.one.dao;

import com.one.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import javax.transaction.Transactional;

/**
 * 在Spring中给我们提供的JPA对持久层框架做了统一的封装，而且本质上就是基于HibernateJPA来实现的，
 * 所以我们在使用的时候也可以通过SpringDataJPA的API来操作dao的接口只需要继承JpaRepository接口即可
 *
 */
public interface IUserDao extends JpaRepository<User,Integer> {

    /**
     * JPQL中是没有limit的，JPQL希望做到的忽略底层数据库的特殊语法
     * @param name 查询参数
     * @return 查询结果
     */
    @Query("select u.name, u.age, u.username from User u where u.name = ?1")
    User queryByname(String name);

    /**
     * JPQL面向实体对象，原生SQL面向数据库表‌，这是最核心的区别。JPQL操作的是Java实体类和属性，由JPA自动翻译成对应数据库的SQL；
     * 原生SQL直接操作真实表名和列名，需设置nativeQuery = true
     * @param username 查询参数
     * @return 查询结果
     */
    @Query(value = "select u.name, u.age, u.username from User u where u.username = ?1 limit 1", nativeQuery = true)
    User queryByUsername(String username);

    /**
     * 如果要自定义的update，那么就需要用到@Modifying，并且需要在事务中，因此需要加上@Transactional
     * @param id 查询参数
     * @param username 查询参数
     */
    @Query("update User u set u.username = ?2 where u.id = ?1")
    @Modifying
    @Transactional
    void update(Long id, String username);

    /**
     * 直接通过方法名称来定义 jpql 语句
     * @param username 用户名
     * @param id id
     * @return User
     */
    User getFirstByUsernameEqualsIgnoreCaseAndIdAfter(String username, Integer id);
}
