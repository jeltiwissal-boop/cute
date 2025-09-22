<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
    <meta charset="UTF-8">
    <title>لوحة المشرف - إدارة الحسابات</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #f0f4ff, #e8f7f1);
            font-family: "Tajawal", sans-serif;
        }
        .card {
            border-radius: 0.75rem;
            box-shadow: 0 6px 18px rgba(0,0,0,0.08);
        }
        .btn-delete {
            background: #ff6b6b;
            color: white;
            border: none;
        }
        .btn-delete:hover { opacity: 0.9; }
        table th, table td { vertical-align: middle !important; }
    </style>
</head>
<body>
<div class="container py-5">
    <div class="card p-4">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h4 class="m-0">إدارة الحسابات</h4>
            <div>
                <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-secondary me-2">العودة للصفحة الرئيسية</a>
                <a href="${pageContext.request.contextPath}/homeadmin/add" class="btn btn-success">➕ إضافة مستخدم جديد</a>
            </div>
        </div>

        <!-- Messages -->
        <c:if test="${not empty adminMsg}">
            <div class="alert alert-success">${adminMsg}</div>
        </c:if>
        <c:if test="${not empty adminError}">
            <div class="alert alert-danger">${adminError}</div>
        </c:if>

        <div class="table-responsive">
            <table class="table table-hover">
                <thead class="table-light">
                <tr>
                    <th>#</th>
                    <th>الاسم</th>
                    <th>البريد الإلكتروني</th>
                    <th>المزوّد</th>
                    <th>الدور</th>
                    <th>إجراءات</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="user" items="${users}">
                    <tr>
                        <td>${user.id}</td>
                        <td>${user.name}</td>
                        <td>${user.email}</td>
                        <td>${user.provider}</td>
                        <td>
                            <c:choose>
                                <c:when test="${user.role == 'ADMIN'}">مشرف</c:when>
                                <c:otherwise>مستخدم</c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <!-- Delete form -->
                            <form method="post" action="${pageContext.request.contextPath}/homeadmin"
                                  onsubmit="return confirm('هل أنت متأكد من حذف هذا الحساب؟');"
                                  style="display:inline;">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${user.id}">
                                <button type="submit" class="btn btn-delete btn-sm">🗑️ حذف</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>

        <c:if test="${empty users}">
            <div class="text-center text-muted">لا توجد حسابات لعرضها.</div>
        </c:if>
    </div>
</div>
</body>
</html>
