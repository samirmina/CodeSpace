package web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import services.PomodoroService;
import services.SettingsService;
import services.TaskService;
import services.UserService;
import web.controller.GlobalExceptionHandler;
import web.controller.WebController;
import web.renderer.HtmlRenderer;
import web.security.RateLimitingFilter;
import web.security.SecurityConfig;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = WebController.class)
@AutoConfigureMockMvc(addFilters = true)
@Import({SecurityConfig.class, RateLimitingFilter.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = {
        "server.port=0",
        "app.csp.strict=false",
        "management.endpoints.web.exposure.include=health"
})
class SmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private HtmlRenderer htmlRenderer;
    @MockBean private TaskService taskService;
    @MockBean private UserService userService;
    @MockBean private PomodoroService pomodoroService;
    @MockBean private SettingsService settingsService;
    @MockBean private web.security.RateLimiter rateLimiter;

    @org.junit.jupiter.api.BeforeEach
    void allowRequests() {
        org.mockito.Mockito.when(rateLimiter.allow(org.mockito.Mockito.anyString(), org.mockito.Mockito.anyInt(), org.mockito.Mockito.anyLong()))
                .thenReturn(true);
        org.mockito.Mockito.when(rateLimiter.allow(org.mockito.Mockito.anyString())).thenReturn(true);
    }
    @MockBean private web.security.CustomOAuth2UserService customOAuth2UserService;
    @MockBean private web.security.OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
    @MockBean private org.springframework.security.oauth2.client.registration.ClientRegistrationRepository clientRegistrationRepository;

    @Test
    void loginPageReturnsOk() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void timerRedirectsWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/timer")).andExpect(status().is3xxRedirection());
    }
}
