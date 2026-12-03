package web.renderer.pages;

import models.User;
import org.springframework.stereotype.Component;
import web.renderer.AbstractPageRenderer;

@Component
public class HomeRenderer extends AbstractPageRenderer {

    public String renderHomePage(User currentUser, String csrfToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>Chronos — Pomodoro &amp; Task Manager</title>\n");
        sb.append(css());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");

        sb.append(renderNav(null, csrfToken));

        if (currentUser == null) {
            sb.append("<div class=\"card\" style=\"max-width: 700px; margin: 2rem auto;\">\n");
            sb.append("<h2>Welcome to Chronos</h2>\n");
            sb.append("<p>Chronos is a Pomodoro &amp; Task Manager built entirely in Java. Track your focus sessions, manage tasks, and view productivity reports — all in a clean, professional interface.</p>\n");
            sb.append("<h3>Key Features</h3>\n");
            sb.append("<ul>\n");
            sb.append("<li><strong>&#128325; Pomodoro Timer</strong> — timed focus sessions with task selection and custom duration</li>\n");
            sb.append("<li><strong>&#128391; Task Management</strong> — CRUD tasks with priority, status, tags, due dates, and user assignment</li>\n");
            sb.append("<li><strong>&#128103; Multi-User</strong> — role-based access (Admin, Developer, Manager) with per-user data isolation</li>\n");
            sb.append("<li><strong>&#128198; Sessions</strong> — track every pomodoro session and view active timers</li>\n");
            sb.append("<li><strong>&#128197; Reports</strong> — completion rates, top performers, and task status breakdowns</li>\n");
            sb.append("<li><strong>&#9881; Settings</strong> — theme, default duration, notifications, auto-start, and daily focus goals</li>\n");
            sb.append("</ul>\n");
            sb.append("<div class=\"card\" style=\"background: #e8f5e9; border: 1px solid #a5d6a7; border-radius: 8px; padding: 1.5rem; margin-top: 1rem;\">\n");
            sb.append("<h3>Sign In</h3>\n");
            sb.append("<p>Enter your email to sign in. If you don't have an account yet, one will be created for you automatically.</p>\n");
            sb.append("<form method=\"post\" action=\"/login\">\n");
            sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
            sb.append("<div class=\"form-group\">\n<label>Email Address</label><input type=\"email\" name=\"email\" class=\"form-control\" placeholder=\"you@example.com\" required/></div>\n");
            sb.append("<button type=\"submit\" class=\"btn btn-primary\" style=\"width: 100%;\">Sign In</button>\n");
            sb.append("</form>\n");
            sb.append("</div>\n");
        } else {
            sb.append("<div class=\"card\" style=\"max-width: 700px; margin: 2rem auto;\">\n");
            sb.append("<h2>Welcome back, ").append(escapeHtml(currentUser.get_name())).append("!</h2>\n");
            sb.append("<p>You're logged in as <strong>").append(escapeHtml(currentUser.get_name())).append("</strong> (").append(currentUser.get_role()).append(").</p>\n");
            sb.append("<div class=\"stat-grid\">\n");
            sb.append(renderStatCard("Timer", "Start a focus session"));
            sb.append(renderStatCard("Tasks", "Manage your task list"));
            sb.append(renderStatCard("Sessions", "View your pomodoro history"));
            sb.append(renderStatCard("Reports", "See your productivity stats"));
            sb.append("</div>\n");
            sb.append("<p>Choose a page from the navigation above to get started.</p>\n");
            sb.append("</div>\n");
        }

        sb.append("</div>\n</body>\n</html>");
        return sb.toString();
    }
}
