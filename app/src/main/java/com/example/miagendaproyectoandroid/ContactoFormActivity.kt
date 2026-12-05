package com.example.miagendaproyectoandroid
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
class ContactoFormActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_ID = "id"
        private const val TAG = "ContactoFormActivity"
    }
    private var idEditar = ""
    private lateinit var tvTituloForm: TextView
    private lateinit var etNombre: EditText
    private lateinit var etTelefono: EditText
    private lateinit var etEmail: EditText
    private lateinit var spCategoria: Spinner
    private lateinit var etNotas: EditText
    private lateinit var chkFavorito: CheckBox
    private lateinit var btnGuardar: Button
    private lateinit var btnCancelar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacto_form)
        Log.d(TAG, "onCreate")

        tvTituloForm = findViewById(R.id.tvTituloForm)
        etNombre = findViewById(R.id.etNombre)
        etTelefono = findViewById(R.id.etTelefono)
        etEmail = findViewById(R.id.etEmail)
        spCategoria = findViewById(R.id.spCategoria)
        etNotas = findViewById(R.id.etNotas)
        chkFavorito = findViewById(R.id.chkFavorito)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnCancelar = findViewById(R.id.btnCancelar)

        spCategoria.adapter = ArrayAdapter.createFromResource(
            this, R.array.categorias, android.R.layout.simple_spinner_item
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        idEditar = intent.getStringExtra(EXTRA_ID) ?: ""
        if (idEditar.isEmpty()) {
            tvTituloForm.setText(R.string.titulo_nuevo)
        } else {
            tvTituloForm.setText(R.string.titulo_editar)
            if (savedInstanceState == null) cargarContacto()
        }
        btnGuardar.setOnClickListener { if (validar()) guardar() }
        btnCancelar.setOnClickListener { finish() }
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

    private fun cargarContacto() {
        RepositoryProvider.get(this).obtenerPorId(
            idEditar,
            { c ->
                if (!isDestroyed) {
                    if (c == null) {
                        finish()
                    } else {
                        etNombre.setText(c.nombre)
                        etTelefono.setText(c.telefono)
                        etEmail.setText(c.email ?: "")
                        etNotas.setText(c.notas ?: "")
                        chkFavorito.isChecked = c.favorito
                        val posicion = resources.getStringArray(R.array.categorias).indexOf(c.categoria)
                        if (posicion >= 0) spCategoria.setSelection(posicion)
                    }
                }
            },
            { mensaje -> Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show() }
        )
    }
    private fun guardar() {
        val email = etEmail.text.toString().trim()
        val notas = etNotas.text.toString().trim()
        val contacto = Contacto(
            id = idEditar,
            nombre = etNombre.text.toString().trim(),
            telefono = etTelefono.text.toString().trim(),
            email = if (email.isEmpty()) null else email,
            categoria = spCategoria.selectedItem.toString(),
            favorito = chkFavorito.isChecked,
            notas = if (notas.isEmpty()) null else notas
        )
        btnGuardar.isEnabled = false
        RepositoryProvider.get(this).guardar(
            contacto,
            { if (!isDestroyed) finish() },
            { mensaje ->
                btnGuardar.isEnabled = true
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
            }
        )
    }
    private fun validar(): Boolean {
        var valido = true

        if (etNombre.text.toString().trim().isEmpty()) {
            etNombre.error = getString(R.string.error_nombre_vacio)
            valido = false
        } else {
            etNombre.error = null
        }

        val telefono = etTelefono.text.toString().trim()
        if (telefono.length != 9 || !telefono.all { it.isDigit() }) {
            etTelefono.error = getString(R.string.error_telefono)
            valido = false
        } else {
            etTelefono.error = null
        }
        return valido
    }
}