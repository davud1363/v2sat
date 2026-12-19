package app.sateya.v2sat

import app.sateya.v2sat.dto.entities.RulesetItem
import com.google.gson.Gson
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/** The default routing of v2sat: Iranian traffic goes direct, ads are blocked, the rest is proxied. */
class IranRoutingPresetTest {
    private val rules: List<RulesetItem> by lazy {
        val file = File("src/main/assets/custom_routing_white_iran")
        Gson().fromJson(file.readText(), Array<RulesetItem>::class.java).toList()
    }

    @Test
    fun presetParses() {
        assertTrue(rules.isNotEmpty())
    }

    @Test
    fun iranIpsAndDomainsGoDirect() {
        val direct = rules.filter { it.outboundTag == "direct" }
        assertTrue(direct.any { it.ip?.contains("geoip:ir") == true })
        assertTrue(direct.any { it.domain?.contains("geosite:category-ir") == true })
        assertTrue(direct.any { it.domain?.contains("domain:ir") == true })
        assertTrue(direct.any { it.ip?.contains("geoip:private") == true })
    }

    @Test
    fun adsAndQuicAreBlocked() {
        val blocked = rules.filter { it.outboundTag == "block" }
        assertTrue(blocked.any { it.domain?.contains("geosite:ads") == true })
        assertTrue(blocked.any { it.port == "443" && it.network == "udp" })
    }

    @Test
    fun blockingComesBeforeDirect() {
        val firstDirect = rules.indexOfFirst { it.outboundTag == "direct" }
        val adsBlock = rules.indexOfFirst { it.domain?.contains("geosite:ads") == true }
        assertTrue(adsBlock in 0 until firstDirect)
    }

    @Test
    fun noRuleSendsEverythingElseSomewhereUnexpected() {
        // Anything not matched falls through to the proxy; the preset must not contain a catch-all.
        assertEquals(0, rules.count { it.outboundTag == "proxy" && it.domain == null && it.ip == null && it.port == null })
    }
}
