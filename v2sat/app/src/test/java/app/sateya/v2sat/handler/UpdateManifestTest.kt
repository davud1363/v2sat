package app.sateya.v2sat.handler

import app.sateya.v2sat.dto.UpdateManifest
import com.google.gson.Gson
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class UpdateManifestTest {
    @Test
    fun parsesManifest() {
        val json = """{"version":"1.0.1","notes":"Fixes","downloads":{"arm64-v8a":"https://x/a.apk","universal":"https://x/u.apk"}}"""
        val m = Gson().fromJson(json, UpdateManifest::class.java)
        assertEquals("1.0.1", m.version)
        assertEquals("Fixes", m.notes)
        assertEquals("https://x/a.apk", m.downloads?.get("arm64-v8a"))
    }

    @Test
    fun missingFieldsDoNotCrash() {
        val m = Gson().fromJson("{}", UpdateManifest::class.java)
        assertEquals("", m.version)
    }
}
