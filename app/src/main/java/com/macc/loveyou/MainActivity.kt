package com.macc.loveyou

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.macc.loveyou.databinding.ActivityMainBinding
import com.macc.loveyou.ui.features.heart.HeartViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: HeartViewModel by viewModels()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupWebView()
        setupButton()
        observeEvents()
    }

    private fun setupWebView() {
        binding.heartWebView.apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                mediaPlaybackRequiresUserGesture = false
                setSupportZoom(false)
            }

            setBackgroundColor(Color.BLACK)

            addJavascriptInterface(HeartJsBridge(), "AndroidBridge")

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    android.util.Log.d("HeartApp", "✅ HTML cargado: $url")
                }

                override fun onReceivedError(
                    view: WebView,
                    errorCode: Int,
                    description: String,
                    failingUrl: String
                ) {
                    android.util.Log.e("HeartApp", "❌ Error WebView: $description en $failingUrl")
                }
            }

            loadUrl("file:///android_asset/heart.html")
        }
    }

    private fun setupButton() {
        binding.btnStart.setOnClickListener {
            it.animate()
                .alpha(0f)
                .setDuration(300)
                .withEndAction {
                    binding.btnStart.visibility = View.GONE
                    binding.heartWebView.visibility = View.VISIBLE
                    // Avisa al JS que empiece
                    binding.heartWebView.evaluateJavascript("startHeart();", null)
                }.start()
        }
    }

    private fun observeEvents() {
        lifecycleScope.launch {
            viewModel.event.collect { event ->
                when (event) {
                    is HeartViewModel.HeartEvent.Explode -> {
                        binding.heartWebView.evaluateJavascript("triggerExplosion();", null)
                    }
                    is HeartViewModel.HeartEvent.Reset -> {
                        // Listo para nueva sesión
                    }
                }
            }
        }
    }

    // JS llama a Android
    inner class HeartJsBridge {
        @JavascriptInterface
        fun onHeartTapped() {
            runOnUiThread { viewModel.onHeartTapped() }
        }

        @JavascriptInterface
        fun onExplosionComplete() {
            runOnUiThread { viewModel.onHeartReady() }
        }
    }
}