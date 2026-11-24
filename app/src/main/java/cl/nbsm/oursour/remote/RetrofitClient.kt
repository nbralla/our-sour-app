package cl.nbsm.oursour.remote

import cl.nbsm.oursour.BuildConfig
import cl.nbsm.oursour.repository.Sesion
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Cliente HTTP único de la app ("object" = una sola instancia), igual que la base de datos Room.
// BASE_URL apunta al api-gateway del backend (BuildConfig.API_URL, ver app/build.gradle.kts).
object RetrofitClient {

    // Interceptor: antes de cada llamada agrega "Authorization: Bearer <token>" si hay sesión.
    // Así ningún repositorio tiene que acordarse de mandar el token.
    private val http = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val token = Sesion.token
            val peticion = if (token == null) chain.request()
            else chain.request().newBuilder().header("Authorization", "Bearer $token").build()
            chain.proceed(peticion)
        }
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Una interfaz por microservicio; Retrofit escribe el código de cada llamada
    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    val usuarioApi: UsuarioApi by lazy { retrofit.create(UsuarioApi::class.java) }
    val recetaApi: RecetaApi by lazy { retrofit.create(RecetaApi::class.java) }
    val productoApi: ProductoApi by lazy { retrofit.create(ProductoApi::class.java) }
    val carritoApi: CarritoApi by lazy { retrofit.create(CarritoApi::class.java) }
    val pedidoApi: PedidoApi by lazy { retrofit.create(PedidoApi::class.java) }
    val metricaApi: MetricaApi by lazy { retrofit.create(MetricaApi::class.java) }
}
