package web.renderer.pages;

import models.Role;
import models.User;
import org.springframework.stereotype.Component;
import web.renderer.AbstractPageRenderer;

import java.util.List;

@Component
public class UsersRenderer extends AbstractPageRenderer {

    public String renderUsersPage(User currentUser, List<User> users, int totalUsers,
                                  int adminCount, int devCount, int mgrCount,
                                  String flashMessage, String flashType, String csrfToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>Chronos - Users</title>\n");
        sb.append(csrfToken != null && !csrfToken.isEmpty() ? renderCsrfMetaTag(csrfToken) : "");
        sb.append(css());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");

        if (flashMessage != null && !flashMessage.isEmpty()) {
            sb.append(renderFlash(flashMessage, flashType));
        }

        sb.append(renderNav(currentUser, csrfToken));
        sb.append(renderUserBadge(currentUser));
        sb.append("<div class=\"card\">\n<h2>&#128103; Users</h2>\n");
        sb.append("<div class=\"stat-grid\">\n");
        sb.append(renderStatCard("Total Users", String.valueOf(totalUsers)));
        sb.append(renderStatCard("Admins", String.valueOf(adminCount)));
        sb.append(renderStatCard("Developers", String.valueOf(devCount)));
        sb.append(renderStatCard("Managers", String.valueOf(mgrCount)));
        sb.append("</div>\n");

        sb.append("<div style=\"margin-bottom: 1.5rem;\"><h3>Add New User</h3>\n<form method=\"post\" action=\"/users\">\n");
        sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
        sb.append("<div class=\"form-group\"><label>Name</label><input type=\"text\" name=\"name\" class=\"form-control\" required/></div>\n");
        sb.append("<div class=\"form-group\"><label>Email</label><input type=\"email\" name=\"email\" class=\"form-control\" required/></div>\n");
        sb.append("<div class=\"form-group\"><label>Role</label><select name=\"role\" class=\"form-control\">\n");
        sb.append("<option value=\"ADMIN\">Admin</option>\n");
        sb.append("<option value=\"DEVELOPER\">Developer</option>\n");
        sb.append("<option value=\"MANAGER\">Manager</option>\n");
        sb.append("</select></div>\n");
        sb.append("<button type=\"submit\" class=\"btn btn-primary\">Create User</button>\n");
        sb.append("</form>\n</div>\n");

        sb.append("<table class=\"table\">\n<thead>\n<tr><th>Name</th><th>Email</th><th>Role</th><th>Actions</th></tr>\n</thead>\n<tbody>\n");
        if (users != null) {
            for (User user : users) {
                sb.append("<tr>\n");
                sb.append("<td>").append(escapeHtml(user.get_name())).append("</td>\n");
                sb.append("<td>").append(escapeHtml(user.get_email())).append("</td>\n");
                sb.append("<td><span class=\"badge badge-status-").append(user.get_role().name().toLowerCase()).append("\">").append(user.get_role()).append("</span></td>\n");
                sb.append("<td>\n");
                sb.append("<form method=\"post\" action=\"/users/").append(user.get_id()).append("/delete\" style=\"display:inline;\" onsubmit=\"return confirm('Delete this user?');\">\n");
                sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
                sb.append("<button class=\"btn btn-danger btn-sm\">Delete</button></form>\n");
                sb.append("</td>\n");
                sb.append("</tr>\n");
            }
        }
        sb.append("</tbody>\n</table>\n");
        if (users == null || users.isEmpty()) {
            sb.append("<div class=\"empty-state\">No users found.</div>\n");
        }
        sb.append("</div>\n</div>\n</body>\n</html>");
        return sb.toString();
    }
}
