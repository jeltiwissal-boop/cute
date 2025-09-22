<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*, model.Goal" %>
<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <title>Goals</title>
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;500;700&display=swap" rel="stylesheet">
  <style>
    :root{ --bg1:#ffe6f0; --bg2:#fff0f8; --card:#fff; --ink:#4a2c2a; --accent:#ff8ac9; --accent2:#ff6fa5; }
    *{box-sizing:border-box;margin:0;padding:0}
    body{ min-height:100vh; font-family:Poppins,sans-serif; color:var(--ink);
          background:linear-gradient(135deg,var(--bg1),var(--bg2));
          display:flex; align-items:center; justify-content:center; padding:26px; }
    .wrap{ width:min(900px,96vw); background:var(--card); border-radius:28px; padding:22px;
           box-shadow:0 18px 40px rgba(255,105,180,.25); }
    h1{ text-align:center; color:var(--accent2); margin-bottom:10px }
    .tabs{ display:flex; gap:8px; justify-content:center; flex-wrap:wrap; margin:8px 0 12px }
    .tab{ padding:8px 14px; border-radius:999px; border:2px solid #ffd0e6; cursor:pointer; user-select:none; text-decoration:none; color:inherit }
    .tab.active{ background:linear-gradient(135deg,var(--accent),#a78bfa); color:#fff; border-color:transparent }
    .ctrl{ display:flex; gap:10px; justify-content:center; align-items:center; margin-bottom:12px; flex-wrap:wrap }
    .ctrl input[type="date"], .ctrl select{
      padding:8px 10px; border:2px solid #ffd0e6; border-radius:12px; background:#fff;
    }
    .sec{ border:2px solid #ffd0e6; border-radius:16px; padding:14px; background:#fff; }
    .row{ display:flex; gap:8px; align-items:center; margin:8px 0 }
    .row input[type="text"]{ flex:1; padding:10px 12px; border:1.8px solid #ffd0e6; border-radius:12px }
    .row input[type="checkbox"]{ width:18px; height:18px }
    .add{ margin-top:6px; font-size:.9rem; color:#b30059; cursor:pointer; user-select:none }
    .bar{ display:flex; justify-content:center; gap:12px; margin-top:16px; align-items:center }
    .btn{ padding:12px 18px; border-radius:14px; border:none; cursor:pointer; font-weight:700; color:#fff;
          background:linear-gradient(135deg,var(--accent),#a78bfa); box-shadow:0 8px 20px rgba(240,163,255,.35); }
    .links a{ text-decoration:none; color:#b30059; font-weight:600 }
  </style>
</head>
<body>
<%
  String scope = (String) request.getAttribute("scope"); if (scope == null) scope = "DAY";
  String dateStr = (String) request.getAttribute("date"); // yyyy-MM-dd normalisée par le servlet
  if (dateStr == null || dateStr.isEmpty()) dateStr = java.time.LocalDate.now().toString();

  Integer yearSel  = (Integer) request.getAttribute("yearSel");
  Integer monthSel = (Integer) request.getAttribute("monthSel");
  Integer weekSel  = (Integer) request.getAttribute("weekSel");
  java.time.LocalDate now = java.time.LocalDate.now();
  if (yearSel  == null) yearSel  = now.getYear();
  if (monthSel == null) monthSel = now.getMonthValue();
  if (weekSel  == null) weekSel  = 1;

  List<Goal> goals = (List<Goal>) request.getAttribute("goals");
  if (goals == null) goals = java.util.Collections.emptyList();
  String pref = scope.toLowerCase(); // day/week/month/year
%>

<div class="wrap">
  <h1>🎯 Mes objectifs</h1>

  <div class="tabs">
    <a class="tab <%= "DAY".equals(scope)?"active":"" %>"   href="${pageContext.request.contextPath}/goals?scope=DAY">Aujourd’hui</a>
    <a class="tab <%= "WEEK".equals(scope)?"active":"" %>"  href="${pageContext.request.contextPath}/goals?scope=WEEK">Semaine</a>
    <a class="tab <%= "MONTH".equals(scope)?"active":"" %>" href="${pageContext.request.contextPath}/goals?scope=MONTH">Mois</a>
    <a class="tab <%= "YEAR".equals(scope)?"active":"" %>"  href="${pageContext.request.contextPath}/goals?scope=YEAR">Année</a>
  </div>

  <!-- Contrôles de sélection en fonction du scope -->
  <form method="get" action="${pageContext.request.contextPath}/goals" class="ctrl">
    <input type="hidden" name="scope" value="<%= scope %>"/>

    <% if ("DAY".equals(scope)) { %>
      <input type="date" name="date" value="<%= dateStr %>"/>
    <% } else if ("WEEK".equals(scope)) { %>
      <select name="year" aria-label="Année">
        <%
          int yNow = now.getYear();
          for (int yy=yNow-3; yy<=yNow+3; yy++) {
        %>
          <option value="<%=yy%>" <%= (yy==yearSel)?"selected":"" %>><%=yy%></option>
        <% } %>
      </select>
      <select name="week" aria-label="Semaine">
        <%
          for (int w=1; w<=53; w++) {
        %>
          <option value="<%=w%>" <%= (w==weekSel)?"selected":"" %>>Semaine <%=w%></option>
        <% } %>
      </select>
    <% } else if ("MONTH".equals(scope)) { %>
      <select name="year" aria-label="Année">
        <%
          int yNow = now.getYear();
          for (int yy=yNow-3; yy<=yNow+3; yy++) {
        %>
          <option value="<%=yy%>" <%= (yy==yearSel)?"selected":"" %>><%=yy%></option>
        <% } %>
      </select>
      <select name="month" aria-label="Mois">
        <%
          String[] mois = {"Jan","Fév","Mar","Avr","Mai","Juin","Juil","Aoû","Sep","Oct","Nov","Déc"};
          for (int m=1; m<=12; m++) {
        %>
          <option value="<%=m%>" <%= (m==monthSel)?"selected":"" %>><%= mois[m-1] %></option>
        <% } %>
      </select>
    <% } else { %> <%-- YEAR --%>
      <select name="year" aria-label="Année">
        <%
          int yNow = now.getYear();
          for (int yy=yNow-3; yy<=yNow+3; yy++) {
        %>
          <option value="<%=yy%>" <%= (yy==yearSel)?"selected":"" %>><%=yy%></option>
        <% } %>
      </select>
    <% } %>

    <button class="btn" type="submit">Aller</button>
  </form>

  <!-- Formulaire de la checklist -->
  <form method="post" action="${pageContext.request.contextPath}/goals" id="goalsForm">
    <input type="hidden" name="scope" value="<%= scope %>">
    <input type="hidden" name="date"  value="<%= dateStr %>">

    <div class="sec" id="<%=pref%>Sec">
      <div class="rows">
        <%
          int rows = Math.max(goals.size(), 3);
          for (int i=0;i<rows;i++){
            Goal g = (i < goals.size()) ? goals.get(i) : null;
            String title = "";
            if (g != null && g.getTitle() != null) {
              title = g.getTitle()
                        .replace("&","&amp;")
                        .replace("<","&lt;")
                        .replace(">","&gt;")
                        .replace("\"","&quot;");
            }
        %>
        <div class="row">
          <input type="hidden" name="<%=pref%>_id" value="<%= (g!=null)? g.getId() : 0 %>">
          <input type="text"  name="<%=pref%>_title" value="<%= title %>" placeholder="Écrire un objectif...">
          <input type="checkbox" name="<%=pref%>_done" value="<%= i %>" <%= (g!=null && g.isDone() ? "checked" : "") %> >
        </div>
        <% } %>
      </div>
      <div class="add" data-pref="<%=pref%>">+ Ajouter un objectif</div>
    </div>

    <div class="bar">
      <button type="submit" class="btn">💾 Enregistrer</button>
      <div class="links">
        <a href="${pageContext.request.contextPath}/home">Home</a>
      </div>
    </div>
  </form>
</div>

<script>
(function(){
  function addRow(secId, pref){
    var sec = document.getElementById(secId);
    var box = sec.querySelector('.rows');
    var idx = box.querySelectorAll('.row').length;

    var div = document.createElement('div');
    div.className = 'row';

    var hidden = document.createElement('input');
    hidden.type = 'hidden'; hidden.name = pref + '_id'; hidden.value = '0';

    var text = document.createElement('input');
    text.type = 'text'; text.name = pref + '_title'; text.placeholder = 'Écrire un objectif...';

    var cb = document.createElement('input');
    cb.type = 'checkbox'; cb.name = pref + '_done'; cb.value = String(idx);

    div.appendChild(hidden);
    div.appendChild(text);
    div.appendChild(cb);
    box.appendChild(div);
  }

  var add = document.querySelector('.add');
  if (add){
    add.addEventListener('click', function(){
      var pref = this.getAttribute('data-pref');
      addRow(pref + 'Sec', pref);
    });
  }
})();
</script>
</body>
</html>
