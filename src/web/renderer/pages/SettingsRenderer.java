package web.renderer.pages;

import models.AppSettings;
import models.Role;
import models.User;
import org.springframework.stereotype.Component;
import web.renderer.AbstractPageRenderer;

@Component
public class SettingsRenderer extends AbstractPageRenderer {

    public String renderSettingsPage(User currentUser, AppSettings settings,
                                     Role role,
                                     String flashMessage, String flashType, String csrfToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>Chronos - Settings</title>\n");
        sb.append(csrfToken != null && !csrfToken.isEmpty() ? renderCsrfMetaTag(csrfToken) : "");
        sb.append(css());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");

        if (flashMessage != null && !flashMessage.isEmpty()) {
            sb.append(renderFlash(flashMessage, flashType));
        }

        sb.append(renderNav(currentUser, csrfToken));
        sb.append(renderUserBadge(currentUser));
        sb.append("<div class=\"card\">\n<h2>&#9881; Settings</h2>\n");
        sb.append("<div class=\"form-group\"><label>Theme</label>\n<select name=\"theme\" class=\"form-control\" onchange=\"this.form.submit()\">\n");
        sb.append("<option value=\"LIGHT\" ").append(settings.getTheme() == AppSettings.Theme.LIGHT ? "selected" : "").append(">Light</option>\n");
        sb.append("<option value=\"DARK\" ").append(settings.getTheme() == AppSettings.Theme.DARK ? "selected" : "").append(">Dark</option>\n");
        sb.append("</select></div>\n");
        sb.append("<form method=\"post\" action=\"/settings/theme\">\n");
        sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
        sb.append("<input type=\"hidden\" name=\"theme\" value=\"\"/>\n</form>\n");

        sb.append("<div class=\"form-group\"><label>Default Pomodoro Duration (minutes)</label><input type=\"number\" name=\"minutes\" class=\"form-control\" value=\"").append(settings.getDefaultPomodoroDuration()).append("\" min=\"1\" max=\"180\"/></div>\n");
        sb.append("<form method=\"post\" action=\"/settings/default-duration\">\n");
        sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
        sb.append("<input type=\"hidden\" name=\"minutes\" value=\"\"/>\n<button type=\"submit\" class=\"btn btn-primary btn-sm\">Update Duration</button>\n</form>\n");

        sb.append("<div class=\"form-group\"><label>Notification Sound</label><label style=\"margin-left: 0.5rem;\"><input type=\"checkbox\" name=\"enabled\" ").append(settings.isNotificationSound() ? "checked" : "").append(" onchange=\"this.form.submit()\"> Enabled</label></div>\n");
        sb.append("<form method=\"post\" action=\"/settings/notification-sound\">\n");
        sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
        sb.append("<input type=\"hidden\" name=\"enabled\" value=\"\"/>\n</form>\n");

        sb.append("<div class=\"form-group\"><label>Auto-start Next Session</label><label style=\"margin-left: 0.5rem;\"><input type=\"checkbox\" name=\"enabled\" ").append(settings.isAutoStartNextSession() ? "checked" : "").append(" onchange=\"this.form.submit()\"> Enabled</label></div>\n");
        sb.append("<form method=\"post\" action=\"/settings/auto-start\">\n");
        sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
        sb.append("<input type=\"hidden\" name=\"enabled\" value=\"\"/>\n</form>\n");

        sb.append("<div class=\"form-group\"><label>Show All Tasks</label><label style=\"margin-left: 0.5rem;\"><input type=\"checkbox\" name=\"enabled\" ").append(settings.isShowAllTasks() ? "checked" : "").append(" onchange=\"this.form.submit()\"> Enabled</label></div>\n");
        sb.append("<form method=\"post\" action=\"/settings/show-all-tasks\">\n");
        sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
        sb.append("<input type=\"hidden\" name=\"enabled\" value=\"\"/>\n</form>\n");

        sb.append("<div class=\"form-group\"><label>Daily Focus Goal (minutes)</label><input type=\"number\" name=\"goal\" class=\"form-control\" value=\"").append(settings.getDailyFocusGoal()).append("\" min=\"1\"/></div>\n");
        sb.append("<form method=\"post\" action=\"/settings/daily-focus-goal\">\n");
        sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
        sb.append("<input type=\"hidden\" name=\"goal\" value=\"\"/>\n<button type=\"submit\" class=\"btn btn-primary btn-sm\">Update Goal</button>\n</form>\n");

        sb.append("<div style=\"margin-top: 1rem;\"><p><strong>Role:</strong> ").append(role).append("</p>\n");
        sb.append("</div>\n</div>\n</div>\n</body>\n</html>");
        return sb.toString();
    }
}
