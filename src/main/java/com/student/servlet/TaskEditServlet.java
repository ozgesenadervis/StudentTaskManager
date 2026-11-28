package com.student.servlet;

import com.student.database.DatabaseConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/TaskEditServlet")
public class TaskEditServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        String id = request.getParameter("id");

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM tasks WHERE id = ?")) {
            statement.setInt(1, Integer.parseInt(id));
            try (java.sql.ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    String title = result.getString("title");
                    String description = result.getString("description");
                    java.sql.Date taskDate = result.getDate("deadline");
                    String deadline = "";
                    if (taskDate != null) {
                        deadline = taskDate.toString();
                    }
                    String priority = result.getString("priority");
                    java.io.PrintWriter out = response.getWriter();

                    out.println("<!DOCTYPE html>");
                    out.println("<html>");
                    out.println("<head>");
                    out.println("<meta charset='UTF-8'>");
                    out.println("<title>Edit Task</title>");
                    out.println("<link rel='stylesheet' href='css/style.css'>");
                    out.println("</head>");
                    out.println("<body>");
                    out.println("<div class='container'>");
                    out.println("<h1>Edit Task</h1>");
                    out.println("<div class='task-form'>");
                    out.println("<form action='TaskEditServlet' method='post'>");
                    out.println("<input type='hidden' name='id' value='" + id + "'>");
                    out.println("<input type='text' name='title' value='"
                            + escapeHtml(title)
                            + "' placeholder='Enter task title' maxlength='100' required>");
                    out.println("<textarea name='description' "
                            + "placeholder='Enter task description' maxlength='500'>"
                            + escapeHtml(description)
                            + "</textarea>");
                    out.println("<label>Deadline:</label>");
                    out.println("<input type='date' name='deadline' value='"
                            + deadline + "' required>");
                    out.println("<label>Priority:</label>");
                    out.println("<select name='priority' required>");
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
                    out.println("<div class='submit-section'>");
                    out.println("<button type='submit'>Update Task</button>");
                    out.println("</div>");
                    out.println("</form>");
                    out.println("</div>");
                    out.println("<div class='task-list-link'>");
                    out.println("<a href='TaskListServlet'>Back to My Tasks</a>");
                    out.println("</div>");
                    out.println("</div>");
                    out.println("</body>");
                    out.println("</html>");
                } else {
                    response.sendRedirect("TaskListServlet");
                }
            }
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        int id = Integer.parseInt(request.getParameter("id"));
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String deadline = request.getParameter("deadline");
        String priority = request.getParameter("priority");
        String errorMessage = null;
        if (title == null || title.trim().isEmpty()) {
            errorMessage = "Task title cannot be empty.";
        } else if (title.trim().length() > 100) {
            errorMessage = "Task title cannot exceed 100 characters.";
        } else if (description != null && description.length() > 500) {
            errorMessage = "Description cannot exceed 500 characters.";
        } else if (!"Low".equals(priority)
                && !"Medium".equals(priority)
                && !"High".equals(priority)) {
            errorMessage = "Please select a valid priority.";
        } else {
            try {
                java.time.LocalDate selectedDate
                        = java.time.LocalDate.parse(deadline);
                if (selectedDate.isBefore(java.time.LocalDate.now())) {
                    errorMessage = "Deadline cannot be in the past.";
                }
            } catch (java.time.format.DateTimeParseException
                    | NullPointerException e) {
                errorMessage = "Please enter a valid deadline.";
            }
        }
        if (errorMessage != null) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<h2>" + errorMessage + "</h2>");
            response.getWriter().println(
                    "<a href='TaskEditServlet?id=" + id + "'>Go Back</a>");
            return;
        }
        String sql = "UPDATE tasks SET title = ?, description = ?, "
                + "deadline = ?, priority = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, title.trim());
            statement.setString(2, description);
            statement.setDate(3, java.sql.Date.valueOf(deadline));
            statement.setString(4, priority);
            statement.setInt(5, id);
            statement.executeUpdate();
        } catch (SQLException | IllegalArgumentException e) {
            throw new ServletException(e);
        }
        response.sendRedirect("TaskListServlet");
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
