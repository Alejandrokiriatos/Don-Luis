package com.alexandrokiriatos.donluiskeyboard

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

object TranslationEngine {
    private val translators = mutableMapOf<String, Translator>()
    private val readyModels = mutableSetOf<String>()

    private fun translatorFor(source: String, target: String): Translator {
        val key = "$source->$target"
        return synchronized(translators) {
            translators.getOrPut(key) {
                val options = TranslatorOptions.Builder()
                    .setSourceLanguage(source)
                    .setTargetLanguage(target)
                    .build()
                Translation.getClient(options)
            }
        }
    }

    fun translate(
        sourceTag: String,
        targetTag: String,
        text: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (text.isBlank()) {
            onError("Escribe un texto para traducir.")
            return
        }
        val source = LanguageCatalog.supportedTag(sourceTag)
        val target = LanguageCatalog.supportedTag(targetTag)
        if (source == null || target == null) {
            onError("Google ML Kit no admite uno de los idiomas seleccionados.")
            return
        }
        if (source == target) {
            onSuccess(text)
            return
        }

        val key = "$source->$target"
        val translator = translatorFor(source, target)

        fun performTranslation() {
            translator.translate(text)
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener { error ->
                    onError(error.localizedMessage ?: "No se pudo traducir el texto.")
                }
        }

        val modelReady = synchronized(readyModels) { key in readyModels }
        if (modelReady) {
            performTranslation()
        } else {
            translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
                .addOnSuccessListener {
                    synchronized(readyModels) { readyModels.add(key) }
                    performTranslation()
                }
                .addOnFailureListener { error ->
                    onError(error.localizedMessage ?: "No se pudo descargar el idioma. Comprueba tu conexión e inténtalo de nuevo.")
                }
        }
    }
}
