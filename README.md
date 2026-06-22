# 👗 Clothify - Fashion Store Web Application

A full-stack Java web application for an online fashion store built with Java Servlets, JSP, and MySQL.

## 🚀 Features

- 🛍️ **Product Browsing** – Browse and filter fashion products
- 🛒 **Shopping Cart** – Add/remove items from cart
- 💳 **Checkout** – Complete order placement
- 🔐 **User Authentication** – Register, Login & Logout
- 👤 **Profile Management** – View and update user profile
- 📦 **Order History** – Track placed orders

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | HTML5, CSS3, JavaScript |
| Backend | Java Servlets |
| Server | Apache Tomcat 10.1 |
| Database | MySQL |
| Build Tool | Maven |

## 📁 Project Structure

```
FASHION_STORE/
├── src/
│   └── main/
│       ├── java/com/clothify/     # Java Servlets
│       │   ├── LoginServlet.java
│       │   ├── RegisterServlet.java
│       │   ├── ProductsServlet.java
│       │   ├── AddToCartServlet.java
│       │   ├── ViewCartServlet.java
│       │   ├── CheckoutServlet.java
│       │   ├── OrdersServlet.java
│       │   ├── ProfileServlet.java
│       │   └── ...
│       └── webapp/                # Frontend
│           ├── index.html
│           ├── login.html
│           ├── register.html
│           ├── products.html
│           ├── cart.html
│           ├── orders.html
│           ├── profile.html
│           ├── css/style.css
│           └── WEB-INF/web.xml
├── pom.xml
└── README.md
```

## ⚙️ Setup & Installation

### Prerequisites
- Java JDK 11+
- Apache Tomcat 10.1
- MySQL Server
- Maven

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/Shashank030604/fashion-store.git
   cd fashion-store
   ```

2. **Configure the Database**
   - Create a MySQL database named `clothify`
   - Update DB credentials in `DBConnection.java`

3. **Build the project**
   ```bash
   mvn clean package
   ```

4. **Deploy to Tomcat**
   - Copy the generated `.war` file from `target/` to Tomcat's `webapps/` folder
   - Start Tomcat

5. **Access the App**
   - Open your browser and go to: `http://localhost:8080/Clothify`

## 📸 Screenshots

> Login | Register | Products | Cart | Orders

## 🤝 Contributing

Pull requests are welcome! For major changes, please open an issue first.

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---
Made with ❤️ by [Shashank](https://github.com/Shashank030604)
