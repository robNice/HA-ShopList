package de.robnice.homeshoplist.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import de.robnice.homeshoplist.R
import de.robnice.homeshoplist.data.backup.BackupSection
import de.robnice.homeshoplist.data.backup.SettingsBackupPayload
import de.robnice.homeshoplist.data.backup.SettingsBackupService
import de.robnice.homeshoplist.ui.util.t
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class BackupDialog { EXPORT_SELECTION, EXPORT_PASSWORD, IMPORT_PASSWORD, IMPORT_SELECTION }

@Composable
fun SettingsBackupSection(
    context: Context,
    onImported: (SettingsBackupPayload, Set<BackupSection>) -> Unit
) {
    val service = remember(context) { SettingsBackupService(context) }
    val scope = rememberCoroutineScope()
    var dialog by remember { mutableStateOf<BackupDialog?>(null) }
    var selected by remember { mutableStateOf(BackupSection.entries.toSet()) }
    // Product pictures are included by default; the dialog shows how much they add
    var includeImages by remember { mutableStateOf(true) }
    var imagesSize by remember { mutableStateOf<Long?>(null) }
    var pendingPassword by remember { mutableStateOf<CharArray?>(null) }
    var importUri by remember { mutableStateOf<Uri?>(null) }
    var importPayload by remember { mutableStateOf<SettingsBackupPayload?>(null) }
    var busy by remember { mutableStateOf(false) }
    // Shown in a blocking dialog while busy: decrypting/encrypting takes a few seconds, and leaving
    // the settings in that time (e.g. "Save") would cancel the import or export.
    var busyText by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val createDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(SettingsBackupService.MIME_TYPE)
    ) { uri ->
        val password = pendingPassword
        val sections = selected
        val withImages = includeImages && BackupSection.SCANNED_PRODUCTS in sections
        pendingPassword = null
        if (uri != null && password != null) {
            scope.launch {
                busy = true
                busyText = context.getString(R.string.settings_backup_busy_export)
                status = null
                try {
                    withContext(Dispatchers.IO) { service.export(uri, password, sections, withImages) }
                    status = context.getString(R.string.settings_backup_export_success)
                } catch (e: Exception) {
                    val message = context.getString(R.string.settings_backup_export_error, e.message.orEmpty())
                    status = message
                } finally {
                    password.fill('\u0000')
                    busy = false
                    busyText = null
                }
            }
        } else {
            password?.fill('\u0000')
        }
    }

    val openDocument = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            importUri = uri
            dialog = BackupDialog.IMPORT_PASSWORD
        }
    }

    // Title and help come from the surrounding settings card
    Text(
        text = t(R.string.settings_backup_description),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = {
                selected = BackupSection.entries.toSet()
                includeImages = true
                imagesSize = null
                status = null
                errorMessage = null
                dialog = BackupDialog.EXPORT_SELECTION
                scope.launch { imagesSize = service.productImagesBackupSize() }
            },
            enabled = !busy,
            contentPadding = BackupButtonPadding,
            modifier = Modifier.weight(1f)
        ) {
            ProvideTextStyle(MaterialTheme.typography.labelMedium) {
                ButtonIconLabel(Icons.Default.Upload, t(R.string.settings_backup_export_button))
            }
        }
        OutlinedButton(
            onClick = {
                status = null
                errorMessage = null
                openDocument.launch(arrayOf(SettingsBackupService.MIME_TYPE, "application/*", "*/*"))
            },
            enabled = !busy,
            contentPadding = BackupButtonPadding,
            modifier = Modifier.weight(1f)
        ) {
            ProvideTextStyle(MaterialTheme.typography.labelMedium) {
                ButtonIconLabel(Icons.Default.Download, t(R.string.settings_backup_import_button))
            }
        }
    }
    status?.let {
        Spacer(Modifier.height(8.dp))
        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    when (dialog) {
        BackupDialog.EXPORT_SELECTION -> BackupSectionSelectionDialog(
            title = t(R.string.settings_backup_export_selection_title),
            available = BackupSection.entries.toSet(),
            selected = selected,
            onSelected = { selected = it },
            imagesOption = imagesSize?.takeIf { it > 0L }?.let { size ->
                ImagesOption(
                    checked = includeImages,
                    size = android.text.format.Formatter.formatShortFileSize(context, size),
                    onCheckedChange = { includeImages = it }
                )
            },
            onDismiss = { dialog = null },
            onConfirm = { dialog = BackupDialog.EXPORT_PASSWORD }
        )
        BackupDialog.EXPORT_PASSWORD -> BackupPasswordDialog(
            title = t(R.string.settings_backup_export_password_title),
            confirmPassword = true,
            onDismiss = { dialog = null },
            onConfirm = { password ->
                pendingPassword = password
                dialog = null
                val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.ROOT).format(Date())
                createDocument.launch("HomeShoppingList_$stamp${SettingsBackupService.FILE_EXTENSION}")
            }
        )
        BackupDialog.IMPORT_PASSWORD -> BackupPasswordDialog(
            title = t(R.string.settings_backup_import_password_title),
            confirmPassword = false,
            onDismiss = { dialog = null; importUri = null },
            onConfirm = { password ->
                val uri = importUri ?: return@BackupPasswordDialog
                dialog = null
                scope.launch {
                    busy = true
                    busyText = context.getString(R.string.settings_backup_busy_unlock)
                    try {
                        val payload = withContext(Dispatchers.IO) { service.decrypt(uri, password) }
                        importPayload = payload
                        selected = payload.sections
                        dialog = BackupDialog.IMPORT_SELECTION
                    } catch (e: Exception) {
                        val message = context.getString(R.string.settings_backup_unlock_error)
                        status = message
                        errorMessage = message
                        dialog = null
                    } finally {
                        password.fill('\u0000')
                        busy = false
                        busyText = null
                    }
                }
            }
        )
        BackupDialog.IMPORT_SELECTION -> BackupSectionSelectionDialog(
            title = t(R.string.settings_backup_import_selection_title),
            available = importPayload?.sections.orEmpty(),
            selected = selected,
            onSelected = { selected = it },
            onDismiss = { dialog = null; importPayload = null; importUri = null },
            onConfirm = {
                val payload = importPayload ?: return@BackupSectionSelectionDialog
                val sectionsToImport = selected
                dialog = null
                scope.launch {
                    busy = true
                    busyText = context.getString(R.string.settings_backup_busy_import)
                    try {
                        withContext(Dispatchers.IO) { service.import(payload, sectionsToImport) }
                        onImported(payload, sectionsToImport)
                        status = context.getString(R.string.settings_backup_import_success)
                    } catch (e: Exception) {
                        val message = context.getString(
                            R.string.settings_backup_import_error,
                            e.message.orEmpty()
                        )
                        status = message
                        errorMessage = message
                    } finally {
                        importPayload = null
                        importUri = null
                        busy = false
                        busyText = null
                    }
                }
            }
        )
        null -> Unit
    }

    busyText?.let { text ->
        // Not dismissable on purpose; closes by itself when done
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Card(shape = MaterialTheme.shapes.large) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(16.dp))
                    Text(text, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }

    errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text(t(R.string.settings_backup_import)) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { errorMessage = null }) {
                    Text(t(R.string.close))
                }
            }
        )
    }
}

