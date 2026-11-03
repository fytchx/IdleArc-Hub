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
  function abs(u) { try { return new URL(u, location.href).href; } catch (e) { return String(u); } }
  function rep(kind, method, url, body) {
    try {
      if (window.IALBridge) window.IALBridge.onReq(kind, String(method || 'GET').toUpperCase(), abs(url), snip(body));
    } catch (e) {}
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
      } catch (e) {}
      var p = origFetch.apply(this, arguments);
      if (window.__ialCapture) {
        try {
          p.then(function (resp) {
            try { resp.clone().text().then(function (t) { rep('http-in', String(resp.status), url, t); }).catch(function () {}); } catch (e) {}
          }).catch(function () {});
        } catch (e) {}
      }
      return p;
    };
  }

  if (window.XMLHttpRequest) {
    var open = XMLHttpRequest.prototype.open, send = XMLHttpRequest.prototype.send;
    XMLHttpRequest.prototype.open = function (m, u) { this.__ialM = m; this.__ialU = u; return open.apply(this, arguments); };
    XMLHttpRequest.prototype.send = function (b) {
      rep('xhr', this.__ialM, this.__ialU, b);
      if (window.__ialCapture) {
        var self = this;
        try {
          self.addEventListener('load', function () {
            try { rep('http-in', String(self.status), self.__ialU, self.responseText || ''); } catch (e) {}
          });
        } catch (e) {}
      }
      return send.apply(this, arguments);
    };
  }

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
          if (window.__ialIn) rep('ws-in', 'RECV', ws.url, ev.data);
        });
      } catch (e) {}
      return ws;
    };
    Wrapped.prototype = Orig.prototype;
    Wrapped.CONNECTING = 0; Wrapped.OPEN = 1; Wrapped.CLOSING = 2; Wrapped.CLOSED = 3;
    window.WebSocket = Wrapped;
  }
})();
