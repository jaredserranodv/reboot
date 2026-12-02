package com.buap.reboot.data.bd

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.buap.reboot.data.bd.entidades.ArticuloEntity
import com.buap.reboot.data.bd.entidades.CarritoEntity
import com.buap.reboot.data.bd.entidades.DireccionEnvioEntity
import com.buap.reboot.data.bd.entidades.MetodoPagoEntity
import com.buap.reboot.data.bd.entidades.NotificacionEntity
import com.buap.reboot.data.bd.entidades.ResenaEntity
import com.buap.reboot.data.bd.entidades.TransaccionEntity
import com.buap.reboot.data.bd.entidades.UsuarioEntity
import com.buap.reboot.data.bd.semilla.sembrarProductos
import com.buap.reboot.data.dao.ArticuloDao
import com.buap.reboot.data.dao.CarritoDao
import com.buap.reboot.data.dao.DireccionEnvioDao
import com.buap.reboot.data.dao.MetodoPagoDao
import com.buap.reboot.data.dao.NotificacionDao
import com.buap.reboot.data.dao.ResenaDao
import com.buap.reboot.data.dao.TransaccionDao
import com.buap.reboot.data.dao.UsuarioDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UsuarioEntity::class, ArticuloEntity::class, TransaccionEntity::class, NotificacionEntity::class,
        ResenaEntity::class, DireccionEnvioEntity::class, MetodoPagoEntity::class, CarritoEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class RebootDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun articuloDao(): ArticuloDao
    abstract fun transaccionDao(): TransaccionDao
    abstract fun notificacionDao(): NotificacionDao
    abstract fun resenaDao(): ResenaDao
    abstract fun direccionEnvioDao(): DireccionEnvioDao
    abstract fun metodoPagoDao(): MetodoPagoDao
    abstract fun carritoDao(): CarritoDao

    companion object {
        private const val NOMBRE_BD = "reboot.db"

        @Volatile
        private var instancia: RebootDatabase? = null

        fun obtenerInstancia(contexto: Context): RebootDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(contexto, RebootDatabase::class.java, NOMBRE_BD)
                    .fallbackToDestructiveMigration(true)
                    .addCallback(object : RoomDatabase.Callback() {
                        // Room abre la BD en diferido: para cuando esto se dispara, "instancia" ya
                        // quedo asignada, asi que es seguro reobtenerla para llegar a los DAOs.
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val bd = obtenerInstancia(contexto)
                                sembrarProductos(
                                    contexto, bd.usuarioDao(), bd.articuloDao(), bd.transaccionDao(), bd.resenaDao()
                                )
                            }
                        }
                    })
                    .build()
                    .also { instancia = it }
            }
    }
}
