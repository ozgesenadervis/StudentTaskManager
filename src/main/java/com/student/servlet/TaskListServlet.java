package com.student.servlet;

import com.student.dao.TaskDAO;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@WebServlet("/TaskListServlet")
public class TaskListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        TaskDAO taskDAO = new TaskDAO();
        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");
        String priority = request.getParameter("priority");
        if (keyword == null) {
            keyword = "";
        }
        if (status == null || status.isEmpty()) {
            status = "All";
        }
        if (priority == null || priority.isEmpty()) {
            priority = "All";
        }
        List<Map<String, String>> tasks
                = taskDAO.filterTasks(keyword.trim(), status, priority);

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>My Tasks</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container'>");
        out.println("<h1>My Tasks</h1>");
        out.println("<form action='TaskListServlet' method='get'>");
        out.println("<input type='text' name='keyword' value='"
                + escapeHtml(keyword) + "' placeholder='Search tasks...'>");
        out.println("<select name='status'>");
        out.println("<option value='All' "
                + ("All".equals(status) ? "selected" : "")
                + ">All Tasks</option>");
        out.println("<option value='Pending' "
                + ("Pending".equals(status) ? "selected" : "")
                + ">Pending</option>");
        out.println("<option value='Completed' "
                + ("Completed".equals(status) ? "selected" : "")
                + ">Completed</option>");
        out.println("</select>");
        out.println("<select name='priority'>");
        out.println("<option value='All' "
                + ("All".equals(priority) ? "selected" : "")
                + ">All Priorities</option>");
        out.println("<option value='Low' "
                + ("Low".equals(priority) ? "selected" : "")
                + ">Low</option>");
        out.println("<option value='Medium' "
                + ("Medium".equals(priority) ? "selected" : "")
                + ">Medium</option>");
        out.println("<option value='High' "
                + ("High".equals(priority) ? "selected" : "")
                + ">High</option>");
        out.println("</select>");
        out.println("<button type='submit'>Search / Filter</button>");
        out.println("</form>");
        out.println("<div class='dashboard-navigation'>");
        out.println("<a href='index.html'>Add New Task</a>");
        out.println("</div>");

        if (tasks.isEmpty()) {
            out.println("<p>No tasks found.</p>");
        } else {
            for (Map<String, String> task : tasks) {
                String taskStatus = task.get("status");
                String taskPriority = task.get("priority");
                String deadlineText = task.get("deadline");
                long daysLeft = Long.MAX_VALUE;
                if (deadlineText != null && !deadlineText.equals("null")
                        && !deadlineText.isEmpty()) {
                    LocalDate deadline = LocalDate.parse(deadlineText);
                    daysLeft = ChronoUnit.DAYS.between(
                            LocalDate.now(), deadline);
                }
                out.println("<div class='task-card'>");
                out.println("<h2>" + escapeHtml(task.get("title")) + "</h2>");
                out.println("<p>" + escapeHtml(task.get("description")) + "</p>");
                out.println("<p>Deadline: " + task.get("deadline") + "</p>");
                if (!"Completed".equals(taskStatus)) {
                    if (daysLeft < 0) {
                        out.println("<p class='deadline overdue'>Overdue!</p>");
                    } else if (daysLeft == 0) {
                        out.println("<p class='deadline today'>Due today!</p>");
                    } else if (daysLeft <= 3) {
                        out.println("<p class='deadline upcoming'>Due in "
                                + daysLeft + " days</p>");
                    }
                }
                out.println("<p class='priority "
                        + taskPriority.toLowerCase()
                        + "'>Priority: " + taskPriority + "</p>");
                out.println("<p class='status "
                        + taskStatus.toLowerCase()
                        + "'>Status: " + taskStatus + "</p>");
                out.println("<a href='TaskEditServlet?id="
                        + task.get("id") + "'>Edit</a>");
                out.println("<form action='TaskDeleteServlet' method='post'>");
                out.println("<input type='hidden' name='id' value='"
                        + task.get("id") + "'>");
                out.println("<button type='submit' "
                        + "onclick=\"return confirm('Are you sure you want to delete this task?');\">"
                        + "Delete</button>");
                out.println("</form>");
                out.println("<form action='TaskStatusServlet' method='post'>");
                out.println("<input type='hidden' name='id' value='"
                        + task.get("id") + "'>");

                if ("Pending".equals(taskStatus)) {
                    out.println("<input type='hidden' "
                            + "name='status' value='Completed'>");
                    out.println("<button type='submit'>"
                            + "Mark as Completed</button>");
                } else {
                    out.println("<input type='hidden' "
                            + "name='status' value='Pending'>");
                    out.println("<button type='submit'>"
                            + "Mark as Pending</button>");
                }
                out.println("</form>");
                out.println("</div>");
            }
        }
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
