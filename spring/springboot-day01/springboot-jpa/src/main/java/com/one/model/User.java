package com.one.model;

import lombok.Data;

import javax.persistence.*;

/**
 * 在映射文件的位置，我们也可以通过注解的方式来替换掉映射文件
 */
@Data
@Entity // 使用的注解都是 jpa 规范中的注解
@Table(name = "tb_user")
@NamedQuery(name = "User.findByUsername",
        query = "select u from User u where u.username = ?1")
public class User {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "age")
    private Integer age;

    @Column(name = "user_name")
    private String username;

    @Column(name = "real_name")
    private String realName;

    @Column(name = "password")
    private String password;

    @Column(name = "i_id")
    private Integer dId;
}
