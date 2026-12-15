package com.rafaelsalmeida_dev.pistis_finance;

import org.springframework.boot.SpringApplication;

public class TestPistisFinanceApplication {

	public static void main(String[] args) {
		SpringApplication.from(PistisFinanceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
