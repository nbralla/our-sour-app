package cl.nbsm.oursour.database

import cl.nbsm.oursour.model.Ingrediente
import cl.nbsm.oursour.model.IngredienteReceta
import cl.nbsm.oursour.model.Producto
import cl.nbsm.oursour.model.Receta
import cl.nbsm.oursour.model.Usuario

// Datos ficticios de demostración. Los ids son los mismos del backend (recipe-service y
// product-service), así en la Unidad 3 se pueden reemplazar por llamadas Retrofit sin cambiar nada más.
object DatosIniciales {

    const val DESTILADO = "Destilado"
    const val LICOR = "Licor"
    const val FRUTA = "Fruta"
    const val JUGO = "Jugo"
    const val MIXER = "Mixer"
    const val OUR_SOUR = "Producto Our Sour"
    const val OTRO = "Otro"

    val ingredientes = listOf(
        Ingrediente(1, "Mix Our Sour Limón", OUR_SOUR),
        Ingrediente(2, "Mix Our Sour Maracuyá", OUR_SOUR),
        Ingrediente(3, "Mix Our Sour Frambuesa", OUR_SOUR),
        Ingrediente(4, "Mix Our Sour Mango", OUR_SOUR),
        Ingrediente(5, "Mix Our Sour Jengibre y Limón", OUR_SOUR),
        Ingrediente(6, "Pisco", DESTILADO),
        Ingrediente(7, "Gin", DESTILADO),
        Ingrediente(8, "Ron blanco", DESTILADO),
        Ingrediente(9, "Whisky", DESTILADO),
        Ingrediente(10, "Vodka", DESTILADO),
        Ingrediente(11, "Tequila", DESTILADO),
        Ingrediente(12, "Triple sec", LICOR),
        Ingrediente(13, "Limón", FRUTA),
        Ingrediente(14, "Frambuesas", FRUTA),
        Ingrediente(15, "Naranja", FRUTA),
        Ingrediente(16, "Menta", OTRO),
        Ingrediente(17, "Jugo de piña", JUGO),
        Ingrediente(18, "Agua tónica", MIXER),
        Ingrediente(19, "Agua con gas", MIXER),
        Ingrediente(20, "Ginger ale", MIXER),
        Ingrediente(21, "Hielo", OTRO),
        Ingrediente(22, "Clara de huevo", OTRO),
        Ingrediente(23, "Sal", OTRO)
    )

    // Orden en que se muestran las categorías en la pantalla de ingredientes
    val categorias = listOf(DESTILADO, LICOR, FRUTA, JUGO, MIXER, OUR_SOUR, OTRO)

