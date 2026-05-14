package com.shopnest.controllers;

import com.google.gson.Gson;
import com.shopnest.models.Product;
import com.shopnest.models.User;
import com.shopnest.service.ProductService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/products")
public class ProductServlet extends HttpServlet {

    private final ProductService service = new ProductService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        List<Product> products = service.getAllProducts();

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(gson.toJson(products));
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        User user = getUser(request);

        if (user == null || !"ADMIN".equals(user.getRole())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"error\": \"Admins only can add products.\"}"
            );
            return;
        }

        String name = request.getParameter("name");
        String description = request.getParameter("description");

        double price;

        try {
            price = Double.parseDouble(request.getParameter("price"));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Invalid price\"}");
            return;
        }

        try {
            Product product = new Product(name, description, price);
            boolean success = service.addProduct(product);

            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json");

            response.getWriter().write(
                    success ? "{\"message\": \"Product Added Successfully\"}"
                            : "{\"error\": \"Failed to Add Product\"}"
            );

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        User user = getUser(request);

        if (user == null || !"ADMIN".equals(user.getRole())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"error\": \"Admins only can delete products.\"}"
            );
            return;
        }

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            boolean success = service.deleteProduct(id);

            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json");

            response.getWriter().write(
                    success ? "{\"message\": \"Deleted Successfully\"}"
                            : "{\"error\": \"Failed to Delete\"}"
            );

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Invalid product id\"}");
        }
    }

    // Helper method

    private User getUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (User) session.getAttribute("user") : null;
    }
}