// Performance throttle for the Flutter game. Runs before the game loads.
// Caps how often it redraws and how many pixels it renders, to cut CPU/GPU load.
// It only touches rendering — input handling and game logic are untouched, so
// responsiveness is the same or better (the device isn't saturated).
(function () {
  if (window.__ialPerf) return;
  window.__ialPerf = true;

  var FPS = __FPS__;        // frames per second cap
  var SCALE = __SCALE__;    // 0..1 render-resolution scale

  // 1) Lower the render resolution: Flutter sizes its canvas from devicePixelRatio.
  if (SCALE > 0 && SCALE < 1) {
    try {
      var real = window.devicePixelRatio || 1;
      var capped = Math.max(0.5, real * SCALE);
      Object.defineProperty(window, 'devicePixelRatio', { configurable: true, get: function () { return capped; } });
    } catch (e) {}
  }

  // 2) Cap the frame rate by coalescing requestAnimationFrame callbacks.
  if (FPS > 0 && FPS < 60) {
    var minGap = 1000 / FPS;
    var rAF = window.requestAnimationFrame.bind(window);
    var last = 0, queued = [], scheduled = false;
    function flush(ts) {
      scheduled = false;
      last = ts;
      var cbs = queued; queued = [];
      for (var i = 0; i < cbs.length; i++) { try { cbs[i](ts); } catch (e) {} }
    }
    window.requestAnimationFrame = function (cb) {
      queued.push(cb);
      if (!scheduled) {
        scheduled = true;
        var now = (performance && performance.now) ? performance.now() : Date.now();
        var wait = Math.max(0, minGap - (now - last));
        setTimeout(function () { rAF(flush); }, wait);
      }
      return queued.length;
    };
  }
})();
