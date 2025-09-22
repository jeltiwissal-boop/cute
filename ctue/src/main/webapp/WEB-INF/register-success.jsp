<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
  String ctx = request.getContextPath();
  String message = (String) request.getAttribute("message");
  String code = (String) request.getAttribute("infoCode"); // debug
%>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <title>Vérifie ton e-mail</title>
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;500;700&display=swap" rel="stylesheet">
  <style>
    body{font-family:Poppins,sans-serif;background:linear-gradient(135deg,#ffe6f0,#fff0f8);display:flex;justify-content:center;align-items:center;min-height:100vh;margin:0}
    .card{background:#fff;border-radius:22px;box-shadow:0 18px 40px rgba(255,105,180,.25);padding:22px;width:min(520px,94vw);text-align:center}
    h1{margin:0 0 8px;color:#ff6fa5}
    .btn{margin-top:12px;padding:12px 18px;border:none;border-radius:14px;background:linear-gradient(135deg,#ff8ac9,#a78bfa);color:#fff;font-weight:700;cursor:pointer}
    .code{margin-top:10px;background:#fff4fb;border:1px dashed #ffa8d6;padding:10px;border-radius:10px;color:#b30059}
    a{color:#b30059;text-decoration:none;font-weight:600}
  </style>
</head>
<body>
  <div class="card">
    <h1>Vérifie ton e-mail ✉️</h1>
    <div><%= (message!=null? message : "Un code de vérification vient d’être envoyé.") %></div>

    <% if (code != null) { %>
      <div class="code">[Debug] Code : <%= code %> — ou ouvre le lien reçu par e-mail.</div>
      <div style="margin-top:8px">
        <a href="<%=ctx%>/verify?code=<%=code%>">🔗 Vérifier maintenant</a>
      </div>
    <% } %>

    <div style="margin-top:14px">
      <a href="<%=ctx%>/login">Aller au login</a>
    </div>
  </div>
</body>
</html>
