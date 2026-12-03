package web.controller;

import models.AppSettings;
import models.Pomodoro;
import models.Priority;
import models.Role;
import models.Status;
import models.Task;
import models.User;
import models.Pomodoro;
import services.PomodoroService;
import services.SettingsService;
import services.TaskService;
import services.UserService;
import web.renderer.HtmlRenderer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * WebController - handles all web UI routes with multi-user support.
 * Uses HtmlRenderer for programmatic HTML generation - no external HTML/CSS files.
 * All HTML is generated in Java code.
 */
@Controller
@RequestMapping("/")
@Validated
public class WebController {

    private final UserService userService;
    private final TaskService taskService;
    private final PomodoroService pomodoroService;
    private final SettingsService settingsService;
    private final HtmlRenderer renderer;

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final List<String> OAUTH_PROVIDERS = List.of(
        "google", "apple", "discord", "facebook", "azure",
        "github", "slack", "linkedin", "twitter", "amazon"
    );

    public WebController(UserService userService, TaskService taskService,
                         PomodoroService pomodoroService, SettingsService settingsService,
                         HtmlRenderer renderer) {
        this.userService = userService;
        this.taskService = taskService;
        this.pomodoroService = pomodoroService;
        this.settingsService = settingsService;
        this.renderer = renderer;
    }

    private User currentUser(HttpSession session) {
        return (User) session.getAttribute("currentUser");
    }

    private boolean authenticated(HttpSession session) {
        return session.getAttribute("currentUser") != null;
    }

    private String csrfToken(HttpServletRequest request) {
        var token = request.getAttribute("_csrf");
        return token != null ? token.toString() : "";
    }

