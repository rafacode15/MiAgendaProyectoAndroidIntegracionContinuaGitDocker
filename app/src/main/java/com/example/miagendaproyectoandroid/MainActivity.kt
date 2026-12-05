package com.example.miagendaproyectoandroid
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
class MainActivity : AppCompatActivity() {
    companion object {
        private const val TAG = "MainActivity"
        private const val KEY_FAVORITOS = "solo_favoritos"
        private const val MENU_EDITAR = 1
        private const val MENU_LLAMAR = 2
        private const val MENU_ELIMINAR = 3
    }
    private var listaActual: List<Contacto> = emptyList()
    private var peticion = 0
    private lateinit var tvContador: TextView
    private lateinit var tvPorCategoria: TextView
    private lateinit var tvError: TextView
    private lateinit var etBuscar: EditText
    private lateinit var btnBuscar: Button
    private lateinit var swFavoritos: SwitchCompat
    private lateinit var progreso: ProgressBar
    private lateinit var rvContactos: RecyclerView
    private lateinit var btnAnadir: Button
    private lateinit var adapter: ContactoAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Log.d(TAG, "onCreate")
        tvContador = findViewById(R.id.tvContador)
        tvPorCategoria = findViewById(R.id.tvPorCategoria)
        tvError = findViewById(R.id.tvError)
        etBuscar = findViewById(R.id.etBuscar)
        btnBuscar = findViewById(R.id.btnBuscar)
        swFavoritos = findViewById(R.id.swFavoritos)
        progreso = findViewById(R.id.progreso)
        rvContactos = findViewById(R.id.rvContactos)
        btnAnadir = findViewById(R.id.btnAnadir)

        adapter = ContactoAdapter(
            emptyList(),
            { contacto -> abrirDetalle(contacto) },
            { contacto, vista -> mostrarMenu(contacto, vista) }
        )
        rvContactos.layoutManager = LinearLayoutManager(this)
        rvContactos.adapter = adapter
        swFavoritos.isChecked = savedInstanceState?.getBoolean(KEY_FAVORITOS) ?: false
        swFavoritos.setOnCheckedChangeListener { _, _ -> mostrar() }

        etBuscar.doAfterTextChanged { cargar() }
        btnBuscar.setOnClickListener { cargar() }
        btnAnadir.setOnClickListener {
            startActivity(Intent(this, ContactoFormActivity::class.java))
        }
    }
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
        cargar()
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

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_FAVORITOS, swFavoritos.isChecked)
    }
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_ordenar_nombre -> cambiarOrden(AjustesPrefs.ORDEN_NOMBRE)
            R.id.menu_ordenar_categoria -> cambiarOrden(AjustesPrefs.ORDEN_CATEGORIA)
            R.id.menu_ajustes -> startActivity(Intent(this, AjustesActivity::class.java))
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }
    private fun cambiarOrden(orden: String) {
        AjustesPrefs(this).orden = orden
        mostrar()
    }
    private fun cargar() {
        val repo = RepositoryProvider.get(this)
        val texto = etBuscar.text.toString().trim()
        val id = ++peticion
        progreso.visibility = View.VISIBLE

        val ok: (List<Contacto>) -> Unit = { lista ->
            if (id == peticion && !isDestroyed) {
                listaActual = lista
                progreso.visibility = View.GONE
                tvError.visibility = View.GONE
                mostrar()
            }
        }
        val error: (String) -> Unit = { mensaje ->
            if (id == peticion && !isDestroyed) mostrarError(mensaje)
        }

        if (texto.isEmpty()) repo.obtenerTodos(ok, error) else repo.buscar(texto, ok, error)
    }
    private fun mostrar() {
        val filtrada = if (swFavoritos.isChecked) listaActual.filter { it.favorito } else listaActual
        val ordenada = if (AjustesPrefs(this).orden == AjustesPrefs.ORDEN_CATEGORIA) {
            filtrada.sortedWith(compareBy<Contacto>({ it.categoria.lowercase() }, { it.nombre.lowercase() }))
        } else {
            filtrada.sortedBy { it.nombre.lowercase() }
        }
        adapter.actualizar(ordenada)
        tvContador.text = getString(R.string.contador_contactos, listaActual.size)
        tvPorCategoria.text = listaActual
            .groupingBy { it.categoria }
            .eachCount()
            .toSortedMap()
            .entries
            .joinToString("   ") { getString(R.string.contador_categoria, it.key, it.value) }
    }
    private fun mostrarError(mensaje: String) {
        progreso.visibility = View.GONE
        tvError.text = mensaje
        tvError.visibility = View.VISIBLE
    }
    private fun abrirDetalle(contacto: Contacto) {
        val intent = Intent(this, ContactoDetalleActivity::class.java)
        intent.putExtra(ContactoDetalleActivity.EXTRA_ID, contacto.id)
        startActivity(intent)
    }
    private fun mostrarMenu(contacto: Contacto, vista: View) {
        val popup = PopupMenu(this, vista)
        popup.menu.add(0, MENU_EDITAR, 0, R.string.menu_editar)
        popup.menu.add(0, MENU_LLAMAR, 1, R.string.menu_llamar)
        popup.menu.add(0, MENU_ELIMINAR, 2, R.string.menu_eliminar)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_EDITAR -> {
                    val intent = Intent(this, ContactoFormActivity::class.java)
                    intent.putExtra(ContactoFormActivity.EXTRA_ID, contacto.id)
                    startActivity(intent)
                }
                MENU_LLAMAR -> llamar(contacto.telefono)
                MENU_ELIMINAR -> pedirEliminar(contacto)
            }
            true
        }
        popup.show()
    }

    private fun pedirEliminar(contacto: Contacto) {
        if (AjustesPrefs(this).confirmarBorrado) {
            AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_titulo)
                .setMessage(getString(R.string.confirmar_eliminar, contacto.nombre))
                .setPositiveButton(R.string.si) { _, _ -> eliminar(contacto) }
                .setNegativeButton(R.string.no, null)
                .show()
        } else {
            eliminar(contacto)
        }
    }

    private fun eliminar(contacto: Contacto) {
        RepositoryProvider.get(this).eliminar(
            contacto.id,
            { if (!isDestroyed) cargar() },
            { mensaje -> if (!isDestroyed) mostrarError(mensaje) }
        )
    }
    private fun llamar(telefono: String) {
        try {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono")))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }
}