package com.buap.reboot.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.buap.reboot.data.bd.entidades.ArticuloEntity
import com.buap.reboot.data.bd.entidades.CarritoEntity

@Dao
interface CarritoDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun agregar(carrito: CarritoEntity)

    @Query("DELETE FROM carrito WHERE id_usuario = :idUsuario AND id_articulo = :idArticulo")
    suspend fun quitar(idUsuario: Long, idArticulo: Long)

    @Query("DELETE FROM carrito WHERE id_usuario = :idUsuario")
    suspend fun vaciar(idUsuario: Long)

    @Query(
        """
        SELECT articulos.* FROM articulos
        INNER JOIN carrito ON carrito.id_articulo = articulos.id
        WHERE carrito.id_usuario = :idUsuario
        """
    )
    suspend fun obtenerArticulos(idUsuario: Long): List<ArticuloEntity>
}
