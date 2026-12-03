package web.renderer.pages;

import models.Pomodoro;
import models.User;
import org.springframework.stereotype.Component;
import web.renderer.AbstractPageRenderer;

import java.util.List;

@Component
public class SessionsRenderer extends AbstractPageRenderer {

    public String renderSessionsPage(User currentUser, List<Pomodoro> pomodoros,
                                     int totalSessions, int totalFocusMinutes, int activeDays,
                                     double averageSessions,
                                     String flashMessage, String flashType, String csrfToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>Chronos - Sessions</title>\n");
        sb.append(csrfToken != null && !csrfToken.isEmpty() ? renderCsrfMetaTag(csrfToken) : "");
        sb.append(css());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");

        if (flashMessage != null && !flashMessage.isEmpty()) {
            sb.append(renderFlash(flashMessage, flashType));
        }

        sb.append(renderNav(currentUser, csrfToken));
        sb.append(renderUserBadge(currentUser));
        sb.append("<div class=\"card\">\n<h2>&#128198; Sessions</h2>\n");
        sb.append("<div class=\"stat-grid\">\n");
        sb.append(renderStatCard("Total Sessions", String.valueOf(totalSessions)));
        sb.append(renderStatCard("Focus Minutes", String.valueOf(totalFocusMinutes)));
        sb.append(renderStatCard("Active Days", String.valueOf(activeDays)));
        sb.append(renderStatCard("Avg Sessions/Task", String.format("%.1f", averageSessions)));
        sb.append("</div>\n");

        sb.append("<table class=\"table\">\n<thead>\n<tr><th>Task</th><th>Duration</th><th>Sessions</th><th>Status</th><th>Actions</th></tr>\n</thead>\n<tbody>\n");
        if (pomodoros != null) {
            for (Pomodoro p : pomodoros) {
                sb.append("<tr>\n");
                sb.append("<td>").append(escapeHtml(p.get_task_name())).append("</td>\n");
                sb.append("<td>").append(p.get_duration_minutes()).append(" min</td>\n");
                sb.append("<td>").append(p.get_completed_sessions()).append("</td>\n");
                sb.append("<td><span class=\"badge ").append(p.is_active() ? "badge-status-in-progress" : "badge-status-completed").append("\">").append(p.is_active() ? "Active" : "Stopped").append("</span></td>\n");
                sb.append("<td>\n");
                sb.append("<form method=\"post\" action=\"/sessions/").append(p.get_id()).append("/reset\" style=\"display:inline;\">\n");
                sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
                sb.append("<button class=\"btn btn-outline btn-sm\">Reset</button></form> ");
                sb.append("<form method=\"post\" action=\"/sessions/").append(p.get_id()).append("/delete\" style=\"display:inline;\" onsubmit=\"return confirm('Delete this session?');\">\n");
                sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
                sb.append("<button class=\"btn btn-danger btn-sm\">Delete</button></form>\n");
                sb.append("</td>\n");
                sb.append("</tr>\n");
            }
        }
        sb.append("</tbody>\n</table>\n");
        if (pomodoros == null || pomodoros.isEmpty()) {
            sb.append("<div class=\"empty-state\">No sessions found.</div>\n");
        }
        sb.append("</div>\n</div>\n</body>\n</html>");
        return sb.toString();
    }
}
