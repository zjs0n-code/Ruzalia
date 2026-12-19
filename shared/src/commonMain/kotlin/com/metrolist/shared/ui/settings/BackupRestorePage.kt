@file:Suppress("ktlint:standard:function-naming")

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.shared.backup.AutoBackupFrequency
import com.metrolist.shared.backup.BackupValidationException
import com.metrolist.shared.backup.BackupValidationFailure
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.automatic_backup
import com.metrolist.shared.generated.resources.automatic_backup_daily
import com.metrolist.shared.generated.resources.automatic_backup_description
import com.metrolist.shared.generated.resources.automatic_backup_frequency
import com.metrolist.shared.generated.resources.automatic_backup_location
import com.metrolist.shared.generated.resources.automatic_backup_monthly
import com.metrolist.shared.generated.resources.automatic_backup_weekly
import com.metrolist.shared.generated.resources.backup_create_failed
import com.metrolist.shared.generated.resources.backup_create_success
import com.metrolist.shared.generated.resources.backup_invalid_data
import com.metrolist.shared.generated.resources.backup_restore_busy
import com.metrolist.shared.generated.resources.backup_restore_export_desc
import com.metrolist.shared.generated.resources.backup_restore_import_desc
import com.metrolist.shared.generated.resources.backup_sensitive_message
import com.metrolist.shared.generated.resources.backup_sensitive_title
import com.metrolist.shared.generated.resources.backup_too_large
import com.metrolist.shared.generated.resources.backup_unsupported_database
import com.metrolist.shared.generated.resources.backup_unsupported_format
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.create_backup
import com.metrolist.shared.generated.resources.create_backup_countdown
import com.metrolist.shared.generated.resources.foreign_import_desc
import com.metrolist.shared.generated.resources.foreign_import_title
import com.metrolist.shared.generated.resources.restore_backup
import com.metrolist.shared.generated.resources.restore_confirm_message
import com.metrolist.shared.generated.resources.restore_confirm_title
import com.metrolist.shared.generated.resources.restore_failed
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.ExpressiveSwitch
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonSize
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

enum class BackupRestoreStatus {
    BUSY,
    BACKUP_CREATED,
    BACKUP_FAILED,
    RESTORE_FAILED,
}

