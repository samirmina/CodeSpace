package web.renderer;

import models.Role;
import models.User;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * AbstractPageRenderer - shared rendering utilities used by all page renderers.
 * Holds the global CSS, HTML escaping, and common page chrome (nav, badges, stat cards, flash messages).
 */
@Component
public abstract class AbstractPageRenderer {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final String CSS = buildCss();

    private static String buildCss() {
        StringBuilder s = new StringBuilder();
        s.append("<style>");
        s.append("* { box-sizing: border-box; margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }");
        s.append("body { background: #f5f7fa; color: #333; line-height: 1.6; }");
        s.append(".container { max-width: 1200px; margin: 0 auto; padding: 1rem; }");
        s.append(".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 1.5rem 2rem; border-radius: 12px 12px 0 0; display: flex; justify-content: space-between; align-items: center; }");
        s.append(".header h1 { font-size: 1.75rem; }");
        s.append(".nav { display: flex; gap: 0.5rem; }");
        s.append(".nav a { padding: 0.75rem 1.25rem; background: rgba(255,255,255,0.15); color: white; text-decoration: none; border-radius: 8px; font-size: 0.95rem; transition: all 0.2s; }");
        s.append(".nav a:hover { background: rgba(255,255,255,0.25); }");
        s.append(".nav a.active { background: white; color: #667eea; font-weight: 600; }");
        s.append(".card { background: white; border-radius: 12px; padding: 1.5rem; box-shadow: 0 4px 20px rgba(0,0,0,0.08); margin-bottom: 1.5rem; }");
        s.append(".card h2 { font-size: 1.5rem; color: #333; margin-bottom: 1rem; display: flex; align-items: center; gap: 0.5rem; }");
        s.append(".btn { padding: 0.75rem 1.5rem; border: none; border-radius: 8px; cursor: pointer; font-weight: 600; font-size: 0.95rem; transition: all 0.2s; text-decoration: none; display: inline-block; }");
        s.append(".btn-primary { background: #667eea; color: white; }");
        s.append(".btn-primary:hover { background: #5568d3; }");
        s.append(".btn-success { background: #4caf7a; color: white; }");
        s.append(".btn-success:hover { background: #43a047; }");
        s.append(".btn-warning { background: #f57c00; color: white; }");
        s.append(".btn-warning:hover { background: #ef6c00; }");
        s.append(".btn-danger { background: #c62828; color: white; }");
        s.append(".btn-danger:hover { background: #b71c1c; }");
        s.append(".btn-outline { background: transparent; color: #667eea; border: 2px solid #667eea; }");
        s.append(".btn-outline:hover { background: #667eea; color: white; }");
        s.append(".btn-sm { padding: 0.4rem 0.8rem; font-size: 0.85rem; }");
        s.append(".user-badge { display: inline-block; padding: 0.25rem 0.75rem; background: #e8e8e8; color: #555; border-radius: 20px; font-size: 0.85rem; font-weight: 600; margin-bottom: 1rem; }");
        s.append(".user-badge.guest { background: #c62828; color: white; }");
        s.append(".user-badge.admin { background: #1565c0; color: white; }");
        s.append(".user-badge.developer { background: #2e7d32; color: white; }");
        s.append(".user-badge.manager { background: #f57c00; color: white; }");
        s.append(".form-group { margin-bottom: 1rem; }");
        s.append(".form-group label { display: block; font-weight: 600; color: #555; margin-bottom: 0.4rem; }");
        s.append(".form-control { width: 100%; padding: 0.75rem; border: 1px solid #ddd; border-radius: 8px; font-size: 0.95rem; }");
        s.append(".form-control:focus { outline: none; border-color: #667eea; }");
        s.append(".table { width: 100%; border-collapse: collapse; }");
        s.append(".table th, .table td { padding: 0.75rem; text-align: left; border-bottom: 1px solid #e8e8e8; }");
        s.append(".table th { color: #667eea; font-size: 0.85rem; text-transform: uppercase; font-weight: 600; }");
        s.append(".table tbody tr:hover { background: #f8f9fa; }");
        s.append(".stat-card { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; border-radius: 12px; padding: 1.5rem; text-align: center; }");
        s.append(".stat-card h3 { font-size: 2rem; margin-bottom: 0.25rem; }");
        s.append(".stat-card p { font-size: 0.9rem; opacity: 0.9; }");
        s.append(".stat-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1rem; margin-bottom: 1.5rem; }");
        s.append(".empty-state { text-align: center; color: #888; padding: 2rem; }");
        s.append(".timer-circle { width: 280px; height: 280px; border-radius: 50%; border: 8px solid #e8e8e8; position: relative; margin: 0 auto 1.5rem; display: flex; align-items: center; justify-content: center; background: #fff; }");
        s.append(".timer-circle::before { content: ''; position: absolute; top: 10px; left: 10px; right: 10px; bottom: 10px; border-radius: 50%; border: 4px solid #667eea; mask-image: conic-gradient(from -90deg, #667eea 0% var(--progress, 0%), transparent var(--progress, 0%) 100%); -webkit-mask-image: conic-gradient(from -90deg, #667eea 0% var(--progress, 0%), transparent var(--progress, 0%) 100%); }");
        s.append(".timer-display { font-size: 3rem; font-weight: bold; color: #333; font-family: monospace; z-index: 10; position: relative; }");
        s.append(".timer-status { text-align: center; color: #666; font-weight: bold; margin-bottom: 1rem; font-size: 1.1rem; }");
        s.append(".timer-controls { display: flex; gap: 0.75rem; justify-content: center; margin-bottom: 1.5rem; flex-wrap: wrap; }");
        s.append(".task-selection { background: #f8f9fa; padding: 1.25rem; border-radius: 8px; margin-bottom: 1.5rem; }");
        s.append(".task-selection label { display: block; font-weight: 600; color: #555; margin-bottom: 0.4rem; }");
        s.append(".task-selection select, .task-selection input { width: 100%; padding: 0.75rem; border: 1px solid #ddd; border-radius: 8px; font-size: 0.95rem; }");
        s.append(".duration-selector { display: flex; gap: 0.5rem; align-items: center; margin-bottom: 1rem; }");
        s.append(".duration-selector label { font-weight: 600; color: #555; }");
        s.append(".duration-selector input { width: 80px; padding: 0.75rem; border: 1px solid #ddd; border-radius: 8px; }");
        s.append(".duration-selector span { font-size: 0.9rem; color: #666; }");
        s.append(".badge { display: inline-block; padding: 0.25rem 0.6rem; border-radius: 6px; font-size: 0.8rem; font-weight: 600; }");
        s.append(".badge-status-pending { background: #e3f2fd; color: #1565c0; }");
        s.append(".badge-status-in-progress { background: #fff3e0; color: #ef6c00; }");
        s.append(".badge-status-completed { background: #e8f5e9; color: #2e7d32; }");
        s.append(".badge-status-cancelled { background: #ffebee; color: #c62828; }");
        s.append(".badge-priority-low { background: #c8e6c9; color: #2e7d32; }");
        s.append(".badge-priority-medium { background: #fff9c4; color: #f57c00; }");
        s.append(".badge-priority-high { background: #ffccbc; color: #c62828; }");
        s.append(".badge-priority-urgent { background: #ffcdd2; color: #b71c1c; }");
        s.append(".flash-message { padding: 1rem; border-radius: 8px; margin-bottom: 1.5rem; }");
        s.append(".flash-success { background: #e8f5e9; color: #2e7d32; border: 1px solid #a5d6a7; }");
        s.append(".flash-error { background: #ffebee; color: #c62828; border: 1px solid #ef9a9a; }");
        s.append(".flash-info { background: #e3f2fd; color: #1565c0; border: 1px solid #90caf9; }");
        s.append("</style>");
        return s.toString();
    }

