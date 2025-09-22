<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Register ✨</title>
    <link rel="stylesheet" 
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #fbc2eb, #a6c1ee);
            font-family: "Poppins", sans-serif;
        }
        .card {
            border-radius: 1rem;
            box-shadow: 0 6px 20px rgba(0,0,0,0.15);
        }
        .btn-custom {
            background: #ff7eb3;
            border: none;
            color: white;
            font-weight: 500;
            transition: 0.3s;
        }
        .btn-custom:hover {
            background: #ff4d94;
        }
        .form-label {
            font-weight: 600;
        }
    </style>
</head>
<body>
<div class="container d-flex justify-content-center align-items-center" style="min-height:100vh;">
    <div class="card p-4 col-md-6 col-lg-4">
        <h3 class="text-center mb-3">✨ Create a New Account ✨</h3>

        <!-- Error message -->
        <c:if test="${not empty error}">
            <div class="alert alert-danger text-center">${error}</div>
        </c:if>

        <!-- Info message -->
        <c:if test="${not empty info}">
            <div class="alert alert-info text-center">${info}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register">
            <div class="mb-3">
                <label class="form-label">Full Name</label>
                <input type="text" name="name" class="form-control"
                       value="${prefillName != null ? prefillName : param.name}" required>
            </div>
            <div class="mb-3">
                <label class="form-label">Email</label>
                <input type="email" name="email" class="form-control"
                       value="${prefillEmail != null ? prefillEmail : param.email}" required>
            </div>
            <div class="mb-3">
                <label class="form-label">Password</label>
                <input type="password" name="password" class="form-control" required>
            </div>
            <button type="submit" class="btn btn-custom w-100">Register 🌸</button>
        </form>

        <div class="text-center mt-3">
            <p>Already have an account? <a href="${pageContext.request.contextPath}/login">Login</a></p>
        </div>
    </div>
</div>
</body>
</html>
