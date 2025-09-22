<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="model.PomodoroSession" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Stats</title>
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;500;700&display=swap" rel="stylesheet">
  <style>
    :root{ --bg1:#ffe6f0; --bg2:#fff0f8; --card:#fff; --ink:#4a2c2a; --accent2:#ff6fa5; }
    *{box-sizing:border-box;margin:0;padding:0}
    body{ min-height:100vh; font-family:Poppins,sans-serif; color:var(--ink);
          background:linear-gradient(135deg,var(--bg1),var(--bg2));
          display:flex; align-items:center; justify-content:center; padding:30px; }
    .card{ width:min(900px,95vw); background:var(--card); border-radius:28px; padding:26px;
           box-shadow:0 18px 40px rgba(255,105,180,.25); }
    h1{ font-weight:700; font-size:2rem; color:var(--accent2); margin-bottom:10px; text-align:center }
    .badge{ text-align:center; margin-bottom:16px; }
    table{ width:100%; border-collapse:collapse; }
    th,td{ padding:12px 10px; border-bottom:1px solid #f7cbe2; text-align:left }
    th{ color:#b30059 }
    .links{ text-align:center; margin-top:16px } .links a{ text-decoration:none; color:#b30059; font-weight:600 }
  </style>
</head>
<body>

<%-- Helper: format (LocalDateTime/Timestamp/Date) en "yyyy-MM-dd HH:mm:ss" local --%>
<%!
  private static String fmt(Object t) {
    if (t == null) return "";
    try {
      final String pattern = "yyyy-MM-dd HH:mm:ss";
      if (t instanceof java.sql.Timestamp) {
        java.time.LocalDateTime ldt = ((java.sql.Timestamp) t).toLocalDateTime();
        return ldt.format(java.time.format.DateTimeFormatter.ofPattern(pattern));
      } else if (t instanceof java.time.LocalDateTime) {
        return ((java.time.LocalDateTime) t)
              .format(java.time.format.DateTimeFormatter.ofPattern(pattern));
      } else if (t instanceof java.util.Date) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(pattern);
        return sdf.format((java.util.Date) t);
      } else {
        return String.valueOf(t);
      }
    } catch (Exception e) {
      return String.valueOf(t);
    }
  }
%>

  <div class="card">
    <h1>Your Stats</h1>
    <div class="badge">Total Focus: <strong><%= request.getAttribute("totalMinutes") %></strong> min</div>

    <form method="post" action="${pageContext.request.contextPath}/stats">
      <input type="hidden" name="action" id="statsAction" value="deleteSelected"/>

      <table>
        <thead>
          <tr>
            <th>#</th>
            <th>Label</th>
            <th>Minutes</th>
            <th>Start</th>
            <th>End</th>
            <th><input type="checkbox" id="checkAll" /></th>
          </tr>
        </thead>
        <tbody>
        <%
          List<PomodoroSession> sessions = (List<PomodoroSession>) request.getAttribute("sessions");
          int i=1;
          if (sessions != null && !sessions.isEmpty()) {
            for (PomodoroSession s : sessions) {
        %>
          <tr>
            <td><%= i++ %></td>
            <td><%= s.getLabel() %></td>
            <td><%= s.getDurationMin() %></td>
            <td><%= fmt(s.getStartTime()) %></td>
            <td><%= fmt(s.getEndTime()) %></td>
            <td><input type="checkbox" name="ids" value="<%= s.getId() %>"></td>
          </tr>
        <%
            }
          } else {
        %>
          <tr><td colspan="6">No sessions yet. Do your first Pomodoro! 🌸</td></tr>
        <%
          }
        %>
        </tbody>
      </table>

      <div class="links" style="display:flex; gap:10px; justify-content:center; margin-top:16px">
        <button type="submit" class="btn"
                onclick="document.getElementById('statsAction').value='deleteSelected'">
          🗑 Supprimer la sélection
        </button>
        <button type="submit" class="btn" style="background:linear-gradient(135deg,#ff5c7a,#ff8ac9)"
                onclick="document.getElementById('statsAction').value='deleteAll'; return confirm('Tout supprimer ?');">
          ⚠️ Tout supprimer
        </button>
        <a href="${pageContext.request.contextPath}/pomodoro" class="btn" style="text-decoration:none;display:inline-block">⏱ Pomodoro</a>
        <a href="${pageContext.request.contextPath}/home" class="btn" style="text-decoration:none;display:inline-block">Home</a>
      </div>
    </form>

    <script>
      (function(){
        var checkAll = document.getElementById('checkAll');
        if (checkAll) {
          checkAll.addEventListener('change', function(){
            var boxes = document.querySelectorAll('input[name="ids"]');
            for (var i=0;i<boxes.length;i++){ boxes[i].checked = checkAll.checked; }
          });
        }
      })();
    </script>
  </div>
</body>
</html>
