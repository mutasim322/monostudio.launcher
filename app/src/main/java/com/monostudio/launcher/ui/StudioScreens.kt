package com.monostudio.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.consume
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monostudio.launcher.data.StudioItem
import com.monostudio.launcher.data.StudioItemKind
import com.monostudio.launcher.data.StudioProject
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CreativeStudioScreen(
    initialProject: StudioProject,
    onBack: () -> Unit,
    onSave: (StudioProject) -> Unit
) {
    var project by remember(initialProject.id) { mutableStateOf(initialProject) }
    var selectedItemId by remember(initialProject.id) { mutableStateOf<String?>(null) }
    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    val selectedItem = project.items.firstOrNull { it.id == selectedItemId }

    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            currentTime = LocalTime.now()
        }
    }

    fun updateItem(itemId: String, transform: (StudioItem) -> StudioItem) {
        project = project.copy(items = project.items.map { item ->
            if (item.id == itemId) transform(item) else item
        })
    }

    fun addItem(kind: StudioItemKind) {
        val index = project.items.size
        val text = when (kind) {
            StudioItemKind.TEXT -> "اضغط لتعديل النص"
            StudioItemKind.RECTANGLE -> ""
            StudioItemKind.CIRCLE -> ""
            StudioItemKind.CLOCK -> "الوقت"
        }
        val newItem = StudioItem(
            kind = kind,
            text = text,
            x = (0.08f + (index % 3) * 0.04f).coerceAtMost(0.60f),
            y = (0.12f + (index % 4) * 0.13f).coerceAtMost(0.62f)
        )
        project = project.copy(items = project.items + newItem)
        selectedItemId = newItem.id
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("CREATIVE STUDIO", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9B9B9B), letterSpacing = 1.5.sp)
                Text(project.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = { onSave(project) }) {
                Icon(Icons.Filled.Save, contentDescription = "حفظ المشروع", tint = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(410.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF141414))
            ) {
                val canvasWidth = maxWidth
                val canvasHeight = maxHeight
                val widthPx = with(androidx.compose.ui.platform.LocalDensity.current) { canvasWidth.toPx() }
                val heightPx = with(androidx.compose.ui.platform.LocalDensity.current) { canvasHeight.toPx() }

                if (project.items.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text("مساحة التصميم", style = MaterialTheme.typography.titleMedium, color = Color(0xFFD6D6D6))
                        Text("أضف عنصرًا من الأدوات أسفل المعاينة", style = MaterialTheme.typography.bodySmall, color = Color(0xFF888888))
                    }
                }

                project.items.forEach { item ->
                    val itemWidth = canvasWidth * item.width.coerceIn(0.18f, 1f)
                    val itemHeight = canvasHeight * item.height.coerceIn(0.06f, 0.55f)
                    Box(
                        modifier = Modifier
                            .offset(x = canvasWidth * item.x, y = canvasHeight * item.y)
                            .widthIn(min = 48.dp, max = canvasWidth)
                            .size(width = itemWidth, height = itemHeight)
                            .clip(if (item.kind == StudioItemKind.CIRCLE) CircleShape else RoundedCornerShape(14.dp))
                            .background(
                                color = when (item.kind) {
                                    StudioItemKind.RECTANGLE -> Color(0xFF777777)
                                    StudioItemKind.CIRCLE -> Color(0xFF9A9A9A)
                                    else -> if (selectedItemId == item.id) Color(0xFF303030) else Color.Transparent
                                },
                                shape = if (item.kind == StudioItemKind.CIRCLE) CircleShape else RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedItemId = item.id }
                            .pointerInput(item.id, canvasWidth, canvasHeight) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val deltaX = if (widthPx > 0f) dragAmount.x / widthPx else 0f
                                    val deltaY = if (heightPx > 0f) dragAmount.y / heightPx else 0f
                                    selectedItemId = item.id
                                    updateItem(item.id) { current ->
                                        current.copy(
                                            x = (current.x + deltaX).coerceIn(0f, (1f - current.width).coerceAtLeast(0f)),
                                            y = (current.y + deltaY).coerceIn(0f, (1f - current.height).coerceAtLeast(0f))
                                        )
                                    }
                                }
                            }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (item.kind) {
                            StudioItemKind.TEXT -> Text(
                                item.text,
                                color = Color.White,
                                fontSize = item.fontSize.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            StudioItemKind.CLOCK -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    currentTime.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())),
                                    color = Color.White,
                                    fontSize = item.fontSize.sp,
                                    fontWeight = FontWeight.Light
                                )
                                Text("ساعة رقمية", color = Color(0xFFBDBDBD), style = MaterialTheme.typography.labelSmall)
                            }
                            StudioItemKind.RECTANGLE, StudioItemKind.CIRCLE -> Unit
                        }
                    }
                }
            }

            Text("إضافة عنصر", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToolButton("نص", onClick = { addItem(StudioItemKind.TEXT) })
                ToolButton("مستطيل", onClick = { addItem(StudioItemKind.RECTANGLE) })
                ToolButton("دائرة", onClick = { addItem(StudioItemKind.CIRCLE) })
                ToolButton("ساعة", onClick = { addItem(StudioItemKind.CLOCK) })
            }

            if (selectedItem != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151515))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("خصائص العنصر", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                project = project.copy(items = project.items.filterNot { it.id == selectedItem.id })
                                selectedItemId = null
                            }) {
                                Icon(Icons.Filled.Delete, contentDescription = "حذف العنصر", tint = Color(0xFFCCCCCC))
                            }
                        }
                        if (selectedItem.kind == StudioItemKind.TEXT) {
                            OutlinedTextField(
                                value = selectedItem.text,
                                onValueChange = { value -> updateItem(selectedItem.id) { it.copy(text = value) } },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("النص") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFFBDBDBD),
                                    unfocusedBorderColor = Color(0xFF444444),
                                    focusedLabelColor = Color(0xFFDDDDDD),
                                    unfocusedLabelColor = Color(0xFF888888),
                                    cursorColor = Color.White
                                )
                            )
                        }
                        if (selectedItem.kind == StudioItemKind.TEXT || selectedItem.kind == StudioItemKind.CLOCK) {
                            Text("حجم الخط: ${selectedItem.fontSize.toInt()}", color = Color(0xFFCCCCCC), style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = selectedItem.fontSize.coerceIn(14f, 48f),
                                onValueChange = { value -> updateItem(selectedItem.id) { it.copy(fontSize = value) } },
                                valueRange = 14f..48f
                            )
                        }
                    }
                }
            }

            Text("الطبقات · ${project.items.size}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            if (project.items.isEmpty()) {
                Text("ستظهر طبقات التصميم هنا بعد إضافة العناصر.", color = Color(0xFF888888), style = MaterialTheme.typography.bodySmall)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    project.items.asReversed().forEachIndexed { reverseIndex, item ->
                        val layerNumber = project.items.size - reverseIndex
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedItemId = item.id },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedItemId == item.id) Color(0xFF303030) else Color(0xFF151515)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("$layerNumber", color = Color(0xFF888888), style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    layerName(item),
                                    modifier = Modifier.weight(1f),
                                    color = Color(0xFFE0E0E0),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(item.kind.name, color = Color(0xFF888888), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        Button(
            onClick = { onSave(project) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8E8E8), contentColor = Color(0xFF101010))
        ) {
            Icon(Icons.Filled.Save, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("حفظ المشروع")
        }
    }
}

