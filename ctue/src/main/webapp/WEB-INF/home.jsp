<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page session="true" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Home</title>
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;500;700&family=Sacramento&display=swap" rel="stylesheet">
  <style>
    :root{
      --bg1:#ffe6f0; 
      --bg2:#fff0f8; 
      --card:#fff; 
      --ink:#4a2c2a; 
      --accent1:#ff8ac9;
      --accent2:#ff6fa5;
      --accent3:#f0a3ff;
    }
    *{box-sizing:border-box; margin:0; padding:0;}
    html,body{height:100%;}
    body{
      font-family:'Poppins', sans-serif;
      color:var(--ink);
      background: linear-gradient(135deg, var(--bg1), var(--bg2));
      display:flex; align-items:center; justify-content:center;
      padding:30px;
    }
    .wrap{
      width:min(1000px, 92vw);
      padding:32px;
      background:var(--card);
      border-radius:26px;
      box-shadow:0 12px 30px rgba(255,105,180,.25);
      text-align:center;
      position:relative;
    }
    h1{
      font-family:'Sacramento', cursive;
      font-size:3rem;
      margin-bottom:10px;
      color:var(--accent2);
    }
    p.subtitle{
      margin:0 0 28px;
      font-weight:500;
      font-size:1.1rem;
      color:#555;
    }
    .gallery{
      display:flex; gap:22px; justify-content:center; align-items:center;
      flex-wrap:wrap;
    }
    .tile{
      width:min(280px, 28vw); aspect-ratio:4/3; border-radius:20px; overflow:hidden;
      position:relative; cursor:pointer;
      background:#ffeaf5;
      transition: transform .18s ease, box-shadow .18s ease;
      border:3px solid var(--accent1);
      text-decoration:none;
    }
    .tile:hover{ transform:translateY(-6px) scale(1.02); box-shadow:0 14px 28px rgba(255,105,180,.4); }
    .tile img{ width:100%; height:100%; object-fit:cover; display:block; }
    .cta{
      margin-top:26px;
      display:inline-block; padding:12px 22px; border-radius:14px; text-decoration:none;
      background:linear-gradient(135deg, var(--accent1), var(--accent3));
      color:white; font-weight:600; font-size:1.05rem;
      box-shadow:0 8px 20px rgba(240,163,255,.35);
      transition:all .2s ease;
    }
    .cta:hover{ transform:translateY(-2px); box-shadow:0 12px 28px rgba(240,163,255,.55); }
    .strength{
      margin-top:22px;
      font-size:1rem;
      font-weight:600;
      color:var(--accent2);
      letter-spacing:.5px;
    }
    .topbar{
      position:absolute; top:16px; right:20px;
      font-size:0.9rem; color:#444;
    }
    .topbar a{ color:var(--accent2); font-weight:600; margin-left:10px; text-decoration:none; }

    /* --- NEW: floating Buy Me a Coffee button --- */
    .bmc-float{
      position:fixed; right:22px; bottom:22px; z-index:1000;
      background:linear-gradient(135deg, #ffdd85, #ffc371);
      color:#3b2f00; text-decoration:none; font-weight:700;
      padding:12px 16px; border-radius:14px;
      box-shadow:0 10px 24px rgba(255,179,71,.35);
      display:flex; align-items:center; gap:10px;
      transition:transform .15s ease, box-shadow .15s ease;
    }
    .bmc-float:hover{ transform:translateY(-2px); box-shadow:0 14px 30px rgba(255,179,71,.55); }
    .bmc-cup{ font-size:1.1rem; }
  </style>
</head>
<body>
  <main class="wrap">
    <div class="topbar">
      <% 
        String user = (String) session.getAttribute("userName");
        if (user != null) {
      %>
        Hello, <%= user %> 🌸 | 
        <a href="<%=request.getContextPath()%>/logout">Logout</a>
      <% } else { %>
        <a href="<%=request.getContextPath()%>/login">Logout</a>
      <% } %>
    </div>

    <h1>Welcome ✨</h1>
    <p class="subtitle">Cute. Pink. Strong. This is my vibe 💪🌸</p>

    <section class="gallery">
      <a class="tile" href="<%=request.getContextPath()%>/pomodoro">
        <img src="<%=request.getContextPath()%>/images/pomodoro.PNG" alt="Pomodoro timer">
      </a>
      <a class="tile" href="<%=request.getContextPath()%>/goals">
        <img src="<%=request.getContextPath()%>/images/img2.jpg" alt="Goals">
      </a>
      <a class="tile" href="<%=request.getContextPath()%>/notes">
        <img src="<%=request.getContextPath()%>/images/Paper and Pencil.jpg" alt="Notes">
      </a>
    </section>



   

    <%@ include file="/WEB-INF/fragments/player.jspf" %>
    
    <p class="strength">Just a girl 💖 but also powerful & unstoppable ⚡</p>
  </main>

  <!-- NEW: floating support button (always visible) -->
  <a class="bmc-float" href="https://ko-fi.com/ikarose" target="_blank" rel="noopener" aria-label="Support me on Buy Me a Coffee">
    <span class="bmc-cup">☕</span> Buy me a coffee
  </a>
</body>
</html>
