package com.trainingtracker.ui.screens.exercise

import java.text.SimpleDateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.trainingtracker.R
import com.trainingtracker.data.AppDatabase
import com.trainingtracker.data.entity.WeightRecordEntity
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    database: AppDatabase,
    exerciseId: Long,
    onBack: () -> Unit
) {
    val weightRecordDao = database.weightRecordDao()
    val records by weightRecordDao.getByExerciseFlow(exerciseId).collectAsState(initial = emptyList())
    var selectedDateMs by remember { mutableStateOf<Long?>(null) }
    var weightKg by remember { mutableDoubleStateOf(0.0) }
    var showDatePicker by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val exerciseEntity = remember(exerciseId) { mutableStateOf<com.trainingtracker.data.entity.ExerciseEntity?>(null) }
    androidx.compose.runtime.LaunchedEffect(exerciseId) {
        exerciseEntity.value = database.exerciseDao().getById(exerciseId)
    }
    val ex = exerciseEntity.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(ex?.name ?: stringResource(R.string.exercise))
                        ex?.nameZh?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            val progressStr = stringResource(R.string.progress)
            val addRecordStr = stringResource(R.string.add_record)
            val dateStr = stringResource(R.string.date)
            val weightKgStr = stringResource(R.string.weight_kg)
            val saveRecordStr = stringResource(R.string.save_record)
            Text(
                progressStr,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            WeightChart(
                records = records,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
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
            val dateToShow = (selectedDateMs ?: System.currentTimeMillis()).let { dateFormat.format(Date(it)) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = dateToShow,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text(dateStr) },
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDatePicker = true }
                )
                OutlinedTextField(
                    value = if (weightKg > 0) weightKg.toString() else "",
                    onValueChange = { weightKg = it.toDoubleOrNull() ?: 0.0 },
                    label = { Text(weightKgStr) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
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
            androidx.compose.material3.Button(
                onClick = {
                    val date = selectedDateMs ?: System.currentTimeMillis()
                    val kg = weightKg
                    if (kg > 0) {
                        scope.launch {
                            weightRecordDao.insert(
                                WeightRecordEntity(
                                    exerciseId = exerciseId,
                                    date = date,
                                    weightKg = kg,
                                    weightLb = kg * 2.20462
                                )
                            )
                            weightKg = 0.0
                            selectedDateMs = null
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = weightKg > 0
            ) {
                Text(saveRecordStr)
            }
        }
    }
}

@Composable
private fun WeightChart(
    records: List<WeightRecordEntity>,
    modifier: Modifier = Modifier
) {
    val noRecordsStr = stringResource(R.string.no_records_yet)
    val scrollState = rememberScrollState()
    val sorted = records.sortedBy { it.date }
    if (sorted.isEmpty()) {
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
        return@WeightChart
    }
    val minWeight = sorted.minOf { it.weightKg }.let { (it - 2).coerceAtLeast(0.0) }
    val maxWeight = sorted.maxOf { it.weightKg } + 2
    val weightRange = maxWeight - minWeight
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.primary
    val leftPadding = 36.dp
    val rightPadding = 16.dp
    val chartWidth = (sorted.size * 48).coerceAtLeast(400)
    Column(
        modifier = modifier
            .horizontalScroll(scrollState)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .size(chartWidth.dp, 180.dp)
                    .padding(start = leftPadding, end = rightPadding)
            ) {
                val w = size.width
                val h = size.height
                val pad = 8f
                val graphW = w - pad * 2
                val graphH = h - pad * 2
                val path = Path()
                val points = sorted.mapIndexed { i, r ->
                    val x = pad + (i.toFloat() / (sorted.size - 1).coerceAtLeast(1)) * graphW
                    val y = pad + graphH - ((r.weightKg - minWeight) / weightRange).toFloat().coerceIn(0f, 1f) * graphH
                    Offset(x, y)
                }
                if (points.isNotEmpty()) {
                    path.moveTo(points[0].x, points[0].y)
                    points.drop(1).forEach { path.lineTo(it.x, it.y) }
                    drawPath(path, lineColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
                    points.forEach { p ->
                        drawCircle(dotColor, radius = 6f, center = p)
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .size(chartWidth.dp, 24.dp)
                .padding(start = leftPadding, end = rightPadding),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            sorted.forEach { r ->
                Text(
                    dateFormat.format(Date(r.date)),
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
            }
        }
    }
}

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
    val yearStr = stringResource(R.string.year)
    val monthStr = stringResource(R.string.month)
    val dayStr = stringResource(R.string.day)
    val okStr = stringResource(R.string.ok)
    val cancelStr = stringResource(R.string.cancel)
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(selectDateStr) },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = year.toString(),
                        onValueChange = { year = it.toIntOrNull() ?: year },
                        label = { Text(yearStr) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = (month + 1).toString(),
                        onValueChange = { month = (it.toIntOrNull() ?: (month + 1)) - 1 },
                        label = { Text(monthStr) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = day.toString(),
                        onValueChange = { day = it.toIntOrNull() ?: day },
                        label = { Text(dayStr) },
                        modifier = Modifier.weight(1f)
                    )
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
