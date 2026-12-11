package com.isengard.archivos_minas_tirith

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.squareup.picasso.Picasso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var etRegistro: EditText
    private lateinit var btnConsultar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMensaje: TextView
    private lateinit var llDatos: LinearLayout
    private lateinit var ivRetrato: ImageView
    private lateinit var tvNombre: TextView
    private lateinit var tvAlias: TextView
    private lateinit var tvCorreo: TextView
    private lateinit var tvCiudad: TextView
    private lateinit var tvFortaleza: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etRegistro = findViewById(R.id.etRegistro)
        btnConsultar = findViewById(R.id.btnConsultar)
        progressBar = findViewById(R.id.progressBar)
        tvMensaje = findViewById(R.id.tvMensaje)
        llDatos = findViewById(R.id.llDatos)
        ivRetrato = findViewById(R.id.ivRetrato)
        tvNombre = findViewById(R.id.tvNombre)
        tvAlias = findViewById(R.id.tvAlias)
        tvCorreo = findViewById(R.id.tvCorreo)
        tvCiudad = findViewById(R.id.tvCiudad)
        tvFortaleza = findViewById(R.id.tvFortaleza)

        btnConsultar.setOnClickListener { consultarArchivo() }
    }

    private fun consultarArchivo() {
        // Validar que el registro está entre 1 y 10
        val id = etRegistro.text.toString().toIntOrNull()
        if (id == null || id !in 1..10) {
            etRegistro.error = "Introduce un número del 1 al 10"
            return
        }

        // Comprobar la red antes de llamar (Modo Avión)
        if (!hayConexion()) {
            mostrarMensaje("Sin conexión a Internet. Revisa el Modo Avión.")
            return
        }

        lifecycleScope.launch {
            // Mostrar la carga y bloquear el botón
            progressBar.visibility = View.VISIBLE
            btnConsultar.isEnabled = false

            try {
                // La petición va en un hilo secundario (IO)
                val respuesta = withContext(Dispatchers.IO) {
                    RetrofitClient.api.obtenerExplorador(id)
                }

                val explorador = respuesta.body()
                if (respuesta.isSuccessful && explorador != null) {
                    mostrarExplorador(explorador)
                } else {
                    mostrarMensaje(mensajeHttp(respuesta.code()))
                }
            } catch (e: IOException) {
                // Falla la red (sin Internet, timeout...)
                mostrarMensaje("No se pudo conectar con los archivos de Gondor.")
            } catch (e: Exception) {
                // Cualquier otro fallo (por ejemplo JSON mal formado)
                mostrarMensaje("Error inesperado: ${e.localizedMessage}")
            } finally {
                // Se ejecuta siempre, haya éxito o error
                progressBar.visibility = View.GONE
                btnConsultar.isEnabled = true
            }
        }
    }

    private fun mostrarExplorador(e: ExploradorDto) {
        tvMensaje.visibility = View.GONE
        llDatos.visibility = View.VISIBLE

        tvNombre.text = "Nombre: ${e.nombre}"
        tvAlias.text = "Alias: ${e.alias}"
        tvCorreo.text = "Correo: ${e.correo}"
        tvCiudad.text = "Ciudad: ${e.direccion.ciudad}"
        tvFortaleza.text = "Fortaleza: ${e.fortaleza.nombre}"

        // Retrato con Picasso (la foto cambia con el id)
        Picasso.get()
            .load("https://picsum.photos/id/${10 + e.id}/500/350")
            .placeholder(android.R.drawable.ic_menu_gallery) // mientras descarga
            .error(android.R.drawable.ic_dialog_alert)       // si falla
            .fit()
            .centerCrop()
            .into(ivRetrato)
    }

    private fun mostrarMensaje(texto: String) {
        llDatos.visibility = View.GONE
        tvMensaje.text = texto
        tvMensaje.visibility = View.VISIBLE
    }

    private fun mensajeHttp(codigo: Int): String {
        return when (codigo) {
            404 -> "Registro no encontrado (404)"
            in 400..499 -> "Petición incorrecta ($codigo)"
            in 500..599 -> "Fallo en el servidor ($codigo)"
            else -> "Respuesta no válida ($codigo)"
        }
    }

    // Necesita ACCESS_NETWORK_STATE en el Manifest
    private fun hayConexion(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val red = cm.activeNetwork ?: return false
        val capacidades = cm.getNetworkCapabilities(red) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}