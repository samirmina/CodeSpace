package web.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.header.writers.frameoptions.XFrameOptionsHeaderWriter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomOAuth2UserService oAuth2UserService;
    private final OAuth2LoginSuccessHandler successHandler;
    private final RateLimitingFilter rateLimitingFilter;
    private final boolean cspStrict;

    public SecurityConfig(CustomOAuth2UserService oAuth2UserService,
                          OAuth2LoginSuccessHandler successHandler,
                          RateLimitingFilter rateLimitingFilter,
                          @Value("${app.csp.strict:true}") boolean cspStrict) {
        this.oAuth2UserService = oAuth2UserService;
        this.successHandler = successHandler;
        this.rateLimitingFilter = rateLimitingFilter;
        this.cspStrict = cspStrict;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
            )
            .addFilterBefore(rateLimitingFilter,
                org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/oauth2/**", "/error", "/webjars/**", "/css/**", "/js/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth -> oauth
                .loginPage("/login")
                .userInfoEndpoint(userInfo -> userInfo
                    .userService(oAuth2UserService)
                )
                .successHandler(successHandler)
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "POST"))
                .logoutSuccessUrl("/login")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
            )
            .sessionManagement(session -> {
                session.maximumSessions(1);
                session.sessionFixation().changeSessionId();
            })
            .headers(headers -> {
                headers.frameOptions(frame -> frame.deny());
                headers.addHeaderWriter(new StaticHeadersWriter("X-Content-Type-Options", "nosniff"));
                headers.addHeaderWriter(new StaticHeadersWriter("Referrer-Policy", "strict-origin-when-cross-origin"));
                headers.addHeaderWriter(new StaticHeadersWriter("Strict-Transport-Security",
                    "max-age=31536000; includeSubDomains; preload"));
                headers.addHeaderWriter(new StaticHeadersWriter("Content-Security-Policy",
                    cspStrict
                        ? "default-src 'self'; style-src 'self'; script-src 'self'; img-src 'self' data:; font-src 'self'; connect-src 'self'; frame-ancestors 'none'; base-uri 'self';"
                        : "default-src 'self'; style-src 'self' 'unsafe-inline'; script-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self'; connect-src 'self'; frame-ancestors 'none'; base-uri 'self';"));
            });

        return http.build();
    }
}
