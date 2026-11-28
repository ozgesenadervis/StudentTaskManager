package com.student.servlet;

import com.student.dao.TaskDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/TaskDeleteServlet")
public class TaskDeleteServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String idParameter = request.getParameter("id");

        try {
            int id = Integer.parseInt(idParameter);
            TaskDAO taskDAO = new TaskDAO();
            boolean success = taskDAO.deleteTask(id);
            if (success) {
                System.out.println("Task deleted successfully!");
            } else {
                System.out.println("Task could not be deleted!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid task ID!");
        }
        response.sendRedirect("TaskListServlet");
    }
}
