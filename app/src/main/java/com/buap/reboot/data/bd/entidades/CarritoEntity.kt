package com.buap.reboot.data.bd.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "carrito",
    primaryKeys = ["id_usuario", "id_articulo"],
    foreignKeys = [
        ForeignKey(entity = UsuarioEntity::class, parentColumns = ["id"], childColumns = ["id_usuario"]),
        ForeignKey(entity = ArticuloEntity::class, parentColumns = ["id"], childColumns = ["id_articulo"])
    ],
    indices = [Index(value = ["id_usuario"]), Index(value = ["id_articulo"])]
)
data class CarritoEntity(
    @ColumnInfo(name = "id_usuario") val idUsuario: Long,
    @ColumnInfo(name = "id_articulo") val idArticulo: Long
)
