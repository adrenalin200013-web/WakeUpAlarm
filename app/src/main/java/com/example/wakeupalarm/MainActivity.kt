package com.example.wakeupalarm

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WakeUpAppTheme {
                WakeUpAppFlow()
            }
        }
    }
}

@Composable
fun WakeUpAppTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = Color(0xFFFFB4A2),
        onPrimary = Color(0xFF3B1810),
        surface = Color(0xFF1E1A24),
        onSurface = Color.White
    )
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@Composable
fun WakeUpAppFlow() {
    var currentScreen by remember { mutableIntStateOf(1) }
    val context = LocalContext.current

    BackHandler(enabled = currentScreen > 1) {
        currentScreen -= 1
    }

    when (currentScreen) {
        1 -> WelcomeScreen(
            onContinueClick = { currentScreen = 2 }
        )
        2 -> AlarmInputScreen(
            onNextClick = { finalMessage ->
                copyToClipboard(context, finalMessage)
                currentScreen = 3
            }
        )
        3 -> FinishScreen(
            onNextClick = {
                openTelegramChatAndFinish(context)
            }
        )
    }
}

@Composable
fun ScreenBackground(
    @DrawableRes backgroundResId: Int,
    overlayAlpha: Float = 0.35f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = backgroundResId),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = overlayAlpha))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            content = content
        )
    }
}

@Composable
fun WelcomeScreen(onContinueClick: () -> Unit) {
    ScreenBackground(
        backgroundResId = R.drawable.bg_screen_1,
        overlayAlpha = 0.30f
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.screen1_title),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(id = R.string.screen1_subtitle),
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                lineHeight = 26.sp
            )
        }

        WarmActionButton(
            text = stringResource(id = R.string.btn_continue),
            onClick = onContinueClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun AlarmInputScreen(onNextClick: (String) -> Unit) {
    val initialText = stringResource(id = R.string.initial_alarm_text)
    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        delay(150)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    ScreenBackground(
        backgroundResId = R.drawable.bg_screen_2,
        overlayAlpha = 0.42f
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.screen2_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = textFieldValue,
                onValueChange = { textFieldValue = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 18.sp,
                    color = Color.White,
                    lineHeight = 24.sp
                ),
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.input_hint),
                        color = Color.White.copy(alpha = 0.6f)
                    )
                },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFFFB4A2),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.6f),
                    focusedContainerColor = Color.Black.copy(alpha = 0.45f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.45f),
                    cursorColor = Color(0xFFFFB4A2)
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                minLines = 3,
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(24.dp))

            WarmActionButton(
                text = stringResource(id = R.string.btn_next),
                onClick = { onNextClick(textFieldValue.text) }
            )
        }
    }
}

@Composable
fun FinishScreen(onNextClick: () -> Unit) {
    ScreenBackground(
        backgroundResId = R.drawable.bg_screen_3,
        overlayAlpha = 0.35f
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.screen3_message),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )
        }

        WarmActionButton(
            text = stringResource(id = R.string.btn_open_telegram),
            onClick = onNextClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun WarmActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFFB4A2),
            contentColor = Color(0xFF3B1810)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(
        context.getString(R.string.clipboard_label),
        text
    )
    clipboard.setPrimaryClip(clip)
}

private fun openTelegramChatAndFinish(context: Context) {
    val chatUrl = context.getString(R.string.telegram_chat_url)
    val chatUri = Uri.parse(chatUrl)

    val telegramPackages = listOf(
        "org.telegram.messenger",
        "org.telegram.messenger.web",
        "org.thunderdog.challegram"
    )

    val pm = context.packageManager
    var targetIntent: Intent? = null

    for (pkg in telegramPackages) {
        val intent = Intent(Intent.ACTION_VIEW, chatUri).apply {
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (intent.resolveActivity(pm) != null) {
            targetIntent = intent
            break
        }
    }

    if (targetIntent == null) {
        val hasAnyTelegramClient = telegramPackages.any { pkg ->
            pm.getLaunchIntentForPackage(pkg) != null
        }

        if (hasAnyTelegramClient) {
            val genericViewIntent = Intent(Intent.ACTION_VIEW, chatUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (genericViewIntent.resolveActivity(pm) != null) {
                targetIntent = genericViewIntent
            }
        }
    }

    if (targetIntent != null) {
        context.startActivity(targetIntent)
        (context as? Activity)?.finish()
    } else {
        Toast.makeText(
            context,
            context.getString(R.string.telegram_not_installed),
            Toast.LENGTH_SHORT
        ).show()
    }
}
