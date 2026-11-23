package com.example.savingmoneyapp
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.savingmoneyapp.data.AppDatabase
import com.example.savingmoneyapp.data.AppSetting
import com.example.savingmoneyapp.data.MoneyRecord
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MoneyViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).moneyDao()

    // 現在の残金(DBが変わるたびに、自動で新しい値になる)
    val balance: StateFlow<Long> = dao.getCurrentBalance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    // 履歴の一覧
    val records: StateFlow<List<MoneyRecord>> = dao.getAllRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    // 最初の残高の設定(未設定のときは null が流れる)
    val setting = dao.getSetting()
    // 最初の残高を保存
    fun saveInitialBalance(amount: Long) {
        viewModelScope.launch {
            dao.saveSetting(AppSetting(initialBalance = amount))
        }
    }

    // 取引を保存
    fun addRecord(record: MoneyRecord) {
        viewModelScope.launch { dao.insert(record) }
    }

    // 取引を削除
    fun deleteRecord(record: MoneyRecord) {
        viewModelScope.launch { dao.delete(record) }
    }
}