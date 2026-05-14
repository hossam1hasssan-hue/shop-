package com.shopnest.controllers;

import com.google.gson.Gson;
import com.shopnest.models.Review;
import com.shopnest.models.User;
import com.shopnest.service.ReviewService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/reviews")
public class ReviewServlet extends HttpServlet {

    private final ReviewService reviewService = new ReviewService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        String productIdStr = request.getParameter("productId");

        if (productIdStr == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Missing Product ID\"}");
            return;
        }

        try {
            int productId = Integer.parseInt(productIdStr);

            List<Review> reviews = reviewService.getByProduct(productId);

            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(gson.toJson(reviews));

        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Invalid Product ID\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"User not authenticated\"}");
            return;
        }

        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"User not authenticated\"}");
            return;
        }

        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            String comment = request.getParameter("comment");
            int rating = Integer.parseInt(request.getParameter("rating"));

            Review review = new Review(user.getId(), productId, comment, rating);

            boolean success = reviewService.addReview(review);

            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json");

            if (success) {
                response.getWriter().write("{\"message\": \"Review Added\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"error\": \"Failed to add review\"}");
            }

        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Invalid data format\"}");
        }
    }
}