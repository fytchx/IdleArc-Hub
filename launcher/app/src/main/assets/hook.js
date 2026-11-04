// Passive request watcher. Reports (kind, method, url, body snippet) to the
// launcher so it can start timers. It never changes, blocks or sends anything.
(function () {
  if (window.__ialHooked) return;
  window.__ialHooked = true;

  var dec = (typeof TextDecoder !== 'undefined') ? new TextDecoder('utf-8') : null;
  function snip(b) {
    try {
      if (b == null) return '';
      // Binary frames: decode as text and keep the readable parts (keys like "boss" survive).
      if (dec && (b instanceof ArrayBuffer || ArrayBuffer.isView(b))) {
        return dec.decode(b instanceof ArrayBuffer ? new Uint8Array(b.slice(0, 4000)) : b)
          .replace(/[^ -~]+/g, ' ').trim().slice(0, 4000);
      }
      if (typeof b === 'string') return b.slice(0, 4000);
      if (typeof URLSearchParams !== 'undefined' && b instanceof URLSearchParams) return b.toString().slice(0, 4000);
      if (typeof FormData !== 'undefined' && b instanceof FormData) {
        var parts = [];
        b.forEach(function (v, k) { parts.push(k + '=' + (typeof v === 'string' ? v : '[file]')); });
        return parts.join('&').slice(0, 4000);
      }
    } catch (e) {}
    return '';
  }
  // Full response text for the traffic log. Bodies are kept whole up to 512 KB so nothing
  // gets cut mid-JSON; binary responses (images, fonts, audio) are skipped entirely.
  var FULL_MAX = 512 * 1024;
  function full(t) {
    if (t == null) return '';
    t = String(t);
    return t.length > FULL_MAX ? t.slice(0, FULL_MAX) + ' [truncated at 512 KB]' : t;
  }
  function textual(ct, url) {
    ct = String(ct || '').toLowerCase();
    if (ct) return /json|text|javascript|xml|x-www-form/.test(ct);
    return !/\.(webp|png|jpe?g|gif|svg|ico|woff2?|ttf|otf|mp3|ogg|wav|m4a|mp4|wasm|bin)(\?|$)/i.test(String(url));
  }
  function abs(u) { try { return new URL(u, location.href).href; } catch (e) { return String(u); } }
  function rep(kind, method, url, body) {
    try {
      if (window.IALBridge) window.IALBridge.onReq(kind, String(method || 'GET').toUpperCase(), abs(url), snip(body));
    } catch (e) {}
  }

  function repFull(kind, method, url, text) {
    try {
      if (window.IALBridge) window.IALBridge.onReq(kind, String(method || 'GET').toUpperCase(), abs(url), full(text));
    } catch (e) {}
  }

  // Remember the headers the game itself uses for its API calls (auth token, CSRF and so on)
  // so a request we re-send looks like the game's own. Kept in memory only.
  function isApi(u) { return /\/api\//.test(String(u)); }
  function isStats(u) { return /\/api\/(dashboard|equip-item|gear\/equip|gear\/preset\/\d+\/apply)/.test(String(u)); }
  function isMight(u) { return /\/api\/raids\/status/.test(String(u)); }

  function grabHeaders(h) {
    var out = {};
    try {
      if (!h) return out;
      if (typeof Headers !== 'undefined' && h instanceof Headers) { h.forEach(function (v, k) { out[k] = v; }); }
      else if (Array.isArray(h)) { h.forEach(function (p) { if (p && p.length >= 2) out[String(p[0])] = p[1]; }); }
      else { for (var k in h) { try { out[k] = h[k]; } catch (e) {} } }
    } catch (e) {}
    return out;
  }
  function keepHeaders(url, h) {
    try {
      if (!isApi(url)) return;
      var g = grabHeaders(h), any = false;
      var store = window.__ialHdr || (window.__ialHdr = {});
      for (var k in g) { if (!/^(content-length|cookie|host)$/i.test(k)) { store[k] = g[k]; any = true; } }
      return any;
    } catch (e) {}
  }

  function statsSrc(d) { return (d && d.characterEquipStats) ? d.characterEquipStats : d; }
  function retalVal(r) { if (r == null) return null; if (typeof r === 'object') return r.expectedPerExchange != null ? r.expectedPerExchange : r.max; return r; }
  function slimStats(raw) {
    try {
      var d = statsSrc(raw); if (!d) return null;
      var ad = d.attackDamage || {};
      if (ad.min == null && ad.max == null) return null;
      return {
        ad: [ad.min, ad.max], def: d.defense, retal: retalVal(d.retaliation), gs: d.gear_score,
        crit: d.criticalStrikeChance, critDmg: d.criticalDamage, dh: d.doubleHitChance, dd: d.doubleDamageChance,
        dr: d.damageReduction, hp: d.maxHealth
      };
    } catch (e) { return null; }
  }
  function sendGear(status, url, text) {
    if (!isStats(url)) return;
    try { var s = slimStats(JSON.parse(text)); if (s) repFull('gear-stats', status, url, JSON.stringify(s)); } catch (e) {}
  }

  // Might = "expected damage in one strike", the single number that tells you your real damage.
  // It only appears in /api/raids/status, so we read it from there and also let the launcher
  // re-ask for it after an equip (below), so the on-screen readout updates without opening a menu.
  function mightOf(d) {
    try {
      var m = d && d.might; if (!m) return null;
      var s = m.valueStr != null ? String(m.valueStr) : (m.value != null ? String(m.value) : null);
      if (s == null) return null;
      return JSON.stringify({ might: s, band: (m.band != null ? m.band : 0) });
    } catch (e) { return null; }
  }
  function sendMight(text) {
    try { var s = mightOf(JSON.parse(text)); if (s) repFull('might', 'GET', '/api/raids/status', s); } catch (e) {}
  }
  // Fire a background raids/status read using the game's own headers. The response flows back
  // through the fetch hook below (isMight), which reports the Might, so there's one code path.
  window.__ialMightFetch = function () {
    try {
      var src = window.__ialHdr || {}, h = {};
      for (var k in src) { if (!/^(content-length|content-type|accept-encoding)$/i.test(k)) h[k] = src[k]; }
      window.fetch('/api/raids/status', { method: 'GET', headers: h, credentials: 'include' }).catch(function () {});
    } catch (e) {}
  };

  // Server responses are reported only while recording (__ialCapture) — that's where the
  // useful bug-hunting signal is (what the server sends back), and it's heavier, so it's gated.
  var origFetch = window.fetch;
  if (origFetch) {
    window.fetch = function (input, init) {
      var url = 'GET', method = 'GET';
      try {
        url = typeof input === 'string' ? input : (input && input.url) || String(input);
        method = (init && init.method) || (input && input.method) || 'GET';
        rep('fetch', method, url, init && init.body);
        keepHeaders(url, (init && init.headers) || (input && input.headers));
      } catch (e) {}
      var p = origFetch.apply(this, arguments);
      var wantGear = window.__ialGear && isStats(url);
      var wantMight = isMight(url);   // always on: the damage readout is the headline feature
      if (window.__ialCapture || wantGear || wantMight) {
        try {
          p.then(function (resp) {
            if (window.__ialCapture && !textual(resp.headers && resp.headers.get('content-type'), url)) {
              rep('http-in', String(resp.status), url, '[binary skipped]');
              if (!wantGear && !wantMight) return;
            }
            try { resp.clone().text().then(function (t) {
              if (window.__ialCapture) repFull('http-in', String(resp.status), url, t);
              if (wantGear) sendGear(String(resp.status), url, t);
              if (wantMight) sendMight(t);
            }).catch(function () {}); } catch (e) {}
          }).catch(function () {});
        } catch (e) {}
      }
      return p;
    };
  }

  if (window.XMLHttpRequest) {
    var open = XMLHttpRequest.prototype.open, send = XMLHttpRequest.prototype.send;
    var setH = XMLHttpRequest.prototype.setRequestHeader;
    XMLHttpRequest.prototype.open = function (m, u) { this.__ialM = m; this.__ialU = u; this.__ialH = {}; return open.apply(this, arguments); };
    XMLHttpRequest.prototype.setRequestHeader = function (k, v) {
      try { (this.__ialH || (this.__ialH = {}))[k] = v; } catch (e) {}
      return setH.apply(this, arguments);
    };
    XMLHttpRequest.prototype.send = function (b) {
      rep('xhr', this.__ialM, this.__ialU, b);
      keepHeaders(this.__ialU, this.__ialH);
      if (window.__ialCapture || (window.__ialGear && isStats(this.__ialU)) || isMight(this.__ialU)) {
        var self = this;
        try {
          self.addEventListener('load', function () {
            try {
              var ct = self.getResponseHeader && self.getResponseHeader('content-type');
              var rt = self.responseType;
              var textok = textual(ct, self.__ialU) && (!rt || rt === 'text' || rt === 'json');
              var body = textok ? (rt === 'json' ? JSON.stringify(self.response) : (self.responseText || '')) : '';
              if (window.__ialCapture) {
                if (textok) repFull('http-in', String(self.status), self.__ialU, body);
                else rep('http-in', String(self.status), self.__ialU, '[binary skipped]');
              }
              if (textok && window.__ialGear && isStats(self.__ialU)) sendGear(String(self.status), self.__ialU, body);
              if (textok && isMight(self.__ialU)) sendMight(body);
            } catch (e) {}
          });
        } catch (e) {}
      }
      return send.apply(this, arguments);
    };
  }

  // One quick action = one request, sent through the game's own fetch (so it's logged and
  // can start timers like anything else). Called by the launcher only on a key/button press.
  window.__ialReplay = function (id, method, url, body) {
    var done = function (status, text) {
      try { if (window.IALBridge && window.IALBridge.onMacro) window.IALBridge.onMacro(String(id), Number(status) || 0, String(text || '').slice(0, 400)); } catch (e) {}
    };
    try {
      method = String(method || 'POST').toUpperCase();
      var h = {};
      var src = window.__ialHdr || {};
      for (var k in src) h[k] = src[k];
      var hasCt = Object.keys(h).some(function (k) { return k.toLowerCase() === 'content-type'; });
      var init = { method: method, headers: h, credentials: 'include' };
      if (body && method !== 'GET' && method !== 'HEAD') {
        init.body = body;
        if (!hasCt) h['Content-Type'] = 'application/json';
      }
      window.fetch(url, init)
        .then(function (r) { return r.text().then(function (t) { done(r.status, t); }); })
        .catch(function (e) { done(0, e && e.message); });
    } catch (e) { done(0, e && e.message); }
  };

  if (window.WebSocket) {
    var Orig = window.WebSocket;
    var wsSend = Orig.prototype.send;
    Orig.prototype.send = function (d) { rep('ws', 'SEND', this.url, d); return wsSend.apply(this, arguments); };

    // Also watch what the server sends back (e.g. "boss defeated, +guildstone").
    // Only forwarded while the launcher asks for it (learning, or a timer uses it), to stay light.
    var Wrapped = function (url, protocols) {
      var ws = protocols === undefined ? new Orig(url) : new Orig(url, protocols);
      try {
        ws.addEventListener('message', function (ev) {
          if (!window.__ialIn) return;
          if (window.__ialCapture && typeof ev.data === 'string') repFull('ws-in', 'RECV', ws.url, ev.data);
          else rep('ws-in', 'RECV', ws.url, ev.data);
        });
      } catch (e) {}
      return ws;
    };
    Wrapped.prototype = Orig.prototype;
    Wrapped.CONNECTING = 0; Wrapped.OPEN = 1; Wrapped.CLOSING = 2; Wrapped.CLOSED = 3;
    window.WebSocket = Wrapped;
  }
})();
