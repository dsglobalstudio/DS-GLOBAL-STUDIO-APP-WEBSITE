package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemePreferences
import com.example.notifications.ReminderReceiver
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BrandFilmOverlay
import com.example.ui.screens.MainSanctuaryScaffold
import com.example.ui.theme.DSGlobalStudioTheme
import com.example.ui.theme.LuxuryTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderReceiver.ensureChannel(this)
        val themePreferences = ThemePreferences(applicationContext)

        setContent {
            DSGlobalStudioApp(themePreferences = themePreferences)
        }
    }
}

@Composable
private fun DSGlobalStudioApp(themePreferences: ThemePreferences) {
    val persistedTheme by themePreferences.selectedTheme
        .collectAsStateWithLifecycle(initialValue = LuxuryTheme.OBSIDIAN_GOLD)
    var filmThemeOverride by remember { mutableStateOf<LuxuryTheme?>(null) }
    var showBrandFilm by remember { mutableStateOf(false) }

    val activeTheme = filmThemeOverride ?: persistedTheme
    val scope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    DSGlobalStudioTheme(luxuryTheme = activeTheme) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                selectedTheme = persistedTheme,
                onSelectTheme = { theme ->
                    scope.launch { themePreferences.saveTheme(theme) }
                },
                onOpenBrandFilm = { showBrandFilm = true },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            )
        } else {
            val uid = user.uid
            val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Guest"
            key(uid) {
                MainSanctuaryScaffold(
                    currentUserId = uid,
                    displayName = displayName,
                    selectedTheme = persistedTheme,
                    themePreferences = themePreferences,
                    onThemeChanged = { theme ->
                        scope.launch { themePreferences.saveTheme(theme) }
                    },
                    onLaunchBrandFilm = { showBrandFilm = true },
                )
            }
        }

        AnimatedVisibility(
            visible = showBrandFilm,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            BrandFilmOverlay(
                initialTheme = persistedTheme,
                onMorphTheme = { filmThemeOverride = it },
                onClose = {
                    showBrandFilm = false
                    filmThemeOverride = null
                },
            )
        }
    }
}
