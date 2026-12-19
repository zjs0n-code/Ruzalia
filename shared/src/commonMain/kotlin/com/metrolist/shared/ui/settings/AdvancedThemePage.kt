/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.done
import com.metrolist.shared.generated.resources.nuclear_advanced_theme
import com.metrolist.shared.generated.resources.nuclear_apply_theme
import com.metrolist.shared.generated.resources.nuclear_dark_tokens
import com.metrolist.shared.generated.resources.nuclear_import_failed
import com.metrolist.shared.generated.resources.nuclear_import_hint
import com.metrolist.shared.generated.resources.nuclear_import_theme
import com.metrolist.shared.generated.resources.nuclear_light_tokens
import com.metrolist.shared.generated.resources.nuclear_share_theme
import com.metrolist.shared.generated.resources.nuclear_theme_name
import com.metrolist.shared.generated.resources.token_accent_blue
import com.metrolist.shared.generated.resources.token_accent_cyan
import com.metrolist.shared.generated.resources.token_accent_green
import com.metrolist.shared.generated.resources.token_accent_orange
import com.metrolist.shared.generated.resources.token_accent_purple
import com.metrolist.shared.generated.resources.token_accent_red
import com.metrolist.shared.generated.resources.token_accent_yellow
import com.metrolist.shared.generated.resources.token_background
import com.metrolist.shared.generated.resources.token_background_input
import com.metrolist.shared.generated.resources.token_background_secondary
import com.metrolist.shared.generated.resources.token_border
import com.metrolist.shared.generated.resources.token_foreground
import com.metrolist.shared.generated.resources.token_foreground_secondary
import com.metrolist.shared.generated.resources.token_primary
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.CollapsingTopAppBar
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearColorPicker
import com.metrolist.shared.ui.theme.nuclear.NuclearColorRow
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearPalette
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearThemeFile
import com.metrolist.shared.ui.theme.nuclear.NuclearThemeMode
import com.metrolist.shared.ui.theme.nuclear.rememberNuclearPalette
import com.metrolist.shared.ui.theme.nuclear.token
import com.metrolist.shared.ui.theme.nuclear.withToken
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdvancedThemePage(
    onBack: () -> Unit,
    onShareText: ((subject: String, text: String) -> Unit)? = null,
    bottomPadding: PaddingValues = PaddingValues(0.dp),
) {
    val settings = Settings.shared

    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val storedTheme = settings.nuclearCustomTheme
    val liveLight = rememberNuclearPalette(dark = false)
    val liveDark = rememberNuclearPalette(dark = true)

    var name by rememberSaveable { mutableStateOf(NuclearThemeFile.decodeOrNull(storedTheme)?.name ?: "My theme") }
    var editingDark by rememberSaveable { mutableStateOf(settings.getCurrentThemeIsDark()) }
    var edited by rememberSaveable { mutableStateOf(false) }
    var light by remember { mutableStateOf(liveLight) }
    var dark by remember { mutableStateOf(liveDark) }

    LaunchedEffect(liveLight, liveDark, storedTheme, edited) {
        if (edited) return@LaunchedEffect
        val stored = NuclearThemeFile.decodeOrNull(storedTheme)
        light = stored?.palette(false) ?: liveLight
        dark = stored?.palette(true) ?: liveDark
        stored?.name?.let { name = it }
    }

    var editingToken by remember { mutableStateOf<String?>(null) }
    var showImport by rememberSaveable { mutableStateOf(false) }

    val editing = if (editingDark) dark else light

    fun update(palette: NuclearPalette) {
        edited = true
        if (editingDark) dark = palette else light = palette
    }

    fun currentFile() = NuclearThemeFile.from(name, light, dark)

    val hasOuterTopBar = LocalSettingsPageHasTopBar.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (!hasOuterTopBar) {
                CollapsingTopAppBar(
                    title = stringResource(Res.string.nuclear_advanced_theme),
                    navigationIcon = {
                        NuclearIconButton(
                            onClick = onBack,
                            variant = NuclearButtonVariant.Tertiary,
                            shape = NuclearShapes.medium,
                        ) {
                            Icon(
                                MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.back),
                            )
                        }
                    },
                )
            }
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 16.dp + bottomPadding.calculateBottomPadding(),
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text(stringResource(Res.string.nuclear_theme_name)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NuclearButton(
                        onClick = { editingDark = false },
                        variant = if (editingDark) NuclearButtonVariant.Tertiary else NuclearButtonVariant.Primary,
                    ) { Text(stringResource(Res.string.nuclear_light_tokens)) }
                    NuclearButton(
                        onClick = { editingDark = true },
                        variant = if (editingDark) NuclearButtonVariant.Primary else NuclearButtonVariant.Tertiary,
                    ) { Text(stringResource(Res.string.nuclear_dark_tokens)) }
                }
            }

            items(NuclearThemeFile.TOKENS) { tokenName ->
                NuclearColorRow(
                    label = stringResource(tokenLabel(tokenName)),
                    color = editing.token(tokenName),
                    onClick = { editingToken = tokenName },
                )
            }

            item { Spacer(Modifier.height(8.dp)) }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NuclearButton(
                        onClick = {
                            settings.nuclearCustomTheme = currentFile().encode()
                            settings.nuclearThemeMode = NuclearThemeMode.CUSTOM.name
                        },
                    ) { Text(stringResource(Res.string.nuclear_apply_theme)) }

                    NuclearButton(
                        onClick = {
                            val json = currentFile().encode()
                            if (onShareText != null) {
                                onShareText("$name.ruzalia.json", json)
                            } else {
                                scope.launch { clipboardManager.setText(AnnotatedString(json)) }
                            }
                        },
                        variant = NuclearButtonVariant.Tertiary,
                    ) { Text(stringResource(Res.string.nuclear_share_theme)) }

                    NuclearButton(
                        onClick = { showImport = true },
                        variant = NuclearButtonVariant.Tertiary,
                    ) { Text(stringResource(Res.string.nuclear_import_theme)) }
                }
            }
        }
    }

    editingToken?.let { tokenName ->
        BasicAlertDialog(onDismissRequest = { editingToken = null }) {
            NuclearSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = NuclearShapes.large,
                contentPadding = PaddingValues(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(tokenLabel(tokenName)),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    NuclearColorPicker(
                        color = editing.token(tokenName),
                        onColorChange = { update(editing.withToken(tokenName, it)) },
                    )
                    NuclearButton(
                        onClick = { editingToken = null },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(Res.string.done))
                    }
                }
            }
        }
    }

    if (showImport) {
        var pasted by remember { mutableStateOf("") }
        var failed by remember { mutableStateOf(false) }
        BasicAlertDialog(onDismissRequest = { showImport = false }) {
            NuclearSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = NuclearShapes.large,
                contentPadding = PaddingValues(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(Res.string.nuclear_import_theme),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedTextField(
                        value = pasted,
                        onValueChange = {
                            pasted = it
                            failed = false
                        },
                        label = { Text(stringResource(Res.string.nuclear_import_hint)) },
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                    )
                    if (failed) {
                        Text(
                            text = stringResource(Res.string.nuclear_import_failed),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    NuclearButton(
                        onClick = {
                            val parsed = NuclearThemeFile.decodeOrNull(pasted)
                            if (parsed == null) {
                                failed = true
                            } else {
                                edited = true
                                name = parsed.name
                                light = parsed.palette(false)
                                dark = parsed.palette(true)
                                showImport = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(Res.string.nuclear_import_theme)) }
                }
            }
        }
    }
}

private fun tokenLabel(token: String): StringResource =
    when (token) {
        NuclearThemeFile.TOKEN_BACKGROUND -> Res.string.token_background
        NuclearThemeFile.TOKEN_BACKGROUND_SECONDARY -> Res.string.token_background_secondary
        NuclearThemeFile.TOKEN_BACKGROUND_INPUT -> Res.string.token_background_input
        NuclearThemeFile.TOKEN_FOREGROUND -> Res.string.token_foreground
        NuclearThemeFile.TOKEN_FOREGROUND_SECONDARY -> Res.string.token_foreground_secondary
        NuclearThemeFile.TOKEN_PRIMARY -> Res.string.token_primary
        NuclearThemeFile.TOKEN_BORDER -> Res.string.token_border
        NuclearThemeFile.TOKEN_GREEN -> Res.string.token_accent_green
        NuclearThemeFile.TOKEN_YELLOW -> Res.string.token_accent_yellow
        NuclearThemeFile.TOKEN_PURPLE -> Res.string.token_accent_purple
        NuclearThemeFile.TOKEN_BLUE -> Res.string.token_accent_blue
        NuclearThemeFile.TOKEN_ORANGE -> Res.string.token_accent_orange
        NuclearThemeFile.TOKEN_CYAN -> Res.string.token_accent_cyan
        else -> Res.string.token_accent_red
    }
