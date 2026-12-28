package com.wilwright.authentication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.wilwright.authentication.utils.HashUtils;

@SpringBootApplication
public class AuthenticationApplication {

	public static void main(String[] args) {
        EnvironmentConfig.init();
        
        HashUtils.SetSecretKey(EnvironmentConfig.getHashingSecretKey());

		SpringApplication.run(AuthenticationApplication.class, args);

        Logger.info("Authentication service ready");
	}

}
