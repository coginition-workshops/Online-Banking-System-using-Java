package com.onlinebanking.account.client;

import com.onlinebanking.account.exception.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class AuthServiceClient {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceClient.class);

    private final RestTemplate restTemplate;
    private final String authServiceUrl;

    public AuthServiceClient(RestTemplate restTemplate,
                             @Value("${auth-service.url}") String authServiceUrl) {
        this.restTemplate = restTemplate;
        this.authServiceUrl = authServiceUrl;
    }

    public record TokenValidationResponse(
            boolean valid,
            String customerId,
            String customerName
    ) {}

    public TokenValidationResponse validateToken(String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<TokenValidationResponse> response = restTemplate.exchange(
                    authServiceUrl + "/api/auth/validate",
                    HttpMethod.GET,
                    entity,
                    TokenValidationResponse.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            }

            throw new UnauthorizedException("Invalid token");
        } catch (HttpClientErrorException.Unauthorized e) {
            log.warn("Token validation failed: {}", e.getMessage());
            throw new UnauthorizedException("Invalid or expired token");
        } catch (Exception e) {
            log.error("Error validating token with auth service: {}", e.getMessage());
            throw new UnauthorizedException("Unable to validate token");
        }
    }

    public boolean isCustomerValid(String customerId) {
        try {
            ResponseEntity<Void> response = restTemplate.getForEntity(
                    authServiceUrl + "/api/auth/customers/{customerId}",
                    Void.class,
                    customerId
            );
            return response.getStatusCode() == HttpStatus.OK;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (Exception e) {
            log.error("Error checking customer validity: {}", e.getMessage());
            return false;
        }
    }
}
