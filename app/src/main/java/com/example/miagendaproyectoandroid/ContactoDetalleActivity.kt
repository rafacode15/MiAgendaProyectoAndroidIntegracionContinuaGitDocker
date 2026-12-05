package com.example.miagendaproyectoandroid

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
class ContactoDetalleActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "id"
        private const val TAG = "ContactoDetalleActivity"
    }

    private var id = ""
    private var contacto: Contacto? = null

    private lateinit var tvDetNombre: TextView
    private lateinit var tvDetTelefono: TextView
    private lateinit var tvDetEmail: TextView
    private lateinit var tvDetCategoria: TextView
    private lateinit var tvDetFavorito: TextView
    private lateinit var tvDetNotas: TextView
    private lateinit var btnLlamar: Button
    private lateinit var btnEmail: Button
    private lateinit var btnEditar: Button
    private lateinit var btnEliminar: Button
    private lateinit var btnVolver: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacto_detalle)
        Log.d(TAG, "onCreate")

        tvDetNombre = findViewById(R.id.tvDetNombre)
        tvDetTelefono = findViewById(R.id.tvDetTelefono)
        tvDetEmail = findViewById(R.id.tvDetEmail)
        tvDetCategoria = findViewById(R.id.tvDetCategoria)
        tvDetFavorito = findViewById(R.id.tvDetFavorito)
        tvDetNotas = findViewById(R.id.tvDetNotas)
        btnLlamar = findViewById(R.id.btnLlamar)
        btnEmail = findViewById(R.id.btnEmail)
        btnEditar = findViewById(R.id.btnEditar)
        btnEliminar = findViewById(R.id.btnEliminar)
        btnVolver = findViewById(R.id.btnVolver)

        id = intent.getStringExtra(EXTRA_ID) ?: ""

        btnLlamar.setOnClickListener { contacto?.let { llamar(it.telefono) } }
        btnEmail.setOnClickListener { contacto?.email?.let { escribirCorreo(it) } }
        btnEditar.setOnClickListener {
            val intent = Intent(this, ContactoFormActivity::class.java)
            intent.putExtra(ContactoFormActivity.EXTRA_ID, id)
            startActivity(intent)
        }
        btnEliminar.setOnClickListener { pedirEliminar() }
        btnVolver.setOnClickListener { finish() }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
        cargar()    // se vuelve a leer por si se editó en el formulario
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

    private fun cargar() {
        RepositoryProvider.get(this).obtenerPorId(
            id,
            { c ->
                if (!isDestroyed) {
                    if (c == null) finish() else mostrar(c)
                }
            },
            { mensaje -> Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show() }
        )
    }

    private fun mostrar(c: Contacto) {
        contacto = c
        tvDetNombre.text = c.nombre
        tvDetTelefono.text = getString(R.string.det_telefono, c.telefono)
        tvDetEmail.text = getString(R.string.det_email, c.email ?: getString(R.string.sin_dato))
        tvDetCategoria.text = getString(R.string.det_categoria, c.categoria)
        tvDetFavorito.text = getString(
            R.string.det_favorito, getString(if (c.favorito) R.string.si else R.string.no)
        )
        tvDetNotas.text = getString(R.string.det_notas, c.notas ?: getString(R.string.sin_dato))
        btnEmail.isEnabled = c.email != null
    }

    private fun llamar(telefono: String) {
        try {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono")))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun escribirCorreo(email: String) {
        try {
            startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun pedirEliminar() {
        if (AjustesPrefs(this).confirmarBorrado) {
            AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_titulo)
                .setMessage(getString(R.string.confirmar_eliminar, contacto?.nombre ?: ""))
                .setPositiveButton(R.string.si) { _, _ -> eliminar() }
                .setNegativeButton(R.string.no, null)
                .show()
        } else {
            eliminar()
        }
    }

    private fun eliminar() {
        RepositoryProvider.get(this).eliminar(
            id,
            { if (!isDestroyed) finish() },
            { mensaje -> Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show() }
        )
    }
}