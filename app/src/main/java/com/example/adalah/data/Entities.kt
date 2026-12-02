package com.example.adalah.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class LegalCase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: String,
    val type: String,
    val court: String,
    val circuit: String,
    val client: String,
    val opponent: String,
    val clientRole: String,
    val summary: String = ""
)

@Entity(tableName = "sessions")
data class CaseSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val dateTime: Long,
    val whatHappened: String = "",
    val nextRequirements: String = ""
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val amount: Double,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)
