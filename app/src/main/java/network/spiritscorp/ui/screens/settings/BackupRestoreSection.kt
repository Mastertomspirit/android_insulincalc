package network.spiritscorp.ui.screens.settings

/*
 * Copyright (C) 2026 Tom Spirit
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import network.spiritscorp.insulincalc.R
import network.spiritscorp.data.DatabaseBackupManager
import network.spiritscorp.util.DateTimeUtils
import network.spiritscorp.viewmodel.InsulinCalculatorViewModel

/**
 * Settings section composable for database backup export (JSON/CSV), sharing,
 * restoring from files, and resetting all application data.
 *
 * @param viewModel             The {@link InsulinCalculatorViewModel} handling data operations.
 * @param onShowResetDbDialog   Callback invoked to trigger the database reset confirmation dialog.
 * @param modifier              Optional {@link Modifier} for layout styling.
 * @param isExpanded            Boolean flag indicating whether the accordion section is expanded.
 * @param onToggleExpand        Callback invoked to toggle section expansion.
 */
@Composable
internal fun BackupRestoreSection(
    viewModel: InsulinCalculatorViewModel,
    onShowResetDbDialog: () -> Unit,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false,
    onToggleExpand: () -> Unit = {},
) {
    val context = LocalContext.current
    val backupManager = DatabaseBackupManager(context)
    val backupSuccess = stringResource(R.string.settings_backup_export_json_toast_success)
    val backupError = stringResource(R.string.settings_backup_export_json_toast_error)
    
    // File creation launcher for JSON backups
    val jsonExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.viewModelScope.launch(Dispatchers.IO) {
                val json = viewModel.databaseMainView.exportJsonBackup()
                val success = backupManager.writeTextToUri(context, uri, json)
                viewModel.showToast(if (success) backupSuccess else backupError)
            }
        }
    }

    val backupSuccessCsv = stringResource(R.string.settings_backup_csv_toast_success)
    val backupErrorCsv = stringResource(R.string.settings_backup_csv_toast_error)
    
    // File creation launcher for CSV logbook exports
    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.viewModelScope.launch(Dispatchers.IO) {
                val csv = viewModel.databaseMainView.exportCsvBackup()
                val success = backupManager.writeTextToUri(context, uri, csv)
                viewModel.showToast(if (success) backupSuccessCsv else backupErrorCsv)
            }
        }
    }

    val backupReadError = stringResource(R.string.settings_backup_read_error)
    val backupErrorImport = stringResource(R.string.settings_backup_import_toast_error)
    
    // File picker launcher for importing backup files
    val fileImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.viewModelScope.launch(Dispatchers.IO) {
                val content = backupManager.readTextFromUri(context, uri)
                if (content.isNullOrBlank()) {
                    viewModel.showToast(backupReadError)
                    return@launch
                }
                val result = viewModel.databaseMainView.importBackupContent(content)
                if (result.isSuccess) {
                    viewModel.showToast(result.message)
                } else {
                    viewModel.showToast(backupErrorImport + " " + result.message)
                }
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_backup_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Accordion Section Header
            SettingsSectionHeader(
                icon = Icons.Default.Save,
                title = stringResource(R.string.settings_backup_section_title),
                subtitle = stringResource(R.string.settings_backup_section_subtitle),
                isExpanded = isExpanded,
                onToggle = onToggleExpand
            )

            // Expandable Content
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Export Buttons Row (JSON & CSV)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val dateTag = DateTimeUtils.getFilenameTimestamp()
                                jsonExportLauncher.launch("insulin_backup_$dateTag.json")
                            },
                            modifier = Modifier.weight(1f).testTag("export_json_file_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = stringResource(R.string.settings_backup_export_json_button),
                                textAlign = TextAlign.Center
                            )
                        }
                        val dateTag = DateTimeUtils.getFilenameTimestamp()
                        val fileName = stringResource(R.string.settings_backup_file_name_csv, dateTag )
                        Button(
                            onClick = {
                                csvExportLauncher.launch(fileName)
                            },
                            modifier = Modifier.weight(1f).testTag("export_csv_file_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TableChart,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = stringResource(R.string.settings_backup_export_csv_button),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val shareSuccess = stringResource(R.string.settings_backup_share_json_subject)
                    val shareChooser = stringResource(R.string.settings_backup_share_json_chooser)
                    val shareError = stringResource(R.string.settings_backup_share_error_general)
                    
                    // Share Buttons Row (JSON & CSV sharing intents)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.viewModelScope.launch(Dispatchers.IO) {
//                                    ToDo: Needed?
                                    val json = viewModel.databaseMainView.exportJsonBackup()
                                    withContext(Dispatchers.Main) {
                                        try {
                                            val sendIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TEXT, json)
                                                putExtra(Intent.EXTRA_SUBJECT, shareSuccess)
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, shareChooser))
                                        } catch (e: Exception) {
                                            viewModel.showToast(shareError + e.message)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("share_json_backup_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.settings_backup_share_json_button))
                        }

                        val backupError = stringResource(R.string.settings_backup_share_error_general)
                        val csvSubject = stringResource(R.string.settings_backup_share_csv_subject)
                        val csvChooser = stringResource(R.string.settings_backup_share_csv_chooser)
                        OutlinedButton(
                            onClick = {
                                viewModel.viewModelScope.launch(Dispatchers.IO) {
                                    val csv = viewModel.databaseMainView.exportCsvBackup()
                                    withContext(Dispatchers.Main) {
                                        try {
                                            val sendIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TEXT, csv)
                                                putExtra(Intent.EXTRA_SUBJECT, csvSubject)
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, csvChooser))
                                        } catch (e: Exception) {
                                            viewModel.showToast(backupError + e.message)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("share_csv_backup_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.settings_backup_share_csv_button))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Import Button
                    Button(
                        onClick = {
                            fileImportLauncher.launch(arrayOf("application/json", "text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                        },
                        modifier = Modifier.fillMaxWidth().testTag("import_file_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_backup_import_button))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Reset Data Button (Destructive)
                    OutlinedButton(
                        onClick = onShowResetDbDialog,
                        modifier = Modifier.fillMaxWidth().testTag("reset_all_data_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_backup_reset_button))
                    }
                }
            }
        }
    }
}
