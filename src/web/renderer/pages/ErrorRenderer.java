package web.renderer.pages;

import org.springframework.stereotype.Component;
import web.renderer.AbstractPageRenderer;

@Component
public class ErrorRenderer extends AbstractPageRenderer {

    public String renderErrorPage(String errorMessage, String stackTrace) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>Chronos - Error</title>\n");
        sb.append(css());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");
        sb.append("<div class=\"card\" style=\"max-width: 800px; margin: 2rem auto;\">\n");
        sb.append("<h2 style=\"color: #c62828;\">&#9888; Error</h2>\n");
        sb.append("<div class=\"flash-error\">").append(escapeHtml(errorMessage)).append("</div>\n");
        sb.append("<a href=\"/login\" class=\"btn btn-primary\">Back to Login</a>\n");
        sb.append("</div>\n</div>\n</body>\n</html>");
        return sb.toString();
    }
}
