<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Pomodoro</title>
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;500;700&display=swap" rel="stylesheet">
  <style>
    :root{ --bg1:#ffe6f0; --bg2:#fff0f8; --card:#fff; --ink:#4a2c2a;
           --accent1:#ff8ac9; --accent2:#ff6fa5; --accent3:#f0a3ff; }
    *{box-sizing:border-box;margin:0;padding:0}
    body{ min-height:100vh; font-family:Poppins,sans-serif; color:var(--ink);
          background:linear-gradient(135deg,var(--bg1),var(--bg2));
          display:flex; align-items:center; justify-content:center; padding:30px; }
    .card{ width:min(760px,94vw); background:var(--card); border-radius:28px; padding:28px 28px 34px;
           box-shadow:0 18px 40px rgba(255,105,180,.25); text-align:center; }
    h1{ font-weight:700; font-size:2rem; color:var(--accent2); margin-bottom:8px }
    .subtitle{opacity:.85;margin-bottom:24px}
    .stage{ display:flex; justify-content:center; margin:8px 0 8px; }
    .center{ position:relative; width:min(300px,70vw); height:min(300px,70vw); }
    .ring-bg,.ring{ fill:none; stroke-width:16; transform:rotate(-90deg); transform-origin:50% 50%; }
    .ring-bg{ stroke:rgba(255,130,180,.25) }
    .ring{ stroke:#ff7ec0; stroke-linecap:round; transition:stroke-dashoffset .2s linear }
    .time{ position:absolute; inset:0; display:flex; align-items:center; justify-content:center;
           font-weight:800; font-size:2.2rem; letter-spacing:1px; color:#b30059; }
    .row{ display:flex; gap:12px; justify-content:center; margin:14px 0 4px; flex-wrap:wrap;}
    input[type="number"],input[type="text"]{ padding:11px 13px; border:2px solid #ffd0e6; border-radius:12px; min-width:140px; outline:none }
    .btn{ padding:12px 18px; border-radius:14px; border:none; cursor:pointer; font-weight:700; color:#fff;
          background:linear-gradient(135deg,var(--accent1),var(--accent3)); box-shadow:0 8px 20px rgba(240,163,255,.35); }
    .btn:disabled{ opacity:.6; cursor:not-allowed }
    .links{ margin-top:16px } .links a{ text-decoration:none; color:#b30059; font-weight:600 }
    form{ display:none }
    .hidden{ display:none }
    .celebrate-wrap{ margin-top:10px }
    .gg{ width:140px; height:auto }
    .goodjob{ margin-top:8px; font-weight:700; color:#b30059 }
  </style>
</head>
<body>
  <div class="card">
    <h1>Pomodoro</h1>
    <div class="subtitle">Cute circle, strong focus. 🌸💪</div>

    <!-- TIMER VIEW -->
    <div id="timerView" class="stage">
      <div class="center">
        <svg viewBox="0 0 100 100" width="100%" height="100%" aria-hidden="true">
          <circle class="ring-bg" cx="50" cy="50" r="40"></circle>
          <circle id="ring" class="ring" cx="50" cy="50" r="40"></circle>
        </svg>
        <div id="time" class="time">00:00</div>
      </div>
    </div>

    <!-- CELEBRATION VIEW (hidden until end) -->
    <div id="celebrateView" class="celebrate-wrap hidden">
      <img class="gg" src="${pageContext.request.contextPath}/assets/img/celebrate.gif" alt="celebrate">
      <div class="goodjob">Good job! 🎉</div>
    </div>

    <div class="row">
      <label>Minutes: <input type="number" id="minutes" value="25" min="1" max="120"></label>
      <label>My goal: <input type="text" id="label" placeholder="e.g. Study"></label>
    </div>

    <div class="row">
      <button class="btn" type="button" id="startBtn">Start</button>
      <button class="btn" type="button" id="pauseBtn" disabled>Pause</button>
      <button class="btn" type="button" id="stopBtn" disabled>Stop &amp; Save</button>
      <button class="btn" type="button" id="resetBtn">Reset</button>
    </div>

    <div class="links">
      <a href="${pageContext.request.contextPath}/home">← Home</a> ·
      <a href="${pageContext.request.contextPath}/stats">📊 Stats</a>
    </div>

    <!-- hidden save form used by fetch -->
    <form id="saveForm" action="${pageContext.request.contextPath}/pomodoro" method="post">
      <input type="hidden" name="label" id="f_label">
      <input type="hidden" name="durationMin" id="f_duration">
      <input type="hidden" name="startIso" id="f_start">
      <input type="hidden" name="endIso" id="f_end">
    </form>
  </div>

  <!-- 🔔 alarm sound -->
  <audio id="endSound" preload="auto" loop>
    <source src="${pageContext.request.contextPath}/assets/sounds/alarm.mp3" type="audio/mpeg">
  </audio>
<%@ include file="/WEB-INF/fragments/player.jspf" %>
<script>
(function(){
  const timeEl = document.getElementById('time');
  const ring = document.getElementById('ring');
  const timerView = document.getElementById('timerView');
  const celebrateView = document.getElementById('celebrateView');

  const R = 40, CIRC = 2*Math.PI*R;
  ring.setAttribute('stroke-dasharray', CIRC);
  ring.setAttribute('stroke-dashoffset', 0);

  const minsInput = document.getElementById('minutes');
  const labelInput = document.getElementById('label');
  const startBtn = document.getElementById('startBtn');
  const pauseBtn = document.getElementById('pauseBtn');
  const stopBtn  = document.getElementById('stopBtn');
  const resetBtn = document.getElementById('resetBtn');
  const endSound = document.getElementById('endSound');

  let totalSec = 25*60, leftSec = totalSec, timerId = null, startIso = null, paused = false;

  function nowLocalISO(){
    const d = new Date();
    d.setMinutes(d.getMinutes() - d.getTimezoneOffset());
    return d.toISOString().slice(0,19);
  }
  function mmss(sec){
    const m = Math.floor(sec/60), s = sec%60;
    return String(m).padStart(2,'0') + ':' + String(s).padStart(2,'0');
  }
  function render(){
    timeEl.textContent = mmss(leftSec);
    const progress = 1 - (leftSec/totalSec);
    ring.setAttribute('stroke-dashoffset', progress * CIRC);
  }
  function setFromInput(){
    const val = parseInt(minsInput.value,10);
    totalSec = (isNaN(val) ? 25 : Math.max(1,val)) * 60;
    leftSec = totalSec;
    render();
  }
  minsInput.addEventListener('input', setFromInput);

  function tick(){
    leftSec = Math.max(0, leftSec-1);
    render();
    if (leftSec === 0){
      onTimeEnd();
    }
  }

  function startTimer(){
    if (timerId) return;
    timerId = setInterval(tick, 1000);
  }
  function stopTimer(){
    if (timerId){ clearInterval(timerId); timerId = null; }
  }

  function playEndSound(){
    try { endSound.currentTime = 0; endSound.play().catch(()=>{}); } catch(e){}
  }
  function stopEndSound(){
    try { endSound.pause(); endSound.currentTime = 0; } catch(e){}
  }

  function showCelebrate(){
    timerView.classList.add('hidden');
    celebrateView.classList.remove('hidden');
  }
  function showTimer(){
    celebrateView.classList.add('hidden');
    timerView.classList.remove('hidden');
  }

  async function saveSession(){
    // prepare form data
    document.getElementById('f_label').value = (labelInput.value||"").trim();
    const minutesDone = Math.round((totalSec-leftSec)/60) || Math.round(totalSec/60);
    document.getElementById('f_duration').value = minutesDone;
    const endIso = nowLocalISO();
    document.getElementById('f_start').value = startIso || endIso;
    document.getElementById('f_end').value = endIso;

    // send with fetch (stay on the page)
    const form = document.getElementById('saveForm');
    const fd = new FormData(form);
    try {
      await fetch(form.action, { method:'POST', body: fd });
    } catch (e) {
      console.warn("save failed (network?)", e);
    }
  }

  async function onTimeEnd(){
    stopTimer();
    playEndSound();
    showCelebrate();
    startBtn.disabled=false; pauseBtn.disabled=true; stopBtn.disabled=true;
    pauseBtn.textContent = "Pause"; paused = false;

    await saveSession(); // no redirect
    startIso = null;
  }

  startBtn.addEventListener('click', ()=>{
    // back to timer view if we were celebrating
    stopEndSound();
    showTimer();

    if(timerId) return;
    startIso = startIso || nowLocalISO();
    startBtn.disabled = true; pauseBtn.disabled = false; stopBtn.disabled = false;
    paused = false;
    startTimer();
  });

  pauseBtn.addEventListener('click', ()=>{
    if(paused){
      paused = false;
      pauseBtn.textContent = "Pause";
      startBtn.disabled = true;
      startTimer();
    } else {
      paused = true;
      pauseBtn.textContent = "Resume";
      stopTimer();
      startBtn.disabled = true;
    }
  });

  stopBtn.addEventListener('click', async ()=>{
    stopTimer();
    stopEndSound();
    showTimer();

    startBtn.disabled=false; pauseBtn.disabled=true; stopBtn.disabled=true;
    pauseBtn.textContent = "Pause"; paused = false;

    await saveSession();
    startIso = null;
  });

  resetBtn.addEventListener('click', ()=>{
    stopTimer();
    stopEndSound();
    showTimer();
    setFromInput();
    startBtn.disabled=false; pauseBtn.disabled=true; stopBtn.disabled=true;
    pauseBtn.textContent = "Pause"; paused = false;
    startIso = null;
  });

  setFromInput();
})();

</script>
</body>
</html>
