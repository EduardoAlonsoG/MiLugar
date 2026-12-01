package com.escom.milugar

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.databinding.ActivityReglamentoBinding

/**
 * Reglamento de estacionamiento cargado en un WebView.
 *
 * Lote 3.6, con las tres cosas obligatorias de D3.7: webViewClient propio para que los enlaces
 * no salgan al navegador, permiso INTERNET en el manifiesto y dirección con https.
 */
class ReglamentoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReglamentoBinding

    @SuppressLint("SetJavaScriptEnabled") // Página oficial del IPN; el lote pide JavaScript
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReglamentoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbReglamento)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar

        // Sin esto, el primer enlace que se toque abre el navegador del sistema
        binding.wvReglamento.webViewClient = WebViewClient()
        binding.wvReglamento.settings.javaScriptEnabled = true
        // La URL vive en strings.xml; desde API 28 una dirección http no carga y no da error
        binding.wvReglamento.loadUrl(getString(R.string.url_reglamento))
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
