package com.pvul.adulttv.ui

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.pvul.adulttv.R

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private var showingPlaceholder = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        showingPlaceholder = false
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(48), dp(28), dp(48), dp(28))
            setBackgroundColor(Color.rgb(13, 20, 32))
        }

        val title = TextView(this).apply {
            text = "PVUL TV WEBSHELL"
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(64)
        ))

        val subtitle = TextView(this).apply {
            text = "Выберите раздел"
            textSize = 17f
            setTextColor(Color.rgb(177, 194, 215))
            gravity = Gravity.CENTER
        }
        root.addView(subtitle, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(48)
        ))

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        addMenuButton(buttons, "Открыть сайт") { showPlaceholder("Открыть сайт") }
        addMenuButton(buttons, "Каталог") { showPlaceholder("Каталог") }
        addMenuButton(buttons, "Настройки") { showPlaceholder("Настройки") }
        root.addView(buttons, LinearLayout.LayoutParams(dp(420), LinearLayout.LayoutParams.WRAP_CONTENT))

        setContentView(root)
        buttons.getChildAt(0).requestFocus()
    }

    private fun addMenuButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            textSize = 19f
            isAllCaps = false
            isFocusable = true
            isFocusableInTouchMode = true
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.tv_menu_button)
            setOnClickListener { action() }
            setOnFocusChangeListener { view, hasFocus ->
                view.scaleX = if (hasFocus) 1.035f else 1f
                view.scaleY = if (hasFocus) 1.035f else 1f
                view.alpha = if (hasFocus) 1f else 0.82f
            }
        }
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(62)
        )
        params.topMargin = dp(9)
        params.bottomMargin = dp(9)
        parent.addView(button, params)
    }

    private fun showPlaceholder(section: String) {
        showingPlaceholder = true
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(40), dp(30), dp(40), dp(30))
            setBackgroundColor(Color.rgb(13, 20, 32))
        }
        page.addView(TextView(this).apply {
            text = section
            textSize = 27f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(64)
        ))
        page.addView(TextView(this).apply {
            text = "В разработке"
            textSize = 21f
            setTextColor(Color.rgb(177, 194, 215))
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(70)
        ))
        val back = Button(this).apply {
            text = "На главный экран"
            textSize = 18f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.tv_menu_button)
            setOnClickListener { showHome() }
        }
        val params = LinearLayout.LayoutParams(dp(320), dp(60))
        params.topMargin = dp(24)
        page.addView(back, params)
        setContentView(page)
        back.requestFocus()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (showingPlaceholder) {
                showHome()
            } else {
                finish()
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
