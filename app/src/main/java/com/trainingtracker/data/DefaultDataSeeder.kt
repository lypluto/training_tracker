package com.trainingtracker.data

import com.trainingtracker.data.entity.BodyPartEntity
import com.trainingtracker.data.entity.ExerciseEntity
import kotlinx.coroutines.flow.first

suspend fun seedDefaultDataIfNeeded(database: AppDatabase) {
    val bodyPartDao = database.bodyPartDao()
    if (bodyPartDao.getAllFlow().first().isNotEmpty()) return

    val parts = listOf(
        BodyPartEntity(name = "Chest", nameZh = "胸", sortOrder = 1),
        BodyPartEntity(name = "Back", nameZh = "背", sortOrder = 2),
        BodyPartEntity(name = "Shoulders", nameZh = "肩", sortOrder = 3),
        BodyPartEntity(name = "Arms", nameZh = "手臂", sortOrder = 4),
        BodyPartEntity(name = "Lower Body", nameZh = "下肢训练", sortOrder = 5),
        BodyPartEntity(name = "Abs", nameZh = "腹", sortOrder = 6),
        BodyPartEntity(name = "Others", nameZh = "其他", sortOrder = 7),
        BodyPartEntity(name = "Cardio", nameZh = "有氧运动", sortOrder = 8)
    )
    bodyPartDao.insertAll(parts)
    val allParts = bodyPartDao.getAll()
    val chestId = allParts.find { it.name == "Chest" }!!.id
    val backId = allParts.find { it.name == "Back" }!!.id
    val shouldersId = allParts.find { it.name == "Shoulders" }!!.id
    val armsId = allParts.find { it.name == "Arms" }!!.id
    val lowerBodyId = allParts.find { it.name == "Lower Body" }!!.id
    val absId = allParts.find { it.name == "Abs" }!!.id
    val cardioId = allParts.find { it.name == "Cardio" }!!.id
    val exerciseDao = database.exerciseDao()

    listOf(
        ExerciseEntity(bodyPartId = chestId, name = "Bench Press", nameZh = "卧推", sortOrder = 1),
        ExerciseEntity(bodyPartId = chestId, name = "Incline Press", nameZh = "上斜卧推", sortOrder = 2),
        ExerciseEntity(bodyPartId = chestId, name = "Cable Crossover", nameZh = "龙门架夹胸", sortOrder = 3)
    ).forEach { exerciseDao.insert(it) }

    listOf(
        ExerciseEntity(bodyPartId = backId, name = "Lat Pulldown", nameZh = "高位下拉", sortOrder = 1),
        ExerciseEntity(bodyPartId = backId, name = "Seated Row", nameZh = "坐姿划船", sortOrder = 2),
        ExerciseEntity(bodyPartId = backId, name = "Pull-up", nameZh = "引体向上", sortOrder = 3, measurementType = "count"),
        ExerciseEntity(bodyPartId = backId, name = "Single-Arm Dumbbell Row", nameZh = "单边哑铃划船", sortOrder = 4)
    ).forEach { exerciseDao.insert(it) }

    listOf(
        ExerciseEntity(bodyPartId = shouldersId, name = "Seated Dumbbell Press", nameZh = "坐姿哑铃推肩", sortOrder = 1),
        ExerciseEntity(bodyPartId = shouldersId, name = "Lateral Raise", nameZh = "侧平举", sortOrder = 2),
        ExerciseEntity(bodyPartId = shouldersId, name = "Cable Lateral Raise", nameZh = "绳索侧平举", sortOrder = 3),
        ExerciseEntity(bodyPartId = shouldersId, name = "Face Pull", nameZh = "绳索面拉", sortOrder = 4)
    ).forEach { exerciseDao.insert(it) }

    listOf(
        ExerciseEntity(bodyPartId = armsId, name = "Biceps Curl", nameZh = "二头弯举", sortOrder = 1)
    ).forEach { exerciseDao.insert(it) }

    listOf(
        ExerciseEntity(bodyPartId = lowerBodyId, name = "Squat", nameZh = "深蹲", sortOrder = 1),
        ExerciseEntity(bodyPartId = lowerBodyId, name = "Deadlift", nameZh = "硬拉", sortOrder = 2)
    ).forEach { exerciseDao.insert(it) }

    listOf(
        ExerciseEntity(bodyPartId = absId, name = "Ab Wheel", nameZh = "腹肌轮", sortOrder = 1, measurementType = "count"),
        ExerciseEntity(bodyPartId = absId, name = "Hanging Leg Raise", nameZh = "悬垂举腿", sortOrder = 2, measurementType = "count")
    ).forEach { exerciseDao.insert(it) }

    listOf(
        ExerciseEntity(bodyPartId = cardioId, name = "Treadmill Incline Walking", nameZh = "爬坡训练", sortOrder = 1, measurementType = "time"),
        ExerciseEntity(bodyPartId = cardioId, name = "Walking", nameZh = "散步", sortOrder = 2, measurementType = "time"),
        ExerciseEntity(bodyPartId = cardioId, name = "Jogging", nameZh = "慢跑", sortOrder = 3, measurementType = "time")
    ).forEach { exerciseDao.insert(it) }
}
