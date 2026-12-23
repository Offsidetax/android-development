package com.example.playlistmaker.ui.setting

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playlistmaker.R
import com.example.playlistmaker.ui.theme.HeaderBlue
import com.example.playlistmaker.ui.theme.IconSecondary
import com.example.playlistmaker.ui.theme.SearchFieldBg
import com.example.playlistmaker.ui.theme.SwitchTrackBlue
import com.example.playlistmaker.ui.theme.TextPrimary
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier.Companion
) {
    val context = LocalContext.current

    val shareMessage = stringResource(R.string.share_app_message)
    val supportEmail = stringResource(R.string.support_email)
    val supportSubject = stringResource(R.string.support_email_subject)
    val supportBody = stringResource(R.string.support_email_body)
    val agreementUrl = stringResource(R.string.user_agreement_url)
    val noAppFoundMessage = stringResource(R.string.no_app_found)

    var isDarkTheme by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Companion.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Верхняя панель: стрелка назад и заголовок «Настройки»
        Row(
            modifier = Modifier.Companion
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.Companion.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back_button_description),
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.Companion.width(12.dp))
            Text(
                text = stringResource(R.string.settings_title),
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Companion.Medium
            )
        }

        Spacer(modifier = Modifier.Companion.height(16.dp))

        // Тёмная тема
        Row(
            modifier = Modifier.Companion
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Companion.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dark_theme),
                color = TextPrimary,
                fontSize = 16.sp
            )
            Switch(
                checked = isDarkTheme,
                onCheckedChange = { isDarkTheme = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = HeaderBlue,
                    checkedTrackColor = SwitchTrackBlue,
                    checkedBorderColor = Color.Companion.Transparent,
                    uncheckedThumbColor = IconSecondary,
                    uncheckedTrackColor = SearchFieldBg,
                    uncheckedBorderColor = Color.Companion.Transparent
                )
            )
        }

        // Поделиться приложением
        SettingsItemRow(
            title = stringResource(R.string.share_app),
            onClick = {
                shareApp(
                    context = context,
                    message = shareMessage,
                    errorMessage = noAppFoundMessage
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = IconSecondary,
                    modifier = Modifier.Companion.size(24.dp)
                )
            }
        )

        // Написать разработчикам
        SettingsItemRow(
            title = stringResource(R.string.support),
            onClick = {
                sendEmailToSupport(
                    context = context,
                    email = supportEmail,
                    subject = supportSubject,
                    body = supportBody,
                    errorMessage = noAppFoundMessage
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = IconSecondary,
                    modifier = Modifier.Companion.size(24.dp)
                )
            }
        )

        // Пользовательское соглашение
        SettingsItemRow(
            title = stringResource(R.string.user_agreement),
            onClick = {
                openUserAgreement(
                    context = context,
                    url = agreementUrl,
                    errorMessage = noAppFoundMessage
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = IconSecondary,
                    modifier = Modifier.Companion.size(24.dp)
                )
            }
        )
    }
}

@Composable
private fun SettingsItemRow(
    title: String,
    onClick: () -> Unit,
    trailingIcon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.Companion
            .fillMaxWidth()
            .height(60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Companion.CenterVertically
    ) {
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 16.sp
        )
        trailingIcon()
    }
}

private fun shareApp(
    context: Context,
    message: String,
    errorMessage: String
) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    startActivitySafely(context, Intent.createChooser(sendIntent, null), errorMessage)
}

private fun sendEmailToSupport(
    context: Context,
    email: String,
    subject: String,
    body: String,
    errorMessage: String
) {
    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    startActivitySafely(context, emailIntent, errorMessage)
}

private fun openUserAgreement(
    context: Context,
    url: String,
    errorMessage: String
) {
    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    startActivitySafely(context, browserIntent, errorMessage)
}

private fun startActivitySafely(
    context: Context,
    intent: Intent,
    errorMessage: String
) {
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen(onBackClick = {})
}