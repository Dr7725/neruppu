/*
 * Copyright (C) 2026 thamizh-root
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
 * along with this program.  If not, see <https://www.gnu.org/licenses />.
 */
package org.havenapp.neruppu.ui.features.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import org.havenapp.neruppu.R
import androidx.hilt.navigation.compose.hiltViewModel
import org.havenapp.neruppu.core.ui.theme.BackgroundPrimary
import org.havenapp.neruppu.core.ui.theme.BackgroundSecondary
import org.havenapp.neruppu.core.ui.theme.BorderTertiary
import org.havenapp.neruppu.core.ui.theme.NeruppuBlue
import org.havenapp.neruppu.core.ui.theme.NeruppuGreen
import org.havenapp.neruppu.core.ui.theme.NeruppuOrange
import org.havenapp.neruppu.core.ui.theme.NeruppuRed
import org.havenapp.neruppu.core.ui.theme.NeruppuTheme
import org.havenapp.neruppu.core.ui.theme.TextPrimary
import org.havenapp.neruppu.core.ui.theme.TextSecondary
import org.havenapp.neruppu.ui.components.ScreenHeader

@Composable
fun SettingsScreen(
    motionEnabled: Boolean,
    onMotionToggle: (Boolean) -> Unit,
    soundEnabled: Boolean,
    onSoundToggle: (Boolean) -> Unit,
    lightEnabled: Boolean,
    onLightToggle: (Boolean) -> Unit,
    motionSensitivity: Float,
    onMotionSensitivityChange: (Float) -> Unit,
    soundThreshold: Float,
    onSoundThresholdChange: (Float) -> Unit,
    pushAlerts: Boolean,
    onPushAlertsToggle: (Boolean) -> Unit,
    savePhotos: Boolean,
    onSavePhotosToggle: (Boolean) -> Unit,
    telegramViewModel: TelegramSettingsViewModel = hiltViewModel(),
    matrixViewModel: MatrixSettingsViewModel = hiltViewModel(),
    deletePasswordViewModel: DeletePasswordSettingsViewModel = hiltViewModel()
) {
    val telegramUiState by telegramViewModel.uiState.collectAsState()
    val matrixUiState by matrixViewModel.uiState.collectAsState()
    val deletePasswordUiState by deletePasswordViewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    var showTelegramConfig by remember { mutableStateOf(false) }
    // Matrix UI已屏蔽
    // var showMatrixConfig by remember { mutableStateOf(false) }
    var showSetupPasswordDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showRemovePasswordDialog by remember { mutableStateOf(false) }

    var setupNewPassword by remember { mutableStateOf("") }
    var setupConfirmPassword by remember { mutableStateOf("") }
    var changeCurrentPassword by remember { mutableStateOf("") }
    var changeNewPassword by remember { mutableStateOf("") }
    var changeConfirmPassword by remember { mutableStateOf("") }
    var removeCurrentPassword by remember { mutableStateOf("") }

    LaunchedEffect(deletePasswordUiState.successMessage, deletePasswordUiState.errorMessage) {
        val message = deletePasswordUiState.successMessage ?: deletePasswordUiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = message,
            duration = SnackbarDuration.Short
        )
        deletePasswordViewModel.clearMessages()
    }

    val telegramFields = listOf(
        IntegrationField(
            label = stringResource(R.string.label_bot_token),
            placeholder = "123456:ABC-DEF...",
            value = telegramUiState.botToken,
            onValueChange = telegramViewModel::onTokenChange,
            isPassword = true
        ),
        IntegrationField(
            label = stringResource(R.string.label_chat_id),
            placeholder = "123456789",
            value = telegramUiState.chatId,
            onValueChange = telegramViewModel::onChatIdChange
        )
    )

    // Matrix表单已屏蔽
    /*
    val matrixFields = listOf(
        IntegrationField(
            label = stringResource(R.string.label_homeserver_url),
            placeholder = "https://matrix.org",
            value = matrixUiState.homeserverUrl,
            onValueChange = matrixViewModel::onHomeserverChange
        ),
        IntegrationField(
            label = stringResource(R.string.label_room_id),
            placeholder = "!abc123:matrix.org",
            value = matrixUiState.roomId,
            onValueChange = matrixViewModel::onRoomIdChange
        ),
        IntegrationField(
            label = stringResource(R.string.label_access_token),
            placeholder = "syt_...",
            value = matrixUiState.accessToken,
            onValueChange = matrixViewModel::onTokenChange,
            isPassword = true
        )
    )
    */

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundPrimary,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScreenHeader(title = stringResource(R.string.nav_settings))
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                SectionTitle(stringResource(R.string.section_sensors))
                SettingsList {
                    SettingRow(
                        icon = Icons.Default.CameraAlt,
                        label = stringResource(R.string.motion_detection),
                        subLabel = stringResource(R.string.motion_detection_sub),
                        checked = motionEnabled,
                        onCheckedChange = onMotionToggle
                    )
                    SettingRow(
                        icon = Icons.Default.Mic,
                        label = stringResource(R.string.acoustic_monitor),
                        subLabel = stringResource(R.string.acoustic_monitor_sub),
                        checked = soundEnabled,
                        onCheckedChange = onSoundToggle
                    )
                    SettingRow(
                        icon = Icons.Default.WbSunny,
                        label = stringResource(R.string.luminosity),
                        subLabel = stringResource(R.string.luminosity_sub),
                        checked = lightEnabled,
                        onCheckedChange = onLightToggle
                    )
                }

                SectionTitle(stringResource(R.string.section_sensitivity))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BackgroundSecondary, RoundedCornerShape(12.dp))
                        .border(0.5.dp, BorderTertiary, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    SliderWrap(
                        label = stringResource(R.string.motion_threshold),
                        value = motionSensitivity,
                        onValueChange = onMotionSensitivityChange,
                        displayValue = if (motionSensitivity < 0.3f) stringResource(R.string.low) else if (motionSensitivity < 0.7f) stringResource(R.string.medium) else stringResource(R.string.high),
                        color = NeruppuOrange
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SliderWrap(
                        label = stringResource(R.string.sound_threshold),
                        value = soundThreshold,
                        onValueChange = onSoundThresholdChange,
                        displayValue = "${(soundThreshold * 100).toInt()} dB",
                        color = NeruppuBlue
                    )
                }

                SectionTitle(stringResource(R.string.section_notifications))
                SettingsList {
                    SettingRow(
                        icon = Icons.Default.Notifications,
                        label = stringResource(R.string.push_alerts),
                        subLabel = stringResource(R.string.push_alerts_sub),
                        checked = pushAlerts,
                        onCheckedChange = onPushAlertsToggle
                    )
                    SettingRow(
                        icon = Icons.Default.Photo,
                        label = stringResource(R.string.save_photos),
                        subLabel = stringResource(R.string.save_photos_sub),
                        checked = savePhotos,
                        onCheckedChange = onSavePhotosToggle
                    )
                }

                SectionTitle(stringResource(R.string.section_log_deletion))
                DeletePasswordManagementRow(
                    hasPassword = deletePasswordUiState.hasPassword,
                    onSetClick = { showSetupPasswordDialog = true },
                    onChangeClick = { showChangePasswordDialog = true },
                    onRemoveClick = { showRemovePasswordDialog = true }
                )

                SectionTitle(stringResource(R.string.section_integrations))
                SettingsList {
                    IntegrationSettingRow(
                        icon = Icons.Default.Send,
                        label = stringResource(R.string.telegram_alerts),
                        isConfigured = telegramUiState.isSaved,
                        onClick = { showTelegramConfig = true }
                    )
                    // Matrix入口注释隐藏
                    /*
                    IntegrationSettingRow(
                        icon = Icons.Default.Message,
                        label = stringResource(R.string.matrix_alerts),
                        isConfigured = matrixUiState.isSaved,
                        onClick = { showMatrixConfig = true }
                    )
                    */
                }
            }
        }
    }

    PasswordManagementDialog(
        title = stringResource(R.string.dialog_set_del_pw_title),
        description = stringResource(R.string.dialog_set_del_pw_desc),
        fields = listOf(
            PasswordField(
                label = stringResource(R.string.label_new_password),
                value = setupNewPassword,
                onValueChange = { setupNewPassword = it },
                isPassword = true
            ),
            PasswordField(
                label = stringResource(R.string.label_confirm_password),
                value = setupConfirmPassword,
                onValueChange = { setupConfirmPassword = it },
                isPassword = true
            )
        ),
        confirmText = stringResource(R.string.action_set_password),
        isVisible = showSetupPasswordDialog,
        onConfirm = {
            deletePasswordViewModel.setPassword(setupNewPassword, setupConfirmPassword) {
                showSetupPasswordDialog = false
                setupNewPassword = ""
                setupConfirmPassword = ""
            }
        },
        onDismiss = {
            showSetupPasswordDialog = false
            setupNewPassword = ""
            setupConfirmPassword = ""
        }
    )

    PasswordManagementDialog(
        title = stringResource(R.string.dialog_change_del_pw_title),
        description = stringResource(R.string.dialog_change_del_pw_desc),
        fields = listOf(
            PasswordField(
                label = stringResource(R.string.label_current_password),
                value = changeCurrentPassword,
                onValueChange = { changeCurrentPassword = it },
                isPassword = true
            ),
            PasswordField(
                label = stringResource(R.string.label_new_password),
                value = changeNewPassword,
                onValueChange = { changeNewPassword = it },
                isPassword = true
            ),
            PasswordField(
                label = stringResource(R.string.label_confirm_password),
                value = changeConfirmPassword,
                onValueChange = { changeConfirmPassword = it },
                isPassword = true
            )
        ),
        confirmText = stringResource(R.string.action_change_password),
        isVisible = showChangePasswordDialog,
        onConfirm = {
            deletePasswordViewModel.changePassword(changeCurrentPassword, changeNewPassword, changeConfirmPassword) {
                showChangePasswordDialog = false
                changeCurrentPassword = ""
                changeNewPassword = ""
                changeConfirmPassword = ""
            }
        },
        onDismiss = {
            showChangePasswordDialog = false
            changeCurrentPassword = ""
            changeNewPassword = ""
            changeConfirmPassword = ""
        }
    )

    PasswordManagementDialog(
        title = stringResource(R.string.dialog_remove_del_pw_title),
        description = stringResource(R.string.dialog_remove_del_pw_desc),
        fields = listOf(
            PasswordField(
                label = stringResource(R.string.label_current_password),
                value = removeCurrentPassword,
                onValueChange = { removeCurrentPassword = it },
                isPassword = true
            )
        ),
        confirmText = stringResource(R.string.action_remove_password),
        isVisible = showRemovePasswordDialog,
        onConfirm = {
            deletePasswordViewModel.removePassword(removeCurrentPassword) {
                showRemovePasswordDialog = false
                removeCurrentPassword = ""
            }
        },
        onDismiss = {
            showRemovePasswordDialog = false
            removeCurrentPassword = ""
        }
    )

    IntegrationConfigPopup(
        integrationType = IntegrationType.TELEGRAM,
        isVisible = showTelegramConfig,
        onDismiss = { showTelegramConfig = false },
        uiState = telegramUiState,
        actions = telegramViewModel,
        fields = telegramFields,
        descriptionText = stringResource(R.string.telegram_desc)
    )

    // Matrix配置弹窗注释屏蔽
    /*
    IntegrationConfigPopup(
        integrationType = IntegrationType.MATRIX,
        isVisible = showMatrixConfig,
        onDismiss = { showMatrixConfig = false },
        uiState = matrixUiState,
        actions = matrixViewModel,
        fields = matrixFields,
        descriptionText = stringResource(R.string.matrix_desc)
    )
    */
}

@Composable
fun DeletePasswordManagementRow(
    hasPassword: Boolean,
    onSetClick: () -> Unit,
    onChangeClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundSecondary, RoundedCornerShape(12.dp))
            .border(0.5.dp, BorderTertiary, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Shield,
            contentDescription = null,
            tint = if (hasPassword) NeruppuGreen else TextSecondary,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                stringResource(R.string.delete_password),
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                if (hasPassword) stringResource(R.string.delete_password_required_desc) else stringResource(R.string.delete_password_set_desc),
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onSetClick,
            enabled = !hasPassword,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeruppuOrange)
        ) {
            Text(stringResource(R.string.btn_set), fontWeight = FontWeight.SemiBold)
        }
        Button(
            onClick = onChangeClick,
            enabled = hasPassword,
        
