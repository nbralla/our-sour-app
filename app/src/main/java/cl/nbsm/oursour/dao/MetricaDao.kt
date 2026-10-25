package cl.nbsm.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import cl.nbsm.oursour.model.Busqueda
import cl.nbsm.oursour.model.ConsultaReceta

@Dao
interface MetricaDao {

    @Insert
    suspend fun insertarBusqueda(busqueda: Busqueda)

    @Insert
    suspend fun insertarConsulta(consulta: ConsultaReceta)

    @Query("SELECT * FROM busqueda")
    suspend fun obtenerBusquedas(): List<Busqueda>

    @Query("SELECT COUNT(*) FROM busqueda WHERE resultados = 0")
    suspend fun contarSinResultados(): Int

    @Query("SELECT recetaId FROM consulta_receta")
    suspend fun obtenerRecetasConsultadas(): List<Int>
}
