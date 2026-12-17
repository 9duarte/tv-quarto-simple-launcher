package com.example.tvquarto

import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.example.tvquarto.ui.theme.TvQuartoTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        startForegroundService(Intent(this, WakeService::class.java))
        setContent {
            TvQuartoTheme(isInDarkTheme = true) {
                var online by remember { mutableStateOf(hasInternet()) }
                var notFound by remember { mutableStateOf(false) }
                val focusRequester = remember { FocusRequester() }

                LaunchedEffect(Unit) {
                    while (true) {
                        online = hasInternet()
                        delay(1_000)
                    }
                }

                LaunchedEffect(online) {
                    if (online) focusRequester.requestFocus()
                }

                MenuScreen(
                    online = online,
                    notFound = notFound,
                    focusRequester = focusRequester,
                    onOpenVodafone = {
                        if (VodafoneLauncher.launch(this)) finish() else notFound = true
                    }
                )
            }
        }
    }

    private fun hasInternet(): Boolean {
        val cm = getSystemService(ConnectivityManager::class.java)
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MenuScreen(
    online: Boolean,
    notFound: Boolean,
    focusRequester: FocusRequester,
    onOpenVodafone: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), shape = RectangleShape) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            verticalArrangement = Arrangement.spacedBy(40.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (online) {
                    "Pressione OK para entrar na Vodafone"
                } else {
                    "A ligar à internet...\nAguarde um momento"
                },
                fontSize = 56.sp,
                lineHeight = 72.sp,
                textAlign = TextAlign.Center
            )
            if (online) {
                Button(
                    onClick = onOpenVodafone,
                    modifier = Modifier.focusRequester(focusRequester)
                ) {
                    Text("OK - Entrar na Vodafone", fontSize = 48.sp, lineHeight = 60.sp)
                }
            }
            if (notFound) {
                Text("App da Vodafone não encontrada.", fontSize = 36.sp, lineHeight = 46.sp)
            }
        }
    }
}

@Preview(name = "Com internet", widthDp = 960, heightDp = 540)
@Composable
fun MenuScreenOnlinePreview() {
    TvQuartoTheme(isInDarkTheme = true) {
        MenuScreen(online = true, notFound = false, focusRequester = remember { FocusRequester() }, onOpenVodafone = {})
    }
}

@Preview(name = "Sem internet", widthDp = 960, heightDp = 540)
@Composable
fun MenuScreenOfflinePreview() {
    TvQuartoTheme(isInDarkTheme = true) {
        MenuScreen(online = false, notFound = false, focusRequester = remember { FocusRequester() }, onOpenVodafone = {})
    }
}
