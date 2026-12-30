package com.jai.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

	@Bean
	public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
		return builder.routes()
				// Direct routes
				.route("quiz-service", r -> r.path("/quiz/**")
						.uri("lb://QUIZ-SERVICE"))
				.route("question-service", r -> r.path("/question/**")
						.uri("lb://QUESTION-SERVICE"))
				// Prefixed routes for quiz-service
				.route("quiz-service-lower", r -> r.path("/quiz-service/**")
						.filters(f -> f.stripPrefix(1))
						.uri("lb://QUIZ-SERVICE"))
				.route("quiz-service-upper", r -> r.path("/QUIZ-SERVICE/**")
						.filters(f -> f.stripPrefix(1))
						.uri("lb://QUIZ-SERVICE"))
				// Prefixed routes for question-service
				.route("question-service-lower", r -> r.path("/question-service/**")
						.filters(f -> f.stripPrefix(1))
						.uri("lb://QUESTION-SERVICE"))
				.route("question-service-upper", r -> r.path("/QUESTION-SERVICE/**")
						.filters(f -> f.stripPrefix(1))
						.uri("lb://QUESTION-SERVICE"))
				.route("result-service", r -> r.path("/result/**")
						.uri("lb://RESULT-SERVICE"))
				.build();
	}

}


