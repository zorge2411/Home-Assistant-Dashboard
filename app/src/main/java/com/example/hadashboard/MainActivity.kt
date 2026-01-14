package com.example.hadashboard

import android.content.Context
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

// DataStore extension
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
val KEY_HA_URL = stringPreferencesKey("ha_url")
val KEY_DARK_MODE = androidx.datastore.preferences.core.booleanPreferencesKey("dark_mode")
val KEY_FULL_SCREEN = androidx.datastore.preferences.core.booleanPreferencesKey("full_screen")

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initial Theme Setup (synchronous to prevent flash)
        runBlocking {
            val isDark = dataStore.data.map { it[KEY_DARK_MODE] ?: false }.first()
            val mode = if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            if (AppCompatDelegate.getDefaultNightMode() != mode) {
                AppCompatDelegate.setDefaultNightMode(mode)
            }
        }

        setContent {
            // Apply Material3 Theme based on the system config (which we now control via delegate)
            // Use isSystemInDarkTheme() to ensure we sync with AppCompatDelegate state
            val darkTheme = isSystemInDarkTheme()
            val colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
            
            MaterialTheme(colorScheme = colorScheme) {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    
    // Load URL from DataStore
    val savedUrl = remember(context) {
        context.dataStore.data.map { preferences ->
            preferences[KEY_HA_URL] ?: "https://home-assistant.io"
        }
    }.collectAsState(initial = "https://home-assistant.io")

    // Load Full Screen preference
    val isFullScreen = remember(context) {
        context.dataStore.data.map { preferences ->
            preferences[KEY_FULL_SCREEN] ?: false
        }
    }.collectAsState(initial = false)

    // Load Dark Mode state for the switch
    val isDarkMode = remember(context) {
        context.dataStore.data.map { preferences ->
            preferences[KEY_DARK_MODE] ?: false
        }
    }.collectAsState(initial = false)

    // State for the text field input
    var tempUrl by remember { mutableStateOf("") }
    
    // Update tempUrl when savedUrl loads (only once to avoid overwriting user input)
    LaunchedEffect(savedUrl.value) {
        if (tempUrl.isEmpty()) {
            tempUrl = savedUrl.value
        }
    }

    // Enable gestures ONLY if Full Screen is ON (to allow access to menu since TopBar is gone)
    // If Full Screen is OFF, we have the TopBar button, so we can disable gestures as requested previously.
    val enableGestures = isFullScreen.value

    ModalNavigationDrawer(
        gesturesEnabled = enableGestures,
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Settings", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = tempUrl,
                        onValueChange = { tempUrl = it },
                        label = { Text("Home Assistant URL") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Dark Mode Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Dark Mode")
                        Switch(
                            checked = isDarkMode.value,
                            onCheckedChange = { isChecked ->
                                scope.launch {
                                    context.dataStore.edit { settings ->
                                        settings[KEY_DARK_MODE] = isChecked
                                    }
                                    // Update Global Helper to force Day/Night change 
                                    val mode = if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                                    AppCompatDelegate.setDefaultNightMode(mode)
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Full Screen Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Full Screen")
                            Text(
                                "Hides top bar. Swipe from left to open menu.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isFullScreen.value,
                            onCheckedChange = { isChecked ->
                                scope.launch {
                                    context.dataStore.edit { settings ->
                                        settings[KEY_FULL_SCREEN] = isChecked
                                    }
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = {
                            scope.launch {
                                context.dataStore.edit { settings ->
                                    settings[KEY_HA_URL] = tempUrl
                                }
                                drawerState.close()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save & Reload")
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                // Only show TopBar if NOT in full screen mode
                if (!isFullScreen.value) {
                     TopAppBar(
                         title = { Text("HA Dashboard") },
                         navigationIcon = {
                             IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                 Icon(Icons.Default.Menu, contentDescription = "Menu")
                             }
                         }
                     )
                }
            }
        ) { innerPadding ->
            Surface(modifier = Modifier.padding(innerPadding)) {
                DashboardWebView(url = savedUrl.value)
            }
        }
    }
}

@Composable
fun DashboardWebView(url: String) {
    AndroidView(factory = { context ->
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true // Important for HA
            webViewClient = WebViewClient()
            loadUrl(url)
        }
    }, update = { webView ->
        if (webView.url != url) {
            webView.loadUrl(url)
        }
        // Native WebView will now automatically inherit the Activity's Night Configuration
    })
}
