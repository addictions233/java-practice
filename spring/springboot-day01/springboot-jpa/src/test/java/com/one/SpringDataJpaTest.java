package com.one;


import com.mysql.cj.x.protobuf.MysqlxCrud;
import com.one.dao.IUserDao;
import com.one.model.User;
import com.one.service.IUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class SpringDataJpaTest {

	@Autowired
	private IUserService service;

	@Autowired
	private IUserDao userDao;

	@Test
	public void queryByIdTest() {
		User user = service.queryById(4);
		System.out.println(user);
	}

	@Test
	public void queryByNameTest() {
		User user = userDao.queryByname("张三");
		System.out.println(user);
	}

	@Test
	public void queryByUsernameTest() {
		User user = userDao.queryByUsername("hibernate-1");
		System.out.println(user);
	}

	@Test
	public void getFirstByUsernameEqualsIgnoreCaseAndIdAfterTest() {
		User user = userDao.getFirstByUsernameEqualsIgnoreCaseAndIdAfter("hibernate-1", 1);
		System.out.println(user);
	}

}