    protected void append(StringBuilder sb, String text) {
        sb.append(text);
    }

    protected String css() {
        return CSS;
    }

    protected String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#039;");
    }

    protected String renderNav(User currentUser, String csrfToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("<nav class=\"header\">\n<h1>&#128325; Chronos</h1>\n<div class=\"nav\">\n");
        append(sb, "<a href=\"/timer\" class=\"active\">Timer</a>\n");
        append(sb, "<a href=\"/tasks\">Tasks</a>\n");
        append(sb, "<a href=\"/users\">Users</a>\n");
        append(sb, "<a href=\"/sessions\">Sessions</a>\n");
        append(sb, "<a href=\"/reports\">Reports</a>\n");
        append(sb, "<a href=\"/settings\">Settings</a>\n");
        append(sb, "<button form=\"logoutForm\" style=\"background: rgba(255,255,255,0.2); border: none; color: white; cursor: pointer; padding: 0.75rem 1.25rem; border-radius: 8px; font-size: 0.95rem;\">Logout</button>\n");
        append(sb, "</div>\n</div>\n");
        sb.append(renderLogoutForm(csrfToken));
        return sb.toString();
    }

    protected String renderLogoutForm(String csrfToken) {
        return "<form id=\"logoutForm\" method=\"post\" action=\"/logout\" style=\"display:none;\">\n" +
            "<input type=\"hidden\" name=\"_csrf\" value=\"" + escapeHtml(csrfToken) + "\"/>\n" +
            "</form>\n";
    }

    protected String renderCsrfMetaTag(String csrfToken) {
        return "<meta name=\"_csrf\" content=\"" + escapeHtml(csrfToken) + "\">\n";
    }

    protected String renderUserBadge(User currentUser) {
        if (currentUser == null) {
            return "<div class=\"user-badge guest\">Guest Mode</div>\n";
        }
        String badgeClass = switch (currentUser.get_role()) {
            case ADMIN -> "user-badge admin";
            case DEVELOPER -> "user-badge developer";
            case MANAGER -> "user-badge manager";
            default -> "user-badge";
        };
        return "<div class=\"" + badgeClass + "\">User: " + escapeHtml(currentUser.get_name()) + " (" + currentUser.get_role() + ")</div>\n";
    }

    protected String renderStatCard(String label, String value) {
        return "<div class=\"stat-card\">\n<h3>" + escapeHtml(value) + "</h3>\n<p>" + escapeHtml(label) + "</p>\n</div>\n";
    }

    protected String renderFlash(String message, String type) {
        String cssClass = switch (type) {
            case "error" -> "flash-error";
            case "success" -> "flash-success";
            default -> "flash-info";
        };
        return "<div class=\"flash-message " + cssClass + "\">" + escapeHtml(message) + "</div>\n";
    }
}
