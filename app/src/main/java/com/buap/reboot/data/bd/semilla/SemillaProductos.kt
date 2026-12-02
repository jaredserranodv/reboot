package com.buap.reboot.data.bd.semilla

import android.content.Context
import android.util.Log
import com.buap.reboot.data.bd.entidades.ArticuloEntity
import com.buap.reboot.data.bd.entidades.ResenaEntity
import com.buap.reboot.data.bd.entidades.TransaccionEntity
import com.buap.reboot.data.bd.entidades.UsuarioEntity
import com.buap.reboot.data.dao.ArticuloDao
import com.buap.reboot.data.dao.ResenaDao
import com.buap.reboot.data.dao.TransaccionDao
import com.buap.reboot.data.dao.UsuarioDao
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

private const val ARCHIVO_PRODUCTOS = "products.json"
private const val CORREO_VENDEDOR_SEMILLA = "semilla@reboot.local"

// TODO: ArticuloEntity exige "ciudad" y "estado_articulo", pero products.json no los trae.
// Se usan valores por defecto hasta que se decida si el JSON debe incluirlos.
private const val CIUDAD_POR_DEFECTO = "Puebla"
private const val ESTADO_POR_DEFECTO = "usado"
private const val DIRECCION_ENVIO_POR_DEFECTO = "Calle 5 de Mayo 123, Puebla"

/** Compradores ficticios que se usan para firmar las reseñas semilla. */
private val COMPRADORES_SEMILLA = listOf(
    "María López" to "maria.lopez",
    "Carlos Hernández" to "carlos.hernandez",
    "Ana Martínez" to "ana.martinez",
    "Luis Gómez" to "luis.gomez",
    "Fernanda Torres" to "fernanda.torres",
    "Jorge Ramírez" to "jorge.ramirez",
    "Daniela Sánchez" to "daniela.sanchez",
    "Pedro Castillo" to "pedro.castillo"
)

/** Vendedores ficticios adicionales para que los 32 productos no queden todos bajo el mismo usuario. */
private val VENDEDORES_SEMILLA = listOf(
    "Mariana Flores" to "mariana.flores",
    "Ricardo Ortiz" to "ricardo.ortiz",
    "Sofía Vargas" to "sofia.vargas",
    "Diego Morales" to "diego.morales",
    "Valeria Reyes" to "valeria.reyes"
)

/** Reseña semilla ligada por indice de posicion dentro de products.json (0-based). */
private data class ResenaSemilla(val indiceProducto: Int, val calificacion: Int, val comentario: String)

// Cubre ~18 de los 32 productos, con tonos variados (positivas, neutras y un par con queja menor).
private val RESENAS_SEMILLA = listOf(
    ResenaSemilla(0, 5, "Todo perfecto, tal como lo describió el vendedor. Llegó bien empacado y responde rapidísimo."),
    ResenaSemilla(1, 5, "Excelente compra, el equipo está en las condiciones que mencionó. Lo recomiendo sin dudar."),
    ResenaSemilla(2, 4, "Buen estado general, aunque la batería no dura tanto como esperaba. Aun así cumple bien."),
    ResenaSemilla(3, 5, "Quedé muy contento, se nota que lo cuidaron bien. Llegó antes de lo que esperaba."),
    ResenaSemilla(4, 3, "Cumple, aunque tiene más rayones de los que se veían en las fotos. Nada grave, pero lo menciono."),
    ResenaSemilla(5, 5, "La cámara se ve espectacular, justo como decía la descripción. Muy buena experiencia de compra."),
    ResenaSemilla(6, 4, "El producto está bien, coincide con las fotos. Tardó un par de días en contestar mensajes pero al final todo salió bien."),
    ResenaSemilla(7, 2, "El vendedor tardó bastante en responder los mensajes, estuve a punto de cancelar. El producto en sí funciona bien."),
    ResenaSemilla(9, 5, "Llegó impecable, se nota que casi no se usó. Totalmente recomendado."),
    ResenaSemilla(10, 3, "Funciona correctamente pero esperaba algo mejor cuidado por el precio que pagué."),
    ResenaSemilla(12, 5, "Mejor de lo que esperaba, el Apple Pencil incluido fue un extra que no pensé que vendría tan bien calibrado."),
    ResenaSemilla(13, 4, "Buena tablet para el precio, el S Pen funciona perfecto. Solo tardó un poco en llegar."),
    ResenaSemilla(15, 2, "Tenía un detalle que no mencionó en la descripción, una pequeña marca en el estuche. Funciona bien pero me hubiera gustado que lo dijera."),
    ResenaSemilla(16, 5, "La cancelación de ruido es excelente, se ven como nuevos tal cual los describió."),
    ResenaSemilla(18, 4, "Suena muy bien, cumple lo que promete. Comunicación un poco lenta pero sin problemas serios."),
    ResenaSemilla(19, 5, "Excelente estado, incluyó todos los cables. Muy buena atención del vendedor."),
    ResenaSemilla(23, 3, "La cámara funciona bien pero llegó con menos accesorios de los que pensé que incluía."),
    ResenaSemilla(26, 4, "Buen teclado, se siente solido. El empaque pudo haber sido mejor pero el producto llegó sin daños.")
)

