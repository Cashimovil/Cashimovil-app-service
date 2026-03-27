package com.e22.locker

import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.domain.usecase.urlpay.UrlPayImpl
import com.e22.locker.presentation.AppViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class Plancontrar : AppCompatActivity() {

    private lateinit var webView: WebView
    val viewModel: AppViewModel by viewModels()

    @Inject
    lateinit var getUrlPayUseCase: UrlPayImpl

    @Inject
    lateinit var sharedPreferencesManager: SharedPreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_plancontrar)
        //  SharedPreferencesManager.saveOpenConexion(false)
        viewModel.setAirplaneMode(false)
        viewModel.openWifiSettings()

        Thread.sleep(3000)

        webView = findViewById(R.id.webview)
        webView.settings.javaScriptEnabled = true // Habilita JavaScript si es necesario
        webView.webChromeClient = WebChromeClient() // Permite que se muestren los elementos web

        // Carga la URL en el WebView
        lifecycleScope.launch {
            try {
                val urlpay =
                    getUrlPayUseCase.run(sharedPreferencesManager.getJwtData().distributorId.toString())
                webView.loadUrl(urlpay.toString())
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }


    override fun onBackPressed() {
        // if your webview can go back it will go back
        if (webView.canGoBack())
            webView.goBack()
        // if your webview cannot go back
        // it will exit the application
        else
            super.onBackPressed()
    }
}