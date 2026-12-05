package com.example.spambotv2

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scrollView = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(45, 60, 45, 60)
        }

        val tvTitle = TextView(this).apply {
            text = "TOOL SPAM BOT MADE IN\nCHAU HOANG TRONG KHANG"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1565C0"))
            setPadding(0, 0, 0, 30)
        }

        val tvCount = TextView(this).apply { text = "1. Tổng số câu cần spam (bỏ trống = vô hạn):" }
        val edtCount = EditText(this).apply {
            hint = "Ví dụ: 50 (hoặc để trống)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        val tvCommands = TextView(this).apply {
            text = "2. Nhập các mẫu lệnh (Mỗi dòng là 1 mẫu lệnh):"
            setPadding(0, 20, 0, 0)
        }
        val edtCommands = EditText(this).apply {
            hint = "Ví dụ:\nlong gay\n/give @p diamond 64"
            minLines = 3
            maxLines = 6
        }

        val tvMode = TextView(this).apply {
            text = "3. Chế độ chạy:"
            setPadding(0, 20, 0, 0)
        }
        val radioGroup = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
        }
        val rbSequential = RadioButton(this).apply {
            text = "Đan xen lần lượt"
            id = 1
            isChecked = true
        }
        val rbRandom = RadioButton(this).apply {
            text = "Ngẫu nhiên (Random)"
            id = 2
        }
        radioGroup.addView(rbSequential)
        radioGroup.addView(rbRandom)

        val tvSpeed = TextView(this).apply {
            text = "4. Tốc độ delay (mili-giây, tối thiểu 40ms):"
            setPadding(0, 20, 0, 0)
        }
        val edtSpeed = EditText(this).apply {
            setText("60")
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        val btnOverlay = Button(this).apply {
            text = "Bước A: Cấp quyền Hiển thị trên ứng dụng khác"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                    startActivity(intent)
                } else {
                    Toast.makeText(this@MainActivity, "Đã có quyền hiển thị!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val btnAccessibility = Button(this).apply {
            text = "Bước B: Bật Trợ năng (TOOL SPAM BOT)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnStart = Button(this).apply {
            text = "BẮT ĐẦU: HIỆN 3 NÚT KÉO THẢ"
            setBackgroundColor(Color.parseColor("#2E7D32"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val rawCmds = edtCommands.text.toString().lines().map { it.trim() }.filter { it.isNotEmpty() }
                if (rawCmds.isEmpty()) {
                    Toast.makeText(this@MainActivity, "Vui lòng nhập ít nhất 1 mẫu lệnh!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val maxCount = edtCount.text.toString().trim().toIntOrNull() ?: 0
                val delayMs = (edtSpeed.text.toString().trim().toLongOrNull() ?: 60L).coerceAtLeast(40L)
                val isRandom = (radioGroup.checkedRadioButtonId == 2)

                val service = AutoClickService.instance
                if (service != null) {
                    service.configureSpam(maxCount, rawCmds, isRandom, delayMs)
                    service.showFloatingTargets()
                    moveTaskToBack(true)
                } else {
                    Toast.makeText(this@MainActivity, "Hãy bật Trợ năng ở Bước B trước!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        layout.addView(tvTitle)
        layout.addView(tvCount)
        layout.addView(edtCount)
        layout.addView(tvCommands)
        layout.addView(edtCommands)
        layout.addView(tvMode)
        layout.addView(radioGroup)
        layout.addView(tvSpeed)
        layout.addView(edtSpeed)
        layout.addView(btnOverlay)
        layout.addView(btnAccessibility)
        layout.addView(btnStart)

        scrollView.addView(layout)
        setContentView(scrollView)
    }
}
