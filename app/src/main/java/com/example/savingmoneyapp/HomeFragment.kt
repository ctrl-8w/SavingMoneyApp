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

        // 残金が変わるたびに、表示を更新する
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.balance.collect { balance ->
                    lastMoney.text = "%,d".format(balance)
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