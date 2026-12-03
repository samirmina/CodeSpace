package web.renderer;

import models.AppSettings;
import models.Priority;
import models.Role;
import models.Status;
import models.Task;
import models.User;
import models.Pomodoro;
import models.RecentSessionDTO;
import org.springframework.stereotype.Component;
import web.renderer.pages.*;

import java.util.List;

@Component
public class HtmlRenderer {

    private final HomeRenderer homeRenderer;
    private final LoginRenderer loginRenderer;
    private final TimerRenderer timerRenderer;
    private final TasksRenderer tasksRenderer;
    private final UsersRenderer usersRenderer;
    private final SessionsRenderer sessionsRenderer;
    private final ReportsRenderer reportsRenderer;
    private final SettingsRenderer settingsRenderer;
    private final ErrorRenderer errorRenderer;

    public HtmlRenderer(HomeRenderer homeRenderer,
                        LoginRenderer loginRenderer,
                        TimerRenderer timerRenderer,
                        TasksRenderer tasksRenderer,
                        UsersRenderer usersRenderer,
                        SessionsRenderer sessionsRenderer,
                        ReportsRenderer reportsRenderer,
                        SettingsRenderer settingsRenderer,
                        ErrorRenderer errorRenderer) {
        this.homeRenderer = homeRenderer;
        this.loginRenderer = loginRenderer;
        this.timerRenderer = timerRenderer;
        this.tasksRenderer = tasksRenderer;
        this.usersRenderer = usersRenderer;
        this.sessionsRenderer = sessionsRenderer;
        this.reportsRenderer = reportsRenderer;
        this.settingsRenderer = settingsRenderer;
        this.errorRenderer = errorRenderer;
    }

    public String renderHomePage(User currentUser, String csrfToken) {
        return homeRenderer.renderHomePage(currentUser, csrfToken);
    }

    public String renderLoginPage(List<String> providers, String flashMessage, String flashType,
                                  String csrfToken) {
        return loginRenderer.renderLoginPage(providers, flashMessage, flashType, csrfToken);
    }

    public String renderTimerPage(User currentUser, List<Task> tasks, int defaultDuration,
                                  int totalSessions, int totalFocusMinutes, int storedSessions,
                                  int storedFocusMinutes, int activeDays, String mostProductiveTask,
                                  List<Pomodoro> activePomodoros,
                                  List<RecentSessionDTO> recentSessions,
                                  String flashMessage, String flashType, String csrfToken) {
        return timerRenderer.renderTimerPage(currentUser, tasks, defaultDuration,
            totalSessions, totalFocusMinutes, storedSessions, storedFocusMinutes,
            activeDays, mostProductiveTask, activePomodoros, recentSessions,
            flashMessage, flashType, csrfToken);
    }

    public String renderTasksPage(User currentUser, List<Task> tasks, int totalTasks, double completionRate,
                                  int overdueTasks, long pendingCount, long inProgressCount,
                                  long completedCount, long cancelledCount,
                                  List<Status> statuses, List<Priority> priorities,
                                  String flashMessage, String flashType, String csrfToken) {
        return tasksRenderer.renderTasksPage(currentUser, tasks, totalTasks, completionRate,
            overdueTasks, pendingCount, inProgressCount, completedCount, cancelledCount,
            statuses, priorities, flashMessage, flashType, csrfToken);
    }

    public String renderUsersPage(User currentUser, List<User> users, int totalUsers,
                                  int adminCount, int devCount, int mgrCount,
                                  String flashMessage, String flashType, String csrfToken) {
        return usersRenderer.renderUsersPage(currentUser, users, totalUsers,
            adminCount, devCount, mgrCount, flashMessage, flashType, csrfToken);
    }

    public String renderSessionsPage(User currentUser, List<Pomodoro> pomodoros,
                                     int totalSessions, int totalFocusMinutes, int activeDays,
                                     double averageSessions,
                                     String flashMessage, String flashType, String csrfToken) {
        return sessionsRenderer.renderSessionsPage(currentUser, pomodoros,
            totalSessions, totalFocusMinutes, activeDays, averageSessions,
            flashMessage, flashType, csrfToken);
    }

    public String renderReportsPage(User currentUser, int totalTasks, double completionRate,
                                    int overdueTasks, long pendingCount, long inProgressCount,
                                    long completedCount, long cancelledCount,
                                    int totalSessions, int totalFocusMinutes, String mostProductiveTask,
                                    List<User> topPerformers, double averageCompletionRate,
                                    String flashMessage, String flashType, String csrfToken) {
        return reportsRenderer.renderReportsPage(currentUser, totalTasks, completionRate,
            overdueTasks, pendingCount, inProgressCount, completedCount, cancelledCount,
            totalSessions, totalFocusMinutes, mostProductiveTask, topPerformers, averageCompletionRate,
            flashMessage, flashType, csrfToken);
    }

    public String renderSettingsPage(User currentUser, AppSettings settings,
                                     Role role,
                                     String flashMessage, String flashType, String csrfToken) {
        return settingsRenderer.renderSettingsPage(currentUser, settings, role, flashMessage, flashType, csrfToken);
    }

    public String renderErrorPage(String errorMessage, String stackTrace) {
        return errorRenderer.renderErrorPage(errorMessage, stackTrace);
    }
}
