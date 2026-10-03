package com.demo.sipe;

import org.springframework.boot.SpringApplication;

public class TestSipeApplication {

	public static void main(String[] args) {
		SpringApplication.from(SipeApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
