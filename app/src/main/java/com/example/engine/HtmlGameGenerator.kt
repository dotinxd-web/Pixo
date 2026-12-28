package com.example.engine

import com.example.data.local.HtmlGameEntity

object HtmlGameGenerator {

    fun generateEntity(spec: HtmlGameSpec, existingId: Long = 0): HtmlGameEntity {
        val safeTitle = spec.title.trim().ifBlank { spec.genre.label }.take(38)
        val cleanSpec = spec.copy(title = safeTitle)
        val html = when (cleanSpec.genre) {
            GameGenre.SHOOTER -> HtmlGameComposer.buildShooterHtml(cleanSpec)
            GameGenre.PLATFORMER -> HtmlGameComposer.buildPlatformerHtml(cleanSpec)
            GameGenre.BREAKOUT -> HtmlGameComposer.buildBreakoutHtml(cleanSpec)
            GameGenre.MAZE -> HtmlGameComposer.buildMazeHtml(cleanSpec)
            GameGenre.CATCHER -> buildCatcherHtml(cleanSpec)
            GameGenre.SNAKE -> buildSnakeHtml(cleanSpec)
            GameGenre.FLAPPY -> buildFlappyHtml(cleanSpec)
            GameGenre.DODGER -> buildDodgerHtml(cleanSpec)
            GameGenre.CLICKER -> buildClickerHtml(cleanSpec)
            GameGenre.MEMORY -> buildMemoryHtml(cleanSpec)
            GameGenre.PONG -> buildPongHtml(cleanSpec)
        }
        val mechSummary = cleanSpec.mechanics.summaryTags().take(3).joinToString(" + ")
        val desc = "${cleanSpec.genre.label} · ${cleanSpec.difficulty.label} · $mechSummary"
        return HtmlGameEntity(
            id = existingId,
            title = safeTitle,
            genre = cleanSpec.genre.id,
            themeId = cleanSpec.theme.id,
            difficulty = cleanSpec.difficulty.id,
            playerEmoji = cleanSpec.playerEmoji,
            targetEmoji = cleanSpec.targetEmoji,
            description = desc,
            htmlCode = html,
            createdAt = System.currentTimeMillis()
        )
    }

    private fun escapeHtml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun escapeJs(raw: String): String = raw
        .replace("\\", "\\\\")
        .replace("'", "\\'")
        .replace("\"", "\\\"")
        .replace("\n", " ")
        .replace("\r", " ")
        .replace("</", "<\\/")

    private fun baseCss(t: GameTheme): String = """
        * { box-sizing: border-box; user-select: none; -webkit-user-select: none; -webkit-tap-highlight-color: transparent; }
        html, body {
          margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden;
          background: ${t.bgHex}; color: #F2F5FC;
          font-family: system-ui, -apple-system, "Segoe UI", Roboto, sans-serif;
          touch-action: none; position: fixed; inset: 0;
        }
        .hud {
          position: fixed; top: 12px; left: 12px; right: 12px;
          display: flex; justify-content: space-between; align-items: center;
          z-index: 10; pointer-events: none; gap: 8px;
        }
        .pill {
          background: rgba(20, 25, 38, 0.90);
          border: 1.5px solid ${t.primaryHex}66;
          border-radius: 999px; padding: 7px 14px;
          font-size: 14px; font-weight: 700; color: #F2F5FC;
          box-shadow: 0 4px 16px rgba(0,0,0,0.40);
          white-space: nowrap;
        }
        .pill span { color: ${t.primaryHex}; }
        .overlay {
          position: fixed; inset: 0; display: flex; flex-direction: column;
          align-items: center; justify-content: center; text-align: center;
          background: rgba(11, 14, 23, 0.86); z-index: 20; padding: 24px;
        }
        .overlay h1 { margin: 0 0 10px; font-size: 28px; color: ${t.primaryHex}; line-height: 1.2; }
        .overlay p { margin: 0 0 22px; font-size: 15px; color: #C2CCE0; max-width: 300px; line-height: 1.45; }
        .btn {
          background: ${t.primaryHex}; color: #0B0E17; border: none;
          border-radius: 16px; padding: 15px 30px; font-size: 17px; font-weight: 800;
          box-shadow: 0 8px 24px ${t.primaryHex}44; cursor: pointer;
          min-height: 52px; min-width: 160px; touch-action: manipulation;
        }
        .btn:active { transform: scale(0.96); }
        canvas { display: block; width: 100%; height: 100%; touch-action: none; }
    """.trimIndent()

    private val sharedCanvasJs = """
        function setupCanvas(canvas) {
          var ctx = canvas.getContext('2d');
          var dpr = Math.min(window.devicePixelRatio || 1, 2);
          var w = document.documentElement.clientWidth || window.innerWidth || 360;
          var h = document.documentElement.clientHeight || window.innerHeight || 640;
          if (w < 10) w = 360;
          if (h < 10) h = 640;
          canvas.width = Math.floor(w * dpr);
          canvas.height = Math.floor(h * dpr);
          ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
          return { ctx: ctx, W: w, H: h };
        }
        function roundBox(ctx, x, y, w, h, r) {
          var rr = Math.min(r, w / 2, h / 2);
          ctx.beginPath();
          ctx.moveTo(x + rr, y);
          ctx.arcTo(x + w, y, x + w, y + h, rr);
          ctx.arcTo(x + w, y + h, x, y + h, rr);
          ctx.arcTo(x, y + h, x, y, rr);
          ctx.arcTo(x, y, x + w, y, rr);
          ctx.closePath();
        }
    """.trimIndent()

    private fun buildCatcherHtml(s: HtmlGameSpec): String {
        val t = s.theme
        val titleHtml = escapeHtml(s.title)
        val pHtml = escapeHtml(s.playerEmoji)
        val pJs = escapeJs(s.playerEmoji)
        val targetHtml = escapeHtml(s.targetEmoji)
        val targetJs = escapeJs(s.targetEmoji)
        val speed = s.difficulty.speedMultiplier
        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$titleHtml</title><style>${baseCss(t)}</style></head>
<body>
<div class="hud">
  <div class="pill">Puntos: <span id="sc">0</span></div>
  <div class="pill">Vidas: <span id="lv">❤️❤️❤️</span></div>
</div>
<div class="overlay" id="ov">
  <h1>$pHtml $titleHtml</h1>
  <p>Desliza el dedo para atrapar $targetHtml y esquivar 💣. ¡Las gemas 💎 valen triple!</p>
  <button class="btn" id="st">¡Jugar!</button>
</div>
<canvas id="c"></canvas>
<script>
$sharedCanvasJs
var c = document.getElementById('c');
var env = setupCanvas(c), ctx = env.ctx, W = env.W, H = env.H;
function rs() { env = setupCanvas(c); ctx = env.ctx; W = env.W; H = env.H; px = Math.max(32, Math.min(W - 32, px)); }
window.addEventListener('resize', rs);
setTimeout(rs, 80);

var running = false, score = 0, lives = 3, combo = 0, px = W / 2, items = [], parts = [], spawnT = 0;
var scEl = document.getElementById('sc'), lvEl = document.getElementById('lv'), ov = document.getElementById('ov');
var SPD = $speed, lastTime = 0;

function reset() {
  rs();
  score = 0; lives = 3; combo = 0; items = []; parts = []; spawnT = 0; px = W / 2;
  scEl.textContent = '0'; lvEl.textContent = '❤️❤️❤️';
  running = true; ov.style.display = 'none';
}
document.getElementById('st').addEventListener('click', reset);

function moveX(clientX) {
  var rect = c.getBoundingClientRect();
  px = Math.max(30, Math.min(W - 30, clientX - rect.left));
}
c.addEventListener('pointerdown', function(e) { if (running) moveX(e.clientX); });
c.addEventListener('pointermove', function(e) { if (running) moveX(e.clientX); });
c.addEventListener('touchmove', function(e) { e.preventDefault(); if (running && e.touches[0]) moveX(e.touches[0].clientX); }, { passive: false });

function burst(x, y, col) {
  for (var i = 0; i < 10; i++) {
    var a = Math.random() * Math.PI * 2, sp = 70 + Math.random() * 140;
    parts.push({ x: x, y: y, vx: Math.cos(a) * sp, vy: Math.sin(a) * sp, life: 0.45, max: 0.45, col: col });
  }
}

function loop(now) {
  var dt = lastTime ? Math.min(0.05, (now - lastTime) / 1000) : 0.016;
  lastTime = now;

  ctx.fillStyle = '${t.bgHex}';
  ctx.fillRect(0, 0, W, H);

  if (running) {
    spawnT += dt;
    var rate = Math.max(0.28, (0.72 - score * 0.006) / SPD);
    if (spawnT >= rate) {
      spawnT = 0;
      var bomb = Math.random() < 0.24;
      var bonus = !bomb && Math.random() < 0.16;
      items.push({
        x: 28 + Math.random() * Math.max(40, W - 56),
        y: -30,
        vy: (180 + Math.random() * 120 + score * 2.2) * SPD,
        bomb: bomb,
        bonus: bonus
      });
    }

    var py = H - 86;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';

    for (var i = items.length - 1; i >= 0; i--) {
      var it = items[i];
      it.y += it.vy * dt;
      ctx.font = it.bonus ? '34px sans-serif' : '30px sans-serif';
      ctx.fillText(it.bomb ? '💣' : (it.bonus ? '💎' : '$targetJs'), it.x, it.y);
      if (Math.hypot(it.x - px, it.y - py) < 44) {
        if (it.bomb) {
          lives--; combo = 0;
          burst(it.x, it.y, '#FF6B81');
          lvEl.textContent = lives > 0 ? '❤️'.repeat(lives) : '💔';
        } else {
          combo++;
          score += (it.bonus ? 3 : 1) * (combo >= 5 ? 2 : 1);
          burst(it.x, it.y, it.bonus ? '${t.secondaryHex}' : '${t.primaryHex}');
          scEl.textContent = String(score);
        }
        items.splice(i, 1);
        if (lives <= 0) {
          running = false;
          ov.style.display = 'flex';
          ov.querySelector('h1').textContent = '¡Buena partida! 🏆';
          ov.querySelector('p').textContent = 'Lograste ' + score + ' puntos. ¿Otra ronda?';
          document.getElementById('st').textContent = 'Jugar de nuevo';
        }
      } else if (it.y > H + 40) {
        items.splice(i, 1);
      }
    }

    ctx.beginPath();
    ctx.arc(px, py, 32, 0, Math.PI * 2);
    ctx.fillStyle = '${t.primaryHex}28';
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = '${t.primaryHex}';
    ctx.stroke();
    ctx.font = '34px sans-serif';
    ctx.fillText('$pJs', px, py);

    if (combo >= 3) {
      ctx.fillStyle = '${t.accentHex}';
      ctx.font = 'bold 14px sans-serif';
      ctx.fillText('COMBO x' + combo, px, py - 46);
    }
  }

  for (var j = parts.length - 1; j >= 0; j--) {
    var pt = parts[j];
    pt.x += pt.vx * dt; pt.y += pt.vy * dt; pt.life -= dt;
    ctx.globalAlpha = Math.max(0, pt.life / pt.max);
    ctx.fillStyle = pt.col;
    ctx.beginPath();
    ctx.arc(pt.x, pt.y, 4, 0, Math.PI * 2);
    ctx.fill();
    if (pt.life <= 0) parts.splice(j, 1);
  }
  ctx.globalAlpha = 1;
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script></body></html>""".trimIndent()
    }

    private fun buildSnakeHtml(s: HtmlGameSpec): String {
        val t = s.theme
        val titleHtml = escapeHtml(s.title)
        val foodHtml = escapeHtml(s.targetEmoji)
        val foodJs = escapeJs(s.targetEmoji)
        val tickMs = when (s.difficulty) {
            GameDifficulty.FACIL -> 170
            GameDifficulty.NORMAL -> 128
            GameDifficulty.DIFICIL -> 92
        }
        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$titleHtml</title><style>${baseCss(t)}
.pad{position:fixed;bottom:16px;left:50%;transform:translateX(-50%);display:grid;grid-template-columns:repeat(3,64px);grid-template-rows:repeat(2,56px);gap:8px;z-index:12;}
.d{background:${t.surfaceHex};border:1.5px solid ${t.primaryHex}88;border-radius:16px;color:#F2F5FC;font-size:22px;font-weight:700;touch-action:manipulation;}
.d:active{background:${t.primaryHex};color:#0B0E17;}
</style></head>
<body>
<div class="hud"><div class="pill">Puntos: <span id="sc">0</span></div><div class="pill">Récord: <span id="hi">0</span></div></div>
<div class="overlay" id="ov"><h1>🐍 $titleHtml</h1><p>Usa el pad táctil o desliza para comer $foodHtml.</p><button class="btn" id="st">¡Empezar!</button></div>
<canvas id="c"></canvas>
<div class="pad">
  <div></div><button class="d" id="bUp">▲</button><div></div>
  <button class="d" id="bLeft">◀</button><button class="d" id="bDown">▼</button><button class="d" id="bRight">▶</button>
</div>
<script>
$sharedCanvasJs
var c = document.getElementById('c');
var cols = 15, rows = 17, cell = 20, ox = 0, oy = 64, env = setupCanvas(c), ctx = env.ctx, W = env.W, H = env.H;
function rs() {
  env = setupCanvas(c); ctx = env.ctx; W = env.W; H = env.H;
  cell = Math.max(12, Math.floor(Math.min((W - 24) / cols, (H - 230) / rows)));
  ox = Math.floor((W - cols * cell) / 2);
  oy = Math.max(60, Math.floor((H - 165 - rows * cell) / 2) + 20);
  draw();
}
window.addEventListener('resize', rs);
setTimeout(rs, 80);

var snake = [{x:5,y:8},{x:4,y:8},{x:3,y:8}], dx = 1, dy = 0, ndx = 1, ndy = 0, food = {x:10,y:8}, score = 0, hi = 0, running = false, timer = null;
var scEl = document.getElementById('sc'), hiEl = document.getElementById('hi'), ov = document.getElementById('ov');

function placeFood() {
  var tries = 0;
  do {
    food = { x: Math.floor(Math.random() * cols), y: Math.floor(Math.random() * rows) };
    tries++;
  } while (tries < 200 && snake.some(function(s) { return s.x === food.x && s.y === food.y; }));
}
function dir(x, y) { if (x === -dx && y === -dy) return; ndx = x; ndy = y; }
document.getElementById('bUp').addEventListener('pointerdown', function(e){ e.preventDefault(); dir(0, -1); });
document.getElementById('bDown').addEventListener('pointerdown', function(e){ e.preventDefault(); dir(0, 1); });
document.getElementById('bLeft').addEventListener('pointerdown', function(e){ e.preventDefault(); dir(-1, 0); });
document.getElementById('bRight').addEventListener('pointerdown', function(e){ e.preventDefault(); dir(1, 0); });

var tx = 0, ty = 0;
c.addEventListener('touchstart', function(e) { if (e.touches[0]) { tx = e.touches[0].clientX; ty = e.touches[0].clientY; } }, { passive: true });
c.addEventListener('touchend', function(e) {
  if (!e.changedTouches[0]) return;
  var rx = e.changedTouches[0].clientX - tx, ry = e.changedTouches[0].clientY - ty;
  if (Math.abs(rx) > 22 || Math.abs(ry) > 22) {
    if (Math.abs(rx) > Math.abs(ry)) dir(rx > 0 ? 1 : -1, 0); else dir(0, ry > 0 ? 1 : -1);
  }
}, { passive: true });

function start() {
  rs();
  snake = [{x:5,y:8},{x:4,y:8},{x:3,y:8}]; dx = ndx = 1; dy = ndy = 0; score = 0;
  scEl.textContent = '0'; placeFood(); running = true; ov.style.display = 'none';
  clearInterval(timer); timer = setInterval(step, $tickMs);
  draw();
}
document.getElementById('st').addEventListener('click', start);

function step() {
  if (!running) return;
  dx = ndx; dy = ndy;
  var h = { x: (snake[0].x + dx + cols) % cols, y: (snake[0].y + dy + rows) % rows };
  if (snake.some(function(s) { return s.x === h.x && s.y === h.y; })) {
    running = false; clearInterval(timer);
    if (score > hi) { hi = score; hiEl.textContent = String(hi); }
    ov.style.display = 'flex';
    ov.querySelector('h1').textContent = '¡Buen intento! 😄';
    ov.querySelector('p').textContent = 'Puntos: ' + score + ' · Récord: ' + hi;
    document.getElementById('st').textContent = 'Reintentar';
    return;
  }
  snake.unshift(h);
  if (h.x === food.x && h.y === food.y) { score += 10; scEl.textContent = String(score); placeFood(); }
  else { snake.pop(); }
  draw();
}

function draw() {
  ctx.fillStyle = '${t.bgHex}'; ctx.fillRect(0, 0, W, H);
  ctx.fillStyle = '${t.surfaceHex}';
  roundBox(ctx, ox, oy, cols * cell, rows * cell, 12);
  ctx.fill();
  ctx.strokeStyle = '${t.primaryHex}55'; ctx.lineWidth = 2; ctx.stroke();

  ctx.font = Math.max(12, Math.floor(cell * 0.82)) + 'px sans-serif';
  ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
  ctx.fillText('$foodJs', ox + food.x * cell + cell / 2, oy + food.y * cell + cell / 2);

  for (var i = 0; i < snake.length; i++) {
    var sg = snake[i];
    ctx.fillStyle = i === 0 ? '${t.primaryHex}' : '${t.secondaryHex}';
    roundBox(ctx, ox + sg.x * cell + 2, oy + sg.y * cell + 2, cell - 4, cell - 4, 6);
    ctx.fill();
  }
}
rs();
</script></body></html>""".trimIndent()
    }

    private fun buildFlappyHtml(s: HtmlGameSpec): String {
        val t = s.theme
        val titleHtml = escapeHtml(s.title)
        val pHtml = escapeHtml(s.playerEmoji)
        val pJs = escapeJs(s.playerEmoji)
        val spd = s.difficulty.speedMultiplier
        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$titleHtml</title><style>${baseCss(t)}</style></head>
<body>
<div class="hud"><div class="pill">Portales: <span id="sc">0</span></div><div class="pill">Mejor: <span id="hi">0</span></div></div>
<div class="overlay" id="ov"><h1>$pHtml $titleHtml</h1><p>Toca la pantalla para impulsar tu $pHtml entre los portales de neón.</p><button class="btn" id="st">¡Despegar!</button></div>
<canvas id="c"></canvas>
<script>
$sharedCanvasJs
var c = document.getElementById('c');
var env = setupCanvas(c), ctx = env.ctx, W = env.W, H = env.H;
function rs() { env = setupCanvas(c); ctx = env.ctx; W = env.W; H = env.H; }
window.addEventListener('resize', rs);
setTimeout(rs, 80);

var running = false, y = H / 2, vy = 0, pipes = [], score = 0, hi = 0, spawnT = 0, starT = 0, lastTime = 0;
var scEl = document.getElementById('sc'), hiEl = document.getElementById('hi'), ov = document.getElementById('ov');
var SPD = $spd;

function jump() { if (running) vy = -330; }
c.addEventListener('pointerdown', function(e) { e.preventDefault(); jump(); });
document.getElementById('st').addEventListener('click', function() {
  rs();
  y = H / 2; vy = -200; pipes = []; score = 0; spawnT = 0.6;
  scEl.textContent = '0'; running = true; ov.style.display = 'none';
});
function die() {
  running = false;
  if (score > hi) { hi = score; hiEl.textContent = String(hi); }
  ov.style.display = 'flex';
  ov.querySelector('h1').textContent = '¡Buen vuelo! 🚀';
  ov.querySelector('p').textContent = 'Cruces: ' + score + ' · Récord: ' + hi;
  document.getElementById('st').textContent = 'Volar otra vez';
}

function loop(now) {
  var dt = lastTime ? Math.min(0.05, (now - lastTime) / 1000) : 0.016;
  lastTime = now; starT += dt;
  ctx.fillStyle = '${t.bgHex}'; ctx.fillRect(0, 0, W, H);
  for (var s = 0; s < 20; s++) {
    var sx = ((s * 97 - starT * 42) % W + W) % W;
    ctx.fillStyle = 'rgba(255,255,255,0.18)';
    ctx.fillRect(sx, (s * 59) % H, 2.5, 2.5);
  }
  if (running) {
    vy += 860 * dt; y += vy * dt; spawnT += dt;
    if (spawnT >= (1.7 / SPD)) {
      spawnT = 0;
      var gap = Math.max(165, H * 0.30 - (SPD - 1) * 35);
      var top = 74 + Math.random() * Math.max(40, H - gap - 150);
      pipes.push({ x: W + 30, top: top, gap: gap, passed: false });
    }
    var px = W * 0.28;
    for (var i = pipes.length - 1; i >= 0; i--) {
      var p = pipes[i]; p.x -= 190 * SPD * dt;
      ctx.fillStyle = '${t.secondaryHex}99';
      ctx.fillRect(p.x, 0, 56, p.top);
      ctx.fillRect(p.x, p.top + p.gap, 56, H - p.top - p.gap);
      ctx.strokeStyle = '${t.primaryHex}'; ctx.lineWidth = 2;
      ctx.strokeRect(p.x, 0, 56, p.top);
      ctx.strokeRect(p.x, p.top + p.gap, 56, H - p.top - p.gap);
      if (!p.passed && p.x + 56 < px) { p.passed = true; score++; scEl.textContent = String(score); }
      if (px + 14 > p.x && px - 14 < p.x + 56 && (y - 14 < p.top || y + 14 > p.top + p.gap)) die();
      if (p.x < -70) pipes.splice(i, 1);
    }
    if (y < 18 || y > H - 18) die();
    ctx.font = '34px sans-serif'; ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    ctx.fillText('$pJs', px, y);
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script></body></html>""".trimIndent()
    }

    private fun buildDodgerHtml(s: HtmlGameSpec): String {
        val t = s.theme
        val titleHtml = escapeHtml(s.title)
        val pHtml = escapeHtml(s.playerEmoji)
        val pJs = escapeJs(s.playerEmoji)
        val gemHtml = escapeHtml(s.targetEmoji)
        val gemJs = escapeJs(s.targetEmoji)
        val spd = s.difficulty.speedMultiplier
        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$titleHtml</title><style>${baseCss(t)}</style></head>
<body>
<div class="hud"><div class="pill">Puntos: <span id="sc">0</span></div><div class="pill">Escudo: <span id="sh">ON</span></div></div>
<div class="overlay" id="ov"><h1>$pHtml $titleHtml</h1><p>Arrastra tu $pHtml para esquivar meteoros ☄️ y recoger $gemHtml.</p><button class="btn" id="st">¡A volar!</button></div>
<canvas id="c"></canvas>
<script>
$sharedCanvasJs
var c = document.getElementById('c');
var env = setupCanvas(c), ctx = env.ctx, W = env.W, H = env.H;
function rs() { env = setupCanvas(c); ctx = env.ctx; W = env.W; H = env.H; }
window.addEventListener('resize', rs);
setTimeout(rs, 80);

var running = false, px = W / 2, py = H * 0.76, rocks = [], score = 0, scoreT = 0, shield = true, spawnT = 0, starT = 0, lastTime = 0;
var scEl = document.getElementById('sc'), shEl = document.getElementById('sh'), ov = document.getElementById('ov');
var SPD = $spd;

function mv(clientX, clientY) {
  var rect = c.getBoundingClientRect();
  px = Math.max(26, Math.min(W - 26, clientX - rect.left));
  py = Math.max(76, Math.min(H - 36, clientY - rect.top));
}
c.addEventListener('pointerdown', function(e) { if (running) mv(e.clientX, e.clientY); });
c.addEventListener('pointermove', function(e) { if (running) mv(e.clientX, e.clientY); });
c.addEventListener('touchmove', function(e) { e.preventDefault(); if (running && e.touches[0]) mv(e.touches[0].clientX, e.touches[0].clientY - 22); }, { passive: false });

document.getElementById('st').addEventListener('click', function() {
  rs();
  px = W / 2; py = H * 0.76; rocks = []; score = 0; scoreT = 0; shield = true; spawnT = 0;
  scEl.textContent = '0'; shEl.textContent = 'ON'; running = true; ov.style.display = 'none';
});

function loop(now) {
  var dt = lastTime ? Math.min(0.05, (now - lastTime) / 1000) : 0.016;
  lastTime = now; starT += dt;
  ctx.fillStyle = '${t.bgHex}'; ctx.fillRect(0, 0, W, H);
  for (var s = 0; s < 24; s++) {
    ctx.fillStyle = '${t.primaryHex}33';
    ctx.fillRect((s * 83) % W, (s * 131 + starT * 140) % H, 2, 10);
  }
  if (running) {
    spawnT += dt; scoreT += dt;
    if (scoreT >= 0.45) { scoreT = 0; score++; scEl.textContent = String(score); }
    var rate = Math.max(0.22, 0.46 / SPD);
    if (spawnT >= rate) {
      spawnT = 0;
      rocks.push({
        x: 24 + Math.random() * Math.max(40, W - 48),
        y: -30,
        vy: (210 + Math.random() * 140 + score * 1.5) * SPD,
        good: Math.random() < 0.24
      });
    }
    ctx.font = '30px sans-serif'; ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    for (var i = rocks.length - 1; i >= 0; i--) {
      var r = rocks[i]; r.y += r.vy * dt;
      ctx.fillText(r.good ? '$gemJs' : '☄️', r.x, r.y);
      if (Math.hypot(r.x - px, r.y - py) < 32) {
        if (r.good) { score += 10; scEl.textContent = String(score); rocks.splice(i, 1); }
        else if (shield) { shield = false; shEl.textContent = 'OFF'; rocks.splice(i, 1); }
        else {
          running = false; ov.style.display = 'flex';
          ov.querySelector('h1').textContent = '¡Impacto! 💥';
          ov.querySelector('p').textContent = 'Aguantaste hasta ' + score + ' puntos.';
          document.getElementById('st').textContent = 'Jugar otra vez';
        }
      } else if (r.y > H + 40) { rocks.splice(i, 1); }
    }
    if (shield) { ctx.strokeStyle = '${t.primaryHex}'; ctx.lineWidth = 2.5; ctx.beginPath(); ctx.arc(px, py, 32, 0, Math.PI * 2); ctx.stroke(); }
    ctx.font = '34px sans-serif'; ctx.fillText('$pJs', px, py);
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script></body></html>""".trimIndent()
    }

    private fun buildClickerHtml(s: HtmlGameSpec): String {
        val t = s.theme
        val titleHtml = escapeHtml(s.title)
        val pHtml = escapeHtml(s.playerEmoji)
        val targetHtml = escapeHtml(s.targetEmoji)
        val targetJs = escapeJs(s.targetEmoji)
        val goalTime = when (s.difficulty) {
            GameDifficulty.FACIL -> 30
            GameDifficulty.NORMAL -> 20
            GameDifficulty.DIFICIL -> 15
        }
        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$titleHtml</title><style>${baseCss(t)}
.arena{display:flex;flex-direction:column;align-items:center;justify-content:center;height:100vh;gap:18px;}
.orb{width:176px;height:176px;border-radius:50%;background:radial-gradient(circle,${t.primaryHex}44,${t.surfaceHex});border:3px solid ${t.primaryHex};font-size:70px;display:flex;align-items:center;justify-content:center;box-shadow:0 0 40px ${t.primaryHex}33;transition:transform 0.06s;touch-action:manipulation;}
.orb:active{transform:scale(0.88);}
.bar{width:240px;height:14px;background:${t.surfaceHex};border-radius:99px;overflow:hidden;border:1px solid ${t.primaryHex}55;}
.fill{height:100%;width:0%;background:linear-gradient(90deg,${t.primaryHex},${t.accentHex});transition:width 0.1s;}
.pop{position:fixed;font-weight:900;font-size:22px;color:${t.accentHex};pointer-events:none;animation:up 0.65s forwards;z-index:15;}
@keyframes up{to{transform:translateY(-64px) scale(1.25);opacity:0;}}
</style></head>
<body>
<div class="hud"><div class="pill">Puntos: <span id="sc">0</span></div><div class="pill">Tiempo: <span id="tm">$goalTime</span>s</div></div>
<div class="overlay" id="ov"><h1>$pHtml $titleHtml</h1><p>Toca el botón sin parar durante $goalTime segundos. ¡Llena la barra para FIEBRE x2 $targetHtml!</p><button class="btn" id="st">¡Dale!</button></div>
<div class="arena"><div id="fv" style="color:${t.accentHex};font-weight:800;font-size:15px;">MODO NORMAL</div><button class="orb" id="orb">$pHtml</button><div class="bar"><div class="fill" id="fl"></div></div></div>
<script>
var sc = 0, tm = $goalTime, heat = 0, running = false, timer = null;
var scEl = document.getElementById('sc'), tmEl = document.getElementById('tm'), ov = document.getElementById('ov'), fl = document.getElementById('fl'), fv = document.getElementById('fv');
document.getElementById('st').addEventListener('click', function() {
  sc = 0; tm = $goalTime; heat = 0;
  scEl.textContent = '0'; tmEl.textContent = String(tm); fl.style.width = '0%'; fv.textContent = 'MODO NORMAL';
  running = true; ov.style.display = 'none';
  clearInterval(timer);
  timer = setInterval(function() {
    tm--; tmEl.textContent = String(tm);
    heat = Math.max(0, heat - 10); fl.style.width = heat + '%';
    fv.textContent = heat >= 80 ? '$targetJs ¡FIEBRE x2!' : 'MODO NORMAL';
    if (tm <= 0) {
      clearInterval(timer); running = false; ov.style.display = 'flex';
      ov.querySelector('h1').textContent = '¡' + sc + ' puntos! 🎉';
      ov.querySelector('p').textContent = 'Tu velocidad fue de ' + (sc / $goalTime).toFixed(1) + ' pts/seg.';
      document.getElementById('st').textContent = 'Superar récord';
    }
  }, 1000);
});
document.getElementById('orb').addEventListener('pointerdown', function(e) {
  if (!running) return;
  var pts = heat >= 80 ? 2 : 1;
  sc += pts; heat = Math.min(100, heat + 8);
  scEl.textContent = String(sc); fl.style.width = heat + '%';
  fv.textContent = heat >= 80 ? '$targetJs ¡FIEBRE x2!' : 'MODO NORMAL';
  var pop = document.createElement('div');
  pop.className = 'pop'; pop.textContent = '+' + pts;
  pop.style.left = e.clientX + 'px'; pop.style.top = e.clientY + 'px';
  document.body.appendChild(pop);
  setTimeout(function() { pop.remove(); }, 650);
});
</script></body></html>""".trimIndent()
    }

    private fun buildMemoryHtml(s: HtmlGameSpec): String {
        val t = s.theme
        val titleHtml = escapeHtml(s.title)
        val pHtml = escapeHtml(s.playerEmoji)
        val pairs = when (s.difficulty) {
            GameDifficulty.FACIL -> 4
            GameDifficulty.NORMAL -> 6
            GameDifficulty.DIFICIL -> 8
        }
        // Strictly deduplicated emoji pool so pairs are ALWAYS unique!
        val uniquePool = linkedSetOf(
            s.playerEmoji, s.targetEmoji,
            "🚀", "🎮", "⚡", "💎", "🌙", "🎧", "🔥", "🌈", "🐱", "🍕", "⭐", "👾"
        ).take(pairs)
        val poolJsArray = uniquePool.joinToString(",") { "'${escapeJs(it)}'" }

        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$titleHtml</title><style>${baseCss(t)}
.wrap{height:100vh;display:flex;align-items:center;justify-content:center;padding:70px 14px 20px;}
.grid{display:grid;grid-template-columns:repeat(4,1fr);gap:10px;width:100%;max-width:348px;}
.card{aspect-ratio:1;border-radius:16px;background:${t.surfaceHex};border:2px solid ${t.primaryHex}66;font-size:30px;display:flex;align-items:center;justify-content:center;cursor:pointer;transition:transform 0.14s,background 0.14s;touch-action:manipulation;}
.card.open{background:${t.secondaryHex}33;border-color:${t.primaryHex};transform:scale(1.04);}
.card.done{background:${t.primaryHex}28;border-color:${t.primaryHex};opacity:0.82;}
</style></head>
<body>
<div class="hud"><div class="pill">Movs: <span id="mv">0</span></div><div class="pill">Parejas: <span id="pr">0/$pairs</span></div></div>
<div class="overlay" id="ov"><h1>$pHtml $titleHtml</h1><p>Encuentra las $pairs parejas únicas de neón en el menor número de movimientos.</p><button class="btn" id="st">¡Empezar!</button></div>
<div class="wrap"><div class="grid" id="gr"></div></div>
<script>
var sel = [$poolJsArray];
var deck = [], open = [], matched = 0, moves = 0, lock = false;
var gr = document.getElementById('gr'), mvEl = document.getElementById('mv'), prEl = document.getElementById('pr'), ov = document.getElementById('ov');
function shuffle(a) {
  for (var i = a.length - 1; i > 0; i--) {
    var j = Math.floor(Math.random() * (i + 1));
    var tmp = a[i]; a[i] = a[j]; a[j] = tmp;
  }
  return a;
}
function start() {
  deck = shuffle(sel.concat(sel));
  open = []; matched = 0; moves = 0; lock = false;
  mvEl.textContent = '0'; prEl.textContent = '0/$pairs'; ov.style.display = 'none';
  gr.innerHTML = '';
  deck.forEach(function(em) {
    var d = document.createElement('button');
    d.className = 'card'; d.textContent = '❓';
    d.addEventListener('click', function() {
      if (lock || d.classList.contains('open') || d.classList.contains('done')) return;
      d.textContent = em; d.classList.add('open'); open.push({ d: d, em: em });
      if (open.length === 2) {
        moves++; mvEl.textContent = String(moves); lock = true;
        if (open[0].em === open[1].em) {
          open[0].d.classList.add('done'); open[1].d.classList.add('done');
          open = []; matched++; prEl.textContent = matched + '/$pairs'; lock = false;
          if (matched === $pairs) {
            setTimeout(function() {
              ov.style.display = 'flex';
              ov.querySelector('h1').textContent = '¡Victoria! ✨';
              ov.querySelector('p').textContent = 'Completado en ' + moves + ' movimientos.';
              document.getElementById('st').textContent = 'Jugar otra vez';
            }, 320);
          }
        } else {
          setTimeout(function() {
            open.forEach(function(o) { o.d.textContent = '❓'; o.d.classList.remove('open'); });
            open = []; lock = false;
          }, 620);
        }
      }
    });
    gr.appendChild(d);
  });
}
document.getElementById('st').addEventListener('click', start);
</script></body></html>""".trimIndent()
    }

    private fun buildPongHtml(s: HtmlGameSpec): String {
        val t = s.theme
        val titleHtml = escapeHtml(s.title)
        val pHtml = escapeHtml(s.playerEmoji)
        val aiSpeed = when (s.difficulty) {
            GameDifficulty.FACIL -> 190
            GameDifficulty.NORMAL -> 255
            GameDifficulty.DIFICIL -> 330
        }
        val ballBase = when (s.difficulty) {
            GameDifficulty.FACIL -> 270
            GameDifficulty.NORMAL -> 330
            GameDifficulty.DIFICIL -> 400
        }
        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$titleHtml</title><style>${baseCss(t)}</style></head>
<body>
<div class="hud"><div class="pill">Tú: <span id="ps">0</span></div><div class="pill">Pixo IA: <span id="as">0</span></div></div>
<div class="overlay" id="ov"><h1>$pHtml $titleHtml</h1><p>Arrastra tu paleta inferior para anotar 7 puntos antes que Pixo IA.</p><button class="btn" id="st">¡Saquemos!</button></div>
<canvas id="c"></canvas>
<script>
$sharedCanvasJs
var c = document.getElementById('c');
var env = setupCanvas(c), ctx = env.ctx, W = env.W, H = env.H;
function rs() { env = setupCanvas(c); ctx = env.ctx; W = env.W; H = env.H; }
window.addEventListener('resize', rs);
setTimeout(rs, 80);

var running = false, ps = 0, aiS = 0, padW = 94, padH = 14, px = W / 2, ax = W / 2;
var bx = W / 2, by = H / 2, vx = 220, vy = $ballBase, lastTime = 0;
var psEl = document.getElementById('ps'), asEl = document.getElementById('as'), ov = document.getElementById('ov');

function resetBall(dirY) {
  bx = W / 2; by = H / 2;
  vx = (Math.random() > 0.5 ? 1 : -1) * ($ballBase * 0.65);
  vy = dirY * $ballBase;
}
function movePad(clientX) {
  var rect = c.getBoundingClientRect();
  px = Math.max(padW / 2 + 8, Math.min(W - padW / 2 - 8, clientX - rect.left));
}
c.addEventListener('pointerdown', function(e) { if (running) movePad(e.clientX); });
c.addEventListener('pointermove', function(e) { if (running) movePad(e.clientX); });
c.addEventListener('touchmove', function(e) { e.preventDefault(); if (running && e.touches[0]) movePad(e.touches[0].clientX); }, { passive: false });

document.getElementById('st').addEventListener('click', function() {
  rs(); ps = 0; aiS = 0; px = W / 2; ax = W / 2;
  psEl.textContent = '0'; asEl.textContent = '0';
  resetBall(-1); running = true; ov.style.display = 'none';
});

function finish(won) {
  running = false; ov.style.display = 'flex';
  ov.querySelector('h1').textContent = won ? '¡Ganaste! 🏆' : '¡Buena partida! 😄';
  ov.querySelector('p').textContent = 'Marcador final: Tú ' + ps + ' - ' + aiS + ' Pixo IA.';
  document.getElementById('st').textContent = 'Revancha';
}

function loop(now) {
  var dt = lastTime ? Math.min(0.05, (now - lastTime) / 1000) : 0.016;
  lastTime = now;
  ctx.fillStyle = '${t.bgHex}'; ctx.fillRect(0, 0, W, H);

  ctx.setLineDash([8, 8]); ctx.strokeStyle = '${t.primaryHex}33'; ctx.lineWidth = 2;
  ctx.beginPath(); ctx.moveTo(0, H / 2); ctx.lineTo(W, H / 2); ctx.stroke(); ctx.setLineDash([]);

  var pY = H - 72, aY = 76;
  if (running) {
    bx += vx * dt; by += vy * dt;
    if (bx < 10) { bx = 10; vx = Math.abs(vx); }
    if (bx > W - 10) { bx = W - 10; vx = -Math.abs(vx); }

    // AI tracking
    var diff = bx - ax;
    var step = Math.sign(diff) * Math.min(Math.abs(diff), $aiSpeed * dt);
    ax = Math.max(padW / 2 + 8, Math.min(W - padW / 2 - 8, ax + step));

    // Player paddle collision
    if (vy > 0 && by + 10 >= pY && by - 10 <= pY + padH && bx >= px - padW / 2 - 8 && bx <= px + padW / 2 + 8) {
      vy = -Math.min(540, Math.abs(vy) * 1.05);
      vx = ((bx - px) / (padW / 2)) * 320;
      by = pY - 10;
    }
    // AI paddle collision
    if (vy < 0 && by - 10 <= aY + padH && by + 10 >= aY && bx >= ax - padW / 2 - 8 && bx <= ax + padW / 2 + 8) {
      vy = Math.min(540, Math.abs(vy) * 1.05);
      vx = ((bx - ax) / (padW / 2)) * 280;
      by = aY + padH + 10;
    }

    if (by > H + 20) { aiS++; asEl.textContent = String(aiS); if (aiS >= 7) finish(false); else resetBall(-1); }
    if (by < -20) { ps++; psEl.textContent = String(ps); if (ps >= 7) finish(true); else resetBall(1); }
  }

  ctx.fillStyle = '${t.secondaryHex}';
  roundBox(ctx, ax - padW / 2, aY, padW, padH, 8); ctx.fill();
  ctx.fillStyle = '${t.primaryHex}';
  roundBox(ctx, px - padW / 2, pY, padW, padH, 8); ctx.fill();

  ctx.beginPath(); ctx.arc(bx, by, 10, 0, Math.PI * 2);
  ctx.fillStyle = '${t.accentHex}'; ctx.fill();
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script></body></html>""".trimIndent()
    }
}
