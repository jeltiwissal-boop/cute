<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
    <meta charset="UTF-8">
    <title>إضافة مستخدم جديد</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #fdfbfb, #ebedee);
            font-family: "Tajawal", sans-serif;
        }
        .card {
            border-radius: 0.75rem;
            box-shadow: 0 6px 18px rgba(0,0,0,0.08);
        }
        .btn-save {
            background: #28a745;
            color: white;
            border: none;
        }
        .btn-save:hover { opacity: 0.9; }
    </style>
</head>
<body>
<div class="container py-5">
    <div class="card p-4 col-md-6 mx-auto">
        <h4 class="mb-3 text-center">➕ إضافة مستخدم جديد</h4>

        <!-- Messages -->
        <c:if test="${not empty error}">
            <div class="alert alert-danger">${error}</div>
        </c:if>
        <c:if test="${not empty success}">
            <div class="alert alert-success">${success}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/homeadmin/add">
            <div class="mb-3">
                <label class="form-label">الاسم الكامل</label>
                <input type="text" name="name" class="form-control"
                       value="${param.name}" required>
            </div>
            <div class="mb-3">
                <label class="form-label">البريد الإلكتروني</label>
                <input type="email" name="email" class="form-control"
                       value="${param.email}" required>
            </div>
            <div class="mb-3">
                <label class="form-label">كلمة المرور</label>
                <input type="password" name="password" class="form-control" required>
            </div>
            <div class="mb-3">
                <label class="form-label">الدور</label>
                <select name="role" class="form-select" required>
                    <option value="USER" selected>مستخدم</option>
                    <option value="ADMIN">مشرف</option>
                </select>
            </div>

            <div class="d-flex justify-content-between">
                <a href="${pageContext.request.contextPath}/homeadmin" class="btn btn-outline-secondary">🔙 إلغاء</a>
                <button type="submit" class="btn btn-save">💾 حفظ</button>
            </div>
        </form>
    </div>
</div>
</body>
</html>
