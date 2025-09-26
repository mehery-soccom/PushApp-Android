package com.mehery.pushapp

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.*
import android.webkit.WebView
import android.widget.FrameLayout

class PushAppTooltipWrapperView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private var placeholderId: String? = null
    private lateinit var anchorView: View

    private val tooltipWebView = WebView(context).apply {
        visibility = View.GONE
        setBackgroundColor(Color.TRANSPARENT)
        settings.javaScriptEnabled = true

        // Disable scroll inside WebView
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        setOnTouchListener { _, _ -> true }

        layoutParams = LayoutParams(
            dpToPx(220),
            dpToPx(140)
        )

        elevation = dpToPx(8).toFloat()
    }

    init {
        clipChildren = false
        clipToPadding = false
        addView(tooltipWebView)
    }

    fun setTooltipPlaceholderId(id: String) {
        placeholderId = id
        PushAppPlaceholderManager.registerPlaceholder(id, tooltipWebView)
    }

    fun setAnchorView(view: View) {
        if (::anchorView.isInitialized) {
            removeView(anchorView)
        }

        anchorView = view
        addView(anchorView, LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT
        ))

        // Delay tooltip positioning until anchor is laid out
        view.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                if (anchorView.width > 0 && anchorView.height > 0) {
                    anchorView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    post { positionTooltip() }  // ensure tooltip is placed AFTER layout pass
                }
            }
        })
    }

    private fun positionTooltip() {
        if (!::anchorView.isInitialized) return

        val location = IntArray(2)
        anchorView.getLocationInWindow(location)
        val anchorX = location[0]
        val anchorY = location[1]

        val parentLocation = IntArray(2)
        getLocationInWindow(parentLocation)

        tooltipWebView.measure(
            MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST),
            MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST)
        )

        val tooltipWidth = tooltipWebView.measuredWidth
        val tooltipHeight = tooltipWebView.measuredHeight

        val leftMargin = anchorX - parentLocation[0]
        val topMargin = (anchorY - parentLocation[1]) - tooltipHeight - dpToPx(8)

        val params = tooltipWebView.layoutParams as LayoutParams
        params.leftMargin = leftMargin.coerceAtLeast(0)
        params.topMargin = topMargin.coerceAtLeast(0)
        tooltipWebView.layoutParams = params

        tooltipWebView.visibility = View.VISIBLE
        tooltipWebView.requestLayout()
    }

    override fun onDetachedFromWindow() {
        placeholderId?.let { PushAppPlaceholderManager.unregisterPlaceholder(it) }
        super.onDetachedFromWindow()
    }

    private fun dpToPx(dp: Int): Int =
        (dp * context.resources.displayMetrics.density).toInt()
}
