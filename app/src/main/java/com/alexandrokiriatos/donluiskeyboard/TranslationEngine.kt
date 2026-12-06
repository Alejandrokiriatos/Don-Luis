package com.alexandrokiriatos.donluiskeyboard

import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

object TranslationEngine {
    fun translate(
        sourceTag: String,
        targetTag: String,
        text: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (text.isBlank()) { onError("Escribe o pega un texto para traducir."); return }
        val source = LanguageCatalog.supportedTag(sourceTag)
        val target = LanguageCatalog.supportedTag(targetTag)
        if (source == null || target == null) {
            onError("Google ML Kit no admite uno de los idiomas seleccionados.")
            return
        }
        if (source == target) { onSuccess(text); return }
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(source)
            .setTargetLanguage(target)
            .build()
        val translator = Translation.getClient(options)
        translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
            .addOnSuccessListener {
                translator.translate(text)
                    .addOnSuccessListener { translated ->
                        translator.close()
                        onSuccess(translated)
                    }
                    .addOnFailureListener { error ->
                        translator.close()
                        onError(error.localizedMessage ?: "No se pudo traducir el texto.")
                    }
            }
            .addOnFailureListener { error ->
                translator.close()
                onError(error.localizedMessage ?: "No se pudo descargar el modelo de idioma.")
            }
    }

    fun detectLanguage(text: String, onResult: (String) -> Unit) {
        LanguageIdentification.getClient().identifyLanguage(text)
            .addOnSuccessListener { code -> onResult(code) }
            .addOnFailureListener { onResult("und") }
    }

    fun translateClipboard(
        text: String,
        preferredSource: String,
        preferredTarget: String,
        onSuccess: (String, String, String) -> Unit,
        onError: (String) -> Unit
    ) {
        detectLanguage(text) { detected ->
            val direction = when (detected) {
                preferredTarget -> Pair(preferredTarget, preferredSource)
                preferredSource -> Pair(preferredSource, preferredTarget)
                else -> Pair(preferredTarget, preferredSource)
            }
            translate(direction.first, direction.second, text,
                onSuccess = { onSuccess(it, direction.first, direction.second) },
                onError = onError)
        }
    }
}
