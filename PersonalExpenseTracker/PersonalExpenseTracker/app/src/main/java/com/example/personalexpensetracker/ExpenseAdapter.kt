package com.example.personalexpensetracker

import android.database.Cursor
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExpenseAdapter(
    private val cursor: Cursor,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvExpenseTitle)
        val tvCategory: TextView = itemView.findViewById(R.id.tvExpenseCategory)
        val tvDate: TextView = itemView.findViewById(R.id.tvExpenseDate)
        val tvAmount: TextView = itemView.findViewById(R.id.tvExpenseAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        if (!cursor.moveToPosition(position)) return

        val expenseId = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
        val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
        val amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"))
        val category = cursor.getString(cursor.getColumnIndexOrThrow("category"))
        val date = cursor.getString(cursor.getColumnIndexOrThrow("date"))

        holder.tvTitle.text = title
        holder.tvCategory.text = category
        holder.tvDate.text = date
        holder.tvAmount.text = "-₹%.2f".format(amount)

        // Long click to delete expense
        holder.itemView.setOnLongClickListener {
            onDeleteClick(expenseId)
            true
        }
    }

    override fun getItemCount(): Int {
        return cursor.count
    }
}