@Composable
private fun BackupSectionSelectionDialog(
    title: String,
    available: Set<BackupSection>,
    selected: Set<BackupSection>,
    onSelected: (Set<BackupSection>) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    imagesOption: ImagesOption? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                BackupSection.entries.filter { it in available }.forEach { section ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = section in selected,
                            onCheckedChange = { checked ->
                                onSelected(if (checked) selected + section else selected - section)
                            }
                        )
                        Text(sectionLabel(section))
                    }
                    if (section == BackupSection.SCANNED_PRODUCTS && imagesOption != null) {
                        val enabled = section in selected
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = imagesOption.checked && enabled,
                                enabled = enabled,
                                onCheckedChange = imagesOption.onCheckedChange
                            )
                            Text(
                                androidx.compose.ui.res.stringResource(
                                    R.string.settings_backup_include_images,
                                    imagesOption.size
                                ),
                                // Same color as the other rows; dimmed while scanned products are off
                                color = if (enabled) Color.Unspecified
                                else LocalContentColor.current.copy(alpha = 0.38f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = selected.isNotEmpty()) { Text(t(R.string.next)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(R.string.clear_completed_confirm_btn_cancel)) } }
    )
}

/** Narrower than the default so "Exportieren"/"Importieren" fit next to each other on one line. */
private val BackupButtonPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

/** Checkbox "Include product pictures" under the scanned products, with the size it adds. */
private class ImagesOption(
    val checked: Boolean,
    val size: String,
    val onCheckedChange: (Boolean) -> Unit
)

@Composable
private fun BackupPasswordDialog(
    title: String,
    confirmPassword: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (CharArray) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    val valid = password.isNotEmpty() && (!confirmPassword || password == confirmation)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Text(t(R.string.settings_backup_password_hint), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(t(R.string.settings_backup_password)) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                if (confirmPassword) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmation,
                        onValueChange = { confirmation = it },
                        label = { Text(t(R.string.settings_backup_password_confirm)) },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = confirmation.isNotEmpty() && password != confirmation,
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(password.toCharArray()) }, enabled = valid) { Text(t(R.string.next)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(R.string.clear_completed_confirm_btn_cancel)) } }
    )
}

@Composable
private fun sectionLabel(section: BackupSection): String = when (section) {
    BackupSection.CONNECTION -> t(R.string.settings_backup_section_connection)
    BackupSection.CATEGORIES -> t(R.string.settings_backup_section_categories)
    BackupSection.PRODUCT_HISTORY -> t(R.string.settings_backup_section_history)
    BackupSection.SCANNED_PRODUCTS -> t(R.string.settings_backup_section_scanned_products)
}
