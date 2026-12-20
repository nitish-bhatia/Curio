package com.example.browser

/**
 * Lightweight JavaScript observer that counts short videos watched across
 * TikTok, Instagram Reels, YouTube Shorts, Facebook Reels/Watch, and other
 * vertical/short HTML5 video feeds, calling window.CurioVideoBridge.onShortVideoWatched().
 */
object ShortVideoTracker {
    const val JS_BRIDGE_NAME = "CurioVideoBridge"

    val TRACKER_JS: String = """
        (function() {
          if (window.__curioShortVideoTrackerInstalled) return;
          window.__curioShortVideoTrackerInstalled = true;

          var lastId = '';
          var lastReportedAt = 0;
          var seenIds = new Set();
          var seenElements = typeof WeakMap !== 'undefined' ? new WeakMap() : null;
          var elementSeq = 0;

          function isShortVideoUrl(u) {
            if (!u) return false;
            var lower = u.toLowerCase();
            return lower.indexOf('tiktok.com') !== -1 ||
              lower.indexOf('/reel/') !== -1 ||
              lower.indexOf('/reels') !== -1 ||
              lower.indexOf('/shorts/') !== -1 ||
              lower.indexOf('/short/') !== -1 ||
              lower.indexOf('facebook.com/watch') !== -1 ||
              lower.indexOf('fb.watch') !== -1 ||
              lower.indexOf('snapchat.com/spotlight') !== -1 ||
              lower.indexOf('youtube.com/shorts') !== -1 ||
              lower.indexOf('m.youtube.com/shorts') !== -1;
          }

          function extractCanonicalVideoId(href, videoEl) {
            if (href) {
              var shortsMatch = href.match(/\/shorts\/([A-Za-z0-9_-]{5,})/i);
              if (shortsMatch) return 'yt:' + shortsMatch[1];

              var reelMatch = href.match(/\/reels?\/([A-Za-z0-9_-]{5,})/i);
              if (reelMatch) return 'reel:' + reelMatch[1];

              var videoMatch = href.match(/\/video\/([A-Za-z0-9_-]{5,})/i);
              if (videoMatch) return 'vid:' + videoMatch[1];

              var watchMatch = href.match(/[?&]v=([A-Za-z0-9_-]{5,})/i);
              if (watchMatch && isShortVideoUrl(href)) return 'watch:' + watchMatch[1];

              var spotlightMatch = href.match(/\/spotlight\/([A-Za-z0-9_-]{5,})/i);
              if (spotlightMatch) return 'snap:' + spotlightMatch[1];
            }

            if (videoEl) {
              // Ignore rotating blob:/MSE URLs by pinning a stable ID per element/poster/non-blob path
              var poster = videoEl.getAttribute && (videoEl.getAttribute('poster') || '');
              if (poster) {
                return 'poster:' + poster.split('?')[0].slice(-96);
              }
              var src = videoEl.currentSrc || videoEl.src || '';
              if (src && src.indexOf('blob:') !== 0 && src.indexOf('data:') !== 0) {
                return 'src:' + src.split('?')[0].slice(-96);
              }
              if (seenElements) {
                var assigned = seenElements.get(videoEl);
                if (!assigned) {
                  elementSeq += 1;
                  assigned = 'el:' + elementSeq + '|' + (href ? href.split('#')[0].split('?')[0] : '');
                  seenElements.set(videoEl, assigned);
                }
                return assigned;
              }
            }
            return '';
          }

          function report(videoId) {
            var now = Date.now();
            if (!videoId || videoId === lastId || seenIds.has(videoId)) return;
            if (now - lastReportedAt < 3000) return;
            lastId = videoId;
            lastReportedAt = now;
            seenIds.add(videoId);
            if (seenIds.size > 300) {
              var first = seenIds.values().next().value;
              seenIds.delete(first);
            }
            try {
              if (window.CurioVideoBridge && window.CurioVideoBridge.onShortVideoWatched) {
                window.CurioVideoBridge.onShortVideoWatched(String(location.href || ''));
              }
            } catch (e) {}
          }

          function checkActiveVideos() {
            try {
              var href = String(location.href || '');
              var shortFeed = isShortVideoUrl(href);
              var urlHasSpecificId = /\/(shorts|reel|reels|video|spotlight)\/[A-Za-z0-9_-]{5,}/i.test(href);
              var videos = document.querySelectorAll('video');
              var best = null;
              var bestArea = 0;
              var vw = window.innerWidth || 360;
              var vh = window.innerHeight || 640;

              for (var i = 0; i < videos.length; i++) {
                var v = videos[i];
                var r = v.getBoundingClientRect();
                if (r.width < 120 || r.height < 120) continue;
                var visibleW = Math.max(0, Math.min(r.right, vw) - Math.max(r.left, 0));
                var visibleH = Math.max(0, Math.min(r.bottom, vh) - Math.max(r.top, 0));
                var area = visibleW * visibleH;
                if (area <= 0) continue;
                var playing = !v.paused && !v.ended && v.readyState >= 2;
                var ratio = r.height / Math.max(1, r.width);
                var isShortShape = ratio >= 1.15 || (v.duration && isFinite(v.duration) && v.duration <= 180);
                if (playing && (shortFeed || isShortShape) && area > bestArea) {
                  bestArea = area;
                  best = v;
                }
              }

              if (best && bestArea > (vw * vh * 0.25)) {
                var id = extractCanonicalVideoId(href, best);
                if (id) report(id);
              } else if (shortFeed && urlHasSpecificId) {
                var urlId = extractCanonicalVideoId(href, null);
                if (urlId) report(urlId);
              }
            } catch (e) {}
          }

          // Hook SPA navigation used by TikTok, Instagram Reels, YouTube Shorts, Facebook Reels
          var origPush = history.pushState;
          history.pushState = function() {
            var res = origPush.apply(this, arguments);
            setTimeout(checkActiveVideos, 700);
            return res;
          };
          var origReplace = history.replaceState;
          history.replaceState = function() {
            var res = origReplace.apply(this, arguments);
            setTimeout(checkActiveVideos, 700);
            return res;
          };
          window.addEventListener('popstate', function() { setTimeout(checkActiveVideos, 700); });
          window.addEventListener('touchend', function() { setTimeout(checkActiveVideos, 750); }, { passive: true });
          document.addEventListener('play', function(ev) {
            if (ev && ev.target && ev.target.tagName === 'VIDEO') {
              setTimeout(checkActiveVideos, 500);
            }
          }, true);

          setInterval(checkActiveVideos, 2200);
          setTimeout(checkActiveVideos, 1500);
        })();
    """.trimIndent()

    /**
     * Rewrites common mobile subdomains (m.facebook.com, m.youtube.com, etc.) to desktop
     * hostnames when Desktop Mode is turned on.
     */
    fun toDesktopUrlIfMobile(url: String): String {
        if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) return url
        return runCatching {
            val uri = android.net.Uri.parse(url)
            val host = uri.host ?: return url
            val lower = host.lowercase()
            val desktopHost = when {
                lower.startsWith("m.") && lower != "m.me" -> "www." + host.substring(2)
                lower.startsWith("mobile.") -> "www." + host.substring(7)
                else -> return url
            }
            uri.buildUpon().authority(desktopHost).build().toString()
        }.getOrDefault(url)
    }
}
