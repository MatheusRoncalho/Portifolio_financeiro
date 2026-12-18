package com.roncalho.financial_portfolio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FinancialPortfolioApplication {

	public static void main(String[] args) {
		SpringApplication.run(FinancialPortfolioApplication.class, args);
	}

}
