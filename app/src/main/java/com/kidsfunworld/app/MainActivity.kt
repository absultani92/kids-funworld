package com.kidsfunworld.app

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.WindowManager
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var gameView: WebView
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    inner class SpeechBridge {
        @JavascriptInterface
        fun speak(message: String, language: String) {
            runOnUiThread {
                val tts = textToSpeech ?: return@runOnUiThread
                if (!ttsReady) return@runOnUiThread
                val locale = if (language == "ur") Locale("ur", "PK") else Locale.US
                val result = tts.setLanguage(locale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    if (language == "ur") {
                        tts.setLanguage(Locale.US)
                        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "kidsfunworld-speech")
                    }
                } else {
                    tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "kidsfunworld-speech")
                }
            }
        }

        @JavascriptInterface
        fun stop() {
            runOnUiThread { textToSpeech?.stop() }
        }
    }

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        textToSpeech = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
        gameView = WebView(this)
        gameView.settings.javaScriptEnabled = true
        gameView.settings.domStorageEnabled = false
        gameView.settings.allowFileAccess = true
        gameView.settings.allowContentAccess = false
        gameView.addJavascriptInterface(SpeechBridge(), "AndroidTTS")
        gameView.webViewClient = WebViewClient()
        gameView.webChromeClient = WebChromeClient()
        setContentView(gameView)
        if (savedInstanceState == null) gameView.loadUrl("file:///android_asset/index.html")
        else gameView.restoreState(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        gameView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (gameView.canGoBack()) gameView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        gameView.destroy()
        super.onDestroy()
    }
}