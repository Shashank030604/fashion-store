package com.clothify;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/checkout-page")
public class CheckoutPageServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private String safe(String value) {
        return value == null ? "" : value;
    }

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

        try {
            Connection con = DBConnection.getConnection();

            String userSql = "SELECT full_name, email, phone, address, city, state, pincode FROM users WHERE user_id = ?";
            PreparedStatement userPs = con.prepareStatement(userSql);
            userPs.setInt(1, userId);
            ResultSet userRs = userPs.executeQuery();

            String fullName = "";
            String email = "";
            String phone = "";
            String address = "";
            String city = "";
            String state = "";
            String pincode = "";

            if (userRs.next()) {
                fullName = safe(userRs.getString("full_name"));
                email = safe(userRs.getString("email"));
                phone = safe(userRs.getString("phone"));
                address = safe(userRs.getString("address"));
                city = safe(userRs.getString("city"));
                state = safe(userRs.getString("state"));
                pincode = safe(userRs.getString("pincode"));
            }

            String cartSql =
                    "SELECT c.cart_id, c.product_id, c.variant_id, c.quantity, " +
                    "p.product_name, p.price, p.image_url, " +
                    "v.size, v.color " +
                    "FROM cart c " +
                    "JOIN products p ON c.product_id = p.product_id " +
                    "JOIN product_variants v ON c.variant_id = v.variant_id " +
                    "WHERE c.user_id = ?";

            PreparedStatement cartPs = con.prepareStatement(cartSql);
            cartPs.setInt(1, userId);
            ResultSet cartRs = cartPs.executeQuery();

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Checkout - Clothify</title>");
            out.println("<link rel='stylesheet' href='" + contextPath + "/css/style.css?v=3000'>");
            out.println("</head>");
            out.println("<body>");

            out.println(NavigationUtil.getNavbar(session));

            out.println("<section class='page-title'>");
            out.println("<h1>Checkout</h1>");
            out.println("<p>Complete your order details</p>");
            out.println("</section>");

            boolean hasCartItems = false;
            double totalAmount = 0.0;

            StringBuilder orderSummary = new StringBuilder();

            while (cartRs.next()) {
                hasCartItems = true;

                String productName = cartRs.getString("product_name");
                String size = cartRs.getString("size");
                String color = cartRs.getString("color");
                int quantity = cartRs.getInt("quantity");
                double price = cartRs.getDouble("price");
                double itemTotal = price * quantity;

                totalAmount += itemTotal;

                String imageUrl = cartRs.getString("image_url");

                if (imageUrl == null || imageUrl.trim().isEmpty()) {
                    imageUrl = contextPath + "/images/cat-tshirt.jpg";
                } else if (!imageUrl.startsWith("http") && !imageUrl.startsWith(contextPath)) {
                    imageUrl = contextPath + "/" + imageUrl;
                }

                orderSummary.append("<div class='order-summary-item order-summary-with-img'>");
                orderSummary.append("<img class='checkout-product-img' src='").append(imageUrl).append("' alt='").append(productName).append("'>");
                orderSummary.append("<div>");
                orderSummary.append("<h3>").append(productName).append("</h3>");
                orderSummary.append("<p><b>Size:</b> ").append(size).append("</p>");
                orderSummary.append("<p><b>Color:</b> ").append(color).append("</p>");
                orderSummary.append("<p><b>Quantity:</b> ").append(quantity).append("</p>");
                orderSummary.append("<p><b>Price:</b> ₹").append(price).append("</p>");
                orderSummary.append("<p><b>Item Total:</b> ₹").append(itemTotal).append("</p>");
                orderSummary.append("</div>");
                orderSummary.append("</div>");
            }

            if (!hasCartItems) {
                out.println("<div class='checkout-empty-wrapper'>");
                out.println("<div class='checkout-empty-card'>");
                out.println("<div class='checkout-empty-icon'>🛒</div>");
                out.println("<h2>Your checkout page is empty</h2>");
                out.println("<p>Add some products to your cart before checkout.</p>");
                out.println("<a href='products' class='checkout-empty-btn'>Shop Now</a>");
                out.println("</div>");
                out.println("</div>");
                out.println("</body>");
                out.println("</html>");
                return;
            }

            out.println("<form action='checkout' method='post' onsubmit='return validatePaymentForm()'>");

            out.println("<section class='checkout-main-wrapper'>");

            out.println("<div class='checkout-main-card'>");
            out.println("<h2>Shipping Details</h2>");

            out.println("<label>Full Name</label>");
            out.println("<input type='text' name='full_name' value='" + fullName + "' required>");

            out.println("<label>Email</label>");
            out.println("<input type='email' name='email' value='" + email + "' required>");

            out.println("<label>Phone</label>");
            out.println("<input type='text' name='phone' value='" + phone + "' required>");

            out.println("<label>Address</label>");
            out.println("<textarea name='address' required>" + address + "</textarea>");

            out.println("<label>City</label>");
            out.println("<input type='text' name='city' value='" + city + "' required>");

            out.println("<label>State</label>");
            out.println("<input type='text' name='state' value='" + state + "' required>");

            out.println("<label>Pincode</label>");
            out.println("<input type='text' name='pincode' value='" + pincode + "' required>");

            out.println("</div>");

            out.println("<div class='checkout-main-card'>");
            out.println("<h2>Order Summary</h2>");
            out.println(orderSummary.toString());
            out.println("<div class='checkout-total'>Total: ₹" + totalAmount + "</div>");

            out.println("<div class='payment-method-box'>");
            out.println("<h3>Payment Method</h3>");

            out.println("<label class='payment-option'>");
            out.println("<input type='radio' name='payment_method' value='Cash on Delivery' checked onclick='showPaymentFields()'>");
            out.println("<span>💵 Cash on Delivery</span>");
            out.println("</label>");

            out.println("<label class='payment-option'>");
            out.println("<input type='radio' name='payment_method' value='UPI' onclick='showPaymentFields()'>");
            out.println("<span>📱 UPI</span>");
            out.println("</label>");

            out.println("<div id='upiBox' class='upi-details-box'>");
            out.println("<label>UPI ID</label>");
            out.println("<input type='text' name='upi_id' placeholder='example@upi'>");
            out.println("</div>");

            out.println("<label class='payment-option'>");
            out.println("<input type='radio' name='payment_method' value='Debit / Credit Card' onclick='showPaymentFields()'>");
            out.println("<span>💳 Debit / Credit Card</span>");
            out.println("</label>");

            out.println("<div id='cardBox' class='card-details-box'>");

            out.println("<div class='card-logos'>");
            out.println("<img src='" + contextPath + "/images/visa.png' alt='Visa'>");
            out.println("<img src='" + contextPath + "/images/master.png' alt='Mastercard'>");
            out.println("<img src='" + contextPath + "/images/rupay.png' alt='RuPay'>");
            out.println("<img src='" + contextPath + "/images/american.png' alt='American Express'>");
            out.println("<img src='" + contextPath + "/images/sbi dc.png' alt='Debit Card'>");
            out.println("<img src='" + contextPath + "/images/credit.png' alt='Credit Card'>");
            out.println("</div>");

            out.println("<label>Card Holder Name</label>");
            out.println("<input type='text' name='card_holder' placeholder='Name on card'>");

            out.println("<label>Card Number</label>");
            out.println("<input type='text' name='card_number' placeholder='1234 5678 9012 3456' maxlength='19' oninput='formatCardNumber(this)'>");

            out.println("<div class='card-row'>");

            out.println("<div>");
            out.println("<label>Expiry Date</label>");
            out.println("<input type='text' name='expiry_date' placeholder='MM/YY' maxlength='5' oninput='formatExpiry(this)'>");
            out.println("</div>");

            out.println("<div>");
            out.println("<label>CVV</label>");
            out.println("<input type='password' name='cvv' placeholder='123' maxlength='3' pattern='[0-9]{3}'>");
            out.println("</div>");

            out.println("</div>");

            out.println("</div>");

            out.println("</div>");

            out.println("<button type='submit' class='place-order-btn'>Place Order</button>");

            out.println("</div>");

            out.println("</section>");

            out.println("</form>");

            out.println("<script>");

            out.println("function showPaymentFields() {");
            out.println("  var selected = document.querySelector('input[name=\"payment_method\"]:checked').value;");
            out.println("  var upiBox = document.getElementById('upiBox');");
            out.println("  var cardBox = document.getElementById('cardBox');");

            out.println("  var upiId = document.querySelector('input[name=\"upi_id\"]');");
            out.println("  var cardHolder = document.querySelector('input[name=\"card_holder\"]');");
            out.println("  var cardNumber = document.querySelector('input[name=\"card_number\"]');");
            out.println("  var expiryDate = document.querySelector('input[name=\"expiry_date\"]');");
            out.println("  var cvv = document.querySelector('input[name=\"cvv\"]');");

            out.println("  upiBox.style.display = 'none';");
            out.println("  cardBox.style.display = 'none';");

            out.println("  upiId.required = false;");
            out.println("  cardHolder.required = false;");
            out.println("  cardNumber.required = false;");
            out.println("  expiryDate.required = false;");
            out.println("  cvv.required = false;");

            out.println("  if (selected === 'UPI') {");
            out.println("      upiBox.style.display = 'block';");
            out.println("      upiId.required = true;");
            out.println("  }");

            out.println("  if (selected === 'Debit / Credit Card') {");
            out.println("      cardBox.style.display = 'block';");
            out.println("      cardHolder.required = true;");
            out.println("      cardNumber.required = true;");
            out.println("      expiryDate.required = true;");
            out.println("      cvv.required = true;");
            out.println("  }");
            out.println("}");

            out.println("function validatePaymentForm() {");
            out.println("  var selected = document.querySelector('input[name=\"payment_method\"]:checked').value;");

            out.println("  if (selected === 'UPI') {");
            out.println("      var upiId = document.querySelector('input[name=\"upi_id\"]').value.trim();");
            out.println("      if (upiId === '') {");
            out.println("          alert('Please enter your UPI ID');");
            out.println("          return false;");
            out.println("      }");
            out.println("      if (!upiId.includes('@')) {");
            out.println("          alert('Please enter a valid UPI ID like example@upi');");
            out.println("          return false;");
            out.println("      }");
            out.println("  }");

            out.println("  if (selected === 'Debit / Credit Card') {");
            out.println("      var cardHolder = document.querySelector('input[name=\"card_holder\"]').value.trim();");
            out.println("      var cardNumber = document.querySelector('input[name=\"card_number\"]').value.replace(/\\s/g, '');");
            out.println("      var expiryDate = document.querySelector('input[name=\"expiry_date\"]').value.trim();");
            out.println("      var cvv = document.querySelector('input[name=\"cvv\"]').value.trim();");

            out.println("      if (cardHolder === '') {");
            out.println("          alert('Please enter card holder name');");
            out.println("          return false;");
            out.println("      }");

            out.println("      if (cardNumber === '') {");
            out.println("          alert('Please enter card number');");
            out.println("          return false;");
            out.println("      }");

            out.println("      if (!/^[0-9]{16}$/.test(cardNumber)) {");
            out.println("          alert('Card number must be 16 digits');");
            out.println("          return false;");
            out.println("      }");

            out.println("      if (expiryDate === '') {");
            out.println("          alert('Please enter expiry date');");
            out.println("          return false;");
            out.println("      }");

            out.println("      if (!/^(0[1-9]|1[0-2])\\/([0-9]{2})$/.test(expiryDate)) {");
            out.println("          alert('Expiry date must be in MM/YY format');");
            out.println("          return false;");
            out.println("      }");

            out.println("      if (cvv === '') {");
            out.println("          alert('Please enter CVV');");
            out.println("          return false;");
            out.println("      }");

            out.println("      if (!/^[0-9]{3}$/.test(cvv)) {");
            out.println("          alert('CVV must be 3 digits');");
            out.println("          return false;");
            out.println("      }");
            out.println("  }");

            out.println("  return true;");
            out.println("}");

            out.println("function formatCardNumber(input) {");
            out.println("  var value = input.value.replace(/\\D/g, '').substring(0, 16);");
            out.println("  var formatted = value.replace(/(.{4})/g, '$1 ').trim();");
            out.println("  input.value = formatted;");
            out.println("}");

            out.println("function formatExpiry(input) {");
            out.println("  var value = input.value.replace(/\\D/g, '').substring(0, 4);");
            out.println("  if (value.length >= 3) {");
            out.println("      input.value = value.substring(0, 2) + '/' + value.substring(2);");
            out.println("  } else {");
            out.println("      input.value = value;");
            out.println("  }");
            out.println("}");

            out.println("showPaymentFields();");

            out.println("</script>");

            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {
            e.printStackTrace();

            out.println("<h1>Error loading checkout page</h1>");
            out.println("<p>" + e.getMessage() + "</p>");
            out.println("<a href='viewcart'>Back to Cart</a>");
        }
    }
}