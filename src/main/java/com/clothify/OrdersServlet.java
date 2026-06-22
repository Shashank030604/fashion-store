package com.clothify;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/orders")
public class OrdersServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String contextPath = request.getContextPath();
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user_id") == null) {
            response.sendRedirect(contextPath + "/login.html");
            return;
        }

        int userId = (int) session.getAttribute("user_id");

        String success = request.getParameter("success");
        String successOrderId = request.getParameter("orderId");

        try {
            Connection con = DBConnection.getConnection();

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>My Orders - Clothify</title>");
            out.println("<link rel='stylesheet' href='" + contextPath + "/css/style.css?v=2500'>");
            out.println("</head>");
            out.println("<body>");

            out.println(NavigationUtil.getNavbar(session));

            out.println("<section class='page-title'>");
            out.println("<h1>My Orders</h1>");
            out.println("<p>Same products are combined with increased quantity</p>");
            out.println("</section>");

            if ("1".equals(success) && successOrderId != null && !successOrderId.trim().isEmpty()) {

                String successSql = "SELECT order_id, order_date, total_amount FROM orders WHERE order_id = ? AND user_id = ?";
                PreparedStatement successPs = con.prepareStatement(successSql);
                successPs.setInt(1, Integer.parseInt(successOrderId));
                successPs.setInt(2, userId);

                ResultSet successRs = successPs.executeQuery();

                if (successRs.next()) {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss a");
                    String placedTime = sdf.format(successRs.getTimestamp("order_date"));

                    out.println("<div class='order-success-message'>");
                    out.println("<h2>✅ Order Placed Successfully!</h2>");
                    out.println("<p><b>Order ID:</b> #" + successRs.getInt("order_id") + "</p>");
                    out.println("<p><b>Date & Time:</b> " + placedTime + "</p>");
                    out.println("<p><b>Total Amount:</b> ₹" + successRs.getDouble("total_amount") + "</p>");
                    out.println("</div>");
                }
            }

            String orderSql =
                    "SELECT order_id, order_date, total_amount, order_status " +
                    "FROM orders " +
                    "WHERE user_id = ? " +
                    "ORDER BY order_id DESC";

            PreparedStatement orderPs = con.prepareStatement(orderSql);
            orderPs.setInt(1, userId);
            ResultSet orderRs = orderPs.executeQuery();

            boolean hasOrders = false;

            out.println("<section class='orders-container'>");

            while (orderRs.next()) {
                hasOrders = true;

                int orderId = orderRs.getInt("order_id");
                String orderStatus = orderRs.getString("order_status");
                double totalAmount = orderRs.getDouble("total_amount");

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String orderDate = sdf.format(orderRs.getTimestamp("order_date"));

                String statusClass = "pending";

                if (orderStatus != null) {
                    if (orderStatus.equalsIgnoreCase("Delivered")) {
                        statusClass = "delivered";
                    } else if (orderStatus.equalsIgnoreCase("Shipped")) {
                        statusClass = "shipped";
                    } else {
                        statusClass = "pending";
                    }
                }

                out.println("<div class='order-card'>");

                out.println("<div class='order-header'>");
                out.println("<div>");
                out.println("<h3>Order ID: #" + orderId + "</h3>");
                out.println("<p><b>Order Date:</b> " + orderDate + "</p>");
                out.println("<p><b>Total Amount:</b> ₹" + totalAmount + "</p>");
                out.println("</div>");
                out.println("<span class='status " + statusClass + "'>" + orderStatus + "</span>");
                out.println("</div>");

                String itemSql =
                        "SELECT oi.quantity, oi.price, " +
                        "p.product_name, p.image_url, " +
                        "v.size, v.color " +
                        "FROM order_items oi " +
                        "JOIN products p ON oi.product_id = p.product_id " +
                        "JOIN product_variants v ON oi.variant_id = v.variant_id " +
                        "WHERE oi.order_id = ?";

                PreparedStatement itemPs = con.prepareStatement(itemSql);
                itemPs.setInt(1, orderId);
                ResultSet itemRs = itemPs.executeQuery();

                while (itemRs.next()) {
                    String productName = itemRs.getString("product_name");
                    String size = itemRs.getString("size");
                    String color = itemRs.getString("color");
                    int quantity = itemRs.getInt("quantity");
                    double price = itemRs.getDouble("price");
                    double itemTotal = price * quantity;

                    String imageUrl = itemRs.getString("image_url");

                    if (imageUrl == null || imageUrl.trim().isEmpty()) {
                        imageUrl = contextPath + "/images/cat-tshirt.jpg";
                    } else if (!imageUrl.startsWith("http") && !imageUrl.startsWith(contextPath)) {
                        imageUrl = contextPath + "/" + imageUrl;
                    }

                    out.println("<div class='order-product-box'>");
                    out.println("<img class='order-product-img' src='" + imageUrl + "' alt='" + productName + "'>");
                    out.println("<div>");
                    out.println("<p><b>Product:</b> " + productName + "</p>");
                    out.println("<p><b>Size:</b> " + size + "</p>");
                    out.println("<p><b>Color:</b> " + color + "</p>");
                    out.println("<p><b>Quantity:</b> " + quantity + "</p>");
                    out.println("<p><b>Price:</b> ₹" + price + "</p>");
                    out.println("<p><b>Item Total:</b> ₹" + itemTotal + "</p>");
                    out.println("</div>");
                    out.println("</div>");
                }

                out.println("</div>");
            }

            out.println("</section>");

            if (!hasOrders) {
                out.println("<div class='orders-empty-wrapper'>");
                out.println("<div class='orders-empty-card'>");
                out.println("<div class='orders-empty-icon'>📦</div>");
                out.println("<h2>No orders found</h2>");
                out.println("<p>You have not placed any orders yet.</p>");
                out.println("<a href='products' class='orders-empty-btn'>Shop Now</a>");
                out.println("</div>");
                out.println("</div>");
            }

            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {
            e.printStackTrace();

            out.println("<h1>Error loading orders</h1>");
            out.println("<p>" + e.getMessage() + "</p>");
            out.println("<a href='products'>Back to Products</a>");
        }
    }
}