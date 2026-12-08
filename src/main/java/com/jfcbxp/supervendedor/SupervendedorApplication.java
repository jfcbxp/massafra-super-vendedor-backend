package com.jfcbxp.supervendedor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.reactive.function.client.WebClient;
import reactivefeign.spring.config.EnableReactiveFeignClients;

@SpringBootApplication
@EnableScheduling
@EnableReactiveFeignClients(basePackages = "com.jfcbxp.supervendedor.client")
public class SupervendedorApplication {

	@Bean
	@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
	WebClient.Builder webClientBuilder() {
		return WebClient.builder();
	}

	public static void main(String[] args) {
		SpringApplication.run(SupervendedorApplication.class, args);
	}

}
