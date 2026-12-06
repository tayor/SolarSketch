package app.solarsketch.android.solarsketch.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.solarsketch.android.solarsketch.core.BatteryChemistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "solarsketch_settings")

enum class AppThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT_HIGH_CONTRAST("Light (Outdoor Daylight)"),
    DARK("Dark (Workshop)"),
    AMOLED_BLACK("Pure AMOLED Black")
}

enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F")
}

enum class WeightUnit(val symbol: String) {
    KG("kg"),
    LB("lb")
}

enum class PdfPaperSize(val label: String, val widthPt: Int, val heightPt: Int) {
    A4("A4 (210 × 297 mm)", 595, 842),
    LETTER("US Letter (8.5 × 11 in)", 612, 792)
}

data class DefaultConstants(
    val peakSunHours: Double = 4.5,
    val daysOfAutonomy: Double = 2.0,
    val batteryChemistry: BatteryChemistry = BatteryChemistry.LIFEPO4,
    val maxDoD: Double = 0.80,
    val pvDerate: Double = 0.80,
    val inverterEff: Double = 0.90
)

data class AppSettings(
    val disclaimerAccepted: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT_HIGH_CONTRAST,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val currencySymbol: String = "$",
    val pdfPaperSize: PdfPaperSize = PdfPaperSize.LETTER,
    val defaults: DefaultConstants = DefaultConstants()
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val DISCLAIMER_ACCEPTED = booleanPreferencesKey("disclaimer_accepted")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val PDF_PAPER_SIZE = stringPreferencesKey("pdf_paper_size")
        val DEF_PSH = doublePreferencesKey("def_psh")
        val DEF_AUTONOMY = doublePreferencesKey("def_autonomy")
        val DEF_CHEMISTRY = stringPreferencesKey("def_chemistry")
        val DEF_DOD = doublePreferencesKey("def_dod")
        val DEF_PV_DERATE = doublePreferencesKey("def_pv_derate")
        val DEF_INV_EFF = doublePreferencesKey("def_inv_eff")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            disclaimerAccepted = prefs[Keys.DISCLAIMER_ACCEPTED] ?: false,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                ?: AppThemeMode.LIGHT_HIGH_CONTRAST,
            temperatureUnit = prefs[Keys.TEMP_UNIT]?.let { runCatching { TemperatureUnit.valueOf(it) }.getOrNull() }
                ?: TemperatureUnit.CELSIUS,
            weightUnit = prefs[Keys.WEIGHT_UNIT]?.let { runCatching { WeightUnit.valueOf(it) }.getOrNull() }
                ?: WeightUnit.KG,
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "$",
            pdfPaperSize = prefs[Keys.PDF_PAPER_SIZE]?.let { runCatching { PdfPaperSize.valueOf(it) }.getOrNull() }
                ?: PdfPaperSize.LETTER,
            defaults = DefaultConstants(
                peakSunHours = prefs[Keys.DEF_PSH] ?: 4.5,
                daysOfAutonomy = prefs[Keys.DEF_AUTONOMY] ?: 2.0,
                batteryChemistry = prefs[Keys.DEF_CHEMISTRY]?.let {
                    runCatching { BatteryChemistry.valueOf(it) }.getOrNull()
                } ?: BatteryChemistry.LIFEPO4,
                maxDoD = prefs[Keys.DEF_DOD] ?: 0.80,
                pvDerate = prefs[Keys.DEF_PV_DERATE] ?: 0.80,
                inverterEff = prefs[Keys.DEF_INV_EFF] ?: 0.90
            )
        )
    }

    suspend fun acceptDisclaimer() {
        context.settingsDataStore.edit { it[Keys.DISCLAIMER_ACCEPTED] = true }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.settingsDataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
    }

    suspend fun setWeightUnit(unit: WeightUnit) {
        context.settingsDataStore.edit { it[Keys.WEIGHT_UNIT] = unit.name }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.settingsDataStore.edit { it[Keys.CURRENCY_SYMBOL] = symbol.ifBlank { "$" }.take(4) }
    }

    suspend fun setPdfPaperSize(size: PdfPaperSize) {
        context.settingsDataStore.edit { it[Keys.PDF_PAPER_SIZE] = size.name }
    }

    suspend fun updateDefaultConstants(defaults: DefaultConstants) {
        context.settingsDataStore.edit {
            it[Keys.DEF_PSH] = defaults.peakSunHours.coerceIn(0.5, 10.0)
            it[Keys.DEF_AUTONOMY] = defaults.daysOfAutonomy.coerceIn(0.5, 14.0)
            it[Keys.DEF_CHEMISTRY] = defaults.batteryChemistry.name
            it[Keys.DEF_DOD] = defaults.maxDoD.coerceIn(0.20, 0.95)
            it[Keys.DEF_PV_DERATE] = defaults.pvDerate.coerceIn(0.50, 1.00)
            it[Keys.DEF_INV_EFF] = defaults.inverterEff.coerceIn(0.60, 0.99)
        }
    }
}
