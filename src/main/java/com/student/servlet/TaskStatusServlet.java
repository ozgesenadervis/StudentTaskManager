package com.student.servlet;

import com.student.dao.TaskDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/TaskStatusServlet")
public class TaskStatusServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String status = request.getParameter("status");
            if (!"Pending".equals(status)
                    && !"Completed".equals(status)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            TaskDAO taskDAO = new TaskDAO();
            taskDAO.updateTaskStatus(id, status);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        response.sendRedirect("TaskListServlet");
    }
}
