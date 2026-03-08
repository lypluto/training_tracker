package com.trainingtracker.ui.screens.exercise

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trainingtracker.R
import com.trainingtracker.data.AppDatabase
import com.trainingtracker.data.entity.WeightRecordEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
private val fullDateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ExerciseDetailScreen(
    database: AppDatabase,
    exerciseId: Long,
    currentLanguage: String,
    onBack: () -> Unit
) {
    val weightRecordDao = database.weightRecordDao()
    val records by weightRecordDao.getByExerciseFlow(exerciseId).collectAsState(initial = emptyList())
    var selectedDateMs by remember { mutableStateOf<Long?>(null) }
    var weightInput by remember { mutableStateOf("") }
    var isLb by remember { mutableStateOf(true) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    var recordToEdit by remember { mutableStateOf<WeightRecordEntity?>(null) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var displayCount by remember { mutableStateOf(10) }
    val scope = rememberCoroutineScope()
    val filteredRecords = remember(records, selectedYear) {
        records
            .filter { r ->
                selectedYear == null || Calendar.getInstance().apply { timeInMillis = r.date }.get(Calendar.YEAR) == selectedYear
            }
            .sortedByDescending { it.date }
    }
    val recordsForList = remember(filteredRecords, displayCount) {
        filteredRecords.take(displayCount)
    }
    val availableYears = remember(records) {
        records.map { r ->
            val c = Calendar.getInstance()
            c.timeInMillis = r.date
            c.get(Calendar.YEAR)
        }.distinct().sortedDescending()
    }
    androidx.compose.runtime.LaunchedEffect(selectedYear) {
        displayCount = 10
    }
    val exerciseEntity = remember(exerciseId) { mutableStateOf<com.trainingtracker.data.entity.ExerciseEntity?>(null) }
    androidx.compose.runtime.LaunchedEffect(exerciseId) {
        exerciseEntity.value = database.exerciseDao().getById(exerciseId)
    }
    val ex = exerciseEntity.value
    val measurementType = ex?.measurementType ?: "weight"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        val name = ex?.name ?: stringResource(R.string.exercise)
                        val nameZh = ex?.nameZh
                        if (currentLanguage == "zh") {
                            Text(nameZh ?: name)
                        } else {
                            Text(name)
                            if (currentLanguage == "bi" && nameZh != null) {
                                Text(nameZh, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .clickable { if (isEditMode) isEditMode = false }
        ) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    val progressStr = stringResource(R.string.progress)
                    val addRecordStr = stringResource(R.string.add_record)
                    val dateStr = stringResource(R.string.date)
                    val valueLabel = when (measurementType) {
                        "time" -> stringResource(R.string.duration_min)
                        "count" -> stringResource(R.string.count_reps)
                        else -> if (isLb) stringResource(R.string.weight_lb) else stringResource(R.string.weight_kg)
                    }
                    val saveRecordStr = stringResource(R.string.save_record)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            progressStr,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (measurementType == "weight") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
Text(stringResource(R.string.weight_unit_kg), style = MaterialTheme.typography.labelMedium)
                            Switch(
                                checked = isLb,
                                onCheckedChange = { isLb = it },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            Text(stringResource(R.string.weight_unit_lb), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    WeightChart(
                        records = filteredRecords,
                        measurementType = measurementType,
                        isLb = isLb,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        addRecordStr,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val dateToShow = (selectedDateMs ?: System.currentTimeMillis()).let { fullDateFormat.format(Date(it)) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = dateToShow,
                                onValueChange = { },
                                readOnly = true,
                                label = { Text(dateStr) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showDatePicker = true }
                            )
                        }
                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { weightInput = it },
                            label = { Text(valueLabel) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (measurementType == "count") KeyboardType.Number else KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            )
                        )
                    }
                    if (showDatePicker) {
                        DatePickerDialog(
                            initialMs = selectedDateMs ?: System.currentTimeMillis(),
                            onDismiss = { showDatePicker = false },
                            onDateSelected = {
                                selectedDateMs = it
                                showDatePicker = false
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    val valueNum = weightInput.toDoubleOrNull() ?: 0.0
                    androidx.compose.material3.Button(
                        onClick = {
                            val date = selectedDateMs ?: System.currentTimeMillis()
                            if (valueNum > 0 || (measurementType == "count" && valueNum >= 0)) {
                                scope.launch {
                                    val (kg, lb) = when (measurementType) {
                                        "time" -> Pair(valueNum, 0.0) // minutes in weightKg
                                        "count" -> Pair(valueNum, 0.0) // count in weightKg
                                        else -> Pair(
                                            if (isLb) valueNum / 2.20462 else valueNum,
                                            if (isLb) valueNum else valueNum * 2.20462
                                        )
                                    }
                                    weightRecordDao.insert(
                                        WeightRecordEntity(
                                            exerciseId = exerciseId,
                                            date = date,
                                            weightKg = kg,
                                            weightLb = lb
                                        )
                                    )
                                    weightInput = ""
                                    selectedDateMs = null
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = valueNum > 0 || (measurementType == "count" && valueNum >= 0)
                    ) {
                        Text(saveRecordStr)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.history_records),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        var yearMenuExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = yearMenuExpanded,
                            onExpandedChange = { yearMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = (selectedYear?.toString() ?: stringResource(R.string.year_all)),
                                onValueChange = { },
                                readOnly = true,
                                label = { Text(stringResource(R.string.year_filter)) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                                    .width(120.dp),
                                textStyle = MaterialTheme.typography.bodyMedium,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearMenuExpanded) }
                            )
                            ExposedDropdownMenu(
                                expanded = yearMenuExpanded,
                                onDismissRequest = { yearMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.year_all)) },
                                    onClick = {
                                        selectedYear = null
                                        yearMenuExpanded = false
                                    }
                                )
                                availableYears.forEach { y ->
                                    DropdownMenuItem(
                                        text = { Text(y.toString()) },
                                        onClick = {
                                            selectedYear = y
                                            yearMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            items(recordsForList, key = { it.id }) { record ->
                RecordItem(
                    record = record,
                    measurementType = measurementType,
                    isLb = isLb,
                    isEditMode = isEditMode,
                    onClick = { recordToEdit = record },
                    onLongClick = { isEditMode = true },
                    onDelete = {
                        scope.launch { weightRecordDao.delete(record) }
                    }
                )
            }
            if (filteredRecords.isNotEmpty() && filteredRecords.size > displayCount) {
                item(key = "more") {
                    androidx.compose.material3.OutlinedButton(
                        onClick = { displayCount += 10 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(stringResource(R.string.more))
                    }
                }
            }
        }
    }

    recordToEdit?.let { record ->
        EditRecordDialog(
            record = record,
            measurementType = measurementType,
            isLb = isLb,
            onDismiss = { recordToEdit = null },
            onSave = { newDate, newKg, newLb ->
                scope.launch {
                    weightRecordDao.update(
                        record.copy(date = newDate, weightKg = newKg, weightLb = newLb)
                    )
                    recordToEdit = null
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecordItem(
    record: WeightRecordEntity,
    measurementType: String,
    isLb: Boolean,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: () -> Unit
) {
    val valueText = when (measurementType) {
        "time" -> String.format(Locale.US, "%.0f min", record.weightKg)
        "count" -> String.format(Locale.US, "%.0f", record.weightKg)
        else -> if (isLb) String.format("%.1f lb", record.weightLb) else String.format("%.1f kg", record.weightKg)
    }
    val infiniteTransition = rememberInfiniteTransition(label = "shake")
    val rotation by infiniteTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    if (isEditMode) rotationZ = rotation
                }
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                ),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = fullDateFormat.format(Date(record.date)),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (isEditMode) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 0.dp, end = 0.dp)
                    .size(24.dp)
                    .clickable { onDelete() },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.error
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.delete),
                    modifier = Modifier.size(16.dp).padding(4.dp),
                    tint = MaterialTheme.colorScheme.onError
                )
            }
        }
    }
}

@Composable
private fun WeightChart(
    records: List<WeightRecordEntity>,
    measurementType: String,
    isLb: Boolean,
    modifier: Modifier = Modifier
) {
    val noRecordsStr = stringResource(R.string.no_records_yet)
    if (records.isEmpty()) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                noRecordsStr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val sorted = records.sortedBy { it.date }
    val values = sorted.map { r ->
        when (measurementType) {
            "time", "count" -> r.weightKg
            else -> if (isLb) r.weightLb else r.weightKg
        }
    }
    val valueFormat = when (measurementType) {
        "time" -> "%.0f"
        "count" -> "%.0f"
        else -> "%.1f"
    }
    
    val baseMin = values.minOrNull() ?: 0.0
    val baseMax = values.maxOrNull() ?: 0.0
    
    val minVal = (baseMin - 5.0).coerceAtLeast(0.0)
    val maxVal = baseMax + 5.0
    val range = (maxVal - minVal).coerceAtLeast(1.0)
    
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = labelColor, fontSize = 10.sp)
    val valueStyle = MaterialTheme.typography.labelSmall.copy(color = textColor, fontSize = 10.sp)
    
    val leftPadding = 50.dp
    val rightPadding = 24.dp
    val graphLeftPadding = 32.dp
    val scrollState = rememberScrollState()
    val hasScrolledToEnd = remember { mutableStateOf(false) }
    
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val outerPadding = 56.dp
    val availableWidth = (screenWidth - outerPadding - leftPadding).coerceAtLeast(200.dp)
    val nodeSpacing = (availableWidth / 8).coerceAtLeast(60.dp)
    val totalGraphWidth = graphLeftPadding + (nodeSpacing * (sorted.size - 1).coerceAtLeast(0)) + rightPadding

    androidx.compose.runtime.LaunchedEffect(scrollState.maxValue) {
        if (!hasScrolledToEnd.value && scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
            hasScrolledToEnd.value = true
        }
    }

    val padTop = 40f
    val padBottom = 40f

    Row(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .width(leftPadding)
                .fillMaxHeight()
        ) {
            val h = size.height
            val graphH = h - padTop - padBottom
            val ySteps = 5
            for (i in 0..ySteps) {
                val value = minVal + (range / ySteps) * i
                val y = h - padBottom - (i.toFloat() / ySteps) * graphH
                drawText(
                    textMeasurer = textMeasurer,
                    text = String.format(Locale.US, valueFormat, value),
                    style = labelStyle,
                    topLeft = Offset(10f, y - 15f)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scrollState)
        ) {
            Canvas(
                modifier = Modifier
                    .width(totalGraphWidth)
                    .weight(1f)
            ) {
                val w = size.width
                val h = size.height
                val graphH = h - padTop - padBottom
                
                val ySteps = 5
                val graphLeftPx = graphLeftPadding.toPx()
                for (i in 0..ySteps) {
                    val y = h - padBottom - (i.toFloat() / ySteps) * graphH
                    drawLine(
                        color = labelColor.copy(alpha = 0.1f),
                        start = Offset(graphLeftPx, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                val points = values.mapIndexed { i, v ->
                    val x = graphLeftPx + i.toFloat() * nodeSpacing.toPx()
                    val y = h - padBottom - ((v - minVal) / range).toFloat().coerceIn(0f, 1f) * graphH
                    Offset(x, y)
                }

                if (points.isNotEmpty()) {
                    val path = Path()
                    path.moveTo(points[0].x, points[0].y)
                    points.drop(1).forEach { path.lineTo(it.x, it.y) }
                    drawPath(path, lineColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
                    
                    points.forEachIndexed { i, p ->
                        drawCircle(dotColor, radius = 10f, center = p)
                        drawText(
                            textMeasurer = textMeasurer,
                            text = String.format(Locale.US, valueFormat, values[i]),
                            style = valueStyle,
                            topLeft = Offset((p.x - 20f).coerceAtLeast(4f), p.y - 40f)
                        )
                    }
                }
            }
            
            Box(modifier = Modifier.width(totalGraphWidth).height(24.dp)) {
                sorted.forEachIndexed { i, r ->
                    val x = graphLeftPadding + nodeSpacing * i
                    val startPadding = (x - 20.dp).coerceAtLeast(0.dp)
                    Text(
                        text = dateFormat.format(Date(r.date)),
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        modifier = Modifier
                            .padding(start = startPadding)
                            .width(40.dp)
                            .wrapContentSize(Alignment.Center)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditRecordDialog(
    record: WeightRecordEntity,
    measurementType: String,
    isLb: Boolean,
    onDismiss: () -> Unit,
    onSave: (dateMs: Long, weightKg: Double, weightLb: Double) -> Unit
) {
    var editDateMs by remember(record.id) { mutableStateOf(record.date) }
    var weightInput by remember(record.id) {
        mutableStateOf(
            when (measurementType) {
                "time" -> String.format(Locale.US, "%.0f", record.weightKg)
                "count" -> String.format(Locale.US, "%.0f", record.weightKg)
                else -> if (isLb) String.format(Locale.US, "%.2f", record.weightLb) else String.format(Locale.US, "%.2f", record.weightKg)
            }
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateStr = stringResource(R.string.date)
    val valueLabel = when (measurementType) {
        "time" -> stringResource(R.string.duration_min)
        "count" -> stringResource(R.string.count_reps)
        else -> if (isLb) stringResource(R.string.weight_lb) else stringResource(R.string.weight_kg)
    }
    val saveStr = stringResource(R.string.save_record)
    val cancelStr = stringResource(R.string.cancel)

    if (showDatePicker) {
        DatePickerDialog(
            initialMs = editDateMs,
            onDismiss = { showDatePicker = false },
            onDateSelected = { editDateMs = it; showDatePicker = false }
        )
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_record)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = fullDateFormat.format(Date(editDateMs)),
                        onValueChange = { },
                        readOnly = true,
                        label = { Text(dateStr) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
                }
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text(valueLabel) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (measurementType == "count") KeyboardType.Number else KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    )
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(
                onClick = {
                    val w = weightInput.toDoubleOrNull() ?: 0.0
                    if (w > 0 || (measurementType == "count" && w >= 0)) {
                        val (kg, lb) = when (measurementType) {
                            "time" -> Pair(w, 0.0)
                            "count" -> Pair(w, 0.0)
                            else -> Pair(if (isLb) w / 2.20462 else w, if (isLb) w else w * 2.20462)
                        }
                        onSave(editDateMs, kg, lb)
                    }
                }
            ) {
                Text(saveStr)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(cancelStr)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerDialog(
    initialMs: Long,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = initialMs
    var year by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var month by remember { mutableStateOf(calendar.get(Calendar.MONTH)) }
    var day by remember { mutableStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }
    
    val selectDateStr = stringResource(R.string.select_date)
    val okStr = stringResource(R.string.ok)
    val cancelStr = stringResource(R.string.cancel)

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(selectDateStr) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                var yearExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = yearExpanded,
                    onExpandedChange = { yearExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = year.toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.year)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = yearExpanded,
                        onDismissRequest = { yearExpanded = false }
                    ) {
                        (2020..2100).forEach { y ->
                            DropdownMenuItem(
                                text = { Text(y.toString()) },
                                onClick = {
                                    year = y
                                    yearExpanded = false
                                }
                            )
                        }
                    }
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    var monthExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = monthExpanded,
                        onExpandedChange = { monthExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = (month + 1).toString(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.month)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                        )
                        ExposedDropdownMenu(
                            expanded = monthExpanded,
                            onDismissRequest = { monthExpanded = false }
                        ) {
                            (1..12).forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.toString()) },
                                    onClick = {
                                        month = m - 1
                                        monthExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    var dayExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = dayExpanded,
                        onExpandedChange = { dayExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = day.toString(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.day)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                        )
                        ExposedDropdownMenu(
                            expanded = dayExpanded,
                            onDismissRequest = { dayExpanded = false }
                        ) {
                            val maxDays = Calendar.getInstance().apply {
                                set(Calendar.YEAR, year)
                                set(Calendar.MONTH, month)
                            }.getActualMaximum(Calendar.DAY_OF_MONTH)
                            
                            (1..maxDays).forEach { d ->
                                DropdownMenuItem(
                                    text = { Text(d.toString()) },
                                    onClick = {
                                        day = d
                                        dayExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(
                onClick = {
                    val c = Calendar.getInstance()
                    c.set(year, month, day, 0, 0, 0)
                    c.set(Calendar.MILLISECOND, 0)
                    onDateSelected(c.timeInMillis)
                }
            ) {
                Text(okStr)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(cancelStr)
            }
        }
    )
}
