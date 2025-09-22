<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login ✨</title>
    <link rel="stylesheet" 
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #a18cd1, #fbc2eb);
            font-family: "Poppins", sans-serif;
        }
        .card {
            border-radius: 1rem;
            box-shadow: 0 6px 20px rgba(0,0,0,0.15);
        }
        .btn-custom {
            background: #6a11cb;
            border: none;
            color: white;
            font-weight: 500;
            transition: 0.3s;
        }
        .btn-custom:hover {
            background: #4e0ca5;
        }
        .form-label {
            font-weight: 600;
        }
    </style>
</head>
<body>
<div class="container d-flex justify-content-center align-items-center" style="min-height:100vh;">
    <div class="card p-4 col-md-6 col-lg-4">
        <h3 class="text-center mb-3">✨ Login ✨</h3>

        <!-- Success (registered) -->
        <c:if test="${param.registered == '1'}">
            <div class="alert alert-success text-center">
                Account created successfully 🎉 You can now log in.
            </div>
        </c:if>

        <!-- Error -->
        <c:if test="${not empty error}">
            <div class="alert alert-danger text-center">${error}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="mb-3">
                <label class="form-label">Email</label>
                <input type="email" name="email" class="form-control"
                       value="${prefillEmail != null ? prefillEmail : param.email}" required>
            </div>
            <div class="mb-3">
                <label class="form-label">Password</label>
                <input type="password" name="password" class="form-control" required>
            </div>

            <!-- Preserve redirect param if passed -->
            <c:if test="${not empty param.redirect}">
                <input type="hidden" name="redirect" value="${param.redirect}">
            </c:if>

            <button type="submit" class="btn btn-custom w-100">Login 🚀</button>
            <p class="mt-2">
<p style="margin-top:8px">
  <a href="${pageContext.request.contextPath}/forgot">Forgot your password?</a>
</p>

</p>
            
        </form>

        <div class="text-center mt-3">
            <p>Don’t have an account? <a href="${pageContext.request.contextPath}/register">Create one</a></p>
        </div>
    </div>
</div>
</body>
</html>
