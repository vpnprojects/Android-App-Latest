package com.example.vpnview.ui.server

import android.content.Context
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView

class CustomDividerItemDecoration(context: Context) :
    DividerItemDecoration(context, DividerItemDecoration.VERTICAL) {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)

        // Check if the current item is the last one
        if (position < parent.adapter?.itemCount ?: 0 - 1) {
            // Apply the default divider offset for non-last items
            super.getItemOffsets(outRect, view, parent, state)
        } else {
            // For the last item, set zero offsets to exclude the divider
            outRect.setEmpty()
        }
    }
}
