package com.one;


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

	@Test
	void queryByIdTest() {
		User user = service.queryById(4);
		System.out.println(user);
	}
}
