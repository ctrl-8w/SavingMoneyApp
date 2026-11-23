package com.example.savingmoneyapp.data
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val id: Int = 1,
    val initialBalance: Long
)
