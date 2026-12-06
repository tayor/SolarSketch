package app.solarsketch.android

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SolarSketch", appName)
  }

  @Test
  fun `csv import validates rows and normalizes positive voc coeff`() {
    val csv = """
      manufacturer,model,ratedWatts,voc,vocTempCoeffPctPerC
      TestBrand,400W Panel,400,37.2,0.28
      BadBrand,InvalidPanel,-10,37.2,-0.30
    """.trimIndent()
    val preview = app.solarsketch.android.solarsketch.io.EquipmentIoCodec.parseCsvImport(
      csv,
      app.solarsketch.android.solarsketch.io.EquipmentCatalogType.PANELS
    )
    assertEquals(1, preview.panels.size)
    assertEquals(-0.28, preview.panels.first().vocTempCoeffPctPerC, 0.001)
    assertEquals(1, preview.errorCount)
    assertEquals(1, preview.warningCount)
  }
}
