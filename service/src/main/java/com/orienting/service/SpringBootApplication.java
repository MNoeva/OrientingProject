package com.orienting.service;

import com.orienting.common.enums.UserRole;
import com.orienting.service.entity.UserEntity;
import com.orienting.service.service.AuthenticationService;
import com.orienting.service.service.UserService;
import com.orienting.service.util.Messages;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;

import java.io.IOException;
import java.util.Properties;

@org.springframework.boot.autoconfigure.SpringBootApplication
public class SpringBootApplication implements CommandLineRunner {
	@Autowired
	private UserService userService;
	@Autowired
	private AuthenticationService authenticationService;

	public static void main(String[] args) {
		SpringApplication.run(SpringBootApplication.class, args);
	}

	@Override
	public void run(String... args) throws IOException {
		Properties properties = new Properties();
		properties.load(getClass().getResourceAsStream(Messages.APPLICATION_PROPERTIES));

		String email = properties.getProperty(Messages.AUTH_EMAIL);
		String password = properties.getProperty(Messages.AUTH_PASSWORD);
		String name = properties.getProperty(Messages.AUTH_NAME);
		String ucn = properties.getProperty(Messages.AUTH_UCN);

		UserEntity admin = new UserEntity(email, password, name, name, ucn, UserRole.ADMIN);
		if(userService.getAllUsers(0, 1).getObjects().isEmpty()) authenticationService.register(admin);
	}
}
