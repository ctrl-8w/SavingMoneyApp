package com.example.savingmoneyapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class MonthlySummary(
    val month: String,     // 例: "2026-11"
    val income: Long,
    val expense: Long
)
@Dao
interface MoneyDao {
    // ---- 取引の保存・更新・削除 ----
    @Insert
    suspend fun insert(record: MoneyRecord)

    @Update
    suspend fun update(record: MoneyRecord)

    @Delete
    suspend fun delete(record: MoneyRecord)

    // ---- 取得 ----
    // 履歴(新しい順)
    @Query("SELECT * FROM money_records ORDER BY date DESC, id DESC")
    fun getAllRecords(): Flow<List<MoneyRecord>>

    // 現在の残金 = 最初の残高 + 収入合計 - 支出合計
    @Query("""
        SELECT
            COALESCE((SELECT initialBalance FROM app_settings WHERE id = 1), 0)
            + COALESCE((SELECT SUM(CASE WHEN isIncome = 1 THEN amount ELSE -amount END)
                        FROM money_records), 0)
    """)
    fun getCurrentBalance(): Flow<Long>

    // 月ごとの収入・支出
    @Query("""
        SELECT strftime('%Y-%m', date / 1000, 'unixepoch', 'localtime') AS month,
               COALESCE(SUM(CASE WHEN isIncome = 1 THEN amount ELSE 0 END), 0) AS income,
               COALESCE(SUM(CASE WHEN isIncome = 0 THEN amount ELSE 0 END), 0) AS expense
        FROM money_records
        GROUP BY month
        ORDER BY month DESC
    """)
    fun getMonthlySummaries(): Flow<List<MonthlySummary>>

    // ---- 最初の残高 ----
    // 保存する。すでにあれば上書きする
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSetting(setting: AppSetting)

    // 未設定のときは null が流れる(=初回起動の判定に使える)
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun getSetting(): Flow<AppSetting?>
}
