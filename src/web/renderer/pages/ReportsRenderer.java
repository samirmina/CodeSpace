package web.renderer.pages;

import models.User;
import org.springframework.stereotype.Component;
import web.renderer.AbstractPageRenderer;

import java.util.List;

@Component
public class ReportsRenderer extends AbstractPageRenderer {

    public String renderReportsPage(User currentUser, int totalTasks, double completionRate,
                                    int overdueTasks, long pendingCount, long inProgressCount,
                                    long completedCount, long cancelledCount,
                                    int totalSessions, int totalFocusMinutes, String mostProductiveTask,
                                    List<User> topPerformers, double averageCompletionRate,
                                    String flashMessage, String flashType, String csrfToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>Chronos - Reports</title>\n");
        sb.append(csrfToken != null && !csrfToken.isEmpty() ? renderCsrfMetaTag(csrfToken) : "");
        sb.append(css());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");

        if (flashMessage != null && !flashMessage.isEmpty()) {
            sb.append(renderFlash(flashMessage, flashType));
        }

        sb.append(renderNav(currentUser, csrfToken));
        sb.append(renderUserBadge(currentUser));
        sb.append("<div class=\"card\">\n<h2>&#128197; Reports</h2>\n");
        sb.append("<div class=\"stat-grid\">\n");
        sb.append(renderStatCard("Total Tasks", String.valueOf(totalTasks)));
        sb.append(renderStatCard("Completion Rate", String.format("%.1f%%", completionRate)));
        sb.append(renderStatCard("Overdue Tasks", String.valueOf(overdueTasks)));
        sb.append(renderStatCard("Total Sessions", String.valueOf(totalSessions)));
        sb.append(renderStatCard("Focus Minutes", String.valueOf(totalFocusMinutes)));
        sb.append("</div>\n");

        if (mostProductiveTask != null && !mostProductiveTask.isEmpty()) {
            sb.append("<div class=\"card\" style=\"margin-top: 1rem;\">\n");
            sb.append("<strong>&#127943; Most Productive Task:</strong> ").append(escapeHtml(mostProductiveTask)).append("\n");
            sb.append("</div>\n");
        }

        if (topPerformers != null && !topPerformers.isEmpty()) {
            sb.append("<div class=\"card\" style=\"margin-top: 1rem;\">\n<h2>&#127943; Top Performers</h2>\n");
            sb.append("<table class=\"table\">\n<thead>\n<tr><th>#</th><th>User</th><th>Role</th><th>Tasks Completed</th></tr>\n</thead>\n<tbody>\n");
            int rank = 1;
            for (User user : topPerformers) {
                sb.append("<tr>\n");
                sb.append("<td>").append(rank++).append("</td>\n");
                sb.append("<td>").append(escapeHtml(user.get_name())).append("</td>\n");
                sb.append("<td><span class=\"badge badge-status-").append(user.get_role().name().toLowerCase()).append("\">").append(user.get_role()).append("</span></td>\n");
                sb.append("<td>").append(user.get_tasks_completed_count()).append("</td>\n");
                sb.append("</tr>\n");
            }
            sb.append("</tbody>\n</table>\n");
            sb.append("<p>Average Completion Rate: <strong>").append(String.format("%.1f%%", averageCompletionRate)).append("</strong></p>\n");
            sb.append("</div>\n");
        }

        sb.append("<div class=\"card\" style=\"margin-top: 1rem;\">\n<h2>&#128198; Task Status Breakdown</h2>\n");
        sb.append("<table class=\"table\">\n<tbody>\n");
        sb.append("<tr><td>Pending</td><td>").append(pendingCount).append("</td></tr>\n");
        sb.append("<tr><td>In Progress</td><td>").append(inProgressCount).append("</td></tr>\n");
        sb.append("<tr><td>Completed</td><td>").append(completedCount).append("</td></tr>\n");
        sb.append("<tr><td>Cancelled</td><td>").append(cancelledCount).append("</td></tr>\n");
        sb.append("</tbody>\n</table>\n</div>\n</div>\n</body>\n</html>");
        return sb.toString();
    }
}
