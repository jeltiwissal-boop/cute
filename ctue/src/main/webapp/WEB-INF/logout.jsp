<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <title>Déconnexion</title>
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;500;700&display=swap" rel="stylesheet">
  <style>
    body{font-family:Poppins,sans-serif;min-height:100vh;display:flex;align-items:center;justify-content:center;
         background:linear-gradient(135deg,#ffe6f0,#fff0f8);margin:0}
    .box{background:#fff;padding:26px;border-radius:18px;box-shadow:0 14px 34px rgba(255,105,180,.25);text-align:center}
    a.btn{display:inline-block;margin-top:10px;padding:10px 14px;border-radius:12px;color:#fff;text-decoration:none;
          background:linear-gradient(135deg,#ff8ac9,#a78bfa);font-weight:700}
  </style>
</head>
<body>
  <div class="box">
    <h2>À bientôt 👋</h2>
    <p>Vous êtes bien déconnecté(e).</p>
    <a class="btn" href="${pageContext.request.contextPath}/login">Revenir à la connexion</a>
  </div>
</body>
</html>
