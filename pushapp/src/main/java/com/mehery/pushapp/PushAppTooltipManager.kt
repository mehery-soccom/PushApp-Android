package com.mehery.pushapp

import android.app.Activity
import android.content.Context
import android.graphics.PixelFormat
import android.view.*
import android.webkit.WebView
import android.widget.FrameLayout

object PushAppTooltipManager {

    private var tooltipView: WebView? = null
    private var windowManager: WindowManager? = null

    fun showTooltip(
        activity: Activity,
        anchorView: View,
        html: String,
        widthDp: Int = 220,
        heightDp: Int = 90
    ) {
        removeTooltip() // remove if already present

        val context = activity.applicationContext
        windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        tooltipView = WebView(context).apply {
            settings.javaScriptEnabled = true
            setBackgroundColor(0x00000000)
            loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        }

        val location = IntArray(2)
        anchorView.getLocationOnScreen(location)
        val anchorX = location[0]
        val anchorY = location[1]

        val layoutParams = WindowManager.LayoutParams(
            dpToPx(context, widthDp),
            dpToPx(context, heightDp),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY.takeIf {
                android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O
            } ?: WindowManager.LayoutParams.TYPE_APPLICATION_PANEL,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = anchorX
            y = anchorY - dpToPx(context, heightDp) - dpToPx(context, 8) // show above anchor
        }

        windowManager?.addView(tooltipView, layoutParams)
    }

    fun removeTooltip() {
        tooltipView?.let {
            windowManager?.removeView(it)
        }
        tooltipView = null
        windowManager = null
    }

    private fun dpToPx(context: Context, dp: Int): Int =
        (dp * context.resources.displayMetrics.density).toInt()
}