@Composable
private fun ToolButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF252525), contentColor = Color.White)
    ) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(5.dp))
        Text(label)
    }
}

@Composable
fun ProjectsScreen(
    projects: List<StudioProject>,
    onBack: () -> Unit,
    onCreate: (String) -> Unit,
    onOpen: (StudioProject) -> Unit,
    onDelete: (StudioProject) -> Unit
) {
    var projectName by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
            }
            Column {
                Text("إدارة المشاريع", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text("مشاريع محفوظة على هذا الجهاز", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909090))
            }
        }
        OutlinedTextField(
            value = projectName,
            onValueChange = { projectName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("اسم المشروع") },
            placeholder = { Text("مثال: واجهتي الليلية") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFBDBDBD),
                unfocusedBorderColor = Color(0xFF444444),
                focusedLabelColor = Color(0xFFDDDDDD),
                unfocusedLabelColor = Color(0xFF888888),
                cursorColor = Color.White
            )
        )
        Button(
            onClick = {
                onCreate(projectName)
                projectName = ""
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8E8E8), contentColor = Color(0xFF101010))
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("إنشاء مشروع جديد")
        }
        Text("مشاريعي · ${projects.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

        if (projects.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151515))
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("لا توجد مشاريع محفوظة بعد", fontWeight = FontWeight.SemiBold)
                    Text("أنشئ مشروعًا لبدء تصميم واجهتك الأولى.", color = Color(0xFF929292), style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            projects.forEach { project ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151515))
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(project.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${project.items.size} عنصر · محفوظ على الجهاز", color = Color(0xFF999999), style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onOpen(project) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF353535), contentColor = Color.White)
                            ) { Text("فتح وتعديل") }
                            IconButton(onClick = { onDelete(project) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "حذف المشروع", tint = Color(0xFFBDBDBD))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LauncherSettingsScreen(
    isDefaultHome: Boolean,
    onBack: () -> Unit,
    onRequestDefaultHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
            }
            Text("الإعدادات", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151515))
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("مشغّل الشاشة الرئيسية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    if (isDefaultHome) "Mono Studio Launcher هو المشغّل الافتراضي حاليًا." else "التطبيق ليس المشغّل الافتراضي بعد.",
                    color = Color(0xFFAAAAAA),
                    style = MaterialTheme.typography.bodySmall
                )
                if (!isDefaultHome) {
                    Button(
                        onClick = onRequestDefaultHome,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8E8E8), contentColor = Color(0xFF101010))
                    ) { Text("تعيينه كمشغّل افتراضي") }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151515))
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("معلومات التطبيق", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Mono Studio Launcher", color = Color(0xFFBBBBBB))
                Text("com.monostudio.launcher · الإصدار 0.2", color = Color(0xFF858585), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun layerName(item: StudioItem): String = when (item.kind) {
    StudioItemKind.TEXT -> item.text.ifBlank { "نص" }
    StudioItemKind.RECTANGLE -> "مستطيل"
    StudioItemKind.CIRCLE -> "دائرة"
    StudioItemKind.CLOCK -> "ساعة رقمية"
}
