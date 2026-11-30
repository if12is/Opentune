package com.opentune.data.addons

import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstPartyAddonAuthTest {
    @Test fun onlyExactOfficialOriginNeedsProof() {
        val origin = FirstPartyAddonAuth.ORIGIN
        assertTrue(FirstPartyAddonAuth.protects("$origin/monochrome/search?q=hello".toHttpUrl()))
        assertTrue(FirstPartyAddonAuth.protects("$origin/archive/stream/recording".toHttpUrl()))
        for (url in listOf(
            "$origin/monochrome/manifest.json", "$origin/archive/health", "$origin/",
            "https://public-addon.example/search?q=OpenTune",
            "https://public-addon.example/auth/web/info",
            "https://losslessbridge.de.deplexo.com/stream/123",
            "https://bluebit.jucepe0929.workers.dev/search?q=test",
            "$origin.evil.example/search", "$origin:8443/search",
            origin.replace("https://", "http://") + "/search",
            "https://public-addon.example/redirect?to=$origin/monochrome/search"
        )) assertFalse(url, FirstPartyAddonAuth.protects(url.toHttpUrl()))
        // No Context, AndroidKeyStore, network or token setup is needed for public sources.
    }

    @Test fun onlyTheForkServerNeedsProof() {
        assertTrue(FirstPartyAddonAuth.protects("https://opentune-arabic-lossless.if12is.workers.dev/archive/stream/x".toHttpUrl()))
        assertTrue(FirstPartyAddonAuth.protects("https://opentune-arabic-lossless.if12is.workers.dev/netease/search?q=hello".toHttpUrl()))
        assertFalse(FirstPartyAddonAuth.protects("https://opentune-arabic-lossless.if12is.workers.dev/netease/manifest.json".toHttpUrl()))
        assertFalse(FirstPartyAddonAuth.protects("https://opentune-lossless-addon.create-a-new-site-with-sites.workers.dev/archive/stream/x".toHttpUrl()))
        assertFalse(FirstPartyAddonAuth.protects("https://other.if12is.workers.dev/archive/stream/x".toHttpUrl()))
    }

    @Test fun builtInOfficialSourcesLiveOnTheForkServer() {
        val sources = CommunityAddons.officialCatalog().getJSONArray("sources")
        assertTrue(sources.length() > 0)
        for (i in 0 until sources.length()) {
            val url = sources.getJSONObject(i).getString("url")
            assertTrue(url, url.startsWith(FirstPartyAddonAuth.ORIGIN + "/"))
            assertTrue(url, AddonProtocol.normalize(url).startsWith(FirstPartyAddonAuth.ORIGIN + "/"))
        }
    }
}
