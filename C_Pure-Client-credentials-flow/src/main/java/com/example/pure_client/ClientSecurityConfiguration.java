package com.example.pure_client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.InMemoryOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ClientSecurityConfiguration {

	@Bean
	RestTemplate restTemplate() {

		return new RestTemplate();
	}

	@Bean
	OAuth2AuthorizedClientService oAuth2AuthorizedClientService(ClientRegistrationRepository client) {

		return new InMemoryOAuth2AuthorizedClientService(client);
	}

	@Bean
	OAuth2AuthorizedClientManager oAuth2AuthorizedClientManager(ClientRegistrationRepository repos,
			OAuth2AuthorizedClientService client) {
		var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(repos, client);
		OAuth2AuthorizedClientProvider provider = OAuth2AuthorizedClientProviderBuilder.builder().clientCredentials()
				.build();

		manager.setAuthorizedClientProvider(provider);

		return manager;
	}

	@Bean

	CommandLineRunner run(OAuth2AuthorizedClientManager manager, RestTemplate rest,
			@Value("${service2.url}") String service2Url) {

		return args -> {

			var authRequest = OAuth2AuthorizeRequest.withClientRegistrationId("keycloak-client").principal("machine")
					.build();

			var client = manager.authorize(authRequest);
			String token = client.getAccessToken().getTokenValue();
			HttpHeaders headers = new HttpHeaders();
			headers.setBearerAuth(token);

			var resp = rest.exchange(service2Url + "/data", HttpMethod.GET, new HttpEntity<>(headers), String.class);

			System.out.println("Response from Service 2: " + resp);
		};

	}

}