@Composable
fun BackupRestorePage(
    onExport: () -> Unit,
    onImport: () -> Unit,
    onImportForeign: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    status: BackupRestoreStatus? = null,
    failure: Throwable? = null,
    onAutoBackupSettingsChanged: () -> Unit = {},
    foreignImportStatus: String? = null,
) {
    val settings = Settings.shared
    val autoBackupFrequency = AutoBackupFrequency.fromSetting(settings.autoBackupFrequency)
    var showBackupWarning by remember { mutableStateOf(false) }
    var showRestoreWarning by remember { mutableStateOf(false) }
    var warningSeconds by remember { mutableIntStateOf(5) }

    LaunchedEffect(showBackupWarning) {
        if (showBackupWarning) {
            warningSeconds = 5
            while (warningSeconds > 0) {
                delay(1_000L)
                warningSeconds--
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        NuclearSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = NuclearShapes.medium,
            color = NuclearTheme.colors.backgroundSecondary,
            borderColor = NuclearTheme.colors.border,
            borderWidth = NuclearTheme.metrics.borderWidth,
            shadow = true,
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(Res.string.backup_sensitive_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NuclearTheme.colors.foreground,
                )
                Text(
                    stringResource(Res.string.backup_sensitive_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuclearTheme.colors.foregroundSecondary,
                )
                Text(
                    stringResource(Res.string.backup_restore_export_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuclearTheme.colors.foregroundSecondary,
                )
            }
        }
        NuclearSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = NuclearShapes.medium,
            color = NuclearTheme.colors.backgroundSecondary,
            borderColor = NuclearTheme.colors.border,
            borderWidth = NuclearTheme.metrics.borderWidth,
            shadow = true,
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    stringResource(Res.string.automatic_backup),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NuclearTheme.colors.foreground,
                )
                Text(
                    stringResource(Res.string.automatic_backup_location),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuclearTheme.colors.foregroundSecondary,
                )
                Row(
                    modifier =
                        Modifier.fillMaxWidth().toggleable(
                            value = settings.autoBackupEnabled,
                            role = Role.Switch,
                            onValueChange = {
                                settings.autoBackupEnabled = it
                                onAutoBackupSettingsChanged()
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(Res.string.automatic_backup_description),
                        color = NuclearTheme.colors.foreground,
                        modifier = Modifier.weight(1f),
                    )
                    ExpressiveSwitch(checked = settings.autoBackupEnabled, onCheckedChange = null)
                }
                if (settings.autoBackupEnabled) {
                    Text(
                        stringResource(Res.string.automatic_backup_frequency),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = NuclearTheme.colors.foreground,
                    )
                    AutoBackupFrequency.entries.forEach { frequency ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = autoBackupFrequency == frequency,
                                        role = Role.RadioButton,
                                        onClick = {
                                            settings.autoBackupFrequency = frequency.name
                                            onAutoBackupSettingsChanged()
                                        },
                                    ).padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = autoBackupFrequency == frequency, onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(
                                    when (frequency) {
                                        AutoBackupFrequency.DAILY -> Res.string.automatic_backup_daily
                                        AutoBackupFrequency.WEEKLY -> Res.string.automatic_backup_weekly
                                        AutoBackupFrequency.MONTHLY -> Res.string.automatic_backup_monthly
                                    },
                                ),
                                color = NuclearTheme.colors.foreground,
                                fontWeight = if (autoBackupFrequency == frequency) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
        NuclearButton(
            onClick = { showBackupWarning = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = status != BackupRestoreStatus.BUSY,
            variant = NuclearButtonVariant.Primary,
            size = NuclearButtonSize.Large,
            shape = NuclearShapes.medium,
        ) {
            Text(stringResource(Res.string.create_backup), fontWeight = FontWeight.Bold)
        }
        Text(
            stringResource(Res.string.backup_restore_import_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = NuclearTheme.colors.foregroundSecondary,
        )
        status?.let {
            if (it == BackupRestoreStatus.BUSY) {
                LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            }
            val message =
                when (it) {
                    BackupRestoreStatus.BUSY -> {
                        stringResource(Res.string.backup_restore_busy)
                    }

                    BackupRestoreStatus.BACKUP_CREATED -> {
                        stringResource(Res.string.backup_create_success)
                    }

                    BackupRestoreStatus.BACKUP_FAILED -> {
                        stringResource(Res.string.backup_create_failed)
                    }

                    BackupRestoreStatus.RESTORE_FAILED -> {
                        stringResource(
                            when ((failure as? BackupValidationException)?.reason) {
                                BackupValidationFailure.UNSUPPORTED_FORMAT -> Res.string.backup_unsupported_format
                                BackupValidationFailure.UNSUPPORTED_DATABASE -> Res.string.backup_unsupported_database
                                BackupValidationFailure.TOO_LARGE -> Res.string.backup_too_large
                                BackupValidationFailure.INVALID_DATA -> Res.string.backup_invalid_data
                                null -> Res.string.restore_failed
                            },
                        )
                    }
                }
            Text(
                message,
                color =
                    when (it) {
                        BackupRestoreStatus.BUSY -> NuclearTheme.colors.foregroundSecondary
                        BackupRestoreStatus.BACKUP_CREATED -> NuclearTheme.colors.accents.green
                        else -> NuclearTheme.colors.accents.red
                    },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        NuclearButton(
            onClick = { showRestoreWarning = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = status != BackupRestoreStatus.BUSY,
            variant = NuclearButtonVariant.Tertiary,
            size = NuclearButtonSize.Large,
            shape = NuclearShapes.medium,
        ) {
            Text(stringResource(Res.string.restore_backup), fontWeight = FontWeight.Bold)
        }
        onImportForeign?.let { importForeign ->
            Text(
                stringResource(Res.string.foreign_import_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = NuclearTheme.colors.foregroundSecondary,
            )
            foreignImportStatus?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuclearTheme.colors.foreground,
                )
            }
            NuclearButton(
                onClick = importForeign,
                modifier = Modifier.fillMaxWidth(),
                enabled = status != BackupRestoreStatus.BUSY,
                variant = NuclearButtonVariant.Tertiary,
                size = NuclearButtonSize.Large,
                shape = NuclearShapes.medium,
            ) {
                Text(stringResource(Res.string.foreign_import_title), fontWeight = FontWeight.Bold)
            }
        }
    }

    PopupVisibility(visible = showRestoreWarning) {
        AlertDialog(
            onDismissRequest = { showRestoreWarning = false },
            title = { Text(stringResource(Res.string.restore_confirm_title)) },
            text = { Text(stringResource(Res.string.restore_confirm_message)) },
            confirmButton = {
                NuclearButton(
                    onClick = {
                        showRestoreWarning = false
                        onImport()
                    },
                    variant = NuclearButtonVariant.Primary,
                    size = NuclearButtonSize.Small,
                    shape = NuclearShapes.medium,
                ) { Text(stringResource(Res.string.restore_backup), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                NuclearButton(
                    onClick = { showRestoreWarning = false },
                    variant = NuclearButtonVariant.Tertiary,
                    size = NuclearButtonSize.Small,
                    shape = NuclearShapes.medium,
                ) {
                    Text(stringResource(Res.string.cancel), fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    PopupVisibility(visible = showBackupWarning) {
        AlertDialog(
            onDismissRequest = { showBackupWarning = false },
            title = { Text(stringResource(Res.string.backup_sensitive_title)) },
            text = {
                Text(
                    stringResource(Res.string.backup_sensitive_message),
                    color = NuclearTheme.colors.accents.red,
                )
            },
            confirmButton = {
                NuclearButton(
                    enabled = warningSeconds == 0,
                    onClick = {
                        showBackupWarning = false
                        onExport()
                    },
                    variant = NuclearButtonVariant.Primary,
                    size = NuclearButtonSize.Small,
                    shape = NuclearShapes.medium,
                ) {
                    Text(
                        if (warningSeconds == 0) {
                            stringResource(Res.string.create_backup)
                        } else {
                            stringResource(Res.string.create_backup_countdown, warningSeconds)
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                NuclearButton(
                    onClick = { showBackupWarning = false },
                    variant = NuclearButtonVariant.Tertiary,
                    size = NuclearButtonSize.Small,
                    shape = NuclearShapes.medium,
                ) {
                    Text(stringResource(Res.string.cancel), fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}
