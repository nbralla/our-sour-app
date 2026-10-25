package cl.nbsm.oursour.repository

import cl.nbsm.oursour.dao.IngredienteDao
import cl.nbsm.oursour.dao.MetricaDao
import cl.nbsm.oursour.database.DatosIniciales
import cl.nbsm.oursour.model.Busqueda
import cl.nbsm.oursour.model.ConsultaReceta
import cl.nbsm.oursour.model.Ingrediente
import cl.nbsm.oursour.model.IngredienteDeclarado
import cl.nbsm.oursour.model.Receta
import cl.nbsm.oursour.model.RecetaCompatible

class RecetaRepository(
    private val ingredienteDao: IngredienteDao,
    private val metricaDao: MetricaDao
) {

    // Catálogo maestro: hoy desde DatosIniciales, en la Unidad 3 desde el backend
    fun obtenerIngredientes(): List<Ingrediente> = DatosIniciales.ingredientes

    fun obtenerCategorias(): List<String> = DatosIniciales.categorias

    fun obtenerReceta(id: Int): Receta? = DatosIniciales.recetas.find { it.id == id }

    fun obtenerIngrediente(id: Int): Ingrediente? = DatosIniciales.ingredientes.find { it.id == id }

    // UC-01: ingredientes que el usuario guardó en su teléfono
    suspend fun obtenerDeclarados(usuarioId: Int): Set<Int> = ingredienteDao.obtenerIds(usuarioId).toSet()

    // UC-01: reemplaza la selección guardada por la nueva
    suspend fun guardarDeclarados(usuarioId: Int, ids: Set<Int>) {
        ingredienteDao.borrarDeUsuario(usuarioId)
        ingredienteDao.insertarTodos(ids.map { IngredienteDeclarado(usuarioId, it) })
    }

    // UC-02: calcula las recetas compatibles y registra la búsqueda para las métricas (UC-08).
    // Una receta es compatible si el usuario tiene al menos 1 de sus ingredientes.
    // Se ordena por porcentaje de coincidencia (mayor primero) y luego por menos faltantes.
    suspend fun buscarCompatibles(declarados: Set<Int>): List<RecetaCompatible> {
        val resultado = DatosIniciales.recetas
            .map { receta -> evaluar(receta, declarados) }
            .filter { it.disponibles > 0 }
            .sortedWith(compareByDescending<RecetaCompatible> { it.porcentaje }.thenBy { it.faltantes.size })

        metricaDao.insertarBusqueda(
            Busqueda(
                ingredientes = declarados.joinToString(","),
                resultados = resultado.size,
                fecha = System.currentTimeMillis()
            )
        )
        return resultado
    }

    // Compara una receta con los ingredientes declarados
    fun evaluar(receta: Receta, declarados: Set<Int>): RecetaCompatible {
        val faltantes = receta.ingredientes
            .filter { it.ingredienteId !in declarados }
            .mapNotNull { obtenerIngrediente(it.ingredienteId) }
        return RecetaCompatible(receta, receta.ingredientes.size - faltantes.size, faltantes)
    }

    // UC-03: registra que se abrió el detalle de una receta (para UC-08)
    suspend fun registrarConsulta(recetaId: Int) {
        metricaDao.insertarConsulta(ConsultaReceta(recetaId = recetaId, fecha = System.currentTimeMillis()))
    }
}
