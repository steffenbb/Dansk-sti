package com.example

import com.example.util.DanskStiDhmContourTileSource
import com.example.util.DanskStiDhmHillshadeTileSource
import com.example.util.DanskStiLuftfotoTileSource
import com.example.util.DanskStiTileSource
import com.example.util.DanskStiTileSourceHelper
import com.example.util.DatafordelerEndpoints
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.osmdroid.util.MapTileIndex
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Since Dataforsyningen's platform move (30 Nov 2026) Skærmkort, ortofoto and DHM come from
 * Datafordeleren (wms.datafordeler.dk) with the key as `apikey=`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DanskStiApp::class)
class DatafordelerMapsTest {

    private val tile = MapTileIndex.getTileIndex(13, 4370, 2560)

    // The capabilities lookup updates the shared layer choice; restore it so later tests see the defaults
    @org.junit.After
    fun restoreSelectedLayers() {
        DanskStiTileSourceHelper.parseDhmCapabilitiesXml(DHM_CAPS)
    }

    @Test
    fun allFourMapSources_useDatafordeleren_withApikey() {
        val urls = mapOf(
            DatafordelerEndpoints.SKAERMKORT to DanskStiTileSource("k1").getTileURLString(tile),
            DatafordelerEndpoints.ORTOFOTO_FORAAR to DanskStiLuftfotoTileSource("k1").getTileURLString(tile),
            DatafordelerEndpoints.DHM to DanskStiDhmHillshadeTileSource("k1").getTileURLString(tile),
            "${DatafordelerEndpoints.DHM}#contours" to DanskStiDhmContourTileSource("k1").getTileURLString(tile)
        )
        for ((endpoint, url) in urls) {
            assertTrue(url, url.startsWith(endpoint.substringBefore('#') + "?SERVICE=WMS"))
            assertTrue(url, url.endsWith("&apikey=k1"))
            assertFalse(url, url.contains("token="))
            assertTrue(url, url.contains("SRS=EPSG:3857") && url.contains("WIDTH=256&HEIGHT=256"))
        }
        assertTrue(urls.getValue(DatafordelerEndpoints.SKAERMKORT).contains("LAYERS=dtk_skaermkort&"))
        assertTrue(urls.getValue(DatafordelerEndpoints.ORTOFOTO_FORAAR).contains("LAYERS=orto_foraar&"))
        assertTrue(urls.getValue(DatafordelerEndpoints.DHM).contains("LAYERS=dhm_terraen_skyggekort&") && urls.getValue(DatafordelerEndpoints.DHM).contains("TRANSPARENT=TRUE"))
        assertTrue(urls.getValue("${DatafordelerEndpoints.DHM}#contours").contains("LAYERS=dhm_kurve_traditionel&"))
        assertEquals("https://wms.datafordeler.dk/DKskaermkort/topo_skaermkort/1.0.0/wms", DatafordelerEndpoints.SKAERMKORT)
        assertEquals("https://wms.datafordeler.dk/GeoDanmarkOrto/orto_foraar/1.0.0/WMS", DatafordelerEndpoints.ORTOFOTO_FORAAR)
        assertEquals("https://wms.datafordeler.dk/DHMNedboer/dhm/1.0.0/wms", DatafordelerEndpoints.DHM)
    }

    @Test
    fun tileSourceNames_areUnchanged_soSavedOfflineMapsStillLoad() {
        assertEquals("DanskSti_Skaermkort", DanskStiTileSource("k").name())
        assertEquals("DanskSti_Luftfoto", DanskStiLuftfotoTileSource("k").name())
        assertEquals("DanskSti_DHM_Hillshade", DanskStiDhmHillshadeTileSource("k").name())
        assertEquals("DanskSti_DHM_Contours", DanskStiDhmContourTileSource("k").name())
    }

    /** A fake server that answers with [codes] in turn (200 carries a minimal DHM capabilities document). */
    private fun fakeClient(vararg codes: Int, requested: MutableList<String>): OkHttpClient {
        var i = 0
        return OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
            requested += chain.request().url.toString()
            val code = codes[minOf(i++, codes.size - 1)]
            val body = if (code == 200) DHM_CAPS else "{\"status\":$code}"
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("x")
                .body(body.toResponseBody("text/xml".toMediaType())).build()
        }).build()
    }

    @Test
    fun capabilities_retryWhileANewKeyIsStillSpreading() = runBlocking {
        val requested = mutableListOf<String>()
        val caps = DanskStiTileSourceHelper.fetchDhmCapabilities(apiKey = "k2", client = fakeClient(401, 401, 200, requested = requested))
        assertNotNull(caps)
        assertEquals("dhm_terraen_skyggekort", caps!!.hillshadeLayerName)
        assertEquals(3, requested.size)
        assertTrue(requested.all { it.startsWith("${DatafordelerEndpoints.DHM}?SERVICE=WMS&REQUEST=GetCapabilities") && it.endsWith("apikey=k2") })
    }

    @Test
    fun capabilities_giveUpAfterThreeRefusals_andDoNotRetryOtherErrors() = runBlocking {
        val refused = mutableListOf<String>()
        assertNull(DanskStiTileSourceHelper.fetchDhmCapabilities(apiKey = "k3", client = fakeClient(401, requested = refused)))
        assertEquals(3, refused.size)
        val missing = mutableListOf<String>()
        assertNull(DanskStiTileSourceHelper.fetchSkaermkortCapabilities(apiKey = "k3", client = fakeClient(404, requested = missing)))
        assertEquals(1, missing.size)
    }

    @Test
    fun tileSizeEstimate_doesNotProbeWithoutAKey_andIgnoresErrorBodies() = runBlocking {
        DanskStiTileSourceHelper.hasValidKeyOverrideForTests = false
        try {
            val started = System.currentTimeMillis()
            val size = com.example.util.OfflineDownloadManager.measureAverageTileSize((1..50).map { MapTileIndex.getTileIndex(13, 4370 + it, 2560) })
            assertEquals(10480L, size)
            assertTrue("no network probing without a key", System.currentTimeMillis() - started < 1000)
        } finally {
            DanskStiTileSourceHelper.hasValidKeyOverrideForTests = null
        }
        val main = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
        val manager = main.resolve("java/com/example/util/OfflineDownloadManager.kt").readText()
        assertTrue(manager.contains("if (conn.responseCode != 200) continue"))
        assertEquals(6, com.example.util.OfflineDownloadManager.MEASURE_SAMPLE_TILES)
    }

    @Test
    fun noOldDataforsyningenAddressesLeft_andTheNewKeyIsDocumented() {
        val main = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
        val source = main.resolve("java/com/example/util/DanskStiTileSource.kt").readText()
        assertFalse(source.contains("https://api.dataforsyningen.dk/"))
        assertFalse(source.contains("&token="))
        assertTrue(source.contains("BuildConfig.DATAFORDELER_API_KEY"))
        val envExample = listOf(File(".env.example"), File("../.env.example")).first { it.exists() }.readText()
        assertTrue(envExample.contains("DATAFORDELER_API_KEY=DEFAULT_KEY"))
    }

    private companion object {
        /** A minimal DHM capabilities document in the shape Datafordeleren returns. */
        const val DHM_CAPS =
            "<WMS_Capabilities><Capability><Request><GetMap><Format>image/png</Format><Format>image/jpeg</Format></GetMap></Request>" +
                "<Layer><Name>dhm</Name><SRS>EPSG:3857</SRS><CRS>EPSG:3857</CRS><Layer><Name>dhm_terraen_skyggekort</Name></Layer>" +
                "<Layer><Name>dhm_kurve_traditionel</Name></Layer></Layer></Capability></WMS_Capabilities>"
    }
}
