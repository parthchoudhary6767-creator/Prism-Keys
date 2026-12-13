package com.prismkeys

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.graphics.RenderEffect
import android.graphics.Shader
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.HorizontalScrollView
import android.content.Context

class PrismImeService : InputMethodService() {
    private lateinit var root: LinearLayout
    private lateinit var keys: LinearLayout
    private var page = "keys"
    private var fontIndex = 0
    private var reduceMotion = false
    private var glass = true
    private var emojiPage = 0
    private val fonts = listOf(
        "sans-serif", "sans-serif-light", "sans-serif-condensed", "sans-serif-medium",
        "sans-serif-black", "serif", "serif-monospace", "monospace",
        "casual", "cursive", "sans-serif-smallcaps", "sans-serif-thin",
        "sans-serif-medium", "sans-serif-condensed-light", "sans-serif-condensed-medium",
        "sans-serif", "serif", "monospace", "casual", "cursive"
    )
    private val emoji = listOf(
        "😀","😃","😄","😁","😆","😅","😂","🤣","🥲","😊","😇","🙂","🙃","😉","😍","🥰",
        "😘","😎","🤩","🥳","😭","😡","🤔","🤗","🤫","🤯","🥶","🥵","😴","🤤","🫡","🫶",
        "❤️","🧡","💛","💚","💙","💜","🖤","🤍","✨","🔥","🌈","⭐","🌙","☀️","⚡","💫",
        "👍","👎","👏","🙌","🙏","💪","🤝","✌️","🤞","👌","🫰","👀","💯","🎉","🎂","🚀",
        "🐶","🐱","🦊","🐼","🐸","🦋","🌸","🌺","🍀","🍕","🍔","🍟","🍩","🍓","☕","🎧"
    )

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 10, 8, 12)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(25, 29, 48), Color.rgb(48, 39, 67), Color.rgb(22, 35, 53))
            ).apply { cornerRadius = dp(22).toFloat() }
        }
        if (Build.VERSION.SDK_INT >= 31) {
            root.setRenderEffect(RenderEffect.createBlurEffect(0f, 0f, Shader.TileMode.CLAMP))
        }
        draw()
        return root
    }

    private fun draw() {
        root.removeAllViews()
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(label("✦  PRISM", 17f, Color.WHITE), LinearLayout.LayoutParams(0, dp(42), 1f))
        top.addView(chip("⌂", "keys") { page = "keys"; draw() })
        top.addView(chip("▦", "hub") { page = "hub"; draw() })
        top.addView(chip("⚙", "settings") { page = "settings"; draw() })
        root.addView(top)
        when (page) {
            "settings" -> settingsPage()
            "hub" -> hubPage()
            "emoji" -> emojiPage()
            else -> keyboardPage()
        }
    }

    private fun keyboardPage() {
        val suggestions = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        listOf("✦", "Hello", "⋯", "GIF", "😊").forEach { s ->
            suggestions.addView(chip(s, s) {
                if (s == "😊") { page = "emoji"; draw() }
                else if (s == "⋯") { page = "hub"; draw() }
            })
        }
        root.addView(suggestions)
        val rows = listOf("qwertyuiop", "asdfghjkl", "⇧zxcvbnm⌫")
        rows.forEach { row ->
            val line = LinearLayout(this).apply { gravity = Gravity.CENTER }
            row.forEach { c ->
                val b = key(c.toString())
                line.addView(b, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(2, 3, 2, 3)
                })
            }
            root.addView(line)
        }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        listOf("?123", "☺", ",", "space", ".", "↵").forEach { c ->
            val b = key(c)
            bottom.addView(b, LinearLayout.LayoutParams(0, dp(48), if (c == "space") 3f else 1f).apply {
                setMargins(2, 3, 2, 3)
            })
        }
        root.addView(bottom)
    }

    private fun settingsPage() {
        root.addView(label("GLASS STUDIO", 19f, Color.WHITE))
        root.addView(label("Customize the keyboard without leaving it.", 12f, Color.LTGRAY))
        setting("Glass blur", if (glass) "ON" else "OFF") { glass = !glass; draw() }
        setting("Reduce animations", if (reduceMotion) "ON" else "OFF") { reduceMotion = !reduceMotion; draw() }
        setting("Font preview · ${fontIndex + 1}/20", "NEXT") { fontIndex = (fontIndex + 1) % fonts.size; draw() }
        val preview = label("The quick brown fox  ·  1234567890", 19f, Color.WHITE)
        preview.typeface = Typeface.create(fonts[fontIndex], Typeface.NORMAL)
        root.addView(preview)
        setting("Key sound / haptics", "COMING SOON") { }
        setting("Key shape & spacing", "DEFAULT") { }
        setting("Theme presets", "MIDNIGHT GLASS") { }
        root.addView(chip("← Back to keyboard", "back") { page = "keys"; draw() })
    }

    private fun hubPage() {
        root.addView(label("YOUR TOOLBOX", 19f, Color.WHITE))
        val items = listOf("Emoji" to "emoji", "Fonts" to "fonts", "Themes" to "themes", "Settings" to "settings")
        items.chunked(2).forEach { pair ->
            val row = LinearLayout(this)
            pair.forEach { item ->
                val b = chip(item.first, item.second) {
                    page = when(item.second) { "fonts" -> "settings"; "themes" -> "settings"; else -> item.second }
                    draw()
                }
                row.addView(b, LinearLayout.LayoutParams(0, dp(68), 1f).apply { setMargins(4,4,4,4) })
            }
            root.addView(row)
        }
        root.addView(chip("← Back", "back") { page = "keys"; draw() })
    }

    private fun emojiPage() {
        root.addView(label("EMOJI COLLECTION", 18f, Color.WHITE))
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        emoji.chunked(8).forEach { chunk ->
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
            chunk.forEach { e ->
                val b = chip(e, e) { currentInputConnection?.commitText(e, 1) }
                row.addView(b, LinearLayout.LayoutParams(0, dp(42), 1f))
            }
            grid.addView(row)
        }
        val scroll = HorizontalScrollView(this)
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(chip("← Back to keys", "back") { page = "keys"; draw() })
    }

    private fun setting(name: String, value: String, action: () -> Unit) {
        val row = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = glassDrawable()
            setPadding(dp(12), dp(4), dp(8), dp(4))
        }
        row.addView(label(name, 14f, Color.WHITE), LinearLayout.LayoutParams(0, dp(48), 1f))
        row.addView(chip(value, name, action))
        root.addView(row)
    }

    private fun key(s: String): Button = Button(this).apply {
        text = if (s == "space") " " else s
        textSize = if (s == "space") 13f else 18f
        setTextColor(Color.WHITE)
        typeface = Typeface.create(fonts[fontIndex], Typeface.NORMAL)
        background = glassDrawable()
        isAllCaps = false
        stateListAnimator = null
        setOnClickListener {
            animateTap(this)
            when (s) {
                "⌫" -> currentInputConnection?.deleteSurroundingText(1, 0)
                "↵" -> currentInputConnection?.performEditorAction(currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE)
                "⇧" -> { }
                "space" -> currentInputConnection?.commitText(" ", 1)
                "?123" -> { }
                else -> currentInputConnection?.commitText(s, 1)
            }
        }
    }

    private fun chip(text: String, tag: String, action: () -> Unit): Button =
        Button(this).apply {
            this.text = text
            textSize = 12f
            setTextColor(Color.WHITE)
            isAllCaps = false
            background = glassDrawable()
            stateListAnimator = null
            setOnClickListener { animateTap(this); action() }
        }

    private fun label(t: String, size: Float, color: Int) = TextView(this).apply {
        text = t; textSize = size; setTextColor(color)
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(8), dp(4), dp(8), dp(4))
    }

    private fun glassDrawable() = GradientDrawable().apply {
        setColor(if (glass) 0x44FFFFFF else 0xFF34394D.toInt())
        cornerRadius = dp(13).toFloat()
        setStroke(dp(1), 0x55FFFFFF)
    }

    private fun animateTap(v: View) {
        if (reduceMotion) return
        v.animate().cancel()
        v.scaleX = 0.94f; v.scaleY = 0.94f; v.alpha = 0.78f
        v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(190)
            .setInterpolator(DecelerateInterpolator()).start()
        if (Build.VERSION.SDK_INT >= 31 && glass) {
            v.setRenderEffect(RenderEffect.createBlurEffect(2.5f, 2.5f, Shader.TileMode.CLAMP))
            v.postDelayed({ v.setRenderEffect(null) }, 180)
        }
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
