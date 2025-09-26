package com.mehery.pushapp

import android.app.Activity
import android.content.Context
import android.view.View

class PushAppTooltipAnchor(
    private val context: Context,
    private val anchorView: View
) : PushAppPlaceholderManager.TooltipAnchor {

    override fun showTooltip(html: String) {
        PushAppTooltipManager.showTooltip(
            activity = context as Activity,
            anchorView = anchorView,
            html = html
        )
    }
}
