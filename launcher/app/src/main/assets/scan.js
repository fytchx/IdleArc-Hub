// Reads the Forge panel's real text (not a pixel screen reader — the page's own characters).
// Returns the item being upgraded and every material row with its name and have/need, so the
// launcher can watch the ones you're short on. Read-only: it changes nothing on the page.
(function () {
  function txt(e) { return (e.innerText || e.textContent || '').trim(); }

  // Scope to the Forge modal so the top resource/ML bar isn't mistaken for a material.
  var scope = document.body;
  var all = document.querySelectorAll('*');
  for (var i = 0; i < all.length; i++) {
    var t = txt(all[i]);
    if (t.length < 4000 && /The Forge/i.test(t)) {
      scope = all[i].closest('[role=dialog]') || all[i].parentElement || document.body;
      break;
    }
  }

  // Item title, e.g. "Amulet · A7 +27".
  var item = '';
  var se = scope.querySelectorAll('*');
  for (var j = 0; j < se.length; j++) {
    var tt = txt(se[j]);
    if (tt.length < 60 && /·\s*A\d+|Tier\s*\d/i.test(tt) && /[A-Za-z]/.test(tt)) {
      item = tt.split('\n')[0].trim().replace(/\s*·.*$/, '').trim();
      if (item) break;
    }
  }

  var slash = /([\d.,]+\s*[KMBkmb]?)\s*\/\s*([\d.,]+\s*[KMBkmb]?)/;
  var rows = [], seen = {};
  for (var k = 0; k < se.length; k++) {
    var el = se[k], s = txt(el);
    if (s.length > 160) continue;
    var m = s.match(slash);
    if (!m) continue;
    var name = null, lines = s.split('\n');
    for (var l = 0; l < lines.length; l++) {
      var ln = lines[l].trim();
      if (/[A-Za-z]/.test(ln) && !/^\d/.test(ln) && !slash.test(ln) && ln.length <= 40) { name = ln; break; }
    }
    if (!name) continue;
    if (/^(ML|level|lvl|tier|exp|xp)\b/i.test(name)) continue;   // not a material
    var key = name.toLowerCase();
    if (seen[key] && seen[key] <= s.length) continue;   // keep the tightest element for a name
    seen[key] = s.length;
    rows = rows.filter(function (r) { return r.name.toLowerCase() !== key; });
    rows.push({ name: name, have: m[1].trim(), need: m[2].trim() });
  }

  if (window.IALBridge) window.IALBridge.onScan(JSON.stringify({ item: item, rows: rows }));
})();
