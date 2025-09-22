<%@ page contentType="text/html; charset=UTF-8" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <title>Reset your password</title>
  <style>
    body {
      font-family: 'Poppins', sans-serif;
      background: linear-gradient(135deg, #ffe6f0, #fff0f8);
      display: flex;
      justify-content: center;
      align-items: center;
      height: 100vh;
      margin: 0;
    }
    .card {
      background: #fff;
      border-radius: 16px;
      box-shadow: 0 8px 20px rgba(0,0,0,0.1);
      padding: 2rem;
      width: 350px;
      text-align: center;
    }
    h1 {
      font-size: 1.5rem;
      margin-bottom: 1rem;
      color: #4a2c2a;
    }
    .msg {
      margin-bottom: 1rem;
      font-size: 0.9rem;
    }
    .error { color: #e74c3c; }
    .info  { color: #27ae60; }
    label {
      display: block;
      text-align: left;
      margin-bottom: 0.5rem;
      font-weight: 500;
    }
    input {
      width: 100%;
      padding: 0.6rem;
      margin-bottom: 1rem;
      border: 1px solid #ddd;
      border-radius: 8px;
      font-size: 0.9rem;
    }
    button {
      background: #ff6fa5;
      color: white;
      border: none;
      padding: 0.8rem 1.2rem;
      border-radius: 12px;
      cursor: pointer;
      font-size: 1rem;
      transition: background 0.2s;
      width: 100%;
    }
    button:hover {
      background: #ff4f8a;
    }
    .back {
      margin-top: 1rem;
      display: inline-block;
      font-size: 0.85rem;
      color: #555;
      text-decoration: none;
    }
    .back:hover {
      text-decoration: underline;
    }
  </style>
</head>
<body>
  <div class="card">
    <h1>Reset Password</h1>

    <div class="msg error">${error}</div>
    <div class="msg info">${info}</div>

    <form method="post" action="${pageContext.request.contextPath}/forgot" autocomplete="off">
      <label for="name">Full name</label>
      <input type="text" id="name" name="name" required>

      <label for="email">Email</label>
      <input type="email" id="email" name="email" required>

      <label for="password">New password</label>
      <input type="password" id="password" name="password" minlength="8" maxlength="72" required>

      <label for="password2">Confirm new password</label>
      <input type="password" id="password2" name="password2" minlength="8" maxlength="72" required>

      <button type="submit">💖 Reset password</button>
    </form>

    <a href="${pageContext.request.contextPath}/login" class="back">← Back to login</a>
  </div>
</body>
</html>
