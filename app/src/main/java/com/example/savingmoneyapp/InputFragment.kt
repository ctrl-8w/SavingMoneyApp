package com.example.savingmoneyapp

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.savingmoneyapp.data.MoneyRecord
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class InputFragment : Fragment(R.layout.fragment_input) {

    private val viewModel: MoneyViewModel by activityViewModels()

    private val expenseCategories = listOf(
        "勉学","食費", "交通費", "日用品", "趣味・娯楽", "衣服", "医療", "光熱費", "通信費", "その他"
    )
    private val incomeCategories = listOf("給料", "お小遣い", "臨時収入", "その他")

    private var selectedDate: LocalDate = LocalDate.now()
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toggle = view.findViewById<MaterialButtonToggleGroup>(R.id.toggleType)
        val amountLayout = view.findViewById<TextInputLayout>(R.id.amountLayout)
        val amountInput = view.findViewById<TextInputEditText>(R.id.amountInput)
        val categoryLayout = view.findViewById<TextInputLayout>(R.id.categoryLayout)
        val categoryInput = view.findViewById<AutoCompleteTextView>(R.id.categoryInput)
        val dateInput = view.findViewById<TextInputEditText>(R.id.dateInput)
        val memoInput = view.findViewById<TextInputEditText>(R.id.memoInput)
        val saveButton = view.findViewById<Button>(R.id.saveButton)

        fun isIncome() = toggle.checkedButtonId == R.id.btnIncome

        // 収入/支出に合わせて、カテゴリの選択肢を入れ替える
        fun updateCategories() {
            val list = if (isIncome()) incomeCategories else expenseCategories
            categoryInput.setAdapter(
                ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, list)
            )
            categoryInput.setText("", false)
        }
        updateCategories()
        toggle.addOnButtonCheckedListener { _, _, isChecked ->
            if (isChecked) updateCategories()
        }

        // 日付
        dateInput.setText(selectedDate.format(dateFormatter))
        dateInput.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("日付を選択")
                .setSelection(
                    selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                )
                .build()
            picker.addOnPositiveButtonClickListener { millis ->
                selectedDate = Instant.ofEpochMilli(millis)
                    .atZone(ZoneOffset.UTC).toLocalDate()
                dateInput.setText(selectedDate.format(dateFormatter))
            }
            picker.show(childFragmentManager, "datePicker")
        }

        // 保存
        saveButton.setOnClickListener {
            val amount = amountInput.text?.toString()?.toLongOrNull()
            val category = categoryInput.text?.toString().orEmpty()

            if (amount == null || amount <= 0L) {
                amountLayout.error = "1円以上の数字を入力してください"
                return@setOnClickListener
            }
            amountLayout.error = null

            if (category.isBlank()) {
                categoryLayout.error = "カテゴリを選んでください"
                return@setOnClickListener
            }
            categoryLayout.error = null

            val dateMillis = selectedDate
                .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

            viewModel.addRecord(
                MoneyRecord(
                    amount = amount,
                    isIncome = isIncome(),
                    category = category,
                    memo = memoInput.text?.toString().orEmpty(),
                    date = dateMillis
                )
            )

            // 入力欄をクリアして、続けて入力できるようにする
            amountInput.setText("")
            memoInput.setText("")
            categoryInput.setText("", false)
            Toast.makeText(requireContext(), "保存しました", Toast.LENGTH_SHORT).show()
        }
    }
}