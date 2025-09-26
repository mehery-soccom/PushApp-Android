package com.mehery.pushapp

import android.content.Context
import android.util.AttributeSet
import android.webkit.WebView
import android.widget.FrameLayout

class PushAppPlaceHolderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    var placeholderId: String? = null
        set(value) {
            field = value
            value?.let { PushAppPlaceholderManager.registerPlaceholder(it, webView) }
        }

    private val webView: WebView = WebView(context)

    init {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.MeSendPlaceholderView)
        placeholderId = typedArray.getString(R.styleable.MeSendPlaceholderView_placeholderId)
        typedArray.recycle()

        webView.layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        )
        webView.settings.javaScriptEnabled = true
        webView.setBackgroundColor(0x00000000)

        addView(webView)

        placeholderId?.let {
            PushAppPlaceholderManager.registerPlaceholder(it, webView)
        }
    }

    override fun onDetachedFromWindow() {
        placeholderId?.let {
            PushAppPlaceholderManager.unregisterPlaceholder(it)
        }
        super.onDetachedFromWindow()
    }
}
