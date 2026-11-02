// One-shot "tap a forge material row" reader. The tap is swallowed (not sent to the game);
// it returns the row's text so the launcher can read the material name and its have/need.
(function () {
  if (window.__ialPick) return;
  window.__ialPick = true;

  var box = document.createElement('div');
  box.style.cssText = 'position:fixed;left:0;right:0;top:0;z-index:2147483647;padding:10px;' +
    'background:rgba(120,80,220,.94);color:#fff;font:600 14px sans-serif;text-align:center;pointer-events:none';
  box.textContent = 'Tap the material row you are farming (the one with have / need)';
  document.documentElement.appendChild(box);

  function done(e) {
    e.preventDefault(); e.stopPropagation(); if (e.stopImmediatePropagation) e.stopImmediatePropagation();
    document.removeEventListener('click', done, true);
    box.remove();
    window.__ialPick = false;
    var stack = document.elementsFromPoint ? document.elementsFromPoint(e.clientX, e.clientY) : [e.target];
    var el = null, txt = '';
    // Climb to the nearest element whose text has a "number / number" (have / need).
    for (var i = 0; i < stack.length && !el; i++) {
      var up = stack[i], n = 0, t = (up.innerText || up.textContent || '').trim();
      while (!/\d[\d.,]*\s*[KMBkmb]?\s*\/\s*\d/.test(t) && up.parentElement && n < 5) {
        up = up.parentElement; n++; t = (up.innerText || '').trim();
      }
      if (/\d[\d.,]*\s*[KMBkmb]?\s*\/\s*\d/.test(t) && t.length < 300) { el = up; txt = t; }
    }
    if (!el) { el = e.target; txt = (el.innerText || el.textContent || '').trim(); }
    el.style.outline = '2px solid #b9a3ff';
    setTimeout(function () { el.style.outline = ''; }, 1200);
    if (window.IALBridge) window.IALBridge.onPick(txt.slice(0, 300));
  }
  document.addEventListener('click', done, { capture: true, passive: false });
})();
