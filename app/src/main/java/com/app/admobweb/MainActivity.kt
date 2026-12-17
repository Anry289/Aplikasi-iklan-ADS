package com.app.admobweb

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var adContainer: FrameLayout
    private var bannerView: AdView? = null
    private var interstitialAd: InterstitialAd? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(16, 16, 16, 16)
        }

        val btnAtur = Button(this).apply {
            text = "Atur ID AdMob"
        }
        val btnInter = Button(this).apply {
            text = "Tes Interstitial"
        }

        topBar.addView(btnAtur)
        topBar.addView(btnInter)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            loadUrl("file:///android_asset/iklan.html")
        }

        adContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        root.addView(topBar)
        root.addView(webView)
        root.addView(adContainer)
        setContentView(root)

        MobileAds.initialize(this) {}

        val prefs = getSharedPreferences("AdMobPrefs", Context.MODE_PRIVATE)
        val savedBanner = prefs.getString("banner_id", "") ?: ""
        val savedInter = prefs.getString("interstitial_id", "") ?: ""
        if (savedBanner.isNotEmpty()) loadBanner(savedBanner)
        if (savedInter.isNotEmpty()) loadInterstitial(savedInter)

        btnAtur.setOnClickListener { showAdDialog() }
        btnInter.setOnClickListener {
            if (interstitialAd != null) {
                interstitialAd?.show(this)
            } else {
                Toast.makeText(this, "Interstitial belum siap / ID belum diisi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showAdDialog() {
        val prefs = getSharedPreferences("AdMobPrefs", Context.MODE_PRIVATE)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 10)
        }
        val etBanner = EditText(this).apply {
            hint = "Banner Ad Unit ID (ca-app-pub-.../...)"
            setText(prefs.getString("banner_id", ""))
        }
        val etInter = EditText(this).apply {
            hint = "Interstitial Ad Unit ID (Opsional)"
            setText(prefs.getString("interstitial_id", ""))
        }
        layout.addView(etBanner)
        layout.addView(etInter)

        AlertDialog.Builder(this)
            .setTitle("Masukkan ID Iklan AdMob")
            .setView(layout)
            .setPositiveButton("Simpan & Tayangkan") { _, _ ->
                saveAndLoad(etBanner.text.toString().trim(), etInter.text.toString().trim())
            }
            .setNeutralButton("Isi ID Test") { _, _ ->
                saveAndLoad(
                    "ca-app-pub-3940256099942544/6300978111",
                    "ca-app-pub-3940256099942544/1033173712"
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun saveAndLoad(bannerId: String, interId: String) {
        getSharedPreferences("AdMobPrefs", Context.MODE_PRIVATE).edit()
            .putString("banner_id", bannerId)
            .putString("interstitial_id", interId)
            .apply()
        loadBanner(bannerId)
        loadInterstitial(interId)
        Toast.makeText(this, "ID Disimpan & Iklan Dimuat", Toast.LENGTH_SHORT).show()
    }

    private fun loadBanner(bannerId: String) {
        if (bannerId.isBlank()) return
        adContainer.removeAllViews()
        bannerView?.destroy()
        bannerView = AdView(this).apply {
            adUnitId = bannerId
            setAdSize(AdSize.BANNER)
        }
        adContainer.addView(bannerView)
        bannerView?.loadAd(AdRequest.Builder().build())
    }

    private fun loadInterstitial(interId: String) {
        if (interId.isBlank()) return
        InterstitialAd.load(
            this,
            interId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            interstitialAd = null
                            val id = getSharedPreferences("AdMobPrefs", Context.MODE_PRIVATE)
                                .getString("interstitial_id", "") ?: ""
                            if (id.isNotEmpty()) loadInterstitial(id)
                        }
                    }
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }
}
