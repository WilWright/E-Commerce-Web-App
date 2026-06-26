package com.wilwright.authentication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AuthenticationApplication {

	public static void main(String[] args) {
        EnvironmentConfig.init();
		SpringApplication.run(AuthenticationApplication.class, args);
        Logger.info("Authentication ready");
	}

}
