package com.student.servlet;

import com.student.dao.TaskDAO;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/TaskServlet")
public class TaskServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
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
                LocalDate selectedDate = LocalDate.parse(deadline);
                if (selectedDate.isBefore(LocalDate.now())) {
                    errorMessage = "Deadline cannot be in the past.";
                }
            } catch (DateTimeParseException | NullPointerException e) {
                errorMessage = "Please enter a valid deadline.";
            }
        }

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Task Result</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container'>");
        if (errorMessage != null) {
            out.println("<h1>Invalid Input!</h1>");
            out.println("<div class='task-form'>");
            out.println("<p>" + errorMessage + "</p>");
            out.println("</div>");
        } else {
            TaskDAO taskDAO = new TaskDAO();
            boolean success = taskDAO.addTask(
                    title.trim(), description, deadline, priority);
            if (success) {
                out.println("<h1>Task Added Successfully!</h1>");
                out.println("<div class='task-form'>");
                out.println("<p>Your task has been added successfully.</p>");
                out.println("</div>");
            } else {
                out.println("<h1>Error!</h1>");
                out.println("<div class='task-form'>");
                out.println("<p>Task could not be saved.</p>");
                out.println("</div>");
            }
        }
        out.println("<div class='dashboard-navigation'>");
        out.println("<a href='index.html'>Back to Home</a>");
        out.println("</div>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
}
