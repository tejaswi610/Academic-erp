
package com.academic.erp.service;

import com.academic.erp.entity.AppUser;
import com.academic.erp.entity.Role;
import com.academic.erp.repository.AppUserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomOAuth2UserService {

    private final AppUserRepository userRepository;
    private final Set<String> adminEmails;

    public CustomOAuth2UserService(
            AppUserRepository userRepository,
            @Value("${app.admin-emails:}") String adminEmails) {

        this.userRepository = userRepository;

        this.adminEmails = Arrays.stream(adminEmails.split(","))
                .map(String::trim)
                .filter(email -> !email.isEmpty())
                .map(email -> email.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    public OidcUser loadUser(OidcUserRequest userRequest)
            throws OAuth2AuthenticationException {

        OidcUser googleUser =
                new OidcUserService().loadUser(userRequest);

        String email = googleUser.getEmail();
        String name = googleUser.getFullName();
        String googleId = googleUser.getSubject();

        Boolean emailVerified =
                googleUser.getAttribute("email_verified");

        if (email == null || googleId == null
                || !Boolean.TRUE.equals(emailVerified)) {

            throw new OAuth2AuthenticationException(
                    "Google account must have a verified email address"
            );
        }

        email = email.toLowerCase(Locale.ROOT);

        Role role = adminEmails.contains(email)
                ? Role.ADMIN
                : Role.USER;

        AppUser appUser = userRepository.findByEmail(email)
                .orElseGet(AppUser::new);

        appUser.setEmail(email);
        appUser.setName(name);
        appUser.setGoogleId(googleId);
        appUser.setRole(role);

        userRepository.save(appUser);

        Set<org.springframework.security.core.GrantedAuthority>
                authorities = new HashSet<>(googleUser.getAuthorities());

        authorities.add(
                new SimpleGrantedAuthority("ROLE_" + role.name())
        );

        return new DefaultOidcUser(
                authorities,
                googleUser.getIdToken(),
                googleUser.getUserInfo(),
                "sub"
        );
    }
}
