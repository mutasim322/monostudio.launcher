package com.monostudio.launcher

import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.monostudio.launcher.data.AppCatalog
import com.monostudio.launcher.data.LaunchableApp
import com.monostudio.launcher.data.StudioProjectStore
import com.monostudio.launcher.ui.LauncherScreen
import com.monostudio.launcher.ui.MonoStudioTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MonoStudioTheme {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val projectStore = remember(context) { StudioProjectStore(context) }
                var apps by remember { mutableStateOf<List<LaunchableApp>>(emptyList()) }
                var isLoading by remember { mutableStateOf(true) }
                var isDefaultHome by remember { mutableStateOf(isDefaultHomeApp()) }

                val homeRoleRequest = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) {
                    isDefaultHome = isDefaultHomeApp()
                }

                androidx.compose.runtime.LaunchedEffect(Unit) {
                    apps = withContext(Dispatchers.IO) {
                        AppCatalog(context).loadLaunchableApps()
                    }
                    isLoading = false
                }

                LauncherScreen(
                    apps = apps,
                    isLoading = isLoading,
                    isDefaultHome = isDefaultHome,
                    projectStore = projectStore,
                    onRequestDefaultHome = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            val roleManager = getSystemService(RoleManager::class.java)
                            if (roleManager?.isRoleAvailable(RoleManager.ROLE_HOME) == true) {
                                homeRoleRequest.launch(
                                    roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                                )
                            } else {
                                openHomeSettings()
                            }
                        } else {
                            openHomeSettings()
                        }
                    },
                    onOpenApp = { app ->
                        scope.launch(Dispatchers.IO) {
                            AppCatalog(context).launch(app)
                        }
                    }
                )
            }
        }
    }

    private fun isDefaultHomeApp(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            return roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        @Suppress("DEPRECATION")
        val resolved = packageManager.resolveActivity(homeIntent, 0)
        return resolved?.activityInfo?.packageName == packageName
    }

    private fun openHomeSettings() {
        runCatching {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }.onFailure {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }
}
