package cl.nbsm.oursour.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.nbsm.oursour.database.AppDatabase
import cl.nbsm.oursour.model.Producto
import cl.nbsm.oursour.remote.mensajeDeError
import cl.nbsm.oursour.repository.ProductoRepository
import kotlinx.coroutines.launch

// UC-07: Gestionar catálogo de productos (solo ADMIN)
class AdminCatalogoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductoRepository(AppDatabase.getDatabase(application).productoDao())

    var productos by mutableStateOf(listOf<Producto>())
    var errorLista by mutableStateOf<String?>(null)

    // Formulario (sirve para crear y para editar)
    var editandoId by mutableStateOf(0) // 0 = producto nuevo
    var nombre by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var precio by mutableStateOf("")
    var stock by mutableStateOf("")
    var activo by mutableStateOf(true)
    var error by mutableStateOf<String?>(null)
    var guardando by mutableStateOf(false)

    fun cargar() {
        viewModelScope.launch {
            errorLista = null
            try {
                productos = repository.obtenerTodos()
            } catch (e: Exception) {
                errorLista = mensajeDeError(e)
            }
        }
    }

    // Deja el formulario vacío para crear un producto
    fun nuevo() {
        editandoId = 0
        nombre = ""
        descripcion = ""
        precio = ""
        stock = ""
        activo = true
        error = null
    }

    // Carga en el formulario un producto existente
    fun cargarParaEditar(id: Int) {
        if (id == 0) {
            nuevo()
            return
        }
        viewModelScope.launch {
            try {
                val p = repository.obtenerPorId(id) ?: return@launch
                editandoId = p.id
                nombre = p.nombre
                descripcion = p.descripcion
                precio = p.precio.toString()
                stock = p.stock.toString()
                activo = p.activo
                error = null
            } catch (e: Exception) {
                error = mensajeDeError(e)
            }
        }
    }

    fun cambiarNombre(valor: String) { nombre = valor; error = null }
    fun cambiarDescripcion(valor: String) { descripcion = valor; error = null }
    fun cambiarPrecio(valor: String) { precio = valor.filter { it.isDigit() }; error = null }
    fun cambiarStock(valor: String) { stock = valor.filter { it.isDigit() }; error = null }
    fun cambiarActivo(valor: Boolean) { activo = valor }

    // Flujo alternativo de UC-07: si los datos son inconsistentes no se guarda.
    // Se valida aquí para avisar al tiro; el backend vuelve a validar y su mensaje se muestra igual.
    fun guardar(onGuardado: () -> Unit) {
        val precioNumero = precio.toIntOrNull()
        val stockNumero = stock.toIntOrNull()
        error = when {
            nombre.isBlank() -> "El nombre es obligatorio"
            descripcion.isBlank() -> "La descripción es obligatoria"
            precioNumero == null || precioNumero <= 0 -> "El precio debe ser mayor a 0"
            stockNumero == null -> "El stock es obligatorio"
            else -> null
        }
        if (error != null) return

        viewModelScope.launch {
            guardando = true
            try {
                repository.guardar(
                    Producto(
                        id = editandoId, nombre = nombre.trim(), descripcion = descripcion.trim(),
                        precio = precioNumero!!, stock = stockNumero!!, activo = activo
                    )
                )
                cargar()
                onGuardado()
            } catch (e: Exception) {
                error = mensajeDeError(e)
            } finally {
                guardando = false
            }
        }
    }

    // Baja lógica o reactivación desde la lista
    fun alternarActivo(producto: Producto) {
        viewModelScope.launch {
            try {
                repository.cambiarActivo(producto, !producto.activo)
                cargar()
            } catch (e: Exception) {
                errorLista = mensajeDeError(e)
            }
        }
    }
}
