package com.nexusflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class NexusflowApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(NexusflowApiApplication.class, args);
	}
}