package com.example.reminder.security;

import com.example.reminder.entity.User;
import com.example.reminder.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserService userService;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String email = extractEmail(provider, attributes);
        String username = extractUsername(provider, attributes);
        String name = extractName(provider, attributes);

        log.info("OAuth2 login attempt: provider={}, email={}, username={}", provider, email, username);

        // Создаем или получаем пользователя
        User user = findOrCreateUser(email, username, name);

        return new CustomOAuth2User(oAuth2User, user);
    }

    private String extractEmail(String provider, Map<String, Object> attributes) {
        if ("google".equals(provider)) {
            return (String) attributes.get("email");
        } else if ("github".equals(provider)) {
            return (String) attributes.get("email");
        }
        return null;
    }

    private String extractUsername(String provider, Map<String, Object> attributes) {
        if ("google".equals(provider)) {
            String email = (String) attributes.get("email");
            return email != null ? email.split("@")[0] : "user_" + System.currentTimeMillis();
        } else if ("github".equals(provider)) {
            return (String) attributes.get("login");
        }
        return "user_" + System.currentTimeMillis();
    }

    private String extractName(String provider, Map<String, Object> attributes) {
        if ("google".equals(provider)) {
            return (String) attributes.get("name");
        } else if ("github".equals(provider)) {
            return (String) attributes.get("name");
        }
        return null;
    }

    private User findOrCreateUser(String email, String username, String name) {
        if (email != null && userService.existsByEmail(email)) {
            return userService.getUserByEmail(email);
        }

        if (userService.existsByUsername(username)) {
            username = username + "_" + UUID.randomUUID().toString().substring(0, 5);
        }

        String displayName = name != null ? name : username;
        String password = UUID.randomUUID().toString();

        return userService.createUser(username, email != null ? email : username + "@example.com", password);
    }
}