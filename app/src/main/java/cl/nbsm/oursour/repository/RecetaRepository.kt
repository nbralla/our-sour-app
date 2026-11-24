package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.IngredienteDao
import cl.nbsm.oursour.model.Ingrediente
import cl.nbsm.oursour.model.IngredienteDeclarado
import cl.nbsm.oursour.model.IngredienteReceta
import cl.nbsm.oursour.model.Receta
import cl.nbsm.oursour.model.RecetaCompatible
import cl.nbsm.oursour.remote.RecetaApi
import cl.nbsm.oursour.remote.RetrofitClient
import cl.nbsm.oursour.remote.dto.FaltanteDto
import cl.nbsm.oursour.remote.dto.MatchRequest

// Ingredientes y recetas vienen del backend (recipe-service). Los ingredientes que el usuario
// marcó se guardan solo en el teléfono (Room), para precargarlos la próxima vez.
class RecetaRepository(
    private val ingredienteDao: IngredienteDao,
    private val api: RecetaApi = RetrofitClient.recetaApi
) {

    // Catálogo de ingredientes, ordenado por categoría
    suspend fun obtenerIngredientes(): List<Ingrediente> =
        api.ingredientes()
            .sortedWith(compareBy({ it.idCategoria }, { it.nombre }))
            .map { Ingrediente(it.id, it.nombre, it.categoria) }

    // UC-01: ingredientes que el usuario guardó en su teléfono
    suspend fun obtenerDeclarados(usuarioId: Int): Set<Int> = ingredienteDao.obtenerIds(usuarioId).toSet()

    // UC-01: reemplaza la selección guardada por la nueva
    suspend fun guardarDeclarados(usuarioId: Int, ids: Set<Int>) {
        ingredienteDao.borrarDeUsuario(usuarioId)
        ingredienteDao.insertarTodos(ids.map { IngredienteDeclarado(usuarioId, it) })
    }

    // UC-02: el backend calcula las recetas compatibles, las ordena por porcentaje y registra
    // la búsqueda para las métricas (UC-08)
    suspend fun buscarCompatibles(declarados: Set<Int>): List<RecetaCompatible> =
        api.buscarCompatibles(MatchRequest(declarados)).map {
            RecetaCompatible(
                receta = Receta(it.idReceta, it.titulo, it.descripcion, textoTipo(it.tipo), it.idProducto),
                total = it.totalIngredientes,
                disponibles = it.ingredientesDisponibles,
                faltantes = it.faltantes.map { f -> f.aIngrediente() }
            )
        }

    // UC-03: detalle con pasos; el backend marca qué ingredientes tiene el usuario
    // y registra la vista para las métricas (UC-08)
    suspend fun obtenerDetalle(recetaId: Int, declarados: Set<Int>): RecetaCompatible {
        val dto = api.detalle(recetaId, declarados.joinToString(",").ifEmpty { null })
        val ingredientes = dto.ingredientes.map {
            IngredienteReceta(it.idIngrediente, it.nombre, textoCantidad(it.cantidad, it.unidadMedida), it.disponible)
        }
        val receta = Receta(
            dto.id, dto.titulo, dto.descripcion, textoTipo(dto.tipo), dto.idProducto,
            ingredientes, dto.pasos.sortedBy { it.numero }.map { it.descripcion }
        )
        return RecetaCompatible(receta, ingredientes.size, ingredientes.count { it.disponible }, dto.faltantes.map { it.aIngrediente() })
    }

    // Todas las recetas (resumen), por ejemplo para "Recetas con este producto"
    suspend fun obtenerRecetas(): List<Receta> =
        api.recetas().content.map { Receta(it.id, it.titulo, it.descripcion, textoTipo(it.tipo), it.idProducto) }

    private fun FaltanteDto.aIngrediente() = Ingrediente(idIngrediente, nombre, "")

    // "COCTEL" -> "Cóctel"
    private fun textoTipo(tipo: String) = if (tipo == "MOCKTAIL") "Mocktail" else "Cóctel"

    // 60.0 + "ml" -> "60 ml";  6.0 + "unidad" -> "6 unidades"
    private fun textoCantidad(cantidad: Double, unidad: String): String {
        val numero = if (cantidad % 1.0 == 0.0) cantidad.toInt().toString() else cantidad.toString()
        val texto = if (unidad == "unidad" && cantidad != 1.0) "unidades" else unidad
        return "$numero $texto"
    }
}
