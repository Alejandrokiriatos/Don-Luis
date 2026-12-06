package com.alexandrokiriatos.donluiskeyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val navy = Color.rgb(8, 13, 28)
    private val panel = Color.rgb(19, 28, 50)
    private val blue = Color.rgb(39, 133, 255)
    private val green = Color.rgb(20, 145, 84)
    private val white = Color.rgb(245, 247, 255)
    private val muted = Color.rgb(166, 181, 211)
    private lateinit var sourceButton: Button
    private lateinit var targetButton: Button
    private lateinit var input: EditText
    private lateinit var result: TextView
    private var sourceTag = "es"
    private var targetTag = "en"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sourceTag = LanguagePreferences.source(this)
        targetTag = LanguagePreferences.target(this)
        buildScreen()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(navy) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(26))
        }
        scroll.addView(page)
        setContentView(scroll)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(TextView(this).apply {
            text = "文"; textSize = 29f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            background = rounded(blue, 18)
        }, LinearLayout.LayoutParams(dp(54), dp(54)))
        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), 0, 0, 0)
        }
        heading.addView(text("Traductor Teclado", 23f, white, true))
        heading.addView(text("Escribe, traduce y comunica", 14f, muted))
        header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        page.addView(header)

        page.addView(space(22))
        page.addView(text("TRADUCCIÓN", 12f, muted, true))
        page.addView(space(10))
        val languageRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        sourceButton = languageButton()
        targetButton = languageButton()
        sourceButton.setOnClickListener { chooseLanguage(true) }
        targetButton.setOnClickListener { chooseLanguage(false) }
        languageRow.addView(sourceButton, LinearLayout.LayoutParams(0, dp(58), 1f))
        val swap = button("⇄", panel, white, 22f)
        swap.setOnClickListener {
            val old = sourceTag; sourceTag = targetTag; targetTag = old
            saveAndRefreshLanguages()
        }
        languageRow.addView(swap, LinearLayout.LayoutParams(dp(48), dp(52)).apply {
            leftMargin = dp(8); rightMargin = dp(8)
        })
        languageRow.addView(targetButton, LinearLayout.LayoutParams(0, dp(58), 1f))
        page.addView(languageRow)
        refreshLanguageButtons()

        page.addView(space(18))
        page.addView(text("Texto original", 14f, muted, true))
        page.addView(space(8))
        input = EditText(this).apply {
            hint = "Escribe aquí lo que quieres traducir..."
            setHintTextColor(muted); setTextColor(white); textSize = 19f
            gravity = Gravity.TOP or Gravity.START; minLines = 3; maxLines = 5
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(panel, 18, blue)
        }
        page.addView(input, LinearLayout.LayoutParams(-1, dp(132)))
        page.addView(space(14))
        val translate = button("Traducir ahora   →", blue, Color.WHITE, 17f)
        translate.setOnClickListener { translateText() }
        page.addView(translate, LinearLayout.LayoutParams(-1, dp(54)))

        page.addView(space(17))
        val resultCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(15), dp(17), dp(15))
            background = rounded(Color.rgb(8, 55, 43), 18, green)
        }
        val resultHeader = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        resultHeader.addView(text("✓  Traducción", 15f, Color.rgb(85, 245, 157), true),
            LinearLayout.LayoutParams(0, -2, 1f))
        val copy = button("Copiar", Color.rgb(9, 87, 59), white, 13f)
        copy.setOnClickListener {
            val clip = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            clip.setPrimaryClip(android.content.ClipData.newPlainText("Traducción", result.text))
            Toast.makeText(this, "Traducción copiada", Toast.LENGTH_SHORT).show()
        }
        resultHeader.addView(copy, LinearLayout.LayoutParams(dp(84), dp(38)))
        resultCard.addView(resultHeader)
        result = text("Tu traducción aparecerá aquí.", 20f, white)
        result.setPadding(0, dp(12), 0, dp(5))
        resultCard.addView(result)
        page.addView(resultCard)

        page.addView(space(16))
        page.addView(TextView(this).apply {
            text = "⚡  Traducción en el dispositivo con tecnología de Google"
            textSize = 13f; setTextColor(Color.rgb(104, 238, 171)); gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = rounded(Color.rgb(12, 56, 47), 30)
        })
        page.addView(space(25))
        page.addView(text("ACTIVA TU TECLADO", 12f, muted, true))
        page.addView(space(10))
        page.addView(button("1. Activar Traductor Teclado", panel, white, 15f).apply {
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }, LinearLayout.LayoutParams(-1, dp(52)))
        page.addView(space(9))
        page.addView(button("2. Seleccionar como teclado", panel, white, 15f).apply {
            setOnClickListener {
                (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
        }, LinearLayout.LayoutParams(-1, dp(52)))

        page.addView(space(17))
        page.addView(Switch(this).apply {
            text = "Traducir automáticamente lo que copio"
            textSize = 14f; setTextColor(white)
            isChecked = LanguagePreferences.autoClipboard(this@MainActivity)
            setOnCheckedChangeListener { _, checked ->
                LanguagePreferences.setAutoClipboard(this@MainActivity, checked)
            }
        })
        page.addView(space(8))
        page.addView(text(
            "La traducción del portapapeles se muestra dentro del teclado mientras está abierto. " +
                "Puedes desactivarla aquí cuando no quieras que el teclado lea el texto que copias.",
            12f, muted
        ))
        page.addView(space(18))
        page.addView(text(
            "Los modelos de idioma se descargan la primera vez que traduces. Después, la traducción funciona sin conexión.",
            12f, muted
        ))
    }

    private fun translateText() {
        val original = input.text?.toString().orEmpty()
        result.text = "Preparando traducción..."
        TranslationEngine.translate(sourceTag, targetTag, original,
            onSuccess = { result.text = it },
            onError = { result.text = it })
    }
    private fun chooseLanguage(isSource: Boolean) {
        val menu = PopupMenu(this, if (isSource) sourceButton else targetButton)
        LanguageCatalog.options.forEachIndexed { index, language ->
            menu.menu.add(0, index, index, "${language.flag}  ${language.label}")
        }
        menu.setOnMenuItemClickListener { item ->
            val selected = LanguageCatalog.options[item.itemId]
            if (isSource) sourceTag = selected.tag else targetTag = selected.tag
            saveAndRefreshLanguages()
            true
        }
        menu.show()
    }
    private fun saveAndRefreshLanguages() {
        LanguagePreferences.saveLanguages(this, sourceTag, targetTag)
        refreshLanguageButtons()
    }
    private fun refreshLanguageButtons() {
        sourceButton.text = "${LanguageCatalog.byTag(sourceTag).flag}  ${LanguageCatalog.byTag(sourceTag).label}  ▾"
        targetButton.text = "${LanguageCatalog.byTag(targetTag).flag}  ${LanguageCatalog.byTag(targetTag).label}  ▾"
    }
    private fun languageButton() = button("", Color.rgb(20, 46, 91), white, 14f)
    private fun button(value: String, color: Int, foreground: Int, size: Float) =
        Button(this).apply {
            text = value; textSize = size; setTextColor(foreground); isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD; background = rounded(color, 16)
            minHeight = 0; minimumHeight = 0; setPadding(dp(10), dp(6), dp(10), dp(6))
        }
    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    private fun rounded(color: Int, radius: Int, stroke: Int? = null) =
        GradientDrawable().apply {
            setColor(color); cornerRadius = dp(radius).toFloat()
            if (stroke != null) setStroke(dp(1.5f), stroke)
        }
    private fun space(height: Int) = TextView(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun dp(value: Float) = (value * resources.displayMetrics.density).toInt()
}
