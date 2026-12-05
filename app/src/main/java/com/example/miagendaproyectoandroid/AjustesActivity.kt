package com.example.miagendaproyectoandroid

import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
class AjustesActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "AjustesActivity"
    }

    private lateinit var rgOrden: RadioGroup
    private lateinit var swConfirmar: SwitchCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ajustes)
        Log.d(TAG, "onCreate")
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val prefs = AjustesPrefs(this)

        rgOrden = findViewById(R.id.rgOrden)
        swConfirmar = findViewById(R.id.swConfirmar)

        rgOrden.check(
            if (prefs.orden == AjustesPrefs.ORDEN_CATEGORIA) R.id.rbOrdenCategoria else R.id.rbOrdenNombre
        )
        swConfirmar.isChecked = prefs.confirmarBorrado

        rgOrden.setOnCheckedChangeListener { _, id ->
            prefs.orden = if (id == R.id.rbOrdenCategoria) AjustesPrefs.ORDEN_CATEGORIA else AjustesPrefs.ORDEN_NOMBRE
        }
        swConfirmar.setOnCheckedChangeListener { _, marcado -> prefs.confirmarBorrado = marcado }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }
}