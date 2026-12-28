package com.example.engine

/**
 * Modular HTML5 + Canvas + JS code synthesizer.
 * Assembles independent code blocks (backdrop renderer, particles, screen shake,
 * gravity physics, magnet pull, power-ups, boss waves, procedural DFS maze, goal rules)
 * so every combination generates genuinely different game logic and rules.
 */
object HtmlGameComposer {

    fun escapeHtml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    fun escapeJs(raw: String): String = raw
        .replace("\\", "\\\\")
        .replace("'", "\\'")
        .replace("\"", "\\\"")
        .replace("\n", " ")
        .replace("\r", " ")
        .replace("</", "<\\/")

    fun baseCss(t: GameTheme): String = """
        * { box-sizing: border-box; user-select: none; -webkit-user-select: none; -webkit-tap-highlight-color: transparent; }
        html, body {
          margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden;
          background: ${t.bgHex}; color: #F2F5FC;
          font-family: system-ui, -apple-system, "Segoe UI", Roboto, sans-serif;
          touch-action: none; position: fixed; inset: 0;
        }
        .hud {
          position: fixed; top: 10px; left: 10px; right: 10px;
          display: flex; justify-content: space-between; align-items: center;
          z-index: 10; pointer-events: none; gap: 6px; flex-wrap: wrap;
        }
        .pill {
          background: rgba(20, 25, 38, 0.90);
          border: 1.5px solid ${t.primaryHex}66;
          border-radius: 999px; padding: 6px 12px;
          font-size: 13px; font-weight: 700; color: #F2F5FC;
          box-shadow: 0 4px 16px rgba(0,0,0,0.4); white-space: nowrap;
        }
        .pill span { color: ${t.primaryHex}; }
        .overlay {
          position: fixed; inset: 0; display: flex; flex-direction: column;
          align-items: center; justify-content: center; text-align: center;
          background: rgba(11, 14, 23, 0.88); z-index: 20; padding: 24px;
        }
        .overlay h1 { margin: 0 0 8px; font-size: 27px; color: ${t.primaryHex}; line-height: 1.2; }
        .overlay p { margin: 0 0 18px; font-size: 14px; color: #C2CCE0; max-width: 310px; line-height: 1.45; }
        .tags { display: flex; flex-wrap: wrap; justify-content: center; gap: 6px; margin-bottom: 20px; max-width: 310px; }
        .tag { font-size: 11px; padding: 4px 9px; border-radius: 999px; border: 1px solid ${t.secondaryHex}88; color: #E2D9FF; background: ${t.secondaryHex}22; }
        .btn {
          background: ${t.primaryHex}; color: #0B0E17; border: none;
          border-radius: 16px; padding: 14px 30px; font-size: 17px; font-weight: 800;
          box-shadow: 0 8px 24px ${t.primaryHex}44; cursor: pointer;
          min-height: 52px; min-width: 170px; touch-action: manipulation;
        }
        .btn:active { transform: scale(0.96); }
        canvas { display: block; width: 100%; height: 100%; touch-action: none; }
    """.trimIndent()

    fun backdropModuleJs(t: GameTheme, style: BackdropStyle): String = when (style) {
        BackdropStyle.STARS -> """
            function drawBackdrop(ctx, W, H, tm) {
              ctx.fillStyle = '${t.bgHex}'; ctx.fillRect(0, 0, W, H);
              for (var s = 0; s < 32; s++) {
                var sx = (s * 73 + s * s * 3) % W;
                var sy = (s * 131 + tm * (28 + (s % 4) * 18)) % H;
                ctx.fillStyle = s % 5 === 0 ? '${t.primaryHex}66' : 'rgba(255,255,255,0.22)';
                ctx.fillRect(sx, sy, s % 5 === 0 ? 3 : 2, s % 5 === 0 ? 3 : 2);
              }
            }
        """.trimIndent()
        BackdropStyle.GRID -> """
            function drawBackdrop(ctx, W, H, tm) {
              ctx.fillStyle = '${t.bgHex}'; ctx.fillRect(0, 0, W, H);
              ctx.strokeStyle = '${t.secondaryHex}24'; ctx.lineWidth = 1;
              var step = 42, off = (tm * 36) % step;
              for (var x = 0; x < W; x += step) { ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, H); ctx.stroke(); }
              for (var y = off - step; y < H; y += step) { ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(W, y); ctx.stroke(); }
            }
        """.trimIndent()
        BackdropStyle.BUBBLES -> """
            function drawBackdrop(ctx, W, H, tm) {
              ctx.fillStyle = '${t.bgHex}'; ctx.fillRect(0, 0, W, H);
              for (var i = 0; i < 14; i++) {
                var bx = (i * 97 + Math.sin(tm * 0.6 + i) * 28 + W) % W;
                var by = H - ((i * 119 + tm * (18 + (i % 3) * 10)) % (H + 60));
                var r = 8 + (i % 4) * 6;
                ctx.strokeStyle = i % 2 === 0 ? '${t.primaryHex}28' : '${t.accentHex}28';
                ctx.lineWidth = 1.5; ctx.beginPath(); ctx.arc(bx, by, r, 0, Math.PI * 2); ctx.stroke();
              }
            }
        """.trimIndent()
        BackdropStyle.CLEAN -> """
            function drawBackdrop(ctx, W, H, tm) {
              ctx.fillStyle = '${t.bgHex}'; ctx.fillRect(0, 0, W, H);
            }
        """.trimIndent()
    }

    fun sharedHelpersJs(m: GameMechanics): String = """
        function setupCanvas(canvas) {
          var ctx = canvas.getContext('2d');
          var dpr = Math.min(window.devicePixelRatio || 1, 2);
          var w = document.documentElement.clientWidth || window.innerWidth || 360;
          var h = document.documentElement.clientHeight || window.innerHeight || 640;
          if (w < 10) w = 360; if (h < 10) h = 640;
          canvas.width = Math.floor(w * dpr); canvas.height = Math.floor(h * dpr);
          ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
          return { ctx: ctx, W: w, H: h };
        }
        function roundBox(ctx, x, y, w, h, r) {
          var rr = Math.min(r, w / 2, h / 2);
          ctx.beginPath(); ctx.moveTo(x + rr, y);
          ctx.arcTo(x + w, y, x + w, y + h, rr);
          ctx.arcTo(x + w, y + h, x, y + h, rr);
          ctx.arcTo(x, y + h, x, y, rr);
          ctx.arcTo(x, y, x + w, y, rr); ctx.closePath();
        }
        var _parts = [], _pops = [], _shake = 0;
        function emitBurst(x, y, col, n) {
          ${if (m.particles) """
          for (var i = 0; i < (n || 10); i++) {
            var a = Math.random() * Math.PI * 2, sp = 60 + Math.random() * 150;
            _parts.push({ x: x, y: y, vx: Math.cos(a) * sp, vy: Math.sin(a) * sp, l: 0.42, m: 0.42, c: col });
          }
          """ else ""}
        }
        function emitPop(x, y, txt, col) { _pops.push({ x: x, y: y, t: txt, c: col, l: 0.65 }); }
        function triggerShake(v) { ${if (m.screenShake) "_shake = Math.max(_shake, v || 7);" else ""} }
        function applyFx(ctx, dt) {
          if (_shake > 0.2) {
            ctx.translate((Math.random() - 0.5) * _shake * 2, (Math.random() - 0.5) * _shake * 2);
            _shake *= Math.pow(0.002, dt);
          } else { _shake = 0; }
        }
        function drawFx(ctx, dt) {
          for (var i = _parts.length - 1; i >= 0; i--) {
            var p = _parts[i]; p.x += p.vx * dt; p.y += p.vy * dt; p.l -= dt;
            ctx.globalAlpha = Math.max(0, p.l / p.m); ctx.fillStyle = p.c;
            ctx.beginPath(); ctx.arc(p.x, p.y, 3.5, 0, Math.PI * 2); ctx.fill();
            if (p.l <= 0) _parts.splice(i, 1);
          }
          ctx.globalAlpha = 1; ctx.font = 'bold 15px sans-serif'; ctx.textAlign = 'center';
          for (var j = _pops.length - 1; j >= 0; j--) {
            var pp = _pops[j]; pp.y -= 42 * dt; pp.l -= dt;
            ctx.globalAlpha = Math.max(0, pp.l / 0.65); ctx.fillStyle = pp.c; ctx.fillText(pp.t, pp.x, pp.y);
            if (pp.l <= 0) _pops.splice(j, 1);
          }
          ctx.globalAlpha = 1;
        }
    """.trimIndent()

    fun tagsHtml(m: GameMechanics): String =
        m.summaryTags().joinToString("") { "<span class=\"tag\">${escapeHtml(it)}</span>" }

    // ──────────────────────────────────────────────────────────────
    // 1. PROCEDURAL SHOOTER (Waves + Lasers + Boss + Magnet + Powerups)
    // ──────────────────────────────────────────────────────────────
    fun buildShooterHtml(s: HtmlGameSpec): String {
        val t = s.theme; val m = s.mechanics
        val title = escapeHtml(s.title)
        val pJs = escapeJs(s.playerEmoji); val eJs = escapeJs(s.targetEmoji)
        val spd = s.difficulty.speedMultiplier
        val goalCheck = when (m.goalRule) {
            GoalRule.SCORE_25 -> "if (score >= 25) finish(true, '¡Meta de 25 pts alcanzada! 🏆');"
            GoalRule.TIMER_45 -> "if (elapsed >= 45) finish(true, '¡Sobreviviste los 45 segundos! 🏆');"
            GoalRule.ENDLESS -> ""
        }
        val hudRight = if (m.goalRule == GoalRule.TIMER_45) "Tiempo: <span id=\"tm\">45</span>s" else "Vidas: <span id=\"lv\">❤️❤️❤️</span>"

        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$title</title><style>${baseCss(t)}</style></head><body>
<div class="hud"><div class="pill">Pts: <span id="sc">0</span></div><div class="pill">$hudRight</div></div>
<div class="overlay" id="ov">
  <h1>${escapeHtml(s.playerEmoji)} $title</h1>
  <p>Desliza para moverte y disparar automáticamente contra oleadas de ${escapeHtml(s.targetEmoji)}.</p>
  <div class="tags">${tagsHtml(m)}</div>
  <button class="btn" id="st">¡Despegar!</button>
</div>
<canvas id="c"></canvas>
<script>
${sharedHelpersJs(m)}
${backdropModuleJs(t, m.backdrop)}
var c = document.getElementById('c'), env = setupCanvas(c), ctx = env.ctx, W = env.W, H = env.H;
function rs(){ env = setupCanvas(c); ctx = env.ctx; W = env.W; H = env.H; }
window.addEventListener('resize', rs); setTimeout(rs, 80);

var running = false, score = 0, lives = 3, shield = 0, doubleFire = 0, elapsed = 0, tm = 0, lastT = 0;
var px = W / 2, py = H - 96, bullets = [], enemies = [], coins = [], pu = [], boss = null;
var fireT = 0, spawnT = 0, nextBoss = 14;
var scEl = document.getElementById('sc'), ov = document.getElementById('ov');
var lvEl = document.getElementById('lv'), tmEl = document.getElementById('tm');

function mv(cx, cy){ var r = c.getBoundingClientRect(); px = Math.max(24, Math.min(W-24, cx - r.left)); py = Math.max(H*0.42, Math.min(H-42, cy - r.top)); }
c.addEventListener('pointerdown', function(e){ if(running) mv(e.clientX, e.clientY); });
c.addEventListener('pointermove', function(e){ if(running) mv(e.clientX, e.clientY); });
c.addEventListener('touchmove', function(e){ e.preventDefault(); if(running && e.touches[0]) mv(e.touches[0].clientX, e.touches[0].clientY-24); }, {passive:false});

document.getElementById('st').addEventListener('click', function(){
  rs(); running = true; score = 0; lives = 3; shield = 0; doubleFire = 0; elapsed = 0;
  bullets = []; enemies = []; coins = []; pu = []; boss = null; nextBoss = 14;
  px = W / 2; py = H - 96; _parts = []; _pops = [];
  scEl.textContent = '0'; if(lvEl) lvEl.textContent = '❤️❤️❤️'; ov.style.display = 'none';
});
function finish(won, msg){
  running = false; ov.style.display = 'flex';
  ov.querySelector('h1').textContent = won ? '¡Victoria! 🎉' : '¡Buena batalla! 💥';
  ov.querySelector('p').textContent = msg + ' Puntuación: ' + score;
  document.getElementById('st').textContent = 'Jugar otra vez';
}
function loop(now){
  var dt = lastT ? Math.min(0.05, (now - lastT) / 1000) : 0.016; lastT = now; tm += dt;
  ctx.save(); applyFx(ctx, dt); drawBackdrop(ctx, W, H, tm);
  if (running) {
    elapsed += dt; if (tmEl) tmEl.textContent = String(Math.max(0, Math.ceil(45 - elapsed)));
    if (shield > 0) shield -= dt; if (doubleFire > 0) doubleFire -= dt;
    fireT += dt;
    if (fireT >= (doubleFire > 0 ? 0.14 : 0.22)) {
      fireT = 0;
      if (doubleFire > 0) { bullets.push({x: px-11, y: py-22, vy: -520}); bullets.push({x: px+11, y: py-22, vy: -520}); }
      else bullets.push({x: px, y: py-22, vy: -540});
    }
    spawnT += dt;
    if (!boss && spawnT >= Math.max(0.32, 0.78 / $spd)) {
      spawnT = 0;
      enemies.push({ x: 28 + Math.random() * Math.max(40, W - 56), y: -28, vy: (130 + Math.random()*75 + score*1.4) * $spd, hp: 1 });
    }
    ${if (m.bossWave) """
    if (!boss && score >= nextBoss) {
      boss = { x: W/2, y: 92, vx: 110 * $spd, hp: 14 + Math.floor(score/3), maxHp: 14 + Math.floor(score/3) };
      emitPop(W/2, 130, '⚠️ ¡JEFE!', '${t.accentHex}'); triggerShake(9);
    }
    """ else ""}
    for (var bi = bullets.length - 1; bi >= 0; bi--) {
      var b = bullets[bi]; b.y += b.vy * dt;
      ctx.fillStyle = '${t.primaryHex}'; roundBox(ctx, b.x-3, b.y-10, 6, 18, 3); ctx.fill();
      if (boss && Math.hypot(b.x - boss.x, b.y - boss.y) < 38) {
        boss.hp--; emitBurst(b.x, b.y, '${t.accentHex}', 5); bullets.splice(bi, 1);
        if (boss.hp <= 0) {
          score += 10; nextBoss = score + 20; scEl.textContent = String(score);
          emitBurst(boss.x, boss.y, '${t.primaryHex}', 22); emitPop(boss.x, boss.y, '+10 JEFE!', '${t.accentHex}');
          triggerShake(12); boss = null;
        }
        continue;
      }
      if (b.y < -20) bullets.splice(bi, 1);
    }
    if (boss) {
      boss.x += boss.vx * dt; if (boss.x < 48 || boss.x > W - 48) boss.vx = -boss.vx;
      ctx.fillStyle = '#252D44'; ctx.fillRect(boss.x-36, boss.y-42, 72, 8);
      ctx.fillStyle = '#FF6B81'; ctx.fillRect(boss.x-36, boss.y-42, 72 * Math.max(0, boss.hp/boss.maxHp), 8);
      ctx.font = '46px sans-serif'; ctx.textAlign = 'center'; ctx.textBaseline = 'middle'; ctx.fillText('👹', boss.x, boss.y);
    }
    ctx.textAlign = 'center'; ctx.textBaseline = 'middle'; ctx.font = '28px sans-serif';
    for (var ei = enemies.length - 1; ei >= 0; ei--) {
      var e = enemies[ei]; e.y += e.vy * dt; ctx.fillText('$eJs', e.x, e.y);
      var hit = false;
      for (var k = bullets.length - 1; k >= 0; k--) {
        if (Math.hypot(bullets[k].x - e.x, bullets[k].y - e.y) < 26) {
          bullets.splice(k, 1); score++; scEl.textContent = String(score);
          emitBurst(e.x, e.y, '${t.secondaryHex}', 9); emitPop(e.x, e.y, '+1', '${t.primaryHex}');
          if (Math.random() < 0.42) coins.push({x: e.x, y: e.y, vy: 110});
          ${if (m.powerUps) "if (Math.random() < 0.14) pu.push({x: e.x, y: e.y, vy: 105, k: Math.random() < 0.5 ? 'S' : 'D'});" else ""}
          enemies.splice(ei, 1); hit = true; break;
        }
      }
      if (hit) continue;
      if (Math.hypot(e.x - px, e.y - py) < 30) {
        enemies.splice(ei, 1); triggerShake(9);
        if (shield > 0) { shield = 0; emitBurst(px, py, '${t.primaryHex}', 12); }
        else { lives--; if(lvEl) lvEl.textContent = lives > 0 ? '❤️'.repeat(lives) : '💔'; if (lives <= 0) finish(false, '¡Buen intento!'); }
      } else if (e.y > H + 30) enemies.splice(ei, 1);
    }
    for (var ci = coins.length - 1; ci >= 0; ci--) {
      var cn = coins[ci];
      ${if (m.magnet) "var d = Math.hypot(px-cn.x, py-cn.y); if (d < 150) { cn.x += (px-cn.x)/d*290*dt; cn.y += (py-cn.y)/d*290*dt; } else { cn.y += cn.vy * dt; }" else "cn.y += cn.vy * dt;"}
      ctx.font = '20px sans-serif'; ctx.fillText('🪙', cn.x, cn.y);
      if (Math.hypot(cn.x - px, cn.y - py) < 30) { score += 2; scEl.textContent = String(score); emitPop(cn.x, cn.y, '+2', '${t.accentHex}'); coins.splice(ci, 1); }
      else if (cn.y > H + 30) coins.splice(ci, 1);
    }
    for (var pi = pu.length - 1; pi >= 0; pi--) {
      var pw = pu[pi]; pw.y += pw.vy * dt;
      ctx.font = '22px sans-serif'; ctx.fillText(pw.k === 'S' ? '🛡️' : '⚡', pw.x, pw.y);
      if (Math.hypot(pw.x - px, pw.y - py) < 32) {
        if (pw.k === 'S') { shield = 6; emitPop(px, py-30, '¡ESCUDO!', '${t.primaryHex}'); }
        else { doubleFire = 6; emitPop(px, py-30, '¡DOBLE LÁSER!', '${t.accentHex}'); }
        pu.splice(pi, 1);
      } else if (pw.y > H + 30) pu.splice(pi, 1);
    }
    if (shield > 0) { ctx.strokeStyle = '${t.primaryHex}'; ctx.lineWidth = 2.5; ctx.beginPath(); ctx.arc(px, py, 32, 0, Math.PI*2); ctx.stroke(); }
    ctx.font = '34px sans-serif'; ctx.fillText('$pJs', px, py);
    $goalCheck
  }
  drawFx(ctx, dt); ctx.restore();
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script></body></html>""".trimIndent()
    }

    // ──────────────────────────────────────────────────────────────
    // 2. PROCEDURAL PLATFORMER (Gravity + Double Jump + Coins + Spikes)
    // ──────────────────────────────────────────────────────────────
    fun buildPlatformerHtml(s: HtmlGameSpec): String {
        val t = s.theme; val m = s.mechanics
        val title = escapeHtml(s.title)
        val pJs = escapeJs(s.playerEmoji); val coinJs = escapeJs(s.targetEmoji)
        val grav = m.gravity.value
        val jumpPower = if (m.gravity == GravityMode.LUNAR) -380 else if (m.gravity == GravityMode.HEAVY) -520 else -460
        val maxJumps = if (m.doubleJump) 2 else 1

        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$title</title><style>${baseCss(t)}
.ctrl{position:fixed;bottom:18px;left:16px;right:16px;display:flex;justify-content:space-between;z-index:12;}
.grp{display:flex;gap:10px;}
.cb{width:64px;height:60px;border-radius:18px;background:${t.surfaceHex}EE;border:2px solid ${t.primaryHex}88;color:#F2F5FC;font-size:24px;font-weight:800;touch-action:manipulation;}
.cb:active{background:${t.primaryHex};color:#0B0E17;}
.jb{width:88px;background:${t.secondaryHex}33;border-color:${t.secondaryHex};}
</style></head><body>
<div class="hud"><div class="pill">Monedas: <span id="sc">0</span></div><div class="pill">Gravedad: <span>${m.gravity.label}</span></div></div>
<div class="overlay" id="ov">
  <h1>${escapeHtml(s.playerEmoji)} $title</h1>
  <p>Salta entre plataformas para juntar ${escapeHtml(s.targetEmoji)} y evitar los pinchos 🔺.</p>
  <div class="tags">${tagsHtml(m)}</div>
  <button class="btn" id="st">¡Saltar!</button>
</div>
<canvas id="c"></canvas>
<div class="ctrl"><div class="grp"><button class="cb" id="bl">◀</button><button class="cb" id="br">▶</button></div><button class="cb jb" id="bj">⬆</button></div>
<script>
${sharedHelpersJs(m)}
${backdropModuleJs(t, m.backdrop)}
var c = document.getElementById('c'), env = setupCanvas(c), ctx = env.ctx, W = env.W, H = env.H;
function rs(){ env = setupCanvas(c); ctx = env.ctx; W = env.W; H = env.H; }
window.addEventListener('resize', rs); setTimeout(rs, 80);

var running = false, score = 0, tm = 0, lastT = 0, left = false, right = false;
var pl = { x: 80, y: 200, vx: 0, vy: 0, jumps: 0 };
var plats = [], coins = [], spikes = [];
var scEl = document.getElementById('sc'), ov = document.getElementById('ov');

function buildWorld() {
  plats = [
    { x: 0, y: H - 105, w: W, h: 18 },
    { x: W*0.08, y: H - 205, w: W*0.36, h: 14 },
    { x: W*0.54, y: H - 265, w: W*0.36, h: 14 },
    { x: W*0.16, y: H - 355, w: W*0.38, h: 14 },
    { x: W*0.58, y: H - 430, w: W*0.32, h: 14 }
  ];
  coins = []; spikes = [];
  for (var i = 1; i < plats.length; i++) {
    coins.push({ x: plats[i].x + plats[i].w/2, y: plats[i].y - 28 });
    if (i % 2 === 1) spikes.push({ x: plats[i].x + 22, y: plats[i].y - 12 });
  }
  coins.push({ x: W * 0.5, y: H - 138 });
}
function spawnCoin() {
  var p = plats[Math.floor(Math.random() * plats.length)];
  coins.push({ x: p.x + 28 + Math.random() * Math.max(20, p.w - 56), y: p.y - 28 });
}
function doJump() {
  if (!running) return;
  if (pl.jumps < $maxJumps) {
    pl.vy = $jumpPower; pl.jumps++;
    emitBurst(pl.x, pl.y + 16, '${t.primaryHex}', 6);
  }
}
function bindHold(id, fn){
  var el = document.getElementById(id);
  el.addEventListener('pointerdown', function(e){ e.preventDefault(); fn(true); });
  el.addEventListener('pointerup', function(){ fn(false); });
  el.addEventListener('pointercancel', function(){ fn(false); });
  el.addEventListener('pointerleave', function(){ fn(false); });
}
bindHold('bl', function(v){ left = v; });
bindHold('br', function(v){ right = v; });
document.getElementById('bj').addEventListener('pointerdown', function(e){ e.preventDefault(); doJump(); });

document.getElementById('st').addEventListener('click', function(){
  rs(); buildWorld(); pl = { x: W/2, y: H - 150, vx: 0, vy: 0, jumps: 0 };
  score = 0; scEl.textContent = '0'; _parts = []; _pops = []; running = true; ov.style.display = 'none';
});
function fail(){
  running = false; ov.style.display = 'flex';
  ov.querySelector('h1').textContent = '¡Ouch, pincho! 🔺';
  ov.querySelector('p').textContent = 'Recogiste ' + score + ' monedas. ¿Intentamos de nuevo?';
  document.getElementById('st').textContent = 'Reintentar';
}
function loop(now){
  var dt = lastT ? Math.min(0.05, (now - lastT)/1000) : 0.016; lastT = now; tm += dt;
  ctx.save(); applyFx(ctx, dt); drawBackdrop(ctx, W, H, tm);
  if (plats.length === 0) buildWorld();
  for (var i = 0; i < plats.length; i++) {
    var p = plats[i]; ctx.fillStyle = '${t.surfaceHex}'; roundBox(ctx, p.x, p.y, p.w, p.h, 7); ctx.fill();
    ctx.strokeStyle = '${t.primaryHex}88'; ctx.lineWidth = 2; ctx.stroke();
  }
  ctx.font = '22px sans-serif'; ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
  for (var si = 0; si < spikes.length; si++) ctx.fillText('🔺', spikes[si].x, spikes[si].y);
  if (running) {
    pl.vx = (right ? 225 : 0) - (left ? 225 : 0);
    var prevY = pl.y;
    pl.vy += $grav * dt; pl.x += pl.vx * dt; pl.y += pl.vy * dt;
    if (pl.x < 18) pl.x = 18; if (pl.x > W - 18) pl.x = W - 18;
    for (var pi = 0; pi < plats.length; pi++) {
      var pf = plats[pi];
      if (pl.vy >= 0 && pl.x > pf.x - 10 && pl.x < pf.x + pf.w + 10 && prevY + 18 <= pf.y + 8 && pl.y + 18 >= pf.y) {
        pl.y = pf.y - 18; pl.vy = 0; pl.jumps = 0;
      }
    }
    for (var ci = coins.length - 1; ci >= 0; ci--) {
      var cn = coins[ci];
      ${if (m.magnet) "var d = Math.hypot(pl.x-cn.x, pl.y-cn.y); if (d < 130) { cn.x += (pl.x-cn.x)/d*260*dt; cn.y += (pl.y-cn.y)/d*260*dt; }" else ""}
      if (Math.hypot(pl.x - cn.x, pl.y - cn.y) < 28) {
        score++; scEl.textContent = String(score); emitBurst(cn.x, cn.y, '${t.accentHex}', 8);
        emitPop(cn.x, cn.y, '+1', '${t.accentHex}'); coins.splice(ci, 1); spawnCoin();
        ${if (m.goalRule == GoalRule.SCORE_25) "if (score >= 25) { running=false; ov.style.display='flex'; ov.querySelector('h1').textContent='¡Victoria! 🏆'; ov.querySelector('p').textContent='¡Juntaste 25 monedas!'; }" else ""}
      }
    }
    for (var k = 0; k < spikes.length; k++) {
      if (Math.hypot(pl.x - spikes[k].x, pl.y - spikes[k].y) < 22) { triggerShake(10); fail(); }
    }
  }
  ctx.font = '24px sans-serif';
  for (var cj = 0; cj < coins.length; cj++) ctx.fillText('$coinJs', coins[cj].x, coins[cj].y);
  ctx.font = '32px sans-serif'; ctx.fillText('$pJs', pl.x, pl.y);
  drawFx(ctx, dt); ctx.restore();
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script></body></html>""".trimIndent()
    }

    // ──────────────────────────────────────────────────────────────
    // 3. PROCEDURAL BREAKOUT (Multi-row bricks + Power-ups + Particles)
    // ──────────────────────────────────────────────────────────────
    fun buildBreakoutHtml(s: HtmlGameSpec): String {
        val t = s.theme; val m = s.mechanics
        val title = escapeHtml(s.title)
        val spd = s.difficulty.speedMultiplier
        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$title</title><style>${baseCss(t)}</style></head><body>
<div class="hud"><div class="pill">Pts: <span id="sc">0</span></div><div class="pill">Nivel: <span id="lv">1</span></div></div>
<div class="overlay" id="ov">
  <h1>${escapeHtml(s.playerEmoji)} $title</h1>
  <p>Desliza tu paleta para romper todos los bloques de neón y pasar de nivel.</p>
  <div class="tags">${tagsHtml(m)}</div>
  <button class="btn" id="st">¡Romper!</button>
</div>
<canvas id="c"></canvas>
<script>
${sharedHelpersJs(m)}
${backdropModuleJs(t, m.backdrop)}
var c = document.getElementById('c'), env = setupCanvas(c), ctx = env.ctx, W = env.W, H = env.H;
function rs(){ env = setupCanvas(c); ctx = env.ctx; W = env.W; H = env.H; }
window.addEventListener('resize', rs); setTimeout(rs, 80);

var running = false, score = 0, level = 1, padW = 104, px = W/2, bricks = [], balls = [], pu = [], tm = 0, lastT = 0;
var scEl = document.getElementById('sc'), lvEl = document.getElementById('lv'), ov = document.getElementById('ov');

function makeBricks() {
  bricks = []; var cols = 6, rows = 3 + Math.min(3, level);
  var bw = (W - 28 - (cols - 1) * 6) / cols, bh = 22;
  for (var r = 0; r < rows; r++) {
    for (var co = 0; co < cols; co++) {
      bricks.push({ x: 14 + co * (bw + 6), y: 68 + r * (bh + 6), w: bw, h: bh, c: r % 3 === 0 ? '${t.primaryHex}' : (r % 3 === 1 ? '${t.secondaryHex}' : '${t.accentHex}') });
    }
  }
}
function spawnBall() { balls.push({ x: W/2, y: H - 110, vx: (Math.random() > 0.5 ? 1 : -1) * 190 * $spd, vy: -290 * $spd }); }
function mv(cx){ var r = c.getBoundingClientRect(); px = Math.max(padW/2+6, Math.min(W-padW/2-6, cx - r.left)); }
c.addEventListener('pointerdown', function(e){ if(running) mv(e.clientX); });
c.addEventListener('pointermove', function(e){ if(running) mv(e.clientX); });
c.addEventListener('touchmove', function(e){ e.preventDefault(); if(running && e.touches[0]) mv(e.touches[0].clientX); }, {passive:false});

document.getElementById('st').addEventListener('click', function(){
  rs(); score = 0; level = 1; padW = 104; balls = []; pu = []; px = W/2; _parts = []; _pops = [];
  makeBricks(); spawnBall(); scEl.textContent = '0'; lvEl.textContent = '1'; running = true; ov.style.display = 'none';
});
function loop(now){
  var dt = lastT ? Math.min(0.05, (now - lastT)/1000) : 0.016; lastT = now; tm += dt;
  ctx.save(); applyFx(ctx, dt); drawBackdrop(ctx, W, H, tm);
  var pY = H - 72;
  for (var i = 0; i < bricks.length; i++) { var b = bricks[i]; ctx.fillStyle = b.c; roundBox(ctx, b.x, b.y, b.w, b.h, 6); ctx.fill(); }
  ctx.fillStyle = '${t.primaryHex}'; roundBox(ctx, px - padW/2, pY, padW, 14, 7); ctx.fill();

  if (running) {
    for (var bi = balls.length - 1; bi >= 0; bi--) {
      var bl = balls[bi]; bl.x += bl.vx * dt; bl.y += bl.vy * dt;
      if (bl.x < 9 || bl.x > W - 9) bl.vx = -bl.vx;
      if (bl.y < 14) bl.vy = Math.abs(bl.vy);
      if (bl.vy > 0 && bl.y + 9 >= pY && bl.y - 9 <= pY + 14 && bl.x >= px - padW/2 - 6 && bl.x <= px + padW/2 + 6) {
        bl.vy = -Math.abs(bl.vy); bl.vx = ((bl.x - px)/(padW/2)) * 280; bl.y = pY - 10;
      }
      for (var k = bricks.length - 1; k >= 0; k--) {
        var br = bricks[k];
        if (bl.x > br.x - 6 && bl.x < br.x + br.w + 6 && bl.y > br.y - 6 && bl.y < br.y + br.h + 6) {
          bl.vy = -bl.vy; emitBurst(br.x + br.w/2, br.y + br.h/2, br.c, 8); triggerShake(4);
          score += 2; scEl.textContent = String(score);
          ${if (m.powerUps) "if (Math.random() < 0.16) pu.push({ x: br.x + br.w/2, y: br.y, vy: 130, k: Math.random()<0.5 ? 'B' : 'W' });" else ""}
          bricks.splice(k, 1); break;
        }
      }
      ctx.beginPath(); ctx.arc(bl.x, bl.y, 9, 0, Math.PI*2); ctx.fillStyle = '${t.accentHex}'; ctx.fill();
      if (bl.y > H + 20) balls.splice(bi, 1);
    }
    for (var pi = pu.length - 1; pi >= 0; pi--) {
      var pw = pu[pi]; pw.y += pw.vy * dt;
      ctx.font = '22px sans-serif'; ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
      ctx.fillText(pw.k === 'B' ? '🔮' : '↔️', pw.x, pw.y);
      if (Math.abs(pw.y - pY) < 22 && Math.abs(pw.x - px) < padW/2 + 16) {
        if (pw.k === 'B') spawnBall(); else padW = Math.min(165, padW + 26);
        emitPop(px, pY - 22, pw.k === 'B' ? '+1 BOLA' : 'PALA XL', '${t.primaryHex}');
        pu.splice(pi, 1);
      } else if (pw.y > H + 30) pu.splice(pi, 1);
    }
    if (bricks.length === 0) { level++; lvEl.textContent = String(level); makeBricks(); spawnBall(); }
    if (balls.length === 0) {
      running = false; ov.style.display = 'flex';
      ov.querySelector('h1').textContent = '¡Buen intento! 🏆';
      ov.querySelector('p').textContent = 'Nivel ' + level + ' · Puntos: ' + score;
      document.getElementById('st').textContent = 'Reintentar';
    }
  }
  drawFx(ctx, dt); ctx.restore();
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script></body></html>""".trimIndent()
    }

    // ──────────────────────────────────────────────────────────────
    // 4. PROCEDURAL RANDOM DFS MAZE ESCAPE (New solvable maze every run!)
    // ──────────────────────────────────────────────────────────────
    fun buildMazeHtml(s: HtmlGameSpec): String {
        val t = s.theme; val m = s.mechanics
        val title = escapeHtml(s.title)
        val pJs = escapeJs(s.playerEmoji); val keyJs = escapeJs(s.targetEmoji)
        val cols = if (s.difficulty == GameDifficulty.FACIL) 9 else if (s.difficulty == GameDifficulty.NORMAL) 11 else 13
        val rows = cols
        return """<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>$title</title><style>${baseCss(t)}
.pad{position:fixed;bottom:14px;left:50%;transform:translateX(-50%);display:grid;grid-template-columns:repeat(3,64px);grid-template-rows:repeat(2,56px);gap:8px;z-index:12;}
.d{background:${t.surfaceHex};border:1.5px solid ${t.primaryHex}88;border-radius:16px;color:#F2F5FC;font-size:22px;font-weight:700;touch-action:manipulation;}
.d:active{background:${t.primaryHex};color:#0B0E17;}
</style></head><body>
<div class="hud"><div class="pill">Llaves: <span id="ky">0/2</span></div><div class="pill">Nivel: <span id="lv">1</span></div></div>
<div class="overlay" id="ov">
  <h1>${escapeHtml(s.playerEmoji)} $title</h1>
  <p>¡Laberinto aleatorio nuevo en cada partida! Recoge las llaves ${escapeHtml(s.targetEmoji)} y llega al portal 🌀.</p>
  <div class="tags">${tagsHtml(m)}</div>
  <button class="btn" id="st">¡Explorar!</button>
</div>
<canvas id="c"></canvas>
<div class="pad"><div></div><button class="d" id="u">▲</button><div></div><button class="d" id="l">◀</button><button class="d" id="d">▼</button><button class="d" id="r">▶</button></div>
<script>
${sharedHelpersJs(m)}
var c = document.getElementById('c'), env = setupCanvas(c), ctx = env.ctx, W = env.W, H = env.H;
var cols = $cols, rows = $rows, grid = [], cell = 24, ox = 0, oy = 60;
var px = 1, py = 1, keys = [], got = 0, level = 1, enemy = null, enemyT = null, running = false;
var kyEl = document.getElementById('ky'), lvEl = document.getElementById('lv'), ov = document.getElementById('ov');

function rs(){ env = setupCanvas(c); ctx = env.ctx; W = env.W; H = env.H; cell = Math.max(14, Math.floor(Math.min((W-24)/cols, (H-220)/rows))); ox = Math.floor((W - cols*cell)/2); oy = Math.max(58, Math.floor((H-160-rows*cell)/2)+18); draw(); }
window.addEventListener('resize', rs); setTimeout(rs, 80);

function genMaze() {
  grid = []; for (var y = 0; y < rows; y++) { grid[y] = []; for (var x = 0; x < cols; x++) grid[y][x] = 1; }
  function carve(x, y) {
    grid[y][x] = 0;
    var dirs = [[0,-2],[2,0],[0,2],[-2,0]].sort(function(){ return Math.random()-0.5; });
    for (var i = 0; i < dirs.length; i++) {
      var nx = x + dirs[i][0], ny = y + dirs[i][1];
      if (nx > 0 && nx < cols-1 && ny > 0 && ny < rows-1 && grid[ny][nx] === 1) {
        grid[y + dirs[i][1]/2][x + dirs[i][0]/2] = 0; carve(nx, ny);
      }
    }
  }
  carve(1, 1); px = 1; py = 1; got = 0; kyEl.textContent = '0/2';
  var open = []; for (var yy = 1; yy < rows-1; yy++) for (var xx = 1; xx < cols-1; xx++) if (grid[yy][xx] === 0 && !(xx===1 && yy===1) && !(xx===cols-2 && yy===rows-2)) open.push({x:xx,y:yy});
  open.sort(function(){ return Math.random()-0.5; });
  keys = open.slice(0, 2);
  enemy = open[2] ? { x: open[2].x, y: open[2].y, dx: 1 } : null;
}
function move(dx, dy) {
  if (!running) return;
  var nx = px + dx, ny = py + dy;
  if (nx >= 0 && nx < cols && ny >= 0 && ny < rows && grid[ny][nx] === 0) {
    px = nx; py = ny;
    for (var i = keys.length-1; i >= 0; i--) {
      if (keys[i].x === px && keys[i].y === py) { keys.splice(i,1); got++; kyEl.textContent = got + '/2'; emitPop(ox+px*cell+cell/2, oy+py*cell, '¡LLAVE!', '${t.accentHex}'); }
    }
    if (px === cols-2 && py === rows-2 && got >= 2) {
      level++; lvEl.textContent = String(level); genMaze(); emitPop(W/2, H/2, '¡NUEVO LABERINTO!', '${t.primaryHex}');
    }
    if (enemy && enemy.x === px && enemy.y === py) lose();
    draw();
  }
}
function lose(){ running=false; clearInterval(enemyT); ov.style.display='flex'; ov.querySelector('h1').textContent='¡Te atraparon! 👾'; ov.querySelector('p').textContent='Llegaste al nivel '+level+'. ¡Cada partida genera un laberinto nuevo!'; document.getElementById('st').textContent='Otro laberinto'; }
document.getElementById('u').addEventListener('pointerdown', function(e){ e.preventDefault(); move(0,-1); });
document.getElementById('d').addEventListener('pointerdown', function(e){ e.preventDefault(); move(0,1); });
document.getElementById('l').addEventListener('pointerdown', function(e){ e.preventDefault(); move(-1,0); });
document.getElementById('r').addEventListener('pointerdown', function(e){ e.preventDefault(); move(1,0); });

document.getElementById('st').addEventListener('click', function(){
  rs(); level = 1; lvEl.textContent = '1'; genMaze(); running = true; ov.style.display = 'none';
  clearInterval(enemyT);
  enemyT = setInterval(function(){
    if (!running || !enemy) return;
    var opts = [[1,0],[-1,0],[0,1],[0,-1]].filter(function(d){ return grid[enemy.y+d[1]] && grid[enemy.y+d[1]][enemy.x+d[0]] === 0; });
    if (opts.length) { var ch = opts[Math.floor(Math.random()*opts.length)]; enemy.x += ch[0]; enemy.y += ch[1]; }
    if (enemy.x === px && enemy.y === py) lose();
    draw();
  }, 560);
  draw();
});
function draw() {
  ctx.fillStyle = '${t.bgHex}'; ctx.fillRect(0,0,W,H);
  if (!grid.length) return;
  for (var y = 0; y < rows; y++) {
    for (var x = 0; x < cols; x++) {
      if (grid[y][x] === 1) { ctx.fillStyle = '${t.surfaceHex}'; roundBox(ctx, ox+x*cell+1, oy+y*cell+1, cell-2, cell-2, 4); ctx.fill(); ctx.strokeStyle = '${t.primaryHex}33'; ctx.lineWidth = 1; ctx.stroke(); }
    }
  }
  ctx.font = Math.max(12, Math.floor(cell*0.8)) + 'px sans-serif'; ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
  ctx.fillText(got >= 2 ? '🌀' : '🔒', ox+(cols-2)*cell+cell/2, oy+(rows-2)*cell+cell/2);
  for (var i = 0; i < keys.length; i++) ctx.fillText('$keyJs', ox+keys[i].x*cell+cell/2, oy+keys[i].y*cell+cell/2);
  if (enemy) ctx.fillText('👾', ox+enemy.x*cell+cell/2, oy+enemy.y*cell+cell/2);
  ctx.fillText('$pJs', ox+px*cell+cell/2, oy+py*cell+cell/2);
}
genMaze(); rs();
</script></body></html>""".trimIndent()
    }
}
