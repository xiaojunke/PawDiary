package com.xiaojunke.pawdiary.data.model

/** 体重记录（kg）。 */
data class WeightRecord(
    val id: Long = 0L,
    val petId: Long,
    val weight: Double,
    val recordedAt: Long,
    val note: String = ""
)
