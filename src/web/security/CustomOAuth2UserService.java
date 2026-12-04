package web.security;

import models.Role;
import models.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import services.PostgresUserDAO;
import services.UserService;

import java.util.Map;

@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final PostgresUserDAO postgresUserDAO;
    private final UserService userService;
    private final Role defaultOAuth2Role;

    public CustomOAuth2UserService(PostgresUserDAO postgresUserDAO,
                                   UserService userService,
                                   @Value("${app.oauth2.default-role:DEVELOPER}") String defaultOAuth2RoleCsv) {
        this.postgresUserDAO = postgresUserDAO;
        this.userService = userService;
        Role role;
        try {
            role = Role.valueOf(defaultOAuth2RoleCsv != null ? defaultOAuth2RoleCsv.trim() : "DEVELOPER");
        } catch (IllegalArgumentException e) {
            role = Role.DEVELOPER;
        }
        this.defaultOAuth2Role = role;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate =
            new org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService();

        OAuth2User oAuth2User = delegate.loadUser(userRequest);
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String email = extractEmail(attributes, registrationId);
        String name = extractName(attributes, registrationId);

        if (email == null || email.isEmpty()) {
            throw new OAuth2AuthenticationException("No email address provided by OAuth2 provider: " + registrationId);
        }

        User user = postgresUserDAO.getUserByEmail(email);
        if (user == null) {
            user = userService.create_user(name, email, defaultOAuth2Role);
        }

        return new AuthenticatedOAuth2User(user, attributes);
    }

    private String extractEmail(Map<String, Object> attributes, String registrationId) {
        switch (registrationId) {
            case "apple":
                return asString(attributes.get("email"));
            case "discord":
                return asString(attributes.get("email"));
            case "slack":
                return asString(attributes.get("email"));
            default:
                String email = asString(attributes.get("email"));
                if (email != null) return email;
                Object profileObj = attributes.get("profile");
                if (profileObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> profile = (Map<String, Object>) profileObj;
                    return asString(profile.get("email"));
                }
                return asString(attributes.get("preferred_username"));
        }
    }

    private String extractName(Map<String, Object> attributes, String registrationId) {
        switch (registrationId) {
            case "apple":
                Object appleNameObj = attributes.get("name");
                if (appleNameObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> appleName = (Map<String, Object>) appleNameObj;
                    String first = asString(appleName.get("firstName"));
                    String last = asString(appleName.get("lastName"));
                    if (first != null && last != null) return first + " " + last;
                    if (first != null) return first;
                }
                return asString(attributes.get("email"));
            case "discord":
                String username = asString(attributes.get("username"));
                String discriminator = asString(attributes.get("discriminator"));
                if (username != null) {
                    return discriminator != null ? username + "#" + discriminator : username;
                }
                return asString(attributes.get("global_name"));
            case "slack":
                return asString(attributes.get("real_name"));
            case "linkedin":
                String first = asString(attributes.get("localizedFirstName"));
                String last = asString(attributes.get("localizedLastName"));
                if (first != null && last != null) return first + " " + last;
                return asString(attributes.get("name"));
            default:
                String name = asString(attributes.get("name"));
                if (name != null) return name;
                String givenName = asString(attributes.get("given_name"));
                String familyName = asString(attributes.get("family_name"));
                if (givenName != null) {
                    return familyName != null ? givenName + " " + familyName : givenName;
                }
                String email = asString(attributes.get("email"));
                return email != null ? email.split("@")[0] : "user";
        }
    }

    private String asString(Object value) {
        return value instanceof String ? (String) value : null;
    }
}