    val recetas = listOf(
        Receta(
            1, "Pisco Sour Our Sour", "El clásico chileno con base Our Sour de limón.", "Cóctel", 1,
            listOf(
                IngredienteReceta(6, "60 ml"), IngredienteReceta(1, "90 ml"),
                IngredienteReceta(22, "1 unidad"), IngredienteReceta(21, "6 cubos")
            ),
            listOf(
                "Enfría una copa o vaso corto con hielo.",
                "En una coctelera agrega pisco, mix Our Sour de limón, clara de huevo y hielo.",
                "Agita con energía durante 15 segundos.",
                "Cuela y sirve en la copa fría."
            )
        ),
        Receta(
            2, "Maracuyá Sour", "Pisco con el dulzor ácido del maracuyá.", "Cóctel", 2,
            listOf(IngredienteReceta(6, "50 ml"), IngredienteReceta(2, "90 ml"), IngredienteReceta(21, "6 cubos")),
            listOf(
                "Llena la coctelera con hielo.",
                "Agrega pisco y mix Our Sour de maracuyá.",
                "Agita 10 segundos y sirve colado en vaso corto."
            )
        ),
        Receta(
            3, "Gin Frambuesa Sour", "Gin, frambuesas y espuma sedosa.", "Cóctel", 3,
            listOf(
                IngredienteReceta(7, "60 ml"), IngredienteReceta(3, "90 ml"), IngredienteReceta(22, "1 unidad"),
                IngredienteReceta(14, "4 unidades"), IngredienteReceta(21, "6 cubos")
            ),
            listOf(
                "Machaca las frambuesas en la coctelera.",
                "Agrega gin, mix Our Sour de frambuesa, clara de huevo y hielo.",
                "Agita 15 segundos.",
                "Cuela dos veces y sirve en copa."
            )
        ),
        Receta(
            4, "Margarita de Mango", "Margarita tropical con borde de sal.", "Cóctel", 4,
            listOf(
                IngredienteReceta(11, "50 ml"), IngredienteReceta(4, "90 ml"), IngredienteReceta(12, "20 ml"),
                IngredienteReceta(23, "1 pizca"), IngredienteReceta(21, "6 cubos")
            ),
            listOf(
                "Escarcha el borde de la copa con sal.",
                "Agita tequila, mix Our Sour de mango, triple sec y hielo.",
                "Sirve colado en la copa escarchada."
            )
        ),
        Receta(
            5, "Whisky Sour", "Whisky con mix de limón y clara de huevo.", "Cóctel", 1,
            listOf(
                IngredienteReceta(9, "60 ml"), IngredienteReceta(1, "90 ml"),
                IngredienteReceta(22, "1 unidad"), IngredienteReceta(21, "6 cubos")
            ),
            listOf(
                "Agita en seco whisky, mix Our Sour de limón y clara de huevo.",
                "Agrega hielo y vuelve a agitar.",
                "Sirve en vaso corto con hielo."
            )
        ),
        Receta(
            6, "Moscow Mule Our Sour", "Vodka, jengibre y ginger ale bien frío.", "Cóctel", 5,
            listOf(
                IngredienteReceta(10, "50 ml"), IngredienteReceta(5, "60 ml"), IngredienteReceta(20, "90 ml"),
                IngredienteReceta(13, "1 rodaja"), IngredienteReceta(21, "6 cubos")
            ),
            listOf(
                "Llena un vaso o tazón de cobre con hielo.",
                "Agrega vodka y mix Our Sour de jengibre y limón.",
                "Completa con ginger ale y decora con limón."
            )
        ),
        Receta(
            7, "Limonada Sour sin alcohol", "Limonada con gas y menta fresca.", "Mocktail", 1,
            listOf(
                IngredienteReceta(1, "90 ml"), IngredienteReceta(19, "120 ml"),
                IngredienteReceta(16, "6 hojas"), IngredienteReceta(21, "6 cubos")
            ),
            listOf(
                "Machaca suavemente la menta en un vaso alto.",
                "Agrega hielo y mix Our Sour de limón.",
                "Completa con agua con gas y revuelve."
            )
        ),
        Receta(
            8, "Spritz de Maracuyá sin alcohol", "Maracuyá con agua tónica y naranja.", "Mocktail", 2,
            listOf(
                IngredienteReceta(2, "90 ml"), IngredienteReceta(18, "120 ml"),
                IngredienteReceta(15, "1 rodaja"), IngredienteReceta(21, "6 cubos")
            ),
            listOf(
                "Llena una copa de vino con hielo.",
                "Agrega mix Our Sour de maracuyá y agua tónica.",
                "Decora con una rodaja de naranja."
            )
        ),
        Receta(
            9, "Frambuesa Fizz sin alcohol", "Burbujeante y frutal.", "Mocktail", 3,
            listOf(
                IngredienteReceta(3, "90 ml"), IngredienteReceta(14, "4 unidades"),
                IngredienteReceta(19, "100 ml"), IngredienteReceta(21, "6 cubos")
            ),
            listOf(
                "Machaca las frambuesas en un vaso alto.",
                "Agrega hielo y mix Our Sour de frambuesa.",
                "Completa con agua con gas."
            )
        ),
        Receta(
            10, "Mango Cooler", "Mango y piña con agua con gas.", "Mocktail", 4,
            listOf(
                IngredienteReceta(4, "90 ml"), IngredienteReceta(17, "60 ml"),
                IngredienteReceta(19, "80 ml"), IngredienteReceta(21, "6 cubos")
            ),
            listOf(
                "Llena un vaso alto con hielo.",
                "Agrega mix Our Sour de mango y jugo de piña.",
                "Completa con agua con gas y revuelve."
            )
        )
    )

    // Productos que se insertan en Room la primera vez que se abre la app
    val productos = listOf(
        Producto(1, "Our Sour Mix Limón", "Base sour de limón para pisco sour, whisky sour y limonadas. Botella 500 ml.", 6990, 50),
        Producto(2, "Our Sour Mix Maracuyá", "Base sour de maracuyá, ácida y tropical. Botella 500 ml.", 6990, 50),
        Producto(3, "Our Sour Mix Frambuesa", "Base sour de frambuesa para gin sours y mocktails. Botella 500 ml.", 7490, 40),
        Producto(4, "Our Sour Mix Mango", "Base sour de mango ideal para margaritas. Botella 500 ml.", 7490, 40),
        Producto(5, "Our Sour Mix Jengibre y Limón", "Base de jengibre y limón para moscow mule. Botella 500 ml.", 6490, 30),
        Producto(6, "Pack Degustación Our Sour", "Los cinco mixes en formato 250 ml.", 29990, 20),
        Producto(7, "Shaker Profesional 600 ml", "Coctelera de acero inoxidable con colador.", 12990, 25)
    )

    // Cuentas de prueba (datos ficticios)
    val usuarios = listOf(
        Usuario(nombre = "Administrador", correo = "admin@admin.cl", contrasena = "admin1234", rol = Usuario.ROL_ADMIN),
        Usuario(nombre = "Nicolas", correo = "nicolas@duocuc.cl", contrasena = "demo1234"),
        Usuario(nombre = "Sergio", correo = "sergio@duocuc.cl", contrasena = "demo1234")
    )
}
