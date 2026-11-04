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

  // Quick actions: remember the headers the game itself uses for its API calls (auth token,
  // CSRF and so on) so a re-sent action looks like the game's own. Kept in memory only.
  function isApi(u) { return /\/api\//.test(String(u)); }
  function isGear(u) { return /\/api\/(items-page|gear\/preset)/.test(String(u)); }
  function isDash(u) { return /\/api\/dashboard/.test(String(u)); }
  function slimStats(d) {
    try {
      var bd = d.attackDamageBreakdown || {};
      var ad = d.attackDamage || {};
      return {
        ad: [ad.min, ad.max], def: d.defense, retal: d.retaliation, gs: d.gear_score,
        crit: d.criticalStrikeChance, critDmg: d.criticalDamage, dh: d.doubleHitChance, dd: d.doubleDamageChance,
        bd: { baseMin: bd.baseMin, baseMax: bd.baseMax, addSum: bd.additivePctSum, addMult: bd.additiveMultiplier,
              multProd: bd.multiplicativeProduct, finalMin: bd.finalMin, finalMax: bd.finalMax, postFlat: bd.postBaseFlat,
              additive: bd.additive, multiplicative: bd.multiplicative }
      };
    } catch (e) { return null; }
  }
  function sendGear(status, url, text) {
    if (isDash(url)) { try { var s = slimStats(JSON.parse(text)); if (s) repFull('gear-stats', status, url, JSON.stringify(s)); } catch (e) {} }
    else repFull('gear', status, url, text);
  }
  function grabHeaders(h) {
    var o = {};
    try {
      if (!h) return o;
      if (typeof Headers !== 'undefined' && h instanceof Headers) h.forEach(function (v, k) { o[k] = v; });
      else if (Array.isArray(h)) h.forEach(function (p) { o[p[0]] = p[1]; });
      else for (var k in h) if (Object.prototype.hasOwnProperty.call(h, k)) o[k] = h[k];
    } catch (e) {}
    delete o['content-length']; delete o['Content-Length'];
    return o;
  }
  function keepHeaders(u, o) {
    try { if (isApi(u) && Object.keys(o).length) window.__ialHdr = o; } catch (e) {}
  }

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
        keepHeaders(url, grabHeaders((init && init.headers) || (input && input.headers)));
      } catch (e) {}
      var p = origFetch.apply(this, arguments);
      var wantGear = window.__ialGear && (isGear(url) || isDash(url));
      if (window.__ialCapture || wantGear) {
        try {
          p.then(function (resp) {
            if (window.__ialCapture && !textual(resp.headers && resp.headers.get('content-type'), url)) {
              rep('http-in', String(resp.status), url, '[binary skipped]');
              if (!wantGear) return;
            }
            try { resp.clone().text().then(function (t) {
              if (window.__ialCapture) repFull('http-in', String(resp.status), url, t);
              if (wantGear) sendGear(String(resp.status), url, t);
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
      keepHeaders(this.__ialU, grabHeaders(this.__ialH));
      if (window.__ialCapture || (window.__ialGear && (isGear(this.__ialU) || isDash(this.__ialU)))) {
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
              if (window.__ialGear && (isGear(self.__ialU) || isDash(self.__ialU)) && textok) sendGear(String(self.status), self.__ialU, body);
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
