package com.maxing.app.system

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.ImageView
import com.maxing.app.presentation.OverlayActivity
import kotlin.math.abs

object BubbleController {
    private var bubbleView: ImageView? = null

    fun showBubble(context: Context) {
        if (bubbleView != null) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            return
        }

        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        
        val layoutFlag: Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.END
        params.x = 0
        params.y = 200

        val imageView = ImageView(context).apply {
            setImageResource(android.R.drawable.ic_dialog_info)
            
            var initialX = 0
            var initialY = 0
            var initialTouchX = 0f
            var initialTouchY = 0f
            val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
            
            val displayMetrics = context.resources.displayMetrics
            val screenHeight = displayMetrics.heightPixels

            setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX - (event.rawX - initialTouchX).toInt() // subtracting because Gravity.END
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        
                        // Check if in bottom-right dismiss zone
                        val isDismissZone = params.y > (screenHeight - 400) && params.x < 400
                        view.alpha = if (isDismissZone) 0.5f else 1.0f

                        windowManager.updateViewLayout(view, params)
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        view.alpha = 1.0f
                        val isDismissZone = params.y > (screenHeight - 400) && params.x < 400
                        if (isDismissZone) {
                            hideBubble(context)
                            return@setOnTouchListener true
                        }

                        val diffX = abs(event.rawX - initialTouchX)
                        val diffY = abs(event.rawY - initialTouchY)
                        if (diffX < touchSlop && diffY < touchSlop) {
                            // It's a click
                            OverlayActivity.start(context)
                            hideBubble(context)
                        }
                        true
                    }
                    else -> false
                }
            }
        }
        
        bubbleView = imageView
        windowManager.addView(bubbleView, params)
    }

    fun hideBubble(context: Context) {
        if (bubbleView != null) {
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            windowManager.removeView(bubbleView)
            bubbleView = null
        }
    }
}
