package com.venuevista.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Translates a cloud-provider {@code DATABASE_URL} (e.g. {@code postgres://user:pass@host:port/db})
 * into Spring Boot's {@code spring.datasource.*} properties when {@code SPRING_DATASOURCE_URL}
 * is not explicitly set.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		if (environment.containsProperty("SPRING_DATASOURCE_URL")) {
			return;
		}
		String databaseUrl = environment.getProperty("DATABASE_URL");
		if (databaseUrl == null || databaseUrl.isBlank()) {
			return;
		}

		Map<String, Object> props = new HashMap<>();
		if (databaseUrl.startsWith("jdbc:")) {
			props.put("spring.datasource.url", databaseUrl);
		} else if (databaseUrl.startsWith("postgres://") || databaseUrl.startsWith("postgresql://")) {
			URI uri = URI.create(databaseUrl);
			StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://")
					.append(uri.getHost());
			if (uri.getPort() != -1) {
				jdbcUrl.append(':').append(uri.getPort());
			}
			jdbcUrl.append(uri.getPath() != null ? uri.getPath() : "");
			if (uri.getQuery() != null && !uri.getQuery().isBlank()) {
				jdbcUrl.append('?').append(uri.getQuery());
			}
			props.put("spring.datasource.url", jdbcUrl.toString());

			String userInfo = uri.getRawUserInfo();
			if (userInfo != null && !userInfo.isBlank()) {
				int colon = userInfo.indexOf(':');
				if (colon >= 0) {
					props.put("spring.datasource.username", decode(userInfo.substring(0, colon)));
					props.put("spring.datasource.password", decode(userInfo.substring(colon + 1)));
				} else {
					props.put("spring.datasource.username", decode(userInfo));
				}
			}
		}

		if (!props.isEmpty()) {
			environment.getPropertySources().addFirst(new MapPropertySource("databaseUrl", props));
		}
	}

	private static String decode(String value) {
		return URLDecoder.decode(value, StandardCharsets.UTF_8);
	}
}
