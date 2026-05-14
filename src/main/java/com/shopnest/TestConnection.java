package com.shopnest;

import com.shopnest.utils.DatabaseUtil;

import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        try (Connection conn = DatabaseUtil.getConnection()) {

            if (conn != null) {
                System.out.println("Connected Successfully");
            } else {
                System.out.println("Connection Failed");
            }

        } catch (Exception e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }
    }
}