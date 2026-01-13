package com.a10networks.saas.services;

import com.a10networks.saas.configuration.DynamicClientRegistrationRepository;
import com.a10networks.saas.utils.A10LoginMsvcUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static com.a10networks.saas.utils.A10LoginMsvcUtils.decodeTokenToGetSingleAttribute;
import static com.a10networks.saas.utils.Constants.*;

@Service
public class TenantSecurityService {

    // ... (keep existing fields and methods)

    private static final Logger log = LoggerFactory.getLogger(TenantSecurityService.class);

    public String checkAndUpdateAccessTokenUsingAuthObject(OAuth2AuthenticationToken authentication) throws JsonProcessingException {
        log.info("inside checkAccessToken using object");
        OAuth2AuthorizedClient client = clientService.loadAuthorizedClient(
                authentication.getAuthorizedClientRegistrationId(),
                authentication.getName()
        );
        OAuth2AccessToken currentAccessToken = client.getAccessToken();
        OAuth2RefreshToken currentRefreshToken = client.getRefreshToken();
        String tenantName = (String) session.getAttribute("tenantName");
        if (currentAccessToken.getExpiresAt() != null && (currentAccessToken.getExpiresAt()
                .isBefore(Instant.now().plusSeconds(30))
                || currentAccessToken.getExpiresAt().isBefore(Instant.now()))) {
            log.debug("inside if condition of AuthObjectExpiry ");
            try {
                String response = getTokenObject(tenantName, currentRefreshToken.getTokenValue()).getBody().toString();
                processTokenAndUpdateClient(client, response, authentication);
                client = clientService.loadAuthorizedClient(
                        authentication.getAuthorizedClientRegistrationId(),
                        authentication.getName());
            } catch (HttpClientErrorException e) {
                log.error("Error refreshing token: " + e.getMessage());
                return handleTokenRefreshError(authentication);
            }
        }
        session.setAttribute("access_token", client.getAccessToken().getTokenValue());
        session.setAttribute("refresh_token", client.getRefreshToken().getTokenValue());
        return session.getAttribute("access_token").toString();
    }

    public String checkAndUpdateAccessTokenDirect(String token, OAuth2AuthenticationToken authentication) throws JsonProcessingException {
        log.info("inside directAccessToken update");
        long currentExpLong = Long.parseLong(decodeTokenToGetSingleAttribute(token, "exp").toString());
        Instant currentExp = Instant.ofEpochSecond(currentExpLong);
        OAuth2AuthorizedClient client = clientService.loadAuthorizedClient(
                authentication.getAuthorizedClientRegistrationId(),
                authentication.getName());
        if (currentExp.isBefore(Instant.now().plusSeconds(30)) || currentExp.isBefore(Instant.now())) {
            log.debug("inside if condition of direct");
            try {
                String response = getTokenObject(session.getAttribute("tenantName").toString(), session.getAttribute("refresh_token").toString()).getBody();
                processTokenAndUpdateClient(client, response, authentication);
                client = clientService.loadAuthorizedClient(
                        authentication.getAuthorizedClientRegistrationId(),
                        authentication.getName());
                session.setAttribute("access_token", client.getAccessToken().getTokenValue());
                session.setAttribute("refresh_token", client.getRefreshToken().getTokenValue());
            } catch (HttpClientErrorException e) {
                log.error("Error refreshing token: " + e.getMessage());
                return handleTokenRefreshError(authentication);
            }
        }
        return session.getAttribute("access_token").toString();
    }

    private String handleTokenRefreshError(OAuth2AuthenticationToken authentication) {
        // Clear the session
        session.invalidate();
        
        // Clear the security context
        SecurityContextHolder.clearContext();
        
        // You might want to set a flag in the session to indicate that re-authentication is needed
        session.setAttribute("needsReauthentication", true);
        
        // Return null or a special value to indicate that re-authentication is needed
        return null;
    }

    // ... (keep other existing methods)

}
