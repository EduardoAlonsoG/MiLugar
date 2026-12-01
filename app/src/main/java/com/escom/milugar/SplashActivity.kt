package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val manejador = Handler(Looper.getMainLooper())
    private val irALogin = Runnable {
        startActivity(Intent(this, LoginActivity::class.java))
        finish() // Para que "atrás" no regrese al splash
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        manejador.postDelayed(irALogin, DURACION_SPLASH_MS)
    }

    override fun onDestroy() {
        // Si el usuario sale antes de los 3 s, no abrir Login
        manejador.removeCallbacks(irALogin)
        super.onDestroy()
    }

    companion object {
        private const val DURACION_SPLASH_MS = 3000L
    }
}
