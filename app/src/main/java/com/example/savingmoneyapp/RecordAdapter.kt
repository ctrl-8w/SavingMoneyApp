package com.example.savingmoneyapp
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.savingmoneyapp.data.MoneyRecord
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class RecordAdapter (
    private val onLongClick: (MoneyRecord) -> Unit
): ListAdapter<MoneyRecord, RecordAdapter.ViewHolder>(RecordDiffCallback) {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd")

    // 1行分の部品を、まとめて持っておく入れ物
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val categoryText: TextView = view.findViewById(R.id.categoryText)
        val memoText: TextView = view.findViewById(R.id.memoText)
        val dateText: TextView = view.findViewById(R.id.dateText)
        val amountText: TextView = view.findViewById(R.id.amountText)
    }

    // 1行分の画面(item_record.xml)を作る
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_record, parent, false)
        return ViewHolder(view)
    }

    // 1行分の画面に、データを流し込む
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = getItem(position)

        holder.categoryText.text = record.category

        holder.memoText.text = record.memo
        holder.memoText.visibility =
            if (record.memo.isBlank()) View.GONE else View.VISIBLE

        holder.dateText.text = Instant.ofEpochMilli(record.date)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(dateFormatter)

        if (record.isIncome) {
            holder.amountText.text = "+%,d円".format(record.amount)
            holder.amountText.setTextColor(Color.parseColor("#4CAF50"))
        } else {
            holder.amountText.text = "-%,d円".format(record.amount)
            holder.amountText.setTextColor(Color.parseColor("#F44336"))
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(record)
            true
        }
    }
}

// 「どの行が、新しくなったか」を見分けるためのもの
private object RecordDiffCallback : DiffUtil.ItemCallback<MoneyRecord>() {
    override fun areItemsTheSame(old: MoneyRecord, new: MoneyRecord) = old.id == new.id
    override fun areContentsTheSame(old: MoneyRecord, new: MoneyRecord) = old == new
}