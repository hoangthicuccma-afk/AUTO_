package com.example.spambotv2

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.random.Random

class AutoClickService : AccessibilityService() {

    companion object {
        var instance: AutoClickService? = null
    }

    private lateinit var windowManager: WindowManager
    private lateinit var clipboard: ClipboardManager
    private var isRunning = false
    private var isOverlayShown = false
    private val handler = Handler(Looper.getMainLooper())

    private var maxCount = 0
    private var cmdList: List<String> = listOf("long gay")
    private var isRandomMode = false
    private var delayMs = 60L
    private var sentCount = 0

    private lateinit var targetChat: TextView
    private lateinit var targetPaste: TextView
    private lateinit var targetSend: TextView
    private lateinit var controlPanel: LinearLayout
    private lateinit var btnToggle: Button
    private lateinit var tvCounter: TextView

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }

    fun configureSpam(count: Int, commands: List<String>, randomMode: Boolean, speedMs: Long) {
        maxCount = count
        cmdList = commands
        isRandomMode = randomMode
        delayMs = speedMs
        sentCount = 0
        if (::tvCounter.isInitialized) {
            tvCounter.text = if (maxCount > 0) " 0/$maxCount " else " 0 "
        }
    }

    fun showFloatingTargets() {
        if (isOverlayShown) return
        isOverlayShown = true

        targetChat = createTargetView("1:Chat", Color.RED, 150, 150)
        targetPaste = createTargetView("2:Dán", Color.BLUE, 350, 300)
        targetSend = createTargetView("3:Gửi", Color.MAGENTA, 550, 300)

        controlPanel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#DD000000"))
            setPadding(15, 15, 15, 15)
            gravity = Gravity.CENTER_VERTICAL
        }

        btnToggle = Button(this).apply {
            text = "CHẠY"
            setBackgroundColor(Color.GREEN)
            setTextColor(Color.BLACK)
            setOnClickListener {
                isRunning = !isRunning
                if (isRunning) {
                    sentCount = 0
                    text = "DỪNG"
                    setBackgroundColor(Color.RED)
                    setTextColor(Color.WHITE)
                    startSpamLoop()
                } else {
                    stopSpam()
                }
            }
        }

        tvCounter = TextView(this).apply {
            text = if (maxCount > 0) " 0/$maxCount " else " 0 "
            setTextColor(Color.YELLOW)
            textSize = 14f
            setPadding(15, 0, 15, 0)
        }

        val btnClose = Button(this).apply {
            text = "X"
            setBackgroundColor(Color.DKGRAY)
            setTextColor(Color.WHITE)
            setOnClickListener {
                stopSpam()
                removeOverlays()
            }
        }

        controlPanel.addView(btnToggle)
        controlPanel.addView(tvCounter)
        controlPanel.addView(btnClose)

        val panelParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 450
        }

        windowManager.addView(controlPanel, panelParams)
    }

    private fun stopSpam() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
        if (::btnToggle.isInitialized) {
            btnToggle.text = "CHẠY"
            btnToggle.setBackgroundColor(Color.GREEN)
            btnToggle.setTextColor(Color.BLACK)
        }
    }

    private fun removeOverlays() {
        if (!isOverlayShown) return
        try {
            windowManager.removeView(targetChat)
            windowManager.removeView(targetPaste)
            windowManager.removeView(targetSend)
            windowManager.removeView(controlPanel)
        } catch (_: Exception) {}
        isOverlayShown = false
    }

    private fun createTargetView(label: String, color: Int, initX: Int, initY: Int): TextView {
        val view = TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            setBackgroundColor(color)
            alpha = 0.85f
        }

        val params = WindowManager.LayoutParams(
            130, 130,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initX
            y = initY
        }

        view.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(view, params)
                        return true
                    }
                }
                return false
            }
        })

        windowManager.addView(view, params)
        return view
    }

    private fun startSpamLoop() {
        if (!isRunning) return

        val currentCmd = if (isRandomMode) {
            cmdList[Random.nextInt(cmdList.size)]
        } else {
            cmdList[sentCount % cmdList.size]
        }
        clipboard.setPrimaryClip(ClipData.newPlainText("mc_cmd", currentCmd))

        performClickAtView(targetChat)

        handler.postDelayed({
            if (!isRunning) return@postDelayed
            performClickAtView(targetPaste)

            handler.postDelayed({
                if (!isRunning) return@postDelayed
                performClickAtView(targetSend)

                sentCount++
                tvCounter.text = if (maxCount > 0) " $sentCount/$maxCount " else " $sentCount "

                if (maxCount > 0 && sentCount >= maxCount) {
                    stopSpam()
                    return@postDelayed
                }

                handler.postDelayed({ startSpamLoop() }, delayMs)
            }, delayMs / 2)
        }, delayMs)
    }

    private fun performClickAtView(view: View) {
        val location = IntArray(2)
        view.getLocationOnScreen(location)
        val centerX = (location[0] + view.width / 2).toFloat()
        val centerY = (location[1] + view.height / 2).toFloat()

        val path = Path().apply { moveTo(centerX, centerY) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 10))
            .build()
        dispatchGesture(gesture, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
