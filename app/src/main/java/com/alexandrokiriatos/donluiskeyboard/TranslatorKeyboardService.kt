package com.alexandrokiriatos.donluiskeyboard

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class TranslatorKeyboardService : InputMethodService() {
    private val navy = Color.rgb(7, 11, 24)
    private val panel = Color.rgb(29, 34, 53)
    private val blue = Color.rgb(39, 133, 255)
    private val green = Color.rgb(17, 127, 76)
    private val light = Color.rgb(244, 247, 255)
    private val muted = Color.rgb(164, 176, 202)
    private val typed = StringBuilder()
    private val previewHandler = Handler(Looper.getMainLooper())
    private var previewRunnable: Runnable? = null
    private var previewSource = ""
    private var translatedDraft = ""
    private var translateMode = true
    private var sensitiveField = false
    private var previewCard: LinearLayout? = null
    private var resultCardView: LinearLayout? = null
    private var clipboardManager: ClipboardManager? = null
    private var clipboardListener: ClipboardManager.OnPrimaryClipChangedListener? = null
    private var lastClipboardText = ""
    private var clipboardPanel: LinearLayout? = null
    private var clipboardOriginal: TextView? = null
    private var clipboardTranslation: TextView? = null
    private var pendingClipboardTranslation = ""
    private var typedPreview: TextView? = null
    private var resultPreview: TextView? = null

    override fun onCreateInputView(): View {
        translateMode = LanguagePreferences.translateMode(this)
        return buildKeyboard()
    }
    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        sensitiveField = info?.inputType?.let { isSensitiveInputType(it) } ?: false
        translateMode = !sensitiveField && LanguagePreferences.translateMode(this)
        cancelPreviewTranslation()
        typed.clear()
        previewSource = ""
        translatedDraft = ""
        lastClipboardText = ""
        refreshPreviews()
        resultPreview?.text = "Escribe y espera para ver la traducción."
        if (sensitiveField) {
            hideClipboardPanel()
            resultPreview?.text = "Modo seguro: traducción y portapapeles desactivados."
        }
        registerClipboardListener()
        if (!sensitiveField) readCurrentClipboard()
    }
    override fun onFinishInputView(finishingInput: Boolean) {
        unregisterClipboardListener()
        cancelPreviewTranslation()
        super.onFinishInputView(finishingInput)
    }
    override fun onDestroy() {
        unregisterClipboardListener()
        cancelPreviewTranslation()
        super.onDestroy()
    }

    private fun buildKeyboard(): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(5), dp(6), dp(5))
            setBackgroundColor(navy)
        }
        clipboardPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(Color.rgb(21, 31, 57), 16, blue)
            visibility = View.GONE
        }
        clipboardPanel?.addView(label("▤  Texto copiado · traducción automática", 13f, blue, true))
        clipboardOriginal = label("", 13f, muted)
        clipboardTranslation = label("Traduciendo…", 16f, light, true)
        clipboardPanel?.addView(clipboardOriginal)
        clipboardPanel?.addView(clipboardTranslation)
        val clipButtons = row()
        clipButtons.addView(keyButton("Usar traducción", blue, light) {
            if (pendingClipboardTranslation.isNotBlank()) {
                currentInputConnection?.commitText(pendingClipboardTranslation, 1)
                hideClipboardPanel()
            }
        }, weightParams())
        clipButtons.addView(keyButton("Cerrar", panel, light) { hideClipboardPanel() },
            LinearLayout.LayoutParams(dp(78), dp(40)).apply { leftMargin = dp(6) })
        clipboardPanel?.addView(clipButtons)
        container.addView(clipboardPanel, matchWrap())

        val languages = row().apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(3), dp(2), dp(3), dp(4))
        }
        val source = LanguageCatalog.byTag(LanguagePreferences.source(this))
        val target = LanguageCatalog.byTag(LanguagePreferences.target(this))
        languages.addView(label("${source.flag} ${source.label}", 13f, light, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        languages.addView(label("⇄", 19f, blue, true))
        languages.addView(label("${target.flag} ${target.label}", 13f, light, true),
            LinearLayout.LayoutParams(0, -2, 1f).apply { gravity = Gravity.END })
        languages.addView(keyButton("↔", panel, light) {
            LanguagePreferences.saveLanguages(this,
                LanguagePreferences.target(this), LanguagePreferences.source(this))
            setInputView(buildKeyboard())
        }, LinearLayout.LayoutParams(dp(38), dp(34)).apply { leftMargin = dp(4) })
        container.addView(languages, matchWrap())

        previewCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = rounded(Color.rgb(18, 34, 66), 14, blue)
        }
        previewCard?.addView(label("ESCRIBES", 10f, muted, true))
        typedPreview = label("Tu texto aparecerá aquí…", 16f, light)
        previewCard?.addView(typedPreview)
        container.addView(previewCard, matchWrap())

        resultCardView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = rounded(Color.rgb(7, 57, 42), 14, green)
        }
        resultCardView?.addView(label("✓  TRADUCCIÓN", 10f, Color.rgb(90, 240, 155), true))
        resultPreview = label("Escribe y espera para ver la traducción.", 15f, light)
        resultCardView?.addView(resultPreview)
        container.addView(resultCardView, LinearLayout.LayoutParams(-1, dp(56)).apply { topMargin = dp(4) })

        val tools = row().apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(3), 0, dp(3)) }
        tools.addView(keyButton(if (translateMode) "Traducir ✓" else "Normal", panel, light) {
            if (sensitiveField) {
                Toast.makeText(this, "Desactivado en campos protegidos.", Toast.LENGTH_SHORT).show()
            } else {
                translateMode = !translateMode
                LanguagePreferences.setTranslateMode(this, translateMode)
                typed.clear()
                setInputView(buildKeyboard())
            }
        }, LinearLayout.LayoutParams(0, dp(35), 1f))
        tools.addView(keyButton("Insertar", blue, light) { translateTypedText() },
            LinearLayout.LayoutParams(0, dp(39), 1f).apply { leftMargin = dp(6) })
        tools.addView(keyButton("Borrar", panel, light) {
            typed.clear()
            resultPreview?.text = "Texto borrado."
            refreshPreviews()
        }, LinearLayout.LayoutParams(dp(72), dp(35)).apply { leftMargin = dp(6) })
        container.addView(tools, matchWrap())

        addKeyRow(container, listOf("q","w","e","r","t","y","u","i","o","p"))
        addKeyRow(container, listOf("a","s","d","f","g","h","j","k","l","ñ"))
        val third = row()
        third.addView(keyButton("⇧", panel, light) {}, LinearLayout.LayoutParams(0, dp(39), 1.25f))
        listOf("z","x","c","v","b","n","m").forEach { key ->
            third.addView(keyButton(key, panel, light) { typeKey(key) },
                LinearLayout.LayoutParams(0, dp(43), 1f).apply { leftMargin = dp(3) })
        }
        third.addView(keyButton("⌫", panel, light) { backspace() },
            LinearLayout.LayoutParams(0, dp(43), 1.25f).apply { leftMargin = dp(3) })
        container.addView(third, matchWrap().apply { topMargin = dp(4) })

        val bottom = row()
        bottom.addView(keyButton("?123", panel, light) {
            Toast.makeText(this, "La fila de símbolos se ampliará en una siguiente versión.", Toast.LENGTH_SHORT).show()
        }, LinearLayout.LayoutParams(dp(54), dp(40)))
        bottom.addView(keyButton("☺", panel, light) { typeKey("😊") },
            LinearLayout.LayoutParams(dp(45), dp(44)).apply { leftMargin = dp(4) })
        bottom.addView(keyButton("Español", panel, light) { typeKey(" ") },
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { leftMargin = dp(4) })
        bottom.addView(keyButton(".", panel, light) { typeKey(".") },
            LinearLayout.LayoutParams(dp(42), dp(44)).apply { leftMargin = dp(4) })
        bottom.addView(keyButton("➜", blue, light) { commitOrAction() },
            LinearLayout.LayoutParams(dp(52), dp(44)).apply { leftMargin = dp(4) })
        container.addView(bottom, matchWrap().apply { topMargin = dp(5) })
        return container
    }

    private fun addKeyRow(parent: LinearLayout, keys: List<String>) {
        val line = row()
        keys.forEachIndexed { index, key ->
            val params = LinearLayout.LayoutParams(0, dp(43), 1f)
            if (index > 0) params.leftMargin = dp(3)
            line.addView(keyButton(key, panel, light) { typeKey(key) }, params)
        }
        parent.addView(line, matchWrap().apply { topMargin = dp(5) })
    }
    private fun typeKey(key: String) {
        if (translateMode && !sensitiveField) {
            typed.append(key)
            refreshPreviews()
            schedulePreviewTranslation()
        } else currentInputConnection?.commitText(key, 1)
    }
    private fun backspace() {
        if (translateMode && !sensitiveField && typed.isNotEmpty()) {
            typed.deleteCharAt(typed.length - 1)
            refreshPreviews()
            schedulePreviewTranslation()
        } else currentInputConnection?.deleteSurroundingText(1, 0)
    }
    private fun translateTypedText() {
        if (sensitiveField) {
            resultPreview?.text = "La traducción está desactivada en campos protegidos."
            return
        }
        val original = typed.toString().trim()
        if (original.isEmpty()) { resultPreview?.text = "Escribe primero un texto."; return }
        if (translatedDraft.isNotBlank() && previewSource == original) {
            commitTranslatedText(translatedDraft)
            return
        }
        resultPreview?.text = "Preparando los idiomas…"
        TranslationEngine.translate(
            LanguagePreferences.source(this), LanguagePreferences.target(this), original,
            onSuccess = { commitTranslatedText(it) },
            onError = { resultPreview?.text = it }
        )
    }

    private fun commitTranslatedText(translated: String) {
        currentInputConnection?.commitText(translated, 1)
        typed.clear()
        translatedDraft = ""
        previewSource = ""
        refreshPreviews()
        resultPreview?.text = "Traducción insertada."
    }

    private fun schedulePreviewTranslation() {
        cancelPreviewTranslation()
        val snapshot = typed.toString().trim()
        translatedDraft = ""
        previewSource = snapshot
        if (snapshot.isEmpty()) {
            resultPreview?.text = "Escribe y espera para ver la traducción."
            return
        }
        resultPreview?.text = "Traduciendo…"
        val task = Runnable {
            TranslationEngine.translate(
                LanguagePreferences.source(this),
                LanguagePreferences.target(this),
                snapshot,
                onSuccess = { translated ->
                    if (!sensitiveField && translateMode && typed.toString().trim() == snapshot) {
                        translatedDraft = translated
                        previewSource = snapshot
                        resultPreview?.text = translated
                    }
                },
                onError = { message ->
                    if (!sensitiveField && translateMode && typed.toString().trim() == snapshot) {
                        resultPreview?.text = message
                    }
                }
            )
        }
        previewRunnable = task
        previewHandler.postDelayed(task, 700L)
    }

    private fun cancelPreviewTranslation() {
        previewRunnable?.let { previewHandler.removeCallbacks(it) }
        previewRunnable = null
    }
    private fun commitOrAction() {
        if (translateMode && typed.isNotEmpty()) { translateTypedText(); return }
        val action = (currentInputEditorInfo?.imeOptions ?: EditorInfo.IME_ACTION_NONE) and EditorInfo.IME_MASK_ACTION
        val connection = currentInputConnection
        when (action) {
            EditorInfo.IME_ACTION_GO, EditorInfo.IME_ACTION_SEARCH,
            EditorInfo.IME_ACTION_SEND, EditorInfo.IME_ACTION_NEXT,
            EditorInfo.IME_ACTION_DONE -> connection?.performEditorAction(action)
            else -> connection?.commitText("\n", 1)
        }
    }
    private fun refreshPreviews() {
        typedPreview?.text = typed.toString().ifBlank { "Tu texto aparecerá aquí…" }
    }

    private fun registerClipboardListener() {
        if (sensitiveField || !LanguagePreferences.autoClipboard(this)) return
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
            val clip = clipboardManager?.primaryClip
            val text = clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)
                ?.coerceToText(this)?.toString()?.trim().orEmpty()
            if (text.length >= 3 && text != lastClipboardText) {
                lastClipboardText = text
                translateCopiedText(text)
            }
        }
        clipboardManager?.addPrimaryClipChangedListener(clipboardListener!!)
    }
    private fun readCurrentClipboard() {
        if (sensitiveField || !LanguagePreferences.autoClipboard(this)) return
        val clip = clipboardManager?.primaryClip ?: return
        val text = if (clip.itemCount > 0) clip.getItemAt(0).coerceToText(this)?.toString()?.trim().orEmpty() else ""
        if (text.length >= 3 && text != lastClipboardText) {
            lastClipboardText = text
            translateCopiedText(text)
        }
    }
    private fun unregisterClipboardListener() {
        clipboardListener?.let { clipboardManager?.removePrimaryClipChangedListener(it) }
        clipboardListener = null
    }
    private fun translateCopiedText(text: String) {
        previewCard?.visibility = View.GONE
        resultCardView?.visibility = View.GONE
        clipboardPanel?.visibility = View.VISIBLE
        clipboardOriginal?.text = "Original: $text"
        clipboardTranslation?.text = "Detectando idioma y traduciendo…"
        pendingClipboardTranslation = ""
        TranslationEngine.translateClipboard(
            text, LanguagePreferences.source(this), LanguagePreferences.target(this),
            onSuccess = { translated, from, to ->
                pendingClipboardTranslation = translated
                clipboardTranslation?.text =
                    "${LanguageCatalog.byTag(from).label} → ${LanguageCatalog.byTag(to).label}\n$translated"
            },
            onError = { clipboardTranslation?.text = it }
        )
    }
    private fun hideClipboardPanel() {
        clipboardPanel?.visibility = View.GONE
        previewCard?.visibility = View.VISIBLE
        resultCardView?.visibility = View.VISIBLE
        pendingClipboardTranslation = ""
    }
    private fun isSensitiveInputType(inputType: Int): Boolean {
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return (inputClass == InputType.TYPE_CLASS_TEXT &&
            (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
             variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
             variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) ||
            (inputClass == InputType.TYPE_CLASS_NUMBER &&
             variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    private fun row() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER_VERTICAL
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(3), dp(2), dp(3), dp(2))
        }
    private fun keyButton(value: String, color: Int, foreground: Int, action: () -> Unit) =
        Button(this).apply {
            text = value; textSize = if (value.length == 1) 19f else 12f
            setTextColor(foreground); isAllCaps = false; typeface = Typeface.DEFAULT
            background = rounded(color, 9); minHeight = 0; minimumHeight = 0
            minWidth = 0; minimumWidth = 0; setPadding(dp(2), 0, dp(2), 0)
            setOnClickListener { action() }
        }
    private fun rounded(color: Int, radius: Int, stroke: Int? = null) =
        GradientDrawable().apply {
            setColor(color); cornerRadius = dp(radius).toFloat()
            if (stroke != null) setStroke(dp(1), stroke)
        }
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun weightParams() = LinearLayout.LayoutParams(0, dp(40), 1f)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