/**
 * Precarga los productos reales de assets/products.json en la base de datos, junto con
 * compradores ficticios y reseñas de ejemplo para que la demo no se vea vacía.
 * Se llama solo desde RoomDatabase.Callback.onCreate, es decir, unicamente la
 * primera vez que se crea el archivo fisico de la BD.
 */
suspend fun sembrarProductos(
    contexto: Context,
    usuarioDao: UsuarioDao,
    articuloDao: ArticuloDao,
    transaccionDao: TransaccionDao,
    resenaDao: ResenaDao
) {
    withContext(Dispatchers.IO) {
        val json = contexto.assets.open(ARCHIVO_PRODUCTOS).bufferedReader().use { it.readText() }
        val productos = Gson().fromJson(json, Array<ProductJson>::class.java)

        // ArticuloEntity exige un vendedor (FK id_vendedor); se crea uno generico ("Reboot") mas
        // varios vendedores ficticios adicionales para repartir los productos entre varios usuarios.
        val idVendedorSemilla = usuarioDao.buscarPorCorreo(CORREO_VENDEDOR_SEMILLA)?.id
            ?: usuarioDao.insertar(
                UsuarioEntity(
                    nombreCompleto = "Reboot",
                    correo = CORREO_VENDEDOR_SEMILLA,
                    telefono = "0000000000",
                    contrasenaHash = "",
                    preguntaSeguridad = "",
                    respuestaSeguridad = "",
                    fechaRegistro = LocalDate.now().toString()
                )
            )
        val idsVendedores = listOf(idVendedorSemilla) + sembrarVendedores(usuarioDao)

        val idsCompradores = sembrarCompradores(usuarioDao)

        val fechaPublicacion = LocalDate.now().toString()
        // Se guarda el id real (autogenerado) de cada articulo insertado junto con su vendedor,
        // en el mismo orden del JSON, para poder ligar las reseñas semilla por indice de posicion.
        val articulosSembrados = productos.mapIndexed { indice, producto ->
            val rutasImagenes = (listOf(producto.imagenPrincipal) + producto.imagenesExtra)
                .mapNotNull { resolverRutaDrawable(contexto, it) }
                .joinToString(",")
            // Se reparten los productos entre los vendedores en orden rotativo (~5-7 por vendedor).
            val idVendedorArticulo = idsVendedores[indice % idsVendedores.size]

            val idArticulo = articuloDao.insertar(
                ArticuloEntity(
                    idVendedor = idVendedorArticulo,
                    titulo = producto.titulo,
                    descripcion = producto.descripcion,
                    categoria = producto.categoria,
                    precio = producto.precio,
                    estadoArticulo = ESTADO_POR_DEFECTO,
                    ciudad = CIUDAD_POR_DEFECTO,
                    fechaPublicacion = fechaPublicacion,
                    rutasImagenes = rutasImagenes
                )
            )
            idArticulo to idVendedorArticulo
        }

        sembrarResenas(articulosSembrados, productos, idsCompradores, transaccionDao, resenaDao)
    }
}

/** Crea los compradores ficticios (si aun no existen) y devuelve sus ids. */
private suspend fun sembrarCompradores(usuarioDao: UsuarioDao): List<Long> =
    COMPRADORES_SEMILLA.map { (nombre, slugCorreo) ->
        val correo = "$slugCorreo@reboot.local"
        usuarioDao.buscarPorCorreo(correo)?.id
            ?: usuarioDao.insertar(
                UsuarioEntity(
                    nombreCompleto = nombre,
                    correo = correo,
                    telefono = "0000000000",
                    contrasenaHash = "",
                    preguntaSeguridad = "",
                    respuestaSeguridad = "",
                    fechaRegistro = LocalDate.now().toString()
                )
            )
    }

