package com.e22.locker.screens

import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class StripeWebViewActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val stripeUrl = intent.getStringExtra("payment_url")

        if (stripeUrl.isNullOrBlank()) {
            Log.e("StripeDebug", "No se recibió la URL de pago, cerrando la actividad.")
            Toast.makeText(this, "No se recibió la URL de pago", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.javaScriptEnabled = true
        }


        val container = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            addView(webView)

            ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
                val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
                view.updatePadding(top = statusBarInsets.top)
                insets
            }
        }

        setContentView(container)


        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {

                if (url?.contains("info-payment-success") == true) {
                    Toast.makeText(
                        this@StripeWebViewActivity,
                        "El pago se realizó exitosamente",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish() // o podrías enviar un resultado con setResult(...)
                    return true
                } else if (url?.contains("oxxo") == true) {
                    webView.loadUrl(url)
                } else {
                    finish()
                }

                return true
            }

            override fun onReceivedError(
                view: WebView,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                Log.e("StripeDebug", "Error cargando Stripe: $description")
                Toast.makeText(
                    this@StripeWebViewActivity,
                    "Error al cargar Stripe",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }

        webView.loadUrl(stripeUrl)

        setShowWhenLocked(true)
    }


}