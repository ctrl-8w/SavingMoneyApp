package com.example.savingmoneyapp

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import android.graphics.Color
import kotlin.math.abs

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val viewModel: MoneyViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val lastMoney = view.findViewById<TextView>(R.id.lastMoney)

        // 最初の残高が未設定(初回起動)のときだけ、入力ダイアログを出す
        viewLifecycleOwner.lifecycleScope.launch {
            val setting = viewModel.setting.first()
            if (setting == null) {
                showInitialBalanceDialog()
            }
        }


        val monthIncome = view.findViewById<TextView>(R.id.monthIncome)
        val monthExpense = view.findViewById<TextView>(R.id.monthExpense)
        val monthNet = view.findViewById<TextView>(R.id.monthNet)

// 画面に表示されている間、残金と今月の集計を、更新し続ける
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.balance.collect { balance ->
                        lastMoney.text = "%,d".format(balance)
                    }
                }
                launch {
                    viewModel.thisMonth.collect { summary ->
                        monthIncome.text = "%,d円".format(summary.income)
                        monthExpense.text = "%,d円".format(summary.expense)

                        val net = summary.income - summary.expense
                        monthNet.text = (if (net >= 0) "+%,d円" else "-%,d円").format(abs(net))
                        monthNet.setTextColor(
                            Color.parseColor(if (net >= 0) "#4CAF50" else "#F44336")
                        )
                    }
                }
            }
        }
    }

    private fun showInitialBalanceDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_initial_balance, null)
        val inputLayout = dialogView.findViewById<TextInputLayout>(R.id.balanceInputLayout)
        val input = dialogView.findViewById<TextInputEditText>(R.id.balanceInput)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("最初の残高を入力")
            .setView(dialogView)
            .setCancelable(false)               // 枠の外を押しても、閉じない
            .setPositiveButton("決定", null)    // 動作は、下で設定する
            .create()

        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val amount = input.text?.toString()?.toLongOrNull()
                if (amount == null) {
                    inputLayout.error = "数字を入力してください"
                } else {
                    viewModel.saveInitialBalance(amount)
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }
}