package com.monostudio.launcher.ui

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ColorMatrix as AndroidColorMatrix
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monostudio.launcher.data.LaunchableApp
import com.monostudio.launcher.data.StudioProject
import com.monostudio.launcher.data.StudioProjectStore
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherScreen(
    apps: List<LaunchableApp>,
    isLoading: Boolean,
    isDefaultHome: Boolean,
    projectStore: StudioProjectStore,
    onRequestDefaultHome: () -> Unit,
    onOpenApp: (LaunchableApp) -> Unit
) {
    var showDrawer by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var screen by remember { mutableStateOf("home") }
    var projects by remember { mutableStateOf(projectStore.allProjects()) }
    var currentProject by remember { mutableStateOf<StudioProject?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = LocalDateTime.now()
        }
    }

    val filteredApps = remember(apps, searchQuery) {
        apps.filter { it.label.contains(searchQuery.trim(), ignoreCase = true) }
    }
    val timeText = remember(now) { now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())) }
    val dateText = remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEEE، d MMMM", Locale("ar")))
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent,
        bottomBar = {
            if (!showDrawer) {
                NavigationBar(containerColor = Color(0xFF0C0C0C)) {
                    NavigationBarItem(
                        selected = screen == "home",
                        onClick = { screen = "home" },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text("الرئيسية") }
                    )
                    NavigationBarItem(
                        selected = showDrawer,
                        onClick = { showDrawer = true },
                        icon = { Icon(Icons.Filled.Apps, contentDescription = null) },
                        label = { Text("التطبيقات") }
                    )
                    NavigationBarItem(
                        selected = screen == "studio",
                        onClick = {
                            val project = projectStore.allProjects().firstOrNull()
                                ?: projectStore.createProject("تصميم جديد")
                            projects = projectStore.allProjects()
                            currentProject = project
                            screen = "studio"
                        },
                        icon = { Icon(Icons.Filled.Brush, contentDescription = null) },
                        label = { Text("الاستوديو") }
                    )
                    NavigationBarItem(
                        selected = screen == "projects",
                        onClick = {
                            projects = projectStore.allProjects()
                            screen = "projects"
                        },
                        icon = { Icon(Icons.Filled.Folder, contentDescription = null) },
                        label = { Text("المشاريع") }
                    )
                    NavigationBarItem(
                        selected = screen == "settings",
                        onClick = { screen = "settings" },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                        label = { Text("الإعدادات") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF191919), Color(0xFF080808), Color(0xFF030303))
                    )
                )
                .padding(innerPadding)
        ) {
            if (showDrawer) {
                AppDrawer(
                    apps = filteredApps,
                    isLoading = isLoading,
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onBack = {
                        showDrawer = false
                        searchQuery = ""
                    },
                    onOpenApp = onOpenApp
                )
            } else if (screen == "studio" && currentProject != null) {
                CreativeStudioScreen(
                    initialProject = currentProject!!,
                    onBack = {
                        currentProject?.let { projectStore.saveProject(it) }
                        projects = projectStore.allProjects()
                        currentProject = null
                        screen = "projects"
                    },
                    onSave = { project ->
                        projectStore.saveProject(project)
                        currentProject = project
                        projects = projectStore.allProjects()
                    }
                )
            } else if (screen == "projects") {
                ProjectsScreen(
                    projects = projects,
                    onBack = { screen = "home" },
                    onCreate = { name ->
                        val project = projectStore.createProject(name)
                        projects = projectStore.allProjects()
                        currentProject = project
                        screen = "studio"
                    },
                    onOpen = { project ->
                        currentProject = project
                        screen = "studio"
                    },
                    onDelete = { project ->
                        projectStore.deleteProject(project.id)
                        projects = projectStore.allProjects()
                    }
                )
            } else if (screen == "settings") {
                LauncherSettingsScreen(
                    isDefaultHome = isDefaultHome,
                    onBack = { screen = "home" },
                    onRequestDefaultHome = onRequestDefaultHome
                )
            } else {
                HomeScreen(
                    apps = apps,
                    timeText = timeText,
                    dateText = dateText,
                    isDefaultHome = isDefaultHome,
                    onOpenDrawer = { showDrawer = true },
                    onRequestDefaultHome = onRequestDefaultHome,
                    onOpenApp = onOpenApp
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    apps: List<LaunchableApp>,
    timeText: String,
    dateText: String,
    isDefaultHome: Boolean,
    onOpenDrawer: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenApp: (LaunchableApp) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MONO STUDIO",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "LAUNCHER",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFAAAAAA),
                    letterSpacing = 3.sp
                )
            }
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Filled.Apps, contentDescription = "جميع التطبيقات", tint = Color.White)
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = CircleShape, color = Color(0xFF242424)) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = null,
                        tint = Color(0xFFE5E5E5),
                        modifier = Modifier.padding(14.dp).size(28.dp)
                    )
                }
                Text(
                    text = timeText,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp
                )
                Text(text = dateText, color = Color(0xFFBDBDBD), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "واجهة هادئة، تطبيقاتك في متناولك",
                    color = Color(0xFF858585),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (!isDefaultHome) {
            Button(
                onClick = onRequestDefaultHome,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE8E8E8),
                    contentColor = Color(0xFF101010)
                )
            ) {
                Text("تعيين كمشغّل الشاشة الرئيسية", fontWeight = FontWeight.SemiBold)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("تطبيقاتك", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("${apps.size}", color = Color(0xFF9E9E9E), style = MaterialTheme.typography.labelLarge)
        }

        if (apps.isEmpty()) {
            Text("لم يتم العثور على تطبيقات قابلة للتشغيل.", color = Color(0xFFAAAAAA))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 72.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(apps.take(8), key = { it.packageName + it.activityName }) { app ->
                    AppTile(app = app, onClick = { onOpenApp(app) })
                }
            }
        }

        Button(
            onClick = onOpenDrawer,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF202020),
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Filled.Apps, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("كل التطبيقات")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppDrawer(
    apps: List<LaunchableApp>,
    isLoading: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenApp: (LaunchableApp) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
            }
            Text(
                "جميع التطبيقات",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Filled.Settings, contentDescription = null, tint = Color(0xFF8E8E8E))
        }

        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            placeholder = { Text("ابحث عن تطبيق", color = Color(0xFF888888)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFAAAAAA),
                unfocusedBorderColor = Color(0xFF383838),
                cursorColor = Color.White,
                focusedLeadingIconColor = Color.White,
                unfocusedLeadingIconColor = Color(0xFFAAAAAA)
            )
        )
        Spacer(Modifier.height(12.dp))

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else if (apps.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("لا توجد نتائج مطابقة.", color = Color(0xFFAAAAAA))
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 78.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(apps, key = { it.packageName + it.activityName }) { app ->
                    AppTile(app = app, onClick = { onOpenApp(app) })
                }
            }
        }
    }
}

@Composable
private fun AppTile(app: LaunchableApp, onClick: () -> Unit) {
    val iconBitmap = remember(app.packageName, app.activityName) { app.icon.toImageBitmap() }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF171717)),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Image(
                bitmap = iconBitmap,
                contentDescription = null,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp)),
                colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            )
            Text(
                text = app.label,
                color = Color(0xFFE7E7E7),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun Drawable.toImageBitmap(): ImageBitmap {
    val width = intrinsicWidth.coerceIn(1, 192)
    val height = intrinsicHeight.coerceIn(1, 192)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val oldBounds = bounds
    setBounds(0, 0, width, height)
    draw(canvas)
    setBounds(oldBounds)
    return bitmap.asImageBitmap()
}
