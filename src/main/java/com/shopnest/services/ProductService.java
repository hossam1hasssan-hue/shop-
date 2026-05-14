package com.shopnest.service;

import com.shopnest.dao.ProductDAO;
import com.shopnest.models.Product;

import java.util.List;

public class ProductService {

    private final ProductDAO productDAO = new ProductDAO();

    // Get all products
    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    // Add product
    public boolean addProduct(Product product) {

        if (product.getPrice() <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }

        if (product.getName() == null || product.getName().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }

        return productDAO.addProduct(product);
    }

    // Delete product
    public boolean deleteProduct(int id) {
        return productDAO.deleteProduct(id);
    }

    // Get by id (bonus)
    public Product getProductById(int id) {
        return productDAO.getProductById(id);
    }
}