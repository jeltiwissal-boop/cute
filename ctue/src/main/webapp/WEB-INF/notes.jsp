<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*, model.Note" %>

<%
  // Données envoyées par NotesServlet
  List<Note> notes = (List<Note>) request.getAttribute("notes");
  if (notes == null) notes = java.util.Collections.emptyList();
  Note note = (Note) request.getAttribute("note");

  // id sélectionné (pour surligner la note active)
  long selId = 0L;
  try {
      String p = request.getParameter("id");
      if (p != null && !p.isEmpty()) selId = Long.parseLong(p);
      else if (note != null) selId = note.getId();
  } catch (Exception ignored) {}

  String ctx = request.getContextPath();
%>

<%! // Helper d’échappement HTML
    private static String esc(String s){
      if (s == null) return "";
      return s.replace("&","&amp;")
              .replace("<","&lt;")
              .replace(">","&gt;")
              .replace("\"","&quot;");
    }
%>

<!doctype html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <title>Mes notes</title>
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;500;700&display=swap" rel="stylesheet">
  <style>
    :root{ --bg1:#ffe6f0; --bg2:#fff0f8; --card:#fff; --ink:#3b2a2a;
           --accent:#ff8ac9; --accent2:#a78bfa; --line:#ffd0e6; }
    *{box-sizing:border-box}
    html,body{height:100%}
    body{
      margin:0; font-family:Poppins,system-ui,Segoe UI,Roboto,Arial;
      color:var(--ink); background:linear-gradient(135deg,var(--bg1),var(--bg2));
      display:flex; min-height:100vh;
    }
    .app{ display:grid; grid-template-columns: 320px 1fr; gap:0; width:100% }
    .left{
      background:#fff; border-right:2px solid var(--line);
      padding:14px; overflow:auto;
    }
    .left .titlebar{
      display:flex; align-items:center; justify-content:space-between; gap:10px; margin-bottom:10px;
    }
    .left h2{ margin:0; font-size:1.1rem }
    .btn{
      display:inline-flex; align-items:center; gap:8px;
      padding:10px 14px; border-radius:12px; border:none; cursor:pointer;
      color:#fff; font-weight:700; text-decoration:none;
      background:linear-gradient(135deg,var(--accent),var(--accent2));
      box-shadow:0 8px 18px rgba(167,139,250,.25);
    }
    .btn.danger{
      background:linear-gradient(135deg,#ff6b6b,#ff8aa7);
      box-shadow:0 8px 18px rgba(255,107,107,.25);
    }
    .btn:disabled{ opacity:.6; cursor:not-allowed }

    .list{ display:flex; flex-direction:column; gap:10px }
    .item{
      display:block; padding:12px; border:2px solid var(--line); border-radius:14px;
      text-decoration:none; color:inherit; background:#fff;
    }
    .item.active{ border-color:#ff9bd0; box-shadow:0 6px 16px rgba(255,137,201,.25) }
    .item .t{ font-weight:700; margin-bottom:4px }
    .item .m{ font-size:.85rem; opacity:.75 }

    .right{ padding:14px 18px; overflow:auto }
    .editor{
      background:#fff; border:2px solid var(--line); border-radius:16px; padding:14px; min-height:70vh;
      display:flex; flex-direction:column; gap:12px;
    }
    .titleInput{
      width:100%; padding:10px 12px; border:2px solid var(--line); border-radius:12px; font-weight:700;
    }
    .content{
      width:100%; flex:1; min-height:320px; resize:vertical;
      padding:12px; border:2px solid var(--line); border-radius:12px;
      font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, "Liberation Mono", monospace;
      line-height:1.45;
    }
    .bar{ display:flex; gap:10px; justify-content:flex-end; flex-wrap:wrap }
    @media (max-width: 900px){
      .app{ grid-template-columns: 1fr }
      .left{ border-right:none; border-bottom:2px solid var(--line) }
    }
  </style>
</head>
<body>
  <div class="app">

    <!-- Colonne gauche : liste des notes -->
    <aside class="left">
      <div class="titlebar">
        <h2>🗒 Mes notes</h2>
        <a class="btn" href="<%=ctx%>/notes">+ Nouvelle</a>
      </div>

      <div class="list">
        <% if (notes.isEmpty()) { %>
          <div class="item">
            <div class="t">Aucune note</div>
            <div class="m">Clique sur “+ Nouvelle”.</div>
          </div>
        <% } %>

        <% for (Note n : notes) { %>
          <a class="item <%= (n.getId()==selId ? "active" : "") %>"
             href="<%=ctx%>/notes?id=<%=n.getId()%>">
            <div class="t"><%= esc(n.getTitle()) %></div>
            <div class="m">Modifiée: <%= n.getUpdatedAt() %></div>
          </a>
        <% } %>
      </div>
    </aside>

    <!-- Colonne droite : éditeur -->
    <main class="right">
      <form class="editor" method="post" action="<%=ctx%>/notes" accept-charset="UTF-8">
        <input type="hidden" name="id" value="<%= (note!=null)? note.getId() : 0 %>">

        <input class="titleInput" type="text" name="title"
               value="<%= esc(note!=null ? note.getTitle() : "") %>"
               placeholder="Titre de la note">

        <textarea class="content" name="content" placeholder="Écris ta note ici…"><%= 
            esc(note!=null ? note.getContent() : "") %></textarea>

        <div class="bar">
          <!-- Enregistrer (POST sans action => save/update dans NotesServlet) -->
          <button class="btn" type="submit">💾 Enregistrer</button>

          <!-- Supprimer (POST avec action=delete) -->
          <button class="btn danger" type="submit" name="action" value="delete"
        onclick="return confirm('Supprimer cette note ?');"
        <%= (note==null || note.getId()<=0 ? "disabled" : "") %>>
  🗑 Supprimer
</button>


          <a class="btn" href="<%=ctx%>/home" style="text-decoration:none">Accueil</a>
        </div>
      </form>
    </main>

  </div>
</body>
</html>
