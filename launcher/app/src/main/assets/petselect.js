// Bulk-select helper. You tap one card in a list; it finds all similar cards,
// describes them (text lines, images, colours, style classes) for the launcher to
// filter on, then ticks the chosen ones. It never presses any confirm button.
(function () {
  if (window.__ialSel) return;

  var container = null, ref = null;

  function same(a, b) {
    if (!a || !b || a.tagName !== b.tagName) return false;
    var ca = a.classList, cb = b.classList;
    if (!ca.length && !cb.length) return a.childElementCount > 0 && b.childElementCount > 0;
    var n = 0;
    for (var i = 0; i < ca.length; i++) if (cb.contains(ca[i])) n++;
    return n > 0 && n >= Math.min(ca.length, cb.length) * 0.5;
  }
  function cardsNow() {
    if (!container) return [];
    return Array.prototype.filter.call(container.children, function (s) { return same(s, ref); });
  }
  // Walk up from the tapped element; the level with the most look-alike siblings is the card list.
  function findCards(el) {
    var best = null, bestN = 0, cur = el, depth = 0;
    while (cur && cur.parentElement && cur !== document.body && depth < 14) {
      var c = cur;
      var n = Array.prototype.filter.call(cur.parentElement.children, function (s) { return same(s, c); }).length;
      if (n > bestN) { best = cur; bestN = n; }
      cur = cur.parentElement; depth++;
    }
    if (bestN < 2) return false;
    ref = best; container = best.parentElement;
    return true;
  }
  function file(u) {
    try { var p = String(u).split('?')[0].split('#')[0].split('/'); return p[p.length - 1].replace(/\.[a-z0-9]+$/i, ''); }
    catch (e) { return ''; }
  }
  function feats(card) {
    var f = {};
    (card.innerText || '').split('\n').forEach(function (l) {
      l = l.trim();
      if (!l || l.length > 40) return;
      f['t:' + l] = 1;
      var g = l.replace(/[0-9]+([.,][0-9]+)?/g, '#');
      if (g !== l && /[a-z]/i.test(g)) f['g:' + g] = 1;
    });
    var all = [card].concat(Array.prototype.slice.call(card.querySelectorAll('*'), 0, 250));
    all.forEach(function (e) {
      if (e.classList) for (var i = 0; i < e.classList.length; i++) f['c:' + e.classList[i]] = 1;
      // Vector icons (e.g. the small bonus badge): fingerprint the drawing so same icon = same tag.
      if (e.tagName && e.tagName.toLowerCase() === 'svg') {
        var d = '', ps = e.querySelectorAll('path,use,circle,rect,polygon');
        for (var j = 0; j < ps.length && j < 6; j++) d += (ps[j].getAttribute('d') || ps[j].getAttribute('href') || ps[j].getAttribute('xlink:href') || ps[j].tagName).slice(0, 40);
        var h = 0; for (var q = 0; q < d.length; q++) h = (h * 31 + d.charCodeAt(q)) | 0;
        if (d) f['v:' + (e.getAttribute('aria-label') || e.getAttribute('data-icon') || (h >>> 0).toString(36))] = 1;
      }
      if (e.tagName === 'IMG') {
        var n = file(e.currentSrc || e.src);
        if (n) f['i:' + n] = 1;
        if (e.alt) f['a:' + e.alt.slice(0, 40)] = 1;
      }
    });
    [card].concat(Array.prototype.slice.call(card.children, 0, 6)).forEach(function (e) {
      var cs = getComputedStyle(e);
      var bi = cs.backgroundImage;
      if (bi && bi !== 'none') { var m = bi.match(/url\("?([^")]+)/); if (m) f['i:' + file(m[1])] = 1; }
      if (cs.borderTopWidth !== '0px' && cs.borderTopStyle !== 'none') f['b:' + cs.borderTopColor] = 1;
      if (cs.backgroundColor && cs.backgroundColor !== 'rgba(0, 0, 0, 0)') f['k:' + cs.backgroundColor] = 1;
      var bg = cs.backgroundImage && cs.backgroundImage.match(/gradient\(.*?(rgba?\([^)]+\))/);
      if (bg) f['k:' + bg[1]] = 1;
      if (cs.boxShadow && cs.boxShadow !== 'none') { var s = cs.boxShadow.match(/rgba?\([^)]+\)/); if (s) f['s:' + s[0]] = 1; }
    });
    return Object.keys(f);
  }
  var onMark = null;   // classes the game adds when a card gets selected (learned from the first tap)
  function isOn(card) {
    if (onMark && onMark.length) return onMark.every(function (c) { return card.classList.contains(c); });
    var cb = card.querySelector('input[type=checkbox]');
    if (cb) return cb.checked;
    var a = card.getAttribute('aria-checked') || card.getAttribute('aria-selected') || card.getAttribute('aria-pressed');
    if (a) return a === 'true';
    return /(^|[-_\s])(selected|checked|is-selected|picked)([-_\s]|$)/i.test(card.className || '');
  }
  function press(el, how) {
    if (how === 'click') { el.click(); return; }
    var r = el.getBoundingClientRect();
    var o = { bubbles: true, cancelable: true, view: window, clientX: r.left + r.width / 2, clientY: r.top + r.height / 2,
              pointerId: 1, pointerType: 'touch', isPrimary: true, button: 0, buttons: 1 };
    try { el.dispatchEvent(new PointerEvent('pointerdown', o)); } catch (e) {}
    el.dispatchEvent(new MouseEvent('mousedown', o));
    o.buttons = 0;
    try { el.dispatchEvent(new PointerEvent('pointerup', o)); } catch (e) {}
    el.dispatchEvent(new MouseEvent('mouseup', o));
    el.dispatchEvent(new MouseEvent('click', o));
  }
  function send(fn, o) { if (window.IALBridge) window.IALBridge[fn](JSON.stringify(o)); }

  window.__ialSel = {
    begin: function () {
      var box = document.createElement('div');
      box.style.cssText = 'position:fixed;left:0;right:0;top:0;z-index:2147483647;padding:10px;' +
        'background:rgba(120,80,220,.92);color:#fff;font:600 14px sans-serif;text-align:center;pointer-events:none';
      box.textContent = 'Scroll freely, then tap any one pet';
      document.documentElement.appendChild(box);
      // Only the final tap (click) is caught; touches and scrolling go through untouched.
      function done(e) {
        e.preventDefault(); e.stopPropagation(); if (e.stopImmediatePropagation) e.stopImmediatePropagation();
        document.removeEventListener('click', done, true);
        box.remove();
        // The game may have see-through layers on top; look at everything under the finger.
        var stack = document.elementsFromPoint ? document.elementsFromPoint(e.clientX, e.clientY) : [e.target];
        var ok = false;
        for (var i = 0; i < stack.length && !ok; i++) {
          if (stack[i] === document.body || stack[i] === document.documentElement) continue;
          ok = findCards(stack[i]);
        }
        if (!ok) { send('onSelScan', { error: 'nolist' }); return; }
        var cards = cardsNow();
        send('onSelScan', { n: cards.length, feats: cards.map(feats), on: cards.map(isOn) });
      }
      document.addEventListener('click', done, { capture: true, passive: false });
    },

    // Tick the cards at these positions (skipping ones already ticked). Only ever taps
    // pet cards, never empty space (which clears IdleArc's whole selection).
    // Tries a plain click first, then a real press-and-release, and keeps whichever works.
    apply: function (idx) {
      var cards = cardsNow();
      var todo = idx.filter(function (i) { return cards[i] && !isOn(cards[i]); });
      if (!todo.length) { send('onSelDone', { done: 0, total: 0 }); return; }
      var methods = ['click', 'press'];
      function attempt(m) {
        var first = cardsNow()[todo[0]];
        var before = first.outerHTML, beforeCls = Array.prototype.slice.call(first.classList);
        press(first, methods[m]);
        setTimeout(function () {
          var now = cardsNow()[todo[0]];
          if (!now || now.outerHTML === before) {
            if (m + 1 < methods.length) return attempt(m + 1);
            send('onSelDone', { done: 0, total: todo.length, err: 'nochange' }); return;
          }
          var added = Array.prototype.filter.call(now.classList, function (c) { return beforeCls.indexOf(c) < 0; });
          if (added.length) onMark = added;
          var how = methods[m], k = 1, count = 1;
          (function next() {
            if (k >= todo.length) { send('onSelDone', { done: count, total: todo.length }); return; }
            var c = cardsNow()[todo[k++]];
            if (c && !isOn(c)) { press(c, how); count++; }
            requestAnimationFrame(next);   // one per frame so the game's UI keeps up
          })();
        }, 350);
      }
      attempt(0);
    }
  };
})();
