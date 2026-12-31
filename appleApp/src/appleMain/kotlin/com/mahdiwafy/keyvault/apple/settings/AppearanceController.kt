package com.mahdiwafy.keyvault.apple.settings

import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AppColors
import com.mahdiwafy.keyvault.common.model.AppFont
import com.mahdiwafy.keyvault.common.model.AppTheme
import com.mahdiwafy.keyvault.common.model.AttachmentsOfflineNetwork
import com.mahdiwafy.keyvault.common.model.NavAnimation
import com.mahdiwafy.keyvault.common.usecase.GetAllowTwoPanelLayoutInLandscape
import com.mahdiwafy.keyvault.common.usecase.GetAllowTwoPanelLayoutInPortrait
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineAll
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineMaxSize
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineMaxSizeVariants
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineNetwork
import com.mahdiwafy.keyvault.common.usecase.GetCloseToTray
import com.mahdiwafy.keyvault.common.usecase.GetStartInBackground
import com.mahdiwafy.keyvault.common.usecase.GetColors
import com.mahdiwafy.keyvault.common.usecase.GetColorsVariants
import com.mahdiwafy.keyvault.common.usecase.GetFont
import com.mahdiwafy.keyvault.common.usecase.GetFontVariants
import com.mahdiwafy.keyvault.common.usecase.GetGravatar
import com.mahdiwafy.keyvault.common.usecase.GetKeepScreenOn
import com.mahdiwafy.keyvault.common.usecase.GetLocale
import com.mahdiwafy.keyvault.common.usecase.GetLocaleVariants
import com.mahdiwafy.keyvault.common.usecase.GetMarkdown
import com.mahdiwafy.keyvault.common.usecase.GetMinimizeOnCopy
import com.mahdiwafy.keyvault.common.usecase.GetNavAnimation
import com.mahdiwafy.keyvault.common.usecase.GetNavAnimationVariants
import com.mahdiwafy.keyvault.common.usecase.GetNavLabel
import com.mahdiwafy.keyvault.common.usecase.GetTheme
import com.mahdiwafy.keyvault.common.usecase.GetThemeExpressive
import com.mahdiwafy.keyvault.common.usecase.GetThemeUseAmoledDark
import com.mahdiwafy.keyvault.common.usecase.GetThemeVariants
import com.mahdiwafy.keyvault.common.usecase.GetUseExternalBrowser
import com.mahdiwafy.keyvault.common.usecase.GetWebDavTransactions
import com.mahdiwafy.keyvault.common.usecase.GetWebsiteIcons
import com.mahdiwafy.keyvault.common.usecase.PutAllowTwoPanelLayoutInLandscape
import com.mahdiwafy.keyvault.common.usecase.PutAllowTwoPanelLayoutInPortrait
import com.mahdiwafy.keyvault.common.usecase.PutAttachmentsOfflineAll
import com.mahdiwafy.keyvault.common.usecase.PutAttachmentsOfflineMaxSize
import com.mahdiwafy.keyvault.common.usecase.PutAttachmentsOfflineNetwork
import com.mahdiwafy.keyvault.common.usecase.PutCloseToTray
import com.mahdiwafy.keyvault.common.usecase.PutStartInBackground
import com.mahdiwafy.keyvault.common.usecase.PutColors
import com.mahdiwafy.keyvault.common.usecase.PutFont
import com.mahdiwafy.keyvault.common.usecase.PutKeepScreenOn
import com.mahdiwafy.keyvault.common.usecase.PutLocale
import com.mahdiwafy.keyvault.common.usecase.PutMarkdown
import com.mahdiwafy.keyvault.common.usecase.PutMinimizeOnCopy
import com.mahdiwafy.keyvault.common.usecase.PutNavAnimation
import com.mahdiwafy.keyvault.common.usecase.PutNavLabel
import com.mahdiwafy.keyvault.common.usecase.PutTheme
import com.mahdiwafy.keyvault.common.usecase.PutThemeExpressive
import com.mahdiwafy.keyvault.common.usecase.PutThemeUseAmoledDark
import com.mahdiwafy.keyvault.common.usecase.PutUseExternalBrowser
import com.mahdiwafy.keyvault.common.usecase.PutWebDavTransactions
import com.mahdiwafy.keyvault.copy.CopyEventsSource
import com.mahdiwafy.keyvault.feature.home.settings.component.formatAttachmentsOfflineMaxSize
import com.mahdiwafy.keyvault.feature.home.settings.component.titleRes
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.core.toArgbLong
import com.mahdiwafy.keyvault.apple.model.SettingOptionSnapshot
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.LeLocale
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

