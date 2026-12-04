package web.security;

import models.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

public class AuthenticatedOAuth2User implements OAuth2User {

    private final User user;
    private final Map<String, Object> attributes;

    public AuthenticatedOAuth2User(User user, Map<String, Object> attributes) {
        this.user = user;
        this.attributes = attributes;
    }

    public User getUser() {
        return user;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.get_role().name()));
    }

    @Override
    public String getName() {
        return user.get_name();
    }

    public String getEmail() {
        return user.get_email();
    }
}
