package com.example.campusconnect

import android.content.res.ColorStateList
import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.RecyclerView

data class DashboardMenuItem(
    val id: String,
    val title: String,
    val subtitle: String,
    @param:DrawableRes val iconRes: Int,
    @param:ColorRes val iconTintRes: Int,
    @param:ColorRes val circleBgTintRes: Int,
)

class DashboardMenuAdapter(
    private val items: List<DashboardMenuItem>,
    private val onItemClick: (DashboardMenuItem) -> Unit,
) : RecyclerView.Adapter<DashboardMenuAdapter.MenuViewHolder>() {

    inner class MenuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconCircle: FrameLayout = itemView.findViewById(R.id.iconCircleContainer)
        private val ivIcon: ImageView = itemView.findViewById(R.id.ivCardIcon)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvCardTitle)
        private val tvSubtitle: TextView = itemView.findViewById(R.id.tvCardSubtitle)

        fun bind(item: DashboardMenuItem) {
            val ctx = itemView.context
            ivIcon.setImageResource(item.iconRes)
            ImageViewCompat.setImageTintList(
                ivIcon,
                ColorStateList.valueOf(ContextCompat.getColor(ctx, item.iconTintRes))
            )
            iconCircle.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(ctx, item.circleBgTintRes))
            tvTitle.text = item.title
            tvSubtitle.text = item.subtitle
            tvSubtitle.setTextColor(ContextCompat.getColor(ctx, item.iconTintRes))
            itemView.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dashboard_card, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}

class GridSpacingItemDecoration(
    private val spanCount: Int,
    private val spacingPx: Int,
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State,
    ) {
        val position = parent.getChildAdapterPosition(view)
        if (position == RecyclerView.NO_POSITION) return
        val column = position % spanCount

        outRect.left = column * spacingPx / spanCount
        outRect.right = spacingPx - (column + 1) * spacingPx / spanCount
        if (position >= spanCount) {
            outRect.top = spacingPx
        }
    }
}
