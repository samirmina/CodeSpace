package web.renderer.pages;

import org.springframework.stereotype.Component;
import web.renderer.AbstractPageRenderer;

import java.util.List;

@Component
public class LoginRenderer extends AbstractPageRenderer {

    public String renderLoginPage(List<String> providers, String flashMessage, String flashType,
                                  String csrfToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>Chronos - Login</title>\n");
        sb.append(css());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");

        if (flashMessage != null && !flashMessage.isEmpty()) {
            sb.append(renderFlash(flashMessage, flashType));
        }

        sb.append("<div class=\"card\" style=\"max-width: 500px; margin: 2rem auto;\">\n");
        sb.append("<h2 style=\"text-align: center; margin-bottom: 1.5rem;\">&#128274; Chronos - Sign In</h2>\n");

        if (providers == null || providers.isEmpty()) {
            sb.append("<div class=\"empty-state\">No authentication providers configured. Please contact an administrator.</div>\n");
        } else {
            sb.append("<p style=\"text-align: center; margin-bottom: 1.5rem; color: #555;\">Sign in with your account:</p>\n");
            sb.append("<div style=\"display: flex; flex-direction: column; gap: 0.75rem;\">\n");
            for (String provider : providers) {
                String label = provider.substring(0, 1).toUpperCase() + provider.substring(1);
                sb.append("<a href=\"/oauth2/authorization/").append(provider).append("\" class=\"btn btn-primary\" style=\"width: 100%; text-align: center;\">&#128270; Continue with ").append(escapeHtml(label)).append("</a>\n");
            }
            sb.append("</div>\n");
        }

        sb.append("</div>\n</div>\n</body>\n</html>");
        return sb.toString();
    }
}
