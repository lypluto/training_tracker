package com.trainingtracker.ui.screens.bodypart

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trainingtracker.R
import com.trainingtracker.ui.IconRes
import com.trainingtracker.data.AppDatabase
import com.trainingtracker.data.entity.ExerciseEntity
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BodyPartDetailScreen(
    database: AppDatabase,
    bodyPartId: Long,
    currentLanguage: String,
    onBack: () -> Unit,
    onExerciseClick: (Long) -> Unit
) {
    val bodyPartDao = database.bodyPartDao()
    val exerciseDao = database.exerciseDao()
    val bodyParts by bodyPartDao.getAllFlow().collectAsState(initial = emptyList())
    val bodyPart = remember(bodyPartId, bodyParts) { bodyParts.find { it.id == bodyPartId } }
    val exercises by exerciseDao.getByBodyPartFlow(bodyPartId).collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showAddDialog) {
        AddExerciseDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { nameEn, nameZh, measurementType ->
                scope.launch {
                    val order = exerciseDao.nextSortOrder(bodyPartId)
                    exerciseDao.insert(
                        ExerciseEntity(
                            bodyPartId = bodyPartId,
                            name = nameEn,
                            nameZh = nameZh.ifBlank { null },
                            sortOrder = order,
                            measurementType = measurementType
                        )
                    )
                    showAddDialog = false
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        val name = bodyPart?.name ?: ""
                        val nameZh = bodyPart?.nameZh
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
                actions = {
                    IconButton(onClick = { 
                        if (isEditMode) isEditMode = false
                        else showAddDialog = true 
                    }) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_exercise_content))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .clickable { if (isEditMode) isEditMode = false }
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(exercises, key = { it.id }) { ex ->
                    ExerciseCard(
                        exercise = ex,
                        currentLanguage = currentLanguage,
                        isEditMode = isEditMode,
                        onLongClick = { isEditMode = true },
                        onClick = {
                            if (isEditMode) isEditMode = false
                            else onExerciseClick(ex.id)
                        },
                        onDelete = {
                            scope.launch { exerciseDao.delete(ex) }
                        }
                    )
                }
                item {
                    AddExerciseCard(onClick = { 
                        if (isEditMode) isEditMode = false
                        else showAddDialog = true 
                    })
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExerciseCard(
    exercise: ExerciseEntity,
    currentLanguage: String,
    isEditMode: Boolean,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shake")
    val rotation by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    Box {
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
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(IconRes.exerciseIcon(exercise.name, exercise.measurementType)),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimaryContainer)
                )
                Column(modifier = Modifier.weight(1f)) {
                    if (currentLanguage == "zh") {
                        Text(
                            text = exercise.nameZh ?: exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (currentLanguage == "bi" && exercise.nameZh != null) {
                            Text(
                                text = exercise.nameZh,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (isEditMode) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(24.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.delete),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun AddExerciseCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.add),
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun AddExerciseDialog(
    onDismiss: () -> Unit,
    onConfirm: (nameEn: String, nameZh: String, measurementType: String) -> Unit
) {
    var nameEn by remember { mutableStateOf("") }
    var nameZh by remember { mutableStateOf("") }
    var measurementType by remember { mutableStateOf("weight") }
    val addExercise = stringResource(R.string.add_exercise)
    val nameHint = stringResource(R.string.name_hint_bench_press)
    val nameHintSupport = stringResource(R.string.name_can_be_english_or_chinese)
    val nameZhOpt = stringResource(R.string.name_zh_optional)
    val measurementTypeLabel = stringResource(R.string.measurement_type)
    val measurementWeight = stringResource(R.string.measurement_weight)
    val measurementTime = stringResource(R.string.measurement_time)
    val measurementCount = stringResource(R.string.measurement_count)
    val addStr = stringResource(R.string.add)
    val cancelStr = stringResource(R.string.cancel)
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(addExercise) },
        text = {
            Column {
                androidx.compose.material3.OutlinedTextField(
                    value = nameEn,
                    onValueChange = { nameEn = it },
                    label = { Text(nameHint) },
                    supportingText = { Text(nameHintSupport) },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = nameZh,
                    onValueChange = { nameZh = it },
                    label = { Text(nameZhOpt) },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                Text(
                    measurementTypeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "weight" to measurementWeight,
                        "time" to measurementTime,
                        "count" to measurementCount
                    ).forEach { (value, label) ->
                        val selected = measurementType == value
                        androidx.compose.material3.Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            onClick = { measurementType = value },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(
                onClick = {
                    if (nameEn.isNotBlank()) onConfirm(nameEn.trim(), nameZh.trim(), measurementType)
                }
            ) {
                Text(addStr)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(cancelStr)
            }
        }
    )
}
