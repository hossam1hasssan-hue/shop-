package com.shopnest.controllers;

import com.shopnest.dao.UserDAO;
import com.shopnest.models.User;
import com.shopnest.utils.JwtUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {


        String email = request.getParameter("email");
        String password = request.getParameter("password");


        UserDAO dao = new UserDAO();
        User user = dao.loginUser(email, password);

        if (user != null) {

            HttpSession session = request.getSession();
            session.setAttribute("user", user);


            String token = JwtUtil.generateToken(user.getEmail(), user.getRole());

            // Add the token to the Response Header
            response.setHeader("Authorization", "Bearer " + token);

            // 3. Send success response in JSON format
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            // Build JSON response with success message, token, and role
            String jsonResponse = String.format(
                    "{\"message\": \"Login Success\", \"token\": \"%s\", \"role\": \"%s\"}",
                    token, user.getRole()
            );

            response.getWriter().write(jsonResponse);

        } else {
            // 4. Handle invalid credentials (401 Unauthorized)
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Invalid Email or Password\"}");
        }
    }
}