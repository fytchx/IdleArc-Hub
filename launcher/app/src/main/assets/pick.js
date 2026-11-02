// One-shot "tap a number" picker. While active, taps are swallowed so they don't
// press game buttons; the tapped element's text and its page location are sent back.
(function () {
  if (window.__ialPicking) return;
  window.__ialPicking = true;

  function path(el) {
    var parts = [];
    while (el && el.nodeType === 1 && el !== document.body && el !== document.documentElement) {
      var i = 1, s = el;
      while ((s = s.previousElementSibling)) i++;
      parts.unshift(el.tagName.toLowerCase() + ':nth-child(' + i + ')');
      el = el.parentElement;
    }
    return 'body > ' + parts.join(' > ');
  }

  var box = document.createElement('div');
  box.style.cssText = 'position:fixed;left:0;right:0;top:0;z-index:2147483647;padding:10px;' +
    'background:rgba(120,80,220,.92);color:#fff;font:600 14px sans-serif;text-align:center;pointer-events:none';
  box.textContent = 'Scroll freely, then tap the number to read';
  document.documentElement.appendChild(box);

  function done(e) {
    e.preventDefault(); e.stopPropagation(); if (e.stopImmediatePropagation) e.stopImmediatePropagation();
    document.removeEventListener('click', done, true);
    box.remove();
    window.__ialPicking = false;
    var stack = document.elementsFromPoint ? document.elementsFromPoint(e.clientX, e.clientY) : [e.target];
    var el = null, txt = '';
    // First element under the finger (through see-through layers) that has digits nearby.
    for (var i = 0; i < stack.length && !el; i++) {
      var up = stack[i], n = 0, t = (up.innerText || up.textContent || '').trim();
      while (!/\d/.test(t) && up.parentElement && n < 3) { up = up.parentElement; n++; t = (up.innerText || '').trim(); }
      if (/\d/.test(t) && t.length < 200) { el = up; txt = t; }
    }
    if (!el) { el = e.target; txt = (el.innerText || el.textContent || '').trim(); }
    el.style.outline = '2px solid #b48cff';
    setTimeout(function () { el.style.outline = ''; }, 1200);
    if (window.IALBridge) window.IALBridge.onPick(path(el), txt.slice(0, 200));
  }
  document.addEventListener('click', done, { capture: true, passive: false });
})();
