package web.renderer.pages;

import models.Pomodoro;
import models.RecentSessionDTO;
import models.Task;
import models.User;
import org.springframework.stereotype.Component;
import web.renderer.AbstractPageRenderer;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class TimerRenderer extends AbstractPageRenderer {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String renderTimerPage(User currentUser, List<Task> tasks, int defaultDuration,
                                  int totalSessions, int totalFocusMinutes, int storedSessions,
                                  int storedFocusMinutes, int activeDays, String mostProductiveTask,
                                  List<Pomodoro> activePomodoros,
                                  List<RecentSessionDTO> recentSessions,
                                  String flashMessage, String flashType, String csrfToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>Chronos - Timer</title>\n");
        sb.append(csrfToken != null && !csrfToken.isEmpty() ? renderCsrfMetaTag(csrfToken) : "");
        sb.append(css());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");

        if (flashMessage != null && !flashMessage.isEmpty()) {
            sb.append(renderFlash(flashMessage, flashType));
        }

        sb.append(renderNav(currentUser, csrfToken));
        sb.append(renderUserBadge(currentUser));

        sb.append("<div class=\"card\">\n<h2>&#128325; Pomodoro Timer</h2>\n");
        sb.append("<div class=\"timer-circle\" style=\"--progress: 50%;\">\n");
        sb.append("<div class=\"timer-display\" id=\"timerDisplay\">25:00</div>\n");
        sb.append("</div>\n");
        sb.append("<div class=\"timer-status\" id=\"timerStatus\">Select a task to begin</div>\n");
        sb.append("<div class=\"task-selection\">\n");
        sb.append("<label for=\"taskSelect\">Select Task</label>\n<select id=\"taskSelect\" class=\"form-control\">\n");
        sb.append("<option value=\"\">-- No Task --</option>\n");
        if (tasks != null) {
            for (Task task : tasks) {
                sb.append("<option value=\"").append(task.get_id()).append("\">").append(escapeHtml(task.get_title())).append(" [").append(task.get_priority()).append("]</option>\n");
            }
        }
        sb.append("</select>\n</div>\n");
        sb.append("<div class=\"duration-selector\">\n");
        sb.append("<label for=\"durationInput\">Duration (min)</label>\n");
        sb.append("<input type=\"number\" id=\"durationInput\" class=\"form-control\" value=\"").append(defaultDuration).append("\" min=\"1\" max=\"180\"/>\n");
        sb.append("<span>minutes</span>\n");
        sb.append("</div>\n");
        sb.append("<div class=\"timer-controls\">\n");
        sb.append("<button class=\"btn btn-success btn-sm\" onclick=\"startTimer()\">Start</button>\n");
        sb.append("<button class=\"btn btn-warning btn-sm\" onclick=\"pauseTimer()\" id=\"btnPause\" disabled>Pause</button>\n");
        sb.append("<button class=\"btn btn-success btn-sm\" onclick=\"resumeTimer()\" id=\"btnResume\" disabled>Resume</button>\n");
        sb.append("<button class=\"btn btn-danger btn-sm\" onclick=\"completeTimer()\" id=\"btnComplete\" disabled>Complete</button>\n");
        sb.append("<button class=\"btn btn-outline btn-sm\" onclick=\"resetTimer()\" id=\"btnReset\" disabled>Reset</button>\n");
        sb.append("</div>\n");
        sb.append("</div>\n");

        sb.append("<div class=\"stat-grid\">\n");
        sb.append(renderStatCard("Total Sessions", String.valueOf(totalSessions)));
        sb.append(renderStatCard("Focus Minutes", String.valueOf(totalFocusMinutes)));
        sb.append(renderStatCard("Stored Sessions", String.valueOf(storedSessions)));
        sb.append(renderStatCard("Active Days", String.valueOf(activeDays)));
        sb.append("</div>\n");

        if (mostProductiveTask != null && !mostProductiveTask.isEmpty()) {
            sb.append("<div class=\"card\" style=\"margin-top: 1rem;\">\n");
            sb.append("<strong>&#127943; Most Productive Task:</strong> ").append(escapeHtml(mostProductiveTask)).append("\n");
            sb.append("</div>\n");
        }

        if (activePomodoros != null && !activePomodoros.isEmpty()) {
            sb.append("<div class=\"card\" style=\"margin-top: 1rem;\">\n<h2>&#9201; Active Sessions</h2>\n");
            for (Pomodoro p : activePomodoros) {
                sb.append("<div style=\"display: flex; justify-content: space-between; padding: 0.75rem; border-bottom: 1px solid #e8e8e8;\">\n");
                sb.append("<span>").append(escapeHtml(p.get_task_name())).append("</span>\n");
                sb.append("<button class=\"btn btn-danger btn-sm\">Pause</button>\n");
                sb.append("</div>\n");
            }
            sb.append("</div>\n");
        }

        if (recentSessions != null && !recentSessions.isEmpty()) {
            sb.append("<div class=\"card\" style=\"margin-top: 1rem;\">\n<h2>&#128198; Recent Sessions</h2>\n");
            sb.append("<table class=\"table\">\n<thead>\n<tr><th>Task</th><th>Duration (min)</th><th>Date</th></tr>\n</thead>\n<tbody>\n");
            for (RecentSessionDTO session : recentSessions) {
                sb.append("<tr>\n");
                sb.append("<td>").append(escapeHtml(session.getTaskName())).append("</td>\n");
                sb.append("<td>").append(session.getDurationMinutes()).append("</td>\n");
                sb.append("<td>").append(session.getTimestamp() != null ? session.getTimestamp().format(TS_FMT) : "-").append("</td>\n");
                sb.append("</tr>\n");
            }
            sb.append("</tbody>\n</table>\n</div>\n");
        } else {
            sb.append("<div class=\"empty-state\" style=\"margin-top: 1rem;\">No recent sessions.</div>\n");
        }

        sb.append("</div>\n</div>\n");
        sb.append("<script>\n");
        sb.append("const csrfToken = document.querySelector('meta[name=\"_csrf\"]').content;\n");
        sb.append("function startTimer() {\n");
        sb.append("  const taskId = document.getElementById('taskSelect').value;\n");
        sb.append("  const duration = document.getElementById('durationInput').value;\n");
        sb.append("  if (!taskId) { alert('Please select a task'); return; }\n");
        sb.append("  fetch('/timer/start?taskId=' + taskId + '&durationMinutes=' + duration, { method: 'POST', headers: { 'X-CSRF-TOKEN': csrfToken } }).then(() => location.reload());\n");
        sb.append("}\n");
        sb.append("function pauseTimer() { fetch('/timer/pause', { method: 'POST', headers: { 'X-CSRF-TOKEN': csrfToken } }).then(() => location.reload()); }\n");
        sb.append("function resumeTimer() { fetch('/timer/resume', { method: 'POST', headers: { 'X-CSRF-TOKEN': csrfToken } }).then(() => location.reload()); }\n");
        sb.append("function completeTimer() { fetch('/timer/complete', { method: 'POST', headers: { 'X-CSRF-TOKEN': csrfToken } }).then(() => location.reload()); }\n");
        sb.append("function resetTimer() { fetch('/timer/reset', { method: 'POST', headers: { 'X-CSRF-TOKEN': csrfToken } }).then(() => location.reload()); }\n");
        sb.append("</script>\n");
        sb.append("</body>\n</html>");
        return sb.toString();
    }
}
