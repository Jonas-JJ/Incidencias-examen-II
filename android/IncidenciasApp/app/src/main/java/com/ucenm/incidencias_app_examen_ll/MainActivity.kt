package com.ucenm.incidencias_app_examen_ll

import android.R
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ucenm.incidencias_app_examen_ll.databinding.ActivityMainBinding
import com.ucenm.incidencias_app_examen_ll.network.*
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tokenManager: TokenManager
    private lateinit var api: IncidenciasApiService
    private lateinit var adapter: IncidenciaAdapter

    private val estados = listOf("Abierta", "EnProceso", "Resuelta", "Cerrada")
    private var editingId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            tokenManager = TokenManager(this)
            ApiClient.configureTokenProvider { tokenManager.getToken() }
            api = ApiClient.create(tokenManager.getBaseUrl())

            binding.etBaseUrl.setText(tokenManager.getBaseUrl())

            val spinnerAdapter = ArrayAdapter(this, R.layout.simple_spinner_dropdown_item, estados)
            binding.spEstadoForm.adapter = spinnerAdapter

            adapter = IncidenciaAdapter(
                items = emptyList(),
                onEditClick = { item -> startEditing(item) },
                onStatusClick = { item -> showChangeStatusDialog(item) },
                onDeleteClick = { item -> confirmDelete(item) }
            )
            binding.rvIncidencias.layoutManager = LinearLayoutManager(this)
            binding.rvIncidencias.adapter = adapter

            setupListeners()

            if (!tokenManager.getToken().isNullOrBlank()) {
                showCrudSection()
                loadIncidencias()
            } else {
                showLoginSection()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            try {
                if (!::binding.isInitialized) {
                    binding = ActivityMainBinding.inflate(layoutInflater)
                    setContentView(binding.root)
                }
                if (!::tokenManager.isInitialized) {
                    tokenManager = TokenManager(this)
                }
                showLoginSection()
                showBanner("Advertencia de inicio: ${e.localizedMessage ?: e.javaClass.simpleName}")
            } catch (inner: Exception) {
                inner.printStackTrace()
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val baseUrl = binding.etBaseUrl.text?.toString()?.trim().orEmpty()
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()

            if (baseUrl.isBlank()) {
                showBanner("La URL base de la API es obligatoria.")
                return@setOnClickListener
            }
            if (email.isBlank() || password.isBlank()) {
                showBanner("Ingresa correo y contrasena para iniciar sesion.")
                return@setOnClickListener
            }

            tokenManager.saveBaseUrl(baseUrl)
            api = ApiClient.create(tokenManager.getBaseUrl())

            lifecycleScope.launch {
                setLoading(true, "Iniciando sesion...")
                when (val result = safeApiCall { api.login(LoginRequest(email, password)) }) {
                    is ApiResult.Success -> {
                        tokenManager.saveSession(result.data.token.orEmpty(), result.data.email.orEmpty())
                        setLoading(false)
                        showCrudSection()
                        showBanner("Sesion iniciada como ${result.data.email.orEmpty()}.")
                        loadIncidencias()
                    }
                    is ApiResult.ValidationError -> {
                        setLoading(false)
                        showBanner("Validacion: ${result.message}")
                    }
                    is ApiResult.SessionExpired -> {
                        setLoading(false)
                        showBanner("Credenciales invalidas (401).")
                    }
                    is ApiResult.NetworkError -> {
                        setLoading(false)
                        showBanner("Error de conexion: ${result.message}")
                    }
                    is ApiResult.HttpError -> {
                        setLoading(false)
                        showBanner(result.message)
                    }
                }
            }
        }

        binding.btnLogout.setOnClickListener {
            tokenManager.clearSession()
            clearForm()
            showLoginSection()
            showBanner("Sesion cerrada.")
        }

        binding.btnGuardarIncidencia.setOnClickListener {
            val titulo = binding.etTitulo.text?.toString()?.trim().orEmpty()
            val descripcion = binding.etDescripcion.text?.toString()?.trim().orEmpty()
            val estado = binding.spEstadoForm.selectedItem?.toString() ?: "Abierta"

            if (titulo.isBlank() || descripcion.isBlank()) {
                showBanner("El titulo y la descripcion son obligatorios.")
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val idToEdit = editingId
                if (idToEdit == null) {
                    setLoading(true, "Creando incidencia...")
                    when (val res = safeApiCall {
                        api.createIncidencia(CreateIncidenciaRequest(titulo, descripcion, estado))
                    }) {
                        is ApiResult.Success -> {
                            setLoading(false)
                            clearForm()
                            showBanner("Incidencia creada.")
                            loadIncidencias()
                        }
                        else -> handleApiFailure(res)
                    }
                } else {
                    setLoading(true, "Actualizando incidencia...")
                    when (val res = safeApiCall {
                        api.updateIncidencia(idToEdit, UpdateIncidenciaRequest(titulo, descripcion, estado))
                    }) {
                        is ApiResult.Success -> {
                            setLoading(false)
                            clearForm()
                            showBanner("Incidencia actualizada.")
                            loadIncidencias()
                        }
                        else -> handleApiFailure(res)
                    }
                }
            }
        }

        binding.btnCancelarEdicion.setOnClickListener {
            clearForm()
            showBanner("Formulario limpio.")
        }

        binding.btnRefrescar.setOnClickListener {
            loadIncidencias()
        }
    }

    private fun loadIncidencias() {
        lifecycleScope.launch {
            setLoading(true, "Cargando incidencias...")
            when (val res = safeApiCall { api.getIncidencias() }) {
                is ApiResult.Success -> {
                    setLoading(false)
                    adapter.submitList(res.data)
                    if (res.data.isEmpty()) {
                        showBanner("No hay incidencias registradas.")
                    } else {
                        hideBanner()
                    }
                }
                else -> handleApiFailure(res)
            }
        }
    }

    private fun startEditing(item: IncidenciaDto) {
        editingId = item.id
        binding.etTitulo.setText(item.titulo)
        binding.etDescripcion.setText(item.descripcion)
        val idx = estados.indexOfFirst { it.equals(item.estado, ignoreCase = true) }
        if (idx >= 0) binding.spEstadoForm.setSelection(idx)
        binding.btnGuardarIncidencia.text = "Guardar cambios (#${item.id})"
        showBanner("Editando incidencia #${item.id}.")
    }

    private fun showChangeStatusDialog(item: IncidenciaDto) {
        val currentIdx = estados.indexOfFirst { it.equals(item.estado, ignoreCase = true) }.coerceAtLeast(0)
        var selectedEstado = estados[currentIdx]

        MaterialAlertDialogBuilder(this)
            .setTitle("Cambiar estado (#${item.id})")
            .setSingleChoiceItems(estados.toTypedArray(), currentIdx) { _, which ->
                selectedEstado = estados[which]
            }
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Actualizar") { _, _ ->
                lifecycleScope.launch {
                    setLoading(true, "Cambiando estado...")
                    when (val res = safeApiCall {
                        api.changeEstado(item.id, UpdateEstadoRequest(selectedEstado))
                    }) {
                        is ApiResult.Success -> {
                            setLoading(false)
                            showBanner("Estado actualizado a $selectedEstado.")
                            loadIncidencias()
                        }
                        else -> handleApiFailure(res)
                    }
                }
            }
            .show()
    }

    private fun confirmDelete(item: IncidenciaDto) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Confirmar eliminacion")
            .setMessage("¿Deseas eliminar la incidencia \"${item.titulo}\"?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    setLoading(true, "Eliminando incidencia...")
                    when (val res = safeApiCall { api.deleteIncidencia(item.id) }) {
                        is ApiResult.Success -> {
                            setLoading(false)
                            if (editingId == item.id) clearForm()
                            showBanner("Incidencia eliminada.")
                            loadIncidencias()
                        }
                        else -> handleApiFailure(res)
                    }
                }
            }
            .show()
    }

    private fun <T> handleApiFailure(result: ApiResult<T>) {
        setLoading(false)
        when (result) {
            is ApiResult.SessionExpired -> {
                tokenManager.clearSession()
                clearForm()
                showLoginSection()
                showBanner("Sesion invalida o expirada (401). Inicia sesion nuevamente.")
            }
            is ApiResult.ValidationError -> showBanner("Validacion: ${result.message}")
            is ApiResult.NetworkError -> showBanner("Error de conexion: ${result.message}")
            is ApiResult.HttpError -> showBanner(result.message)
            is ApiResult.Success -> Unit
        }
    }

    private fun clearForm() {
        editingId = null
        binding.etTitulo.text?.clear()
        binding.etDescripcion.text?.clear()
        binding.spEstadoForm.setSelection(0)
        binding.btnGuardarIncidencia.text = "Crear incidencia"
    }

    private fun showLoginSection() {
        binding.layoutLogin.visibility = View.VISIBLE
        binding.layoutCrud.visibility = View.GONE
    }

    private fun showCrudSection() {
        binding.layoutLogin.visibility = View.GONE
        binding.layoutCrud.visibility = View.VISIBLE
        binding.tvSessionUser.text = "Usuario: ${tokenManager.getEmail() ?: "autenticado"}"
    }

    private fun setLoading(loading: Boolean, message: String? = null) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !loading
        binding.btnGuardarIncidencia.isEnabled = !loading
        binding.btnRefrescar.isEnabled = !loading
        if (loading && !message.isNullOrBlank()) {
            showBanner(message)
        }
    }

    private fun showBanner(message: String) {
        binding.tvStatusBanner.text = message
        binding.tvStatusBanner.visibility = View.VISIBLE
    }

    private fun hideBanner() {
        binding.tvStatusBanner.visibility = View.GONE
    }
}