internal class AppearanceController(
    private val ctx: CoreContext,
) {
    private val getTheme: GetTheme by lazy { ctx.koin.get() }
    private val getThemeVariants: GetThemeVariants by lazy { ctx.koin.get() }
    private val putTheme: PutTheme by lazy { ctx.koin.get() }
    private val getThemeUseAmoledDark: GetThemeUseAmoledDark by lazy { ctx.koin.get() }
    private val putThemeUseAmoledDark: PutThemeUseAmoledDark by lazy { ctx.koin.get() }
    private val getThemeExpressive: GetThemeExpressive by lazy { ctx.koin.get() }
    private val putThemeExpressive: PutThemeExpressive by lazy { ctx.koin.get() }
    private val getColors: GetColors by lazy { ctx.koin.get() }
    private val getColorsVariants: GetColorsVariants by lazy { ctx.koin.get() }
    private val putColors: PutColors by lazy { ctx.koin.get() }
    private val getFont: GetFont by lazy { ctx.koin.get() }
    private val getFontVariants: GetFontVariants by lazy { ctx.koin.get() }
    private val putFont: PutFont by lazy { ctx.koin.get() }
    private val getMarkdown: GetMarkdown by lazy { ctx.koin.get() }
    private val putMarkdown: PutMarkdown by lazy { ctx.koin.get() }
    private val getNavAnimation: GetNavAnimation by lazy { ctx.koin.get() }
    private val getNavAnimationVariants: GetNavAnimationVariants by lazy { ctx.koin.get() }
    private val putNavAnimation: PutNavAnimation by lazy { ctx.koin.get() }
    private val getNavLabel: GetNavLabel by lazy { ctx.koin.get() }
    private val putNavLabel: PutNavLabel by lazy { ctx.koin.get() }
    private val getUseExternalBrowser: GetUseExternalBrowser by lazy { ctx.koin.get() }
    private val putUseExternalBrowser: PutUseExternalBrowser by lazy { ctx.koin.get() }
    private val getWebDavTransactions: GetWebDavTransactions by lazy { ctx.koin.get() }
    private val putWebDavTransactions: PutWebDavTransactions by lazy { ctx.koin.get() }
    private val getAttachmentsOfflineAll: GetAttachmentsOfflineAll by lazy { ctx.koin.get() }
    private val putAttachmentsOfflineAll: PutAttachmentsOfflineAll by lazy { ctx.koin.get() }
    private val getAttachmentsOfflineMaxSize: GetAttachmentsOfflineMaxSize by lazy { ctx.koin.get() }
    private val getAttachmentsOfflineMaxSizeVariants: GetAttachmentsOfflineMaxSizeVariants by lazy { ctx.koin.get() }
    private val putAttachmentsOfflineMaxSize: PutAttachmentsOfflineMaxSize by lazy { ctx.koin.get() }
    private val getAttachmentsOfflineNetwork: GetAttachmentsOfflineNetwork by lazy { ctx.koin.get() }
    private val putAttachmentsOfflineNetwork: PutAttachmentsOfflineNetwork by lazy { ctx.koin.get() }
    private val getKeepScreenOn: GetKeepScreenOn by lazy { ctx.koin.get() }
    private val putKeepScreenOn: PutKeepScreenOn by lazy { ctx.koin.get() }
    private val getMinimizeOnCopy: GetMinimizeOnCopy by lazy { ctx.koin.get() }
    private val putMinimizeOnCopy: PutMinimizeOnCopy by lazy { ctx.koin.get() }
    private val getCloseToTray: GetCloseToTray by lazy { ctx.koin.get() }
    private val putCloseToTray: PutCloseToTray by lazy { ctx.koin.get() }
    private val getStartInBackground: GetStartInBackground by lazy { ctx.koin.get() }
    private val putStartInBackground: PutStartInBackground by lazy { ctx.koin.get() }
    private val getLocale: GetLocale by lazy { ctx.koin.get() }
    private val getLocaleVariants: GetLocaleVariants by lazy { ctx.koin.get() }
    private val putLocale: PutLocale by lazy { ctx.koin.get() }
    private val getTwoPanelPortrait: GetAllowTwoPanelLayoutInPortrait by lazy { ctx.koin.get() }
    private val putTwoPanelPortrait: PutAllowTwoPanelLayoutInPortrait by lazy { ctx.koin.get() }
    private val getTwoPanelLandscape: GetAllowTwoPanelLayoutInLandscape by lazy { ctx.koin.get() }
    private val putTwoPanelLandscape: PutAllowTwoPanelLayoutInLandscape by lazy { ctx.koin.get() }
    private val getWebsiteIcons: GetWebsiteIcons by lazy { ctx.koin.get() }
    private val getGravatar: GetGravatar by lazy { ctx.koin.get() }

    private var latestThemeVariants: List<AppTheme?> = emptyList()
    private var latestFontVariants: List<AppFont?> = emptyList()
    private var latestNavAnimationVariants: List<NavAnimation> = emptyList()
    private var latestColorsVariants: List<AppColors?> = emptyList()
    private var latestLocaleVariants: List<String?> = emptyList()

    fun observeAppearanceSettings(
        onChange: (AppearanceSettingsSnapshot) -> Unit,
    ): KeyVaultCancellable {
        val leContext = ctx.koin.get<LeContext>()
        val togglesA = combine(
            getThemeUseAmoledDark(),
            getThemeExpressive(),
            getMarkdown(),
            getNavLabel(),
        ) { values -> values.toList() }
        val togglesB = combine(
            getUseExternalBrowser(),
            getMinimizeOnCopy(),
            getCloseToTray(),
            getWebsiteIcons(),
            getGravatar(),
        ) { values -> values.toList() }
        val togglesC = combine(
            getTwoPanelPortrait(),
            getTwoPanelLandscape(),
            getKeepScreenOn(),
        ) { values -> values.toList() }
        val themeFlow = combine(getTheme(), getThemeVariants()) { current, variants -> current to variants }
        val fontFlow = combine(getFont(), getFontVariants()) { current, variants -> current to variants }
        val navAnimFlow = combine(
            getNavAnimation(),
            getNavAnimationVariants(),
        ) { current, variants -> current to variants }
        val localeFlow = combine(getLocale(), getLocaleVariants()) { current, variants -> current to variants }
        val accentFlow = combine(getColors(), getColorsVariants()) { current, variants -> current to variants }
        val pickers1 = combine(themeFlow, fontFlow, navAnimFlow) { theme, font, nav -> Triple(theme, font, nav) }
        val pickers2 = combine(localeFlow, accentFlow) { locale, accent -> locale to accent }
        val job = ctx.scope.launch {
            combine(togglesA, togglesB, togglesC, pickers1, pickers2) { tA, tB, tC, p1, p2 ->
                val theme = p1.first
                val font = p1.second
                val navAnim = p1.third
                val locale = p2.first
                val accent = p2.second
                latestThemeVariants = theme.second
                latestFontVariants = font.second
                latestNavAnimationVariants = navAnim.second
                latestColorsVariants = accent.second
                // Locale options follow the common provider's ordering: the
                // follow-system entry first, then by display name.
                val sortedLocales = locale.second
                    .map { it to localeTitle(it, leContext) }
                    .sortedWith(compareBy({ it.first != null }, { it.second }))
                latestLocaleVariants = sortedLocales.map { it.first }
                AppearanceSettingsSnapshot(
                    loaded = true,
                    amoledDark = tA[0],
                    expressive = tA[1],
                    markdown = tA[2],
                    navLabel = tA[3],
                    useExternalBrowser = tB[0],
                    minimizeOnCopy = tB[1],
                    closeToTray = tB[2],
                    websiteIcons = tB[3],
                    gravatar = tB[4],
                    twoPanelPortrait = tC[0],
                    twoPanelLandscape = tC[1],
                    keepScreenOn = tC[2],
                    themeTitle = themeTitle(theme.first, leContext),
                    themeOptions = theme.second.map { value ->
                        SettingOptionSnapshot(value.optionId(), themeTitle(value, leContext), value == theme.first)
                    },
                    fontTitle = fontTitle(font.first, leContext),
                    fontOptions = font.second.map { value ->
                        SettingOptionSnapshot(value.optionId(), fontTitle(value, leContext), value == font.first)
                    },
                    navAnimationTitle = textResource(navAnim.first.title, leContext),
                    navAnimationOptions = navAnim.second.map { value ->
                        SettingOptionSnapshot(
                            value.optionId(),
                            textResource(value.title, leContext),
                            value == navAnim.first,
                        )
                    },
                    localeTitle = localeTitle(locale.first, leContext),
                    localeOptions = sortedLocales.map { pair ->
                        SettingOptionSnapshot(localeOptionId(pair.first), pair.second, pair.first == locale.first)
                    },
                    accentTitle = accentTitle(accent.first, leContext),
                    accentOptions = accent.second.map { value ->
                        SettingOptionSnapshot(value.optionId(), accentTitle(value, leContext), value == accent.first)
                    },
                )
            }.collect { onChange(it) }
        }
        return KeyVaultCancellable(job)
    }

    private suspend fun themeTitle(theme: AppTheme?, leContext: LeContext): String = when (theme) {
        null -> textResource(Res.string.follow_system_settings, leContext)
        AppTheme.DARK -> textResource(Res.string.theme_dark, leContext)
        AppTheme.LIGHT -> textResource(Res.string.theme_light, leContext)
    }

    private suspend fun fontTitle(font: AppFont?, leContext: LeContext): String = when (font) {
        null -> textResource(Res.string.follow_system_settings, leContext)
        AppFont.ROBOTO -> "Roboto"
        AppFont.NOTO -> "Noto"
        AppFont.ATKINSON_HYPERLEGIBLE -> "Atkinson Hyperlegible"
    }

    private suspend fun accentTitle(colors: AppColors?, leContext: LeContext): String = when (colors) {
        null -> textResource(Res.string.follow_system_settings, leContext)
        else -> colors.title
    }

    private suspend fun localeTitle(locale: String?, leContext: LeContext): String =
        locale?.let { LeLocale.displayName(it) }
            ?: textResource(Res.string.follow_system_settings, leContext)

    fun setAmoledDark(value: Boolean) { putThemeUseAmoledDark(value).launchIn(ctx.scope) }
    fun setExpressive(value: Boolean) { putThemeExpressive(value).launchIn(ctx.scope) }
    fun setMarkdown(value: Boolean) { putMarkdown(value).launchIn(ctx.scope) }
    fun setNavLabel(value: Boolean) { putNavLabel(value).launchIn(ctx.scope) }
    fun setUseExternalBrowser(value: Boolean) { putUseExternalBrowser(value).launchIn(ctx.scope) }
    fun setWebDavTransactions(value: Boolean) { putWebDavTransactions(value).launchIn(ctx.scope) }
    fun setAttachmentsOfflineAll(value: Boolean) { putAttachmentsOfflineAll(value).launchIn(ctx.scope) }
    fun setKeepScreenOn(value: Boolean) { putKeepScreenOn(value).launchIn(ctx.scope) }
    fun setMinimizeOnCopy(value: Boolean) { putMinimizeOnCopy(value).launchIn(ctx.scope) }
    fun setCloseToTray(value: Boolean) { putCloseToTray(value).launchIn(ctx.scope) }

    fun setStartInBackground(value: Boolean) { putStartInBackground(value).launchIn(ctx.scope) }
    fun setTwoPanelPortrait(value: Boolean) { putTwoPanelPortrait(value).launchIn(ctx.scope) }
    fun setTwoPanelLandscape(value: Boolean) { putTwoPanelLandscape(value).launchIn(ctx.scope) }

    // Option ids are the variant's own name (the locale tag for locales), not its
    // position, so a pick made against a list that has since been re-sorted or
    // re-emitted still selects the variant the user saw.
    fun setTheme(optionId: String) {
        val index = latestThemeVariants.indexOfFirst { it.optionId() == optionId }
        if (index < 0) return
        putTheme(latestThemeVariants[index]).launchIn(ctx.scope)
    }

    fun setFont(optionId: String) {
        val index = latestFontVariants.indexOfFirst { it.optionId() == optionId }
        if (index < 0) return
        putFont(latestFontVariants[index]).launchIn(ctx.scope)
    }

    fun setColors(optionId: String) {
        val index = latestColorsVariants.indexOfFirst { it.optionId() == optionId }
        if (index < 0) return
        putColors(latestColorsVariants[index]).launchIn(ctx.scope)
    }

    fun setLocale(optionId: String) {
        val index = latestLocaleVariants.indexOfFirst { localeOptionId(it) == optionId }
        if (index < 0) return
        putLocale(latestLocaleVariants[index]).launchIn(ctx.scope)
    }

    fun setNavAnimation(optionId: String) {
        val value = latestNavAnimationVariants.firstOrNull { it.optionId() == optionId } ?: return
        putNavAnimation(value).launchIn(ctx.scope)
    }

    /** The option id is the size in bytes. */
    fun setAttachmentsOfflineMaxSize(optionId: String) {
        val value = optionId.toLongOrNull() ?: return
        putAttachmentsOfflineMaxSize(value).launchIn(ctx.scope)
    }

    /** The option id is the name of the network. */
    fun setAttachmentsOfflineNetwork(optionId: String) {
        val value = AttachmentsOfflineNetwork.entries.firstOrNull { it.optionId() == optionId } ?: return
        putAttachmentsOfflineNetwork(value).launchIn(ctx.scope)
    }

    fun observeAppPreferences(
        onChange: (AppPreferencesSnapshot) -> Unit,
    ): KeyVaultCancellable {
        val leContext = ctx.koin.get<LeContext>()
        val attachmentsOfflineMaxSizeFlow = combine(
            getAttachmentsOfflineMaxSize(),
            getAttachmentsOfflineMaxSizeVariants(),
        ) { current, variants -> current to variants }
        val job = ctx.scope.launch {
            combine(
                getTheme(),
                getColors(),
                getCloseToTray(),
                getNavLabel(),
                getLocale(),
            ) { theme, colors, closeToTray, navLabel, locale ->
                AppPreferencesSnapshot(
                    locale = locale,
                    loaded = true,
                    theme = when (theme) {
                        AppTheme.DARK -> "dark"
                        AppTheme.LIGHT -> "light"
                        null -> null
                    },
                    accentArgb = colors?.color?.toArgbLong(),
                    navLabel = navLabel,
                    closeToTray = closeToTray,
                )
            }.combine(getKeepScreenOn()) { preferences, keepScreenOn ->
                preferences.copy(keepScreenOn = keepScreenOn)
            }.combine(getUseExternalBrowser()) { preferences, useExternalBrowser ->
                preferences.copy(useExternalBrowser = useExternalBrowser)
            }.combine(getWebDavTransactions()) { preferences, webDavTransactions ->
                preferences.copy(webDavTransactions = webDavTransactions)
            }.combine(getAttachmentsOfflineAll()) { preferences, attachmentsOfflineAll ->
                preferences.copy(attachmentsOfflineAll = attachmentsOfflineAll)
            }.combine(attachmentsOfflineMaxSizeFlow) { preferences, (maxSize, variants) ->
                preferences.copy(
                    attachmentsOfflineMaxSizeTitle = formatAttachmentsOfflineMaxSize(maxSize, leContext),
                    attachmentsOfflineMaxSizeOptions = variants.map { bytes ->
                        SettingOptionSnapshot(
                            id = bytes.toString(),
                            title = formatAttachmentsOfflineMaxSize(bytes, leContext),
                            selected = bytes == maxSize,
                        )
                    },
                )
            }.combine(attachmentsOfflineNetworkFlow(leContext)) { preferences, (title, options) ->
                preferences.copy(
                    attachmentsOfflineNetworkTitle = title,
                    attachmentsOfflineNetworkOptions = options,
                )
            }.combine(getStartInBackground()) { preferences, startInBackground ->
                preferences.copy(startInBackground = startInBackground)
            }.collect { onChange(it) }
        }
        return KeyVaultCancellable(job)
    }

    /**
     * The title and the options of the networks the offline copies download
     * over. Formats them once per change of the network, not on each change
     * of the other preferences.
     */
    private fun attachmentsOfflineNetworkFlow(
        leContext: LeContext,
    ): Flow<Pair<String, List<SettingOptionSnapshot>>> = getAttachmentsOfflineNetwork().map { network ->
        val options = AttachmentsOfflineNetwork.entries.map { value ->
            SettingOptionSnapshot(
                id = value.optionId(),
                title = textResource(value.titleRes(), leContext),
                selected = value == network,
            )
        }
        options.first { it.selected }.title to options
    }

    fun observeMinimizeOnCopy(
        onMinimize: () -> Unit,
    ): KeyVaultCancellable {
        val clipboard = ctx.koin.get<CopyEventsSource>()
        val job = ctx.scope.launch {
            clipboard.copyEvents.collect {
                val minimize = getMinimizeOnCopy().first()
                if (minimize) {
                    onMinimize()
                }
            }
        }
        return KeyVaultCancellable(job)
    }

}

/** The picker option id of a "follow system settings" (`null`) variant. */
private const val SYSTEM_OPTION_ID = "system"

private fun Enum<*>?.optionId(): String = this?.name ?: SYSTEM_OPTION_ID

private fun localeOptionId(locale: String?): String = locale ?: SYSTEM_OPTION_ID
