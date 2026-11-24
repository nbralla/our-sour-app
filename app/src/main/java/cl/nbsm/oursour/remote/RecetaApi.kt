package cl.nbsm.oursour.remote

import cl.nbsm.oursour.remote.dto.IngredienteDto
import cl.nbsm.oursour.remote.dto.MatchRequest
import cl.nbsm.oursour.remote.dto.Pagina
import cl.nbsm.oursour.remote.dto.RecetaCompatibleDto
import cl.nbsm.oursour.remote.dto.RecetaDetalleDto
import cl.nbsm.oursour.remote.dto.RecetaResumenDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// recipe-service: ingredientes y recetas (UC-01, UC-02, UC-03)
interface RecetaApi {

    @GET("ingredients")
    suspend fun ingredientes(): List<IngredienteDto>

    @POST("recipes/match")
    suspend fun buscarCompatibles(@Body request: MatchRequest): List<RecetaCompatibleDto>

    @GET("recipes")
    suspend fun recetas(@Query("size") size: Int = 100): Pagina<RecetaResumenDto>

    // "disponibles" = ids separados por coma; el backend marca cada ingrediente como disponible o no
    @GET("recipes/{id}")
    suspend fun detalle(@Path("id") id: Int, @Query("disponibles") disponibles: String?): RecetaDetalleDto
}
