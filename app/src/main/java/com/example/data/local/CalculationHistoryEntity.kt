package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val expression: String,
  val result: String,
  val mode: String, // "SCIENTIFIC", "CURRENCY", "DATA", "MEASURING"
  val angleMode: String = "DEG",
  val timestamp: Long = System.currentTimeMillis(),
)