/** Crea los vendedores ficticios adicionales (si aun no existen) y devuelve sus ids. */
private suspend fun sembrarVendedores(usuarioDao: UsuarioDao): List<Long> =
    VENDEDORES_SEMILLA.map { (nombre, slugCorreo) ->
        val correo = "$slugCorreo@reboot.local"
        usuarioDao.buscarPorCorreo(correo)?.id
            ?: usuarioDao.insertar(
                UsuarioEntity(
                    nombreCompleto = nombre,
                    correo = correo,
                    telefono = "0000000000",
                    contrasenaHash = "",
                    preguntaSeguridad = "",
                    respuestaSeguridad = "",
                    fechaRegistro = LocalDate.now().toString()
                )
            )
    }

/**
 * Cada reseña exige una transaccion ya "entregada" (ResenaEntity.idTransaccion es FK unica),
 * asi que primero se crea esa transaccion semilla y luego la reseña sobre ella.
 */
// TODO: TransaccionEntity no tiene columna id_vendedor (solo id_articulo e id_comprador),
// por lo que el vendedor de la transaccion queda implicito via ArticuloEntity.idVendedor.
// Si en el futuro se agrega esa FK directa, habra que poblarla aqui con idVendedorArticulo.
private suspend fun sembrarResenas(
    articulosSembrados: List<Pair<Long, Long>>,
    productos: Array<ProductJson>,
    idsCompradores: List<Long>,
    transaccionDao: TransaccionDao,
    resenaDao: ResenaDao
) {
    val hoy = LocalDate.now()
    RESENAS_SEMILLA.forEachIndexed { posicion, resena ->
        if (resena.indiceProducto >= articulosSembrados.size) return@forEachIndexed
        val (idArticulo, idVendedorArticulo) = articulosSembrados[resena.indiceProducto]
        // Los compradores y vendedores semilla son conjuntos de usuarios disjuntos (correos distintos),
        // asi que idComprador nunca coincide con el idVendedorArticulo real del producto.
        val idComprador = idsCompradores[posicion % idsCompradores.size]

        // Se reparte la fecha de la transaccion entre hace 2 y 3 meses (variando por posicion)
        // para que no todas las compras semilla aparezcan el mismo dia.
        val diasDesdeTransaccion = 60L + (posicion * 5) % 30
        val fechaTransaccion = hoy.minusDays(diasDesdeTransaccion)
        // La reseña se firma unos dias despues de recibida la transaccion.
        val fechaResena = fechaTransaccion.plusDays(3)

        val idTransaccion = transaccionDao.insertar(
            TransaccionEntity(
                idArticulo = idArticulo,
                idComprador = idComprador,
                totalPagado = productos[resena.indiceProducto].precio,
                estado = "entregada",
                fecha = fechaTransaccion.toString(),
                direccionEnvio = DIRECCION_ENVIO_POR_DEFECTO,
                fechaEntregaEstimada = fechaTransaccion.toString()
            )
        )

        resenaDao.insertar(
            ResenaEntity(
                idTransaccion = idTransaccion,
                idVendedor = idVendedorArticulo,
                idComprador = idComprador,
                calificacion = resena.calificacion,
                comentario = resena.comentario,
                recomendado = resena.calificacion >= 3,
                fecha = fechaResena.toString()
            )
        )
    }
}

/**
 * Convierte un nombre de drawable del JSON (p.ej. "iphone_12.jpg") en una Uri "android.resource://"
 * que ImageView.cargarFotoArticulo (ExtensionesImagen.kt) ya sabe abrir con el ContentResolver.
 * Devuelve null si el drawable no existe en res/drawable.
 */
private fun resolverRutaDrawable(contexto: Context, nombreArchivo: String): String? {
    val nombre = nombreArchivo.substringBeforeLast(".")
    val idRecurso = contexto.resources.getIdentifier(nombre, "drawable", contexto.packageName)
    Log.d("SemillaProductos", "getIdentifier(\"$nombre\", \"drawable\", ...) -> $idRecurso")
    return if (idRecurso != 0) "android.resource://${contexto.packageName}/$idRecurso" else null
}
