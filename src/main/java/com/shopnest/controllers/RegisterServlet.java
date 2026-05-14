package com.shopnest.controllers;

import com.shopnest.models.User;
import com.shopnest.service.UserService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // role is still controlled by server logic (inside service)
            User user = new User(username, email, password);

            boolean success = userService.register(user);

            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write(
                        "{\"message\": \"User Registered Successfully\"}"
                );
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                        "{\"error\": \"Registration Failed\"}"
                );
            }

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                    "{\"error\": \"" + e.getMessage() + "\"}"
            );
        }
    }
}