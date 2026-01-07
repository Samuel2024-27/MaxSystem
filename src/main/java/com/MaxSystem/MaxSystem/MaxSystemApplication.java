package com.MaxSystem.MaxSystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = "com.MaxSystem.MaxSystem")
public class MaxSystemApplication {

	public static void main(String[] args) {

        SpringApplication.run(MaxSystemApplication.class, args);
	}

}
