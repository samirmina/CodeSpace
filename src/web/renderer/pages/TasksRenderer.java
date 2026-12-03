package web.renderer.pages;

import models.Priority;
import models.Status;
import models.Task;
import models.User;
import org.springframework.stereotype.Component;
import web.renderer.AbstractPageRenderer;

import java.util.List;

@Component
public class TasksRenderer extends AbstractPageRenderer {

    public String renderTasksPage(User currentUser, List<Task> tasks, int totalTasks, double completionRate,
                                  int overdueTasks, long pendingCount, long inProgressCount,
                                  long completedCount, long cancelledCount,
                                  List<Status> statuses, List<Priority> priorities,
                                  String flashMessage, String flashType, String csrfToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>Chronos - Tasks</title>\n");
        sb.append(csrfToken != null && !csrfToken.isEmpty() ? renderCsrfMetaTag(csrfToken) : "");
        sb.append(css());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");

        if (flashMessage != null && !flashMessage.isEmpty()) {
            sb.append(renderFlash(flashMessage, flashType));
        }

        sb.append(renderNav(currentUser, csrfToken));
        sb.append(renderUserBadge(currentUser));

        sb.append("<div class=\"card\">\n<h2>&#128391; Tasks</h2>\n");
        sb.append("<div class=\"stat-grid\">\n");
        sb.append(renderStatCard("Total Tasks", String.valueOf(totalTasks)));
        sb.append(renderStatCard("Completion Rate", String.format("%.1f%%", completionRate)));
        sb.append(renderStatCard("Overdue Tasks", String.valueOf(overdueTasks)));
        sb.append(renderStatCard("Pending", String.valueOf(pendingCount)));
        sb.append(renderStatCard("In Progress", String.valueOf(inProgressCount)));
        sb.append(renderStatCard("Completed", String.valueOf(completedCount)));
        sb.append(renderStatCard("Cancelled", String.valueOf(cancelledCount)));
        sb.append("</div>\n");

        sb.append("<div style=\"margin-bottom: 1.5rem;\"><h3>Add New Task</h3>\n<form method=\"post\" action=\"/tasks\">\n");
        sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
        sb.append("<div class=\"form-group\"><label>Task Title</label><input type=\"text\" name=\"title\" class=\"form-control\" required/></div>\n");
        sb.append("<div class=\"form-group\"><label>Description</label><textarea name=\"description\" class=\"form-control\" rows=\"3\"></textarea></div>\n");
        sb.append("<div class=\"form-group\"><label>Priority</label><select name=\"priority\" class=\"form-control\">\n");
        if (priorities != null) {
            for (Priority p : priorities) {
                sb.append("<option value=\"").append(p).append("\">").append(p).append("</option>\n");
            }
        }
        sb.append("</select>\n</div>\n");
        sb.append("<button type=\"submit\" class=\"btn btn-primary\">Create Task</button>\n");
        sb.append("</form>\n</div>\n");

        sb.append("<table class=\"table\">\n<thead>\n<tr><th>Title</th><th>Priority</th><th>Status</th><th>Assigned User</th><th>Actions</th></tr>\n</thead>\n<tbody>\n");
        if (tasks != null) {
            for (Task task : tasks) {
                sb.append("<tr>\n");
                sb.append("<td>").append(escapeHtml(task.get_title())).append("</td>\n");
                sb.append("<td><span class=\"badge badge-priority-").append(task.get_priority().name().toLowerCase()).append("\">").append(task.get_priority()).append("</span></td>\n");
                sb.append("<td><span class=\"badge badge-status-").append(task.get_status().name().toLowerCase()).append("\">").append(task.get_status()).append("</span></td>\n");
                sb.append("<td>").append(task.get_assigned_user_id() > 0 ? "User #" + task.get_assigned_user_id() : "Unassigned").append("</td>\n");
                sb.append("<td>\n");
                sb.append("<form method=\"post\" action=\"/tasks/").append(task.get_id()).append("/complete\" style=\"display:inline;\">\n");
                sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
                sb.append("<button class=\"btn btn-success btn-sm\">Complete</button></form> ");
                sb.append("<form method=\"post\" action=\"/tasks/").append(task.get_id()).append("/delete\" style=\"display:inline;\" onsubmit=\"return confirm('Delete this task?');\">\n");
                sb.append("<input type=\"hidden\" name=\"_csrf\" value=\"").append(escapeHtml(csrfToken)).append("\"/>\n");
                sb.append("<button class=\"btn btn-danger btn-sm\">Delete</button></form>\n");
                sb.append("</td>\n");
                sb.append("</tr>\n");
            }
        }
        sb.append("</tbody>\n</table>\n");
        if (tasks == null || tasks.isEmpty()) {
            sb.append("<div class=\"empty-state\">No tasks found.</div>\n");
        }
        sb.append("</div>\n</div>\n</body>\n</html>");
        return sb.toString();
    }
}
