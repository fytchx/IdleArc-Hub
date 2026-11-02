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
  box.textContent = 'Tap the number to read (tap is not sent to the game)';
  document.documentElement.appendChild(box);

  var types = ['pointerdown', 'pointerup', 'mousedown', 'mouseup', 'touchstart', 'touchend'];
  function swallow(e) { e.stopPropagation(); if (e.stopImmediatePropagation) e.stopImmediatePropagation(); }
  function done(e) {
    e.preventDefault(); swallow(e);
    types.forEach(function (t) { document.removeEventListener(t, swallow, true); });
    document.removeEventListener('click', done, true);
    box.remove();
    window.__ialPicking = false;
    var el = e.target;
    var txt = (el.innerText || el.textContent || '').trim();
    // If the exact element has no digits (an icon, a label), walk up a little.
    var up = el, n = 0;
    while (!/\d/.test(txt) && up.parentElement && n < 3) { up = up.parentElement; n++; txt = (up.innerText || '').trim(); }
    if (/\d/.test(txt)) el = up;
    el.style.outline = '2px solid #b48cff';
    setTimeout(function () { el.style.outline = ''; }, 1200);
    if (window.IALBridge) window.IALBridge.onPick(path(el), txt.slice(0, 200));
  }
  types.forEach(function (t) { document.addEventListener(t, swallow, { capture: true, passive: false }); });
  document.addEventListener('click', done, { capture: true, passive: false });
})();
