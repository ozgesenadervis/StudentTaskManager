package com.student.servlet;

import com.student.dao.TaskDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/DashboardServlet")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        TaskDAO dao = new TaskDAO();
        int total = dao.countAllTasks();
        int pending = dao.countTasksByStatus("Pending");
        int completed = dao.countTasksByStatus("Completed");
        int percentage = 0;
        if (total > 0) {
            percentage = (completed * 100) / total;
        }

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html><head><meta charset='UTF-8'>");
        out.println("<title>Dashboard</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("</head><body>");
        out.println("<div class='container'>");
        out.println("<h1>Student Task Manager Dashboard</h1>");
        out.println("<div class='dashboard-card'>");
        out.println("<h2>Total Tasks</h2>");
        out.println("<p>" + total + "</p>");
        out.println("</div>");
        out.println("<div class='dashboard-card'>");
        out.println("<h2>Pending Tasks</h2>");
        out.println("<p>" + pending + "</p>");
        out.println("</div>");
        out.println("<div class='dashboard-card'>");
        out.println("<h2>Completed Tasks</h2>");
        out.println("<p>" + completed + "</p>");
        out.println("</div>");
        out.println("<div class='dashboard-card'>");
        out.println("<h2>Completion Rate</h2>");
        out.println("<p>%" + percentage + "</p>");
        out.println("</div>");
        out.println("<div class='dashboard-navigation'>");
        out.println("<a href='TaskListServlet'>View My Tasks</a>");
        out.println("<a href='index.html'>Home</a>");
        out.println("</div>");
        out.println("</div></body></html>");
    }
}
