package com.example.personalexpensetracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Locale

class CashBookAdapter(
    private var entries: List<CashBookEntry> = emptyList(),
    private var currencySymbol: String = "₹",
    private var showAccountBadge: Boolean = false,
    private val onItemClick: (CashBookEntry) -> Unit,
    private val onItemLongClick: (CashBookEntry) -> Unit
) : RecyclerView.Adapter<CashBookAdapter.ViewHolder>() {

    private val inputDateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDateFmt = SimpleDateFormat("dd MMM", Locale.US)
    private val amountFmt = DecimalFormat("#,##0.##")

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val badgeContainer: FrameLayout = itemView.findViewById(R.id.badgeContainer)
        val ivEntryType: ImageView = itemView.findViewById(R.id.ivEntryType)
        val tvNote: TextView = itemView.findViewById(R.id.tvEntryNote)
        val tvCategory: TextView = itemView.findViewById(R.id.tvEntryCategory)
        val tvDateTime: TextView = itemView.findViewById(R.id.tvEntryDateTime)
        val tvMeta: TextView = itemView.findViewById(R.id.tvEntryMeta)
        val tvAmount: TextView = itemView.findViewById(R.id.tvEntryAmount)
    }

    fun submitList(
        newEntries: List<CashBookEntry>,
        currency: String,
        showAccount: Boolean
    ) {
        entries = newEntries
        currencySymbol = currency
        showAccountBadge = showAccount
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cashbook_entry, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ctx = holder.itemView.context
        val entry = entries[position]
        val isIncome = entry.type == DataHelper.TYPE_IN

        holder.badgeContainer.setBackgroundResource(
            if (isIncome) R.drawable.bg_badge_income else R.drawable.bg_badge_expense
        )
        holder.ivEntryType.setImageResource(
            if (isIncome) R.drawable.ic_income else R.drawable.ic_expense
        )

        holder.tvNote.text = entry.note.ifBlank { entry.title }.ifBlank {
            if (isIncome) "Income" else "Expense"
        }

        holder.tvCategory.text = entry.category.ifBlank { if (isIncome) "Income" else "Expense" }

        val formattedDate = formatDisplayDate(entry.date)
        holder.tvDateTime.text = if (entry.time.isNotBlank()) "$formattedDate • ${entry.time}" else formattedDate

        val metaParts = mutableListOf<String>()
        if (showAccountBadge && entry.accountName.isNotBlank()) metaParts.add(entry.accountName)
        if (entry.billUri.isNotBlank()) metaParts.add("Bill")
        if (entry.itemsJson.isNotBlank() && entry.itemsJson != "[]") metaParts.add("Items")

        if (metaParts.isNotEmpty()) {
            holder.tvMeta.visibility = View.VISIBLE
            holder.tvMeta.text = metaParts.joinToString(" • ")
        } else {
            holder.tvMeta.visibility = View.GONE
        }

        val prefix = if (isIncome) "+" else "−"
        holder.tvAmount.text = "$prefix$currencySymbol${amountFmt.format(entry.amount)}"
        holder.tvAmount.setTextColor(
            ctx.getColor(if (isIncome) R.color.cb_green_dark else R.color.cb_red_dark)
        )

        holder.itemView.setOnClickListener { onItemClick(entry) }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(entry)
            true
        }
    }

    override fun getItemCount(): Int = entries.size

    private fun formatDisplayDate(raw: String): String {
        return try {
            val d = inputDateFmt.parse(raw)
            if (d != null) displayDateFmt.format(d) else raw
        } catch (_: Exception) {
            raw
        }
    }
}
