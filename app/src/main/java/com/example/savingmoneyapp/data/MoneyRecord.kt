package com.example.savingmoneyapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "money_records")
data class MoneyRecord (
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Long,
    val isIncome : Boolean,
    val category: String,
    val memo:String = "",
    val date: Long
)
