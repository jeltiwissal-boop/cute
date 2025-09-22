<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <title>Erreur OAuth</title>
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;500;700&display=swap" rel="stylesheet">
  <style>
    body{font-family:Poppins,sans-serif;min-height:100vh;display:flex;align-items:center;justify-content:center;
         background:linear-gradient(135deg,#ffe6f0,#fff0f8);margin:0}
    .card{background:#fff;padding:24px;border-radius:18px;box-shadow:0 14px 34px rgba(255,105,180,.25);width:min(520px,92vw)}
    h1{margin:0 0 8px;color:#ff6fa5}
    .err{border:2px solid #ffd0e6;border-radius:12px;padding:10px;background:#fff6fb;margin-top:8px}
    a.btn{display:inline-block;margin-top:12px;padding:10px 14px;border-radius:12px;color:#fff;text-decoration:none;
          background:linear-gradient(135deg,#ff8ac9,#a78bfa);font-weight:700}
  </style>
</head>
<body>
  <div class="card">
    <h1>Erreur d’authentification</h1>
    <div class="err">
      <strong>Message :</strong>
      <pre style="white-space:pre-wrap;margin:6px 0 0"><%= request.getParameter("err") %></pre>
    </div>
    <a class="btn" href="${pageContext.request.contextPath}/login">Réessayer</a>
  </div>
</body>
</html>
