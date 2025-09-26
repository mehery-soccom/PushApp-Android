package com.mehery.pushapp

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.view.MotionEvent
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebViewClient
import com.google.android.material.bottomsheet.BottomSheetBehavior

class InAppDisplay(private val activity: Activity) {

    // Queue to show multiple in-app items sequentially
    private var queue: List<Map<String, Any>> = emptyList()
    private var currentIndex = 0

    fun showInApps(items: List<Map<String, Any>>) {
        if (items.isEmpty()) return
        queue = items
        currentIndex = 0
        showNext()
    }

    private fun showNext() {
        if (currentIndex >= queue.size) return

        val data = queue[currentIndex]
        currentIndex++

        val code = data["code"] as? String
        val htmlContent = data["html"] as? String
        val horizontal_align = data["horizontal_align"] as? String
        val vertical_align = data["vertical_align"] as? String
        val draggable = data["draggable"] as? Boolean
        val placeholderId = data["placeholderId"] as? String
        val messageId = data["messageId"] as? String
        var align = "bottom-right"
        if (horizontal_align != null && vertical_align != null) {
            align = getAlignment(vertical_align, horizontal_align)
        }

        if (htmlContent.isNullOrEmpty() || messageId.isNullOrEmpty()) {
            Log.e("InAppDisplay", "Invalid in-app content")
            showNext()
            return
        }

        // ✅ Send ack when shown
        handleAck(messageId)

        if (code != null) {
            when {
                code.contains("roadblock", ignoreCase = true) ->
                    showRoadblock(messageId,htmlContent) {
                        handleDismiss(messageId)   // ✅ Track dismissed when closed
                        showNext()
                    }

                code.contains("banner", ignoreCase = true) ->
                    showBanner(messageId,htmlContent) {
                        handleDismiss(messageId)
                        showNext()
                    }

                code.contains("picture-in-picture", ignoreCase = true) ->
                    showPictureInPicture(messageId,htmlContent, align) {
                        handleDismiss(messageId)
                        showNext()
                    }

                code.contains("floater", ignoreCase = true) ->
                    showFloater(htmlContent, draggable) {
                        handleDismiss(messageId)
                        showNext()
                    }

                code.contains("bottomsheet", ignoreCase = true) ->
                    showBottomSheet(messageId,htmlContent) {
                        handleDismiss(messageId)
                        showNext()
                    }

                code.contains("inline", ignoreCase = true) -> {
                    if (placeholderId != null) {
                        PushAppPlaceholderManager.dispatchPlaceholderContent(
                            placeholderId,
                            code,
                            htmlContent
                        )
                    }
                    // inline doesn’t really dismiss in the same sense, so just move on
                    showNext()
                }

                else -> {
                    Log.e("InAppDisplay", "Unknown layout type: $code")
                    showNext()
                }
            }
        }
    }


    fun getAlignment(vertical: String, horizontal: String): String {
        val verticalPart = when (vertical) {
            "flex-start" -> "top"
            "center" -> "center"
            "flex-end" -> "bottom"
            else -> "bottom"
        }

        val horizontalPart = when (horizontal) {
            "flex-start" -> "left"
            "center" -> "center"
            "flex-end" -> "right"
            else -> "right"
        }

        return "$verticalPart-$horizontalPart"
    }


    private fun isImageUrl(content: String) = content.startsWith("http") &&
            (content.endsWith(".png") || content.endsWith(".jpg") || content.endsWith(".jpeg")
                    || content.endsWith(".gif") || content.endsWith(".webp"))

    @SuppressLint("AddJavascriptInterface", "SetJavaScriptEnabled")
    private fun createContentView(messageId: String,content: String, onMessage: (String) -> Unit): FrameLayout {
        val frame = FrameLayout(activity)

        if (isImageUrl(content)) {
            val imageView = ImageView(activity)
            Glide.with(activity).load(content).into(imageView)
            frame.addView(
                imageView,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
        } else {
            val webView = WebView(activity).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true

                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun postMessage(msg: String) {
                        Log.d("InAppDisplay", "CTA clicked: $msg")
                        onMessage(msg)
                    }
                }, "InAppBridge")

                // See all console.log output from HTML
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(message: android.webkit.ConsoleMessage?): Boolean {
                        Log.d("InAppDisplay", "console: ${message?.message()}")
                        return true
                    }
                }

                // Inject JS bridge after page loads
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        evaluateJavascript(
                            """
        (function () {
          console.log(">>> Injecting InAppBridge...");

          // Patch handleClick
          window.handleClick = function(eventType, val) {
            console.log(">>> Patched handleClick called", eventType, val);
            var message = JSON.stringify({
              event: eventType,
              timestamp: Date.now(),
              data: { url: "", value: val }
            });
            InAppBridge.postMessage(message);
          };

          // Re-bind buttons to use the patched handleClick
          document.querySelectorAll(".cta-button").forEach(function(btn) {
            btn.onclick = function() { window.handleClick("INAPP_CTA", btn.textContent); };
          });

          // Safety fallback for messageHandlers
          window.webkit = window.webkit || {};
          window.webkit.messageHandlers = window.webkit.messageHandlers || {};
          var handler = { postMessage: function (msg) { InAppBridge.postMessage(msg); } };
          window.webkit.messageHandlers[true] = handler;
          window.webkit.messageHandlers["INAPP_CTA"] = handler;
        })();
        """.trimIndent(),
                            null
                        )
                    }


                }
            }

            webView.loadDataWithBaseURL(null, content, "text/html", "UTF-8", null)
            frame.addView(
                webView,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
        }

        return frame
    }




    private fun getNavigationBarHeight(): Int {
        val resources = activity.resources
        val resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android")
        return if (resourceId > 0) resources.getDimensionPixelSize(resourceId) else 0
    }

    // ---------------- Display Types with callback ----------------

    private fun showRoadblock(messageId: String,html: String, onClose: () -> Unit) {
        activity.runOnUiThread {
            val container = FrameLayout(activity).apply {
                setBackgroundColor(Color.parseColor("#B3000000"))
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
                setPadding(0, 0, 0, getNavigationBarHeight())
            }

            val contentView = createContentView(messageId,html) { msg ->
                Log.d("InAppDisplay", "Received from WebView: $msg")
            }
            container.addView(contentView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)

            val closeButton = Button(activity).apply {
                text = "\u2715"
                setTextColor(Color.WHITE)
                textSize = 8f
                setOnClickListener {
                    (container.parent as? ViewGroup)?.removeView(container)
                    onClose()
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#80000000"))
                }
            }

            val closeParams = FrameLayout.LayoutParams(dpToPx(30), dpToPx(30)).apply {
                gravity = Gravity.TOP or Gravity.END
                topMargin = dpToPx(40)
                rightMargin = dpToPx(20)
            }

            container.addView(closeButton, closeParams)
            activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
                .addView(container, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        }
    }

    private fun showBanner(messageId: String,html: String, onClose: () -> Unit) {
        activity.runOnUiThread {
            val container = createContentView(messageId,html) { msg ->
                Log.d("InAppDisplay", "Received from WebView: $msg")
            }
            val closeButton = Button(activity).apply {
                text = "\u2715"
                setTextColor(Color.WHITE)
                textSize = 8f
                setOnClickListener {
                    (container.parent as? ViewGroup)?.removeView(container)
                    onClose()
                }
                background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.parseColor("#80000000")) }
            }
            container.addView(closeButton, FrameLayout.LayoutParams(dpToPx(30), dpToPx(30)).apply { gravity = Gravity.END or Gravity.TOP })
            activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
                .addView(container, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, dpToPx(100)).apply { gravity = Gravity.TOP })
        }
    }

//    @SuppressLint("SetJavaScriptEnabled")
    private fun showPictureInPicture(
        messageId: String,
        html: String,
        align: String = "bottom-right",
        onClose: () -> Unit = {}
    ) {
        activity.runOnUiThread {
            // Main PiP content (WebView container)
            val container = createContentView(messageId,html) { msg ->
                Log.d("InAppDisplay", "Received from WebView: $msg")
            }

            // Wrap everything inside a FrameLayout so we can overlay button
            val pipWrapper = FrameLayout(activity).apply {
                setBackgroundColor(Color.TRANSPARENT)
            }

            // Add content
            pipWrapper.addView(
                container,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )

            // Create maximize button overlay
            val maximizeButton = ImageView(activity).apply {
                setImageResource(R.mipmap.maximize) // your mipmap icon
                setBackgroundColor(Color.parseColor("#66000000")) // translucent background
                setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6))
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                layoutParams = FrameLayout.LayoutParams(dpToPx(28), dpToPx(28)).apply {
                    gravity = Gravity.TOP or Gravity.END
                    topMargin = dpToPx(6)
                    marginEnd = dpToPx(6)
                }

                setOnClickListener {
                    // Remove PiP
                    val rootView = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
                    rootView.removeView(pipWrapper)

                    // Call roadblock with same HTML
                    showRoadblock(messageId,html) { onClose() }
                }
            }

            // Add button on top of PiP
            pipWrapper.addView(maximizeButton)

            // Get screen dimensions (1/3 size PiP)
            val displayMetrics = activity.resources.displayMetrics
            val width = displayMetrics.widthPixels / 3
            val height = displayMetrics.heightPixels / 3

            // Gravity from align string
            val gravity = when (align.lowercase()) {
                "top-left" -> Gravity.TOP or Gravity.START
                "top-center" -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
                "top-right" -> Gravity.TOP or Gravity.END
                "center-left" -> Gravity.CENTER_VERTICAL or Gravity.START
                "center-center", "center" -> Gravity.CENTER
                "center-right" -> Gravity.CENTER_VERTICAL or Gravity.END
                "bottom-left" -> Gravity.BOTTOM or Gravity.START
                "bottom-center" -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                "bottom-right" -> Gravity.BOTTOM or Gravity.END
                else -> Gravity.BOTTOM or Gravity.END
            }

            val rootView = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
            rootView.addView(
                pipWrapper,
                FrameLayout.LayoutParams(width, height).apply {
                    this.gravity = gravity
                    topMargin = if (gravity and Gravity.TOP != 0) dpToPx(20) else 0
                    bottomMargin = if (gravity and Gravity.BOTTOM != 0) dpToPx(20) else 0
                    marginStart = if (gravity and Gravity.START != 0) dpToPx(20) else 0
                    marginEnd = if (gravity and Gravity.END != 0) dpToPx(20) else 0
                }
            )
        }
    }



    private fun showFloater(html: String, draggable: Boolean?, onClose: () -> Unit) {
        println("Draggable: $draggable")
        activity.runOnUiThread {
            // Draggable container
            val container = object : FrameLayout(activity) {
                private var dX = 0f
                private var dY = 0f
                private var dragging = false

                override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
                    return draggable == true
                }

                override fun onTouchEvent(event: MotionEvent): Boolean {
                    if (draggable != true) return super.onTouchEvent(event)

                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            dX = x - event.rawX
                            dY = y - event.rawY
                            dragging = true
                            return true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            if (dragging) {
                                val newX = event.rawX + dX
                                val newY = event.rawY + dY
                                val maxX = activity.resources.displayMetrics.widthPixels - width
                                val maxY = activity.resources.displayMetrics.heightPixels - height
                                x = newX.coerceIn(0f, maxX.toFloat())
                                y = newY.coerceIn(0f, maxY.toFloat())
                            }
                            return true
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            dragging = false
                            return true
                        }
                    }
                    return super.onTouchEvent(event)
                }
            }.apply {
                setBackgroundColor(Color.TRANSPARENT)
            }

            // WebView inside container
            val webView = WebView(activity).apply {
                settings.javaScriptEnabled = true
                setBackgroundColor(Color.TRANSPARENT)
                // Try hardware acceleration first; if still white, switch to SOFTWARE
                setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
            container.addView(webView)

            // Container size & position
            val widthPx = dpToPx(150)
            val heightPx = dpToPx(150)
            container.x = (activity.resources.displayMetrics.widthPixels - widthPx - dpToPx(16)).toFloat()
            container.y = (activity.resources.displayMetrics.heightPixels - heightPx - dpToPx(80)).toFloat()

            val rootView = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
            rootView.addView(container, FrameLayout.LayoutParams(widthPx, heightPx))
            container.bringToFront()
        }
    }


    private fun showBottomSheet(messageId: String,html: String, onClose: () -> Unit) {
        activity.runOnUiThread {
            val dialog = BottomSheetDialog(activity)
            val container = FrameLayout(activity)

            // Create WebView
            val webView = createContentView(messageId,html) { msg ->
                Log.d("InAppDisplay", "Received from WebView: $msg")
            }

            // WebView fills the container
            val webViewParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )

            // Close button
            val closeButton = Button(activity).apply {
                text = "\u2715"
                setTextColor(Color.WHITE)
                textSize = 14f
                setOnClickListener { dialog.dismiss() }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#80000000"))
                }
            }

            val closeParams = FrameLayout.LayoutParams(
                dpToPx(36), dpToPx(36)
            ).apply {
                gravity = Gravity.END or Gravity.TOP
                topMargin = dpToPx(8)
                marginEnd = dpToPx(8)
            }

            // Add views
            container.addView(webView, webViewParams)
            container.addView(closeButton, closeParams)
            dialog.setContentView(container)

            // Force BottomSheetDialog to 60% of screen height
            dialog.setOnShowListener { dlg ->
                val d = dlg as BottomSheetDialog
                val bottomSheet = d.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                bottomSheet?.let { sheet ->
                    val behavior = BottomSheetBehavior.from(sheet)
                    val screenHeight = Resources.getSystem().displayMetrics.heightPixels
                    val desiredHeight = (screenHeight * 0.5).toInt()

                    sheet.layoutParams.height = desiredHeight
                    sheet.requestLayout()
                    behavior.peekHeight = desiredHeight
                    behavior.isFitToContents = true
                }
            }

            dialog.setOnDismissListener { onClose() }
            dialog.show()
        }
    }

    fun handleDismiss(messageId: String) {
        // Call the track API when the in-app is dismissed
        PushApp.getInstance().trackInAppEvent(
            messageId = messageId,
            event = "dismissed",
            filterId = null,
            ctaId = null
        )
    }

    fun handleCtaClick(messageId: String, ctaId: String) {
        PushApp.getInstance().trackInAppEvent(
            messageId = messageId,
            event = "cta",
            ctaId = ctaId
        )
    }

    fun handleAck(messageId: String) {
        // Acknowledge message delivery
        PushApp.getInstance().ackInApp(
            messageId = messageId
        )
    }

    private fun dpToPx(dp: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp.toFloat(), activity.resources.displayMetrics).toInt()
}