    private User requireUser(HttpSession session) {
        User u = currentUser(session);
        if (u == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return u;
    }

    private void requireAdmin(User u) {
        if (u == null || !u.is_admin()) {
            throw new AccessDeniedException("Admin role required");
        }
    }

    private void requireTaskAccess(User u, int taskId) {
        if (u.is_admin()) {
            return;
        }
        if (taskService.try_get_task(taskId, u.get_id()).isEmpty()) {
            throw new AccessDeniedException("Task not found or not owned by user " + u.get_id());
        }
    }

    private void requirePomodoroAccess(User u, int pomodoroId) {
        if (pomodoroService.try_get_pomodoro(pomodoroId).isEmpty()) {
            throw new AccessDeniedException("Pomodoro not found: " + pomodoroId);
        }
    }

    @GetMapping("/")
    public Object home(HttpSession session, HttpServletRequest request) {
        User u = currentUser(session);
        if (u == null) {
            String html = renderer.renderHomePage(null, csrfToken(request));
            return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
        }
        return new RedirectView("/timer");
    }

    @GetMapping("/login")
    public Object login(HttpSession session, HttpServletRequest request) {
        if (authenticated(session)) {
            return new RedirectView("/timer");
        }
        String html = renderer.renderLoginPage(OAUTH_PROVIDERS,
            (String) session.getAttribute("flashMessage"),
            (String) session.getAttribute("flashType"),
            csrfToken(request)
        );
        session.removeAttribute("flashMessage");
        session.removeAttribute("flashType");
        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .body(html);
    }

    @GetMapping("/timer")
    public Object timer(HttpSession session, HttpServletRequest request) {
        User u = requireUser(session);

        long userId = u.get_id();
        List<Task> tasks = taskService.get_all_tasks(userId);

        String html = renderer.renderTimerPage(
            u, tasks,
            settingsService.getSettings().getDefaultPomodoroDuration(),
            pomodoroService.get_total_sessions(),
            pomodoroService.get_total_focus_time_minutes(),
            pomodoroService.get_total_stored_sessions(taskService),
            pomodoroService.get_total_stored_focus_time_minutes(taskService),
            pomodoroService.get_active_days_count(),
            pomodoroService.get_most_productive_task(),
            pomodoroService.get_active_pomodoros(),
            pomodoroService.get_last_sessions(10),
            (String) session.getAttribute("flashMessage"),
            (String) session.getAttribute("flashType"),
            csrfToken(request)
        );
        session.removeAttribute("flashMessage");
        session.removeAttribute("flashType");
        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .body(html);
    }

    @PostMapping("/timer/start")
    public RedirectView startTimer(@RequestParam("taskId") @Min(1) Integer taskId,
                                   @RequestParam("durationMinutes") @Min(1) @Max(180) Integer durationMinutes,
                                   HttpSession session) {
        User u = requireUser(session);
        requireTaskAccess(u, taskId);
        Task task = taskService.try_get_task(taskId, u.get_id()).orElse(null);
        if (task == null) return new RedirectView("/timer");
        int duration = (durationMinutes != null) ? durationMinutes : settingsService.getSettings().getDefaultPomodoroDuration();
        Pomodoro created = pomodoroService.create_pomodoro(taskId, task.get_title(), duration, u.get_id());
        pomodoroService.start_session(created.get_id(), u.get_id());
        return new RedirectView("/timer");
    }

    @PostMapping("/timer/pause")
    public RedirectView pauseTimer(@RequestParam @Min(1) Integer pomodoroId, HttpSession session) {
        User u = requireUser(session);
        requirePomodoroAccess(u, pomodoroId);
        pomodoroService.stop_session(pomodoroId, u.get_id());
        return new RedirectView("/timer");
    }

    @PostMapping("/timer/resume")
    public RedirectView resumeTimer(@RequestParam @Min(1) Integer pomodoroId, HttpSession session) {
        User u = requireUser(session);
        requirePomodoroAccess(u, pomodoroId);
        pomodoroService.start_session(pomodoroId, u.get_id());
        return new RedirectView("/timer");
    }

    @PostMapping("/timer/complete")
    public RedirectView completeTimer(@RequestParam @Min(1) Integer pomodoroId, HttpSession session) {
        User u = requireUser(session);
        requirePomodoroAccess(u, pomodoroId);
        pomodoroService.increment_session(pomodoroId, u.get_id());
        return new RedirectView("/timer");
    }

    @PostMapping("/timer/reset")
    public RedirectView resetTimer(@RequestParam @Min(1) Integer pomodoroId, HttpSession session) {
        User u = requireUser(session);
        requirePomodoroAccess(u, pomodoroId);
        pomodoroService.reset_sessions(pomodoroId, u.get_id());
        return new RedirectView("/timer");
    }

    @PostMapping("/timer/delete")
    public RedirectView deleteTimer(@RequestParam @Min(1) Integer pomodoroId, HttpSession session) {
        User u = requireUser(session);
        requirePomodoroAccess(u, pomodoroId);
        pomodoroService.delete_pomodoro(pomodoroId);
        return new RedirectView("/timer");
    }

    @GetMapping("/tasks")
    public Object tasks(HttpSession session, HttpServletRequest request) {
        User u = requireUser(session);

        List<Task> allTasks = taskService.get_all_tasks(u.get_id());

        String html = renderer.renderTasksPage(
            u, allTasks, allTasks.size(),
            taskService.get_completion_rate(),
            taskService.count_overdue_tasks(),
            countStatus(allTasks, Status.PENDING),
            countStatus(allTasks, Status.IN_PROGRESS),
            countStatus(allTasks, Status.COMPLETED),
            countStatus(allTasks, Status.CANCELLED),
            List.of(Status.values()),
            List.of(Priority.values()),
            (String) session.getAttribute("flashMessage"),
            (String) session.getAttribute("flashType"),
            csrfToken(request)
        );
        session.removeAttribute("flashMessage");
        session.removeAttribute("flashType");
        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .body(html);
    }

    @PostMapping("/tasks")
    public RedirectView createTask(@RequestParam("title") @NotBlank @Size(max = 200) String title,
                                   @RequestParam("description") @Size(max = 2000) String description,
                                   @RequestParam("priority") Priority priority,
                                   @RequestParam("assignedUserId") @Min(0) Integer assignedUserId,
                                   @RequestParam("storeSessions") Boolean storeSessions,
                                   HttpSession session) {
        User u = requireUser(session);
        if (assignedUserId != null && assignedUserId > 0 && !u.is_admin()) {
            throw new AccessDeniedException("Only admins can assign tasks to other users");
        }
        Task created = taskService.create_task(title, description, priority, u.get_id());
        if (assignedUserId != null && assignedUserId > 0) {
            created.set_assigned_user_id(assignedUserId);
        }
        if (storeSessions != null) {
            created.set_store_sessions(storeSessions);
        }
        return new RedirectView("/tasks");
    }

    @PostMapping("/tasks/{id}/delete")
    public RedirectView deleteTask(@PathVariable @Min(1) int id, HttpSession session) {
        User u = requireUser(session);
        requireTaskAccess(u, id);
        pomodoroService.delete_pomodoros_for_task(id, u.get_id());
        taskService.delete_task(id, u.get_id());
        return new RedirectView("/tasks");
    }

    @PostMapping("/tasks/{id}/complete")
    public RedirectView completeTask(@PathVariable @Min(1) int id, HttpSession session) {
        User u = requireUser(session);
        requireTaskAccess(u, id);
        Task task = taskService.update_task_status(id, Status.COMPLETED, u.get_id());
        if (task.get_assigned_user_id() > 0) {
            userService.mark_task_completed_for_user(task.get_assigned_user_id());
        }
        return new RedirectView("/tasks");
    }

    @GetMapping("/users")
    public Object users(HttpSession session, HttpServletRequest request) {
        User u = requireUser(session);
        requireAdmin(u);

        List<User> allUsers = userService.get_all_users();
        String html = renderer.renderUsersPage(
            u, allUsers, allUsers.size(),
            userService.count_users_by_role(Role.ADMIN),
            userService.count_users_by_role(Role.DEVELOPER),
            userService.count_users_by_role(Role.MANAGER),
            (String) session.getAttribute("flashMessage"),
            (String) session.getAttribute("flashType"),
            csrfToken(request)
        );
        session.removeAttribute("flashMessage");
        session.removeAttribute("flashType");
        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .body(html);
    }

    @PostMapping("/users")
    public RedirectView createUser(@RequestParam("name") @NotBlank @Size(max = 100) String name,
                                   @RequestParam("email") @NotBlank @Email String email,
                                   @RequestParam("role") Role role,
                                   HttpSession session) {
        User u = requireUser(session);
        requireAdmin(u);
        if (role == Role.ADMIN && !u.is_admin()) {
            throw new AccessDeniedException("Only admins can create admin accounts");
        }
        userService.create_user(name, email, role);
        return new RedirectView("/users");
    }

    @PostMapping("/users/{id}/delete")
    public RedirectView deleteUser(@PathVariable @Min(1) int id, HttpSession session) {
        User u = requireUser(session);
        requireAdmin(u);
        if (u.get_id() == id) {
            session.setAttribute("flashMessage", "You cannot delete your own account.");
            session.setAttribute("flashType", "error");
            return new RedirectView("/users");
        }
        User target = userService.get_user(id);
        if (target != null && target.is_admin() && userService.count_users_by_role(Role.ADMIN) <= 1) {
            session.setAttribute("flashMessage", "Cannot delete the last admin account.");
            session.setAttribute("flashType", "error");
            return new RedirectView("/users");
        }
        userService.delete_user(id);
        session.setAttribute("flashMessage", "User deleted.");
        session.setAttribute("flashType", "success");
        return new RedirectView("/users");
    }

    @GetMapping("/sessions")
    public Object sessions(HttpSession session, HttpServletRequest request) {
        User u = requireUser(session);

        String html = renderer.renderSessionsPage(
            u, pomodoroService.get_all_pomodoros(u.get_id()),
            pomodoroService.get_total_sessions(u.get_id()),
            pomodoroService.get_total_focus_time_minutes(u.get_id()),
            pomodoroService.get_active_days_count(u.get_id()),
            pomodoroService.get_average_sessions_per_task(u.get_id()),
            (String) session.getAttribute("flashMessage"),
            (String) session.getAttribute("flashType"),
            csrfToken(request)
        );
        session.removeAttribute("flashMessage");
        session.removeAttribute("flashType");
        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .body(html);
    }

    @PostMapping("/sessions/{id}/delete")
    public RedirectView deleteSession(@PathVariable @Min(1) int id, HttpSession session) {
        User u = requireUser(session);
        requirePomodoroAccess(u, id);
        pomodoroService.delete_pomodoro(id, u.get_id());
        return new RedirectView("/sessions");
    }

    @GetMapping("/reports")
    public Object reports(HttpSession session, HttpServletRequest request) {
        User u = requireUser(session);

        List<Task> allTasks = taskService.get_all_tasks(u.get_id());
        String html = renderer.renderReportsPage(
            u, allTasks.size(),
            taskService.get_completion_rate(),
            taskService.count_overdue_tasks(),
            countStatus(allTasks, Status.PENDING),
            countStatus(allTasks, Status.IN_PROGRESS),
            countStatus(allTasks, Status.COMPLETED),
            countStatus(allTasks, Status.CANCELLED),
            pomodoroService.get_total_sessions(u.get_id()),
            pomodoroService.get_total_focus_time_minutes(u.get_id()),
            pomodoroService.get_most_productive_task(u.get_id()),
            u.is_admin() ? userService.get_top_performers(5) : java.util.Collections.emptyList(),
            u.is_admin() ? userService.get_average_completion_rate() : 0.0,
            (String) session.getAttribute("flashMessage"),
            (String) session.getAttribute("flashType"),
            csrfToken(request)
        );
        session.removeAttribute("flashMessage");
        session.removeAttribute("flashType");
        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .body(html);
    }

    @GetMapping("/settings")
    public Object settings(HttpSession session, HttpServletRequest request) {
        User u = requireUser(session);

        AppSettings s = settingsService.getSettings();
        Role role = u.get_role();
        String html = renderer.renderSettingsPage(
            u, s, role,
            (String) session.getAttribute("flashMessage"),
            (String) session.getAttribute("flashType"),
            csrfToken(request)
        );
        session.removeAttribute("flashMessage");
        session.removeAttribute("flashType");
        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .body(html);
    }

    @PostMapping("/settings/theme")
    public RedirectView setTheme(@RequestParam @NotBlank @Size(max = 20) String theme, HttpSession session) {
        User u = requireUser(session);
        requireAdmin(u);
        try {
            settingsService.getSettings().setTheme(AppSettings.Theme.valueOf(theme.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid theme: " + theme);
        }
        return new RedirectView("/settings");
    }

    @PostMapping("/settings/default-duration")
    public RedirectView setDefaultDuration(@RequestParam @Min(1) @Max(180) Integer minutes, HttpSession session) {
        User u = requireUser(session);
        requireAdmin(u);
        if (minutes != null && minutes >= 1 && minutes <= 180) {
            settingsService.getSettings().setDefaultPomodoroDuration(minutes);
            pomodoroService.set_default_duration(minutes);
        }
        return new RedirectView("/settings");
    }

    @PostMapping("/settings/notification-sound")
    public RedirectView setNotificationSound(@RequestParam("enabled") Boolean enabled, HttpSession session) {
        User u = requireUser(session);
        requireAdmin(u);
        settingsService.getSettings().setNotificationSound(enabled != null && enabled);
        return new RedirectView("/settings");
    }

    @PostMapping("/settings/auto-start")
    public RedirectView setAutoStart(@RequestParam("enabled") Boolean enabled, HttpSession session) {
        User u = requireUser(session);
        requireAdmin(u);
        settingsService.getSettings().setAutoStartNextSession(enabled != null && enabled);
        return new RedirectView("/settings");
    }

    @PostMapping("/settings/show-all-tasks")
    public RedirectView setShowAllTasks(@RequestParam("enabled") Boolean enabled, HttpSession session) {
        User u = requireUser(session);
        requireAdmin(u);
        settingsService.getSettings().setShowAllTasks(enabled != null && enabled);
        return new RedirectView("/settings");
    }

    @PostMapping("/settings/daily-focus-goal")
    public RedirectView setDailyFocusGoal(@RequestParam @Min(1) Integer goal, HttpSession session) {
        User u = requireUser(session);
        requireAdmin(u);
        if (goal != null && goal > 0) {
            settingsService.getSettings().setDailyFocusGoal(goal);
        }
        return new RedirectView("/settings");
    }

    // ---- Helpers ----

    private int countStatus(List<Task> tasks, Status status) {
        int c = 0;
        for (Task t : tasks) if (t.get_status() == status) c++;
        return c;
    }
}