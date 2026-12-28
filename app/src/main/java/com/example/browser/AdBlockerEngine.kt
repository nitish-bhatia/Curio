package com.example.browser

import android.net.Uri
import android.webkit.WebResourceResponse
import com.example.data.local.AdBlockRuleEntity
import java.io.ByteArrayInputStream
import java.util.concurrent.CopyOnWriteArraySet

enum class BlockVerdict {
    ALLOW,
    AD,
    TRACKER
}

class AdBlockerEngine {
    private val adDomains = hashSetOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "googletagservices.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "tpc.googlesyndication.com",
        "adnxs.com",
        "adsrvr.org",
        "advertising.com",
        "amazon-adsystem.com",
        "aaxads.com",
        "criteo.com",
        "criteo.net",
        "taboola.com",
        "outbrain.com",
        "mgid.com",
        "revcontent.com",
        "zergnet.com",
        "rubiconproject.com",
        "pubmatic.com",
        "openx.net",
        "casalemedia.com",
        "indexww.com",
        "smartadserver.com",
        "yieldmo.com",
        "sharethrough.com",
        "teads.tv",
        "triplelift.com",
        "media.net",
        "contextweb.com",
        "33across.com",
        "sovrn.com",
        "lijit.com",
        "adcolony.com",
        "unityads.unity3d.com",
        "applovin.com",
        "vungle.com",
        "inmobi.com",
        "mopub.com",
        "ironsrc.com",
        "chartboost.com",
        "admob.com",
        "propellerads.com",
        "popads.net",
        "popcash.net",
        "adsterra.com",
        "exoclick.com",
        "juicyads.com",
        "trafficjunky.net",
        "bidswitch.net",
        "bidvertiser.com",
        "buysellads.com",
        "carbonads.net",
        "serving-sys.com",
        "zedo.com",
        "adroll.com",
        "flashtalking.com",
        "moatads.com",
        "iasds01.com",
        "doubleverify.com",
        "gumgum.com",
        "kargo.com",
        "nativery.com",
        "spotxchange.com",
        "springserve.com",
        "adform.net",
        "2mdn.net",
        "adtech.de",
        "advertising.yahoo.com",
        "ads.yahoo.com",
        "ads.twitter.com",
        "ads-api.twitter.com",
        "ads.linkedin.com",
        "ads.tiktok.com",
        "ads.reddit.com",
        "ad.doubleclick.net",
        "securepubads.g.doubleclick.net",
        "pagead.l.google.com",
        "afs.googlesyndication.com",
        "an.facebook.com",
        "tr.snapchat.com",
        "ads.pinterest.com",
        "d.adroll.com",
        "cdn.taboola.com",
        "widgets.outbrain.com",
        "static.criteo.net"
    )

    private val trackerDomains = hashSetOf(
        "google-analytics.com",
        "ssl.google-analytics.com",
        "www.google-analytics.com",
        "googletagmanager.com",
        "analytics.google.com",
        "connect.facebook.net",
        "pixel.facebook.com",
        "graph.facebook.com",
        "bat.bing.com",
        "scorecardresearch.com",
        "quantserve.com",
        "quantcount.com",
        "hotjar.com",
        "static.hotjar.com",
        "fullstory.com",
        "mouseflow.com",
        "crazyegg.com",
        "clarity.ms",
        "mixpanel.com",
        "api.mixpanel.com",
        "segment.io",
        "cdn.segment.com",
        "api.segment.io",
        "amplitude.com",
        "api.amplitude.com",
        "heapanalytics.com",
        "newrelic.com",
        "js-agent.newrelic.com",
        "bam.nr-data.net",
        "chartbeat.com",
        "chartbeat.net",
        "parsely.com",
        "omtrdc.net",
        "demdex.net",
        "everesttech.net",
        "bluekai.com",
        "krxd.net",
        "lotame.com",
        "crwdcntrl.net",
        "exelator.com",
        "eyeota.net",
        "tapad.com",
        "rlcdn.com",
        "pippio.com",
        "liadm.com",
        "branch.io",
        "appsflyer.com",
        "adjust.com",
        "kochava.com",
        "singular.net",
        "sentry.io",
        "bugsnag.com",
        "logrocket.com",
        "intercom.io",
        "stats.wp.com",
        "pixel.wp.com",
        "sb.scorecardresearch.com",
        "mc.yandex.ru",
        "analytics.tiktok.com",
        "ct.pinterest.com",
        "px.ads.linkedin.com",
        "snap.licdn.com",
        "analytics.twitter.com",
        "t.co/i/adsct",
        "log.optimizely.com",
        "cdn.mxpnl.com",
        "cdn.heapanalytics.com",
        "dsum-sec.casalemedia.com",
        "sync.mathtag.com",
        "colossusssp.com",
        "tags.tiqcdn.com",
        "geolocation.onetrust.com",
        "cdn.cookielaw.org"
    )

    private val adPathHints = listOf(
        "/pagead/",
        "/adservice/",
        "/doubleclick/",
        "/banner_ad",
        "/banner-ad",
        "/ads/show",
        "/ad_server",
        "/popunder",
        "/prebid",
        "/gpt/pubads",
        "/adsbygoogle.js"
    )

    private val trackerPathHints = listOf(
        "/collect?v=",
        "/gtag/js",
        "/analytics.js",
        "/fbevents.js",
        "/pixel.gif",
        "/telemetry/",
        "/beacon.js"
    )

    @Volatile
    private var customBlockPatterns: List<String> = emptyList()

    @Volatile
    private var customAllowPatterns: List<String> = emptyList()

    private val sessionPausedHosts = CopyOnWriteArraySet<String>()

    fun updateCustomRules(rules: List<AdBlockRuleEntity>) {
        customBlockPatterns = rules.filter { it.enabled && !it.isAllowList }.map { it.pattern.lowercase() }
        customAllowPatterns = rules.filter { it.enabled && it.isAllowList }.map { it.pattern.lowercase() }
    }

    fun setHostPaused(host: String, paused: Boolean) {
        val normalized = normalizeHost(host)
        if (normalized.isBlank()) return
        if (paused) sessionPausedHosts.add(normalized) else sessionPausedHosts.remove(normalized)
    }

    fun isHostPaused(host: String?): Boolean {
        val normalized = normalizeHost(host)
        if (normalized.isBlank()) return false
        return sessionPausedHosts.any { normalized == it || normalized.endsWith(".$it") } ||
            customAllowPatterns.any { normalized == it || normalized.endsWith(".$it") }
    }

    fun evaluate(
        requestUrl: String,
        pageHost: String?,
        adBlockEnabled: Boolean,
        trackerBlockEnabled: Boolean
    ): BlockVerdict {
        if (!adBlockEnabled && !trackerBlockEnabled) return BlockVerdict.ALLOW
        if (isHostPaused(pageHost)) return BlockVerdict.ALLOW

        val uri = runCatching { Uri.parse(requestUrl) }.getOrNull() ?: return BlockVerdict.ALLOW
        val host = uri.host?.lowercase() ?: return BlockVerdict.ALLOW
        val normalizedPage = normalizeHost(pageHost)

        // Never block top-level same-origin HTML/CSS/JS by domain heuristic alone
        if (normalizedPage.isNotBlank() && (host == normalizedPage || host.endsWith(".$normalizedPage"))) {
            val lowerPath = requestUrl.lowercase()
            if (adBlockEnabled && adPathHints.any { lowerPath.contains(it) }) return BlockVerdict.AD
            return BlockVerdict.ALLOW
        }

        if (customAllowPatterns.any { matchesDomainOrSubstring(host, requestUrl.lowercase(), it) }) {
            return BlockVerdict.ALLOW
        }

        val lowerUrl = requestUrl.lowercase()
        if (adBlockEnabled && customBlockPatterns.any { matchesDomainOrSubstring(host, lowerUrl, it) }) {
            return BlockVerdict.AD
        }

        if (adBlockEnabled && (matchesSet(host, adDomains) || adPathHints.any { lowerUrl.contains(it) })) {
            return BlockVerdict.AD
        }

        if (trackerBlockEnabled && (matchesSet(host, trackerDomains) || trackerPathHints.any { lowerUrl.contains(it) })) {
            return BlockVerdict.TRACKER
        }

        return BlockVerdict.ALLOW
    }

    fun emptyBlockedResponse(): WebResourceResponse =
        WebResourceResponse("text/plain", "UTF-8", 204, "Blocked by NetWave Shield", emptyMap(), ByteArrayInputStream(ByteArray(0)))

    private fun matchesSet(host: String, domainSet: Set<String>): Boolean {
        var current = host
        while (true) {
            if (current in domainSet) return true
            val dot = current.indexOf('.')
            if (dot <= 0 || dot == current.lastIndex) break
            current = current.substring(dot + 1)
        }
        return false
    }

    private fun matchesDomainOrSubstring(host: String, lowerUrl: String, pattern: String): Boolean {
        val clean = pattern.trim().removePrefix("||").removeSuffix("^").lowercase()
        if (clean.isEmpty()) return false
        return host == clean || host.endsWith(".$clean") || lowerUrl.contains(clean)
    }

    private fun normalizeHost(host: String?): String =
        host?.lowercase()?.removePrefix("www.")?.trim().orEmpty()

    companion object {
        val COSMETIC_BLOCK_JS: String = """
            (function() {
              if (document.getElementById('netwave-cosmetic-shield')) return;
              var style = document.createElement('style');
              style.id = 'netwave-cosmetic-shield';
              style.textContent = [
                'ins.adsbygoogle',
                '[id^="google_ads_"]',
                '[id^="div-gpt-ad"]',
                '.adsbygoogle',
                '.ad-container',
                '.ad-banner',
                '.ad-wrapper',
                '.ad-slot',
                '.advertisement',
                '.sponsored-ad',
                'iframe[src*="doubleclick.net"]',
                'iframe[src*="googlesyndication.com"]',
                'iframe[src*="taboola.com"]',
                'iframe[src*="outbrain.com"]',
                '.taboola-widget',
                '.outbrain-widget',
                '[data-ad-slot]',
                '[data-testid="ad-slot"]'
              ].join(', ') + ' { display: none !important; visibility: hidden !important; height: 0 !important; min-height: 0 !important; }';
              (document.head || document.documentElement).appendChild(style);
            })();
        """.trimIndent()
    }
}
