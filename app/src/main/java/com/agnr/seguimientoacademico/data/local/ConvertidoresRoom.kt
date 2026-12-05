package com.agnr.seguimientoacademico.data.local

import androidx.room.TypeConverter
import com.agnr.seguimientoacademico.RolUsuario
import org.json.JSONArray

class ConvertidoresRoom {

    @TypeConverter
    fun desdeRol(rol: RolUsuario?): String = (rol ?: RolUsuario.MAESTRO).name

    @TypeConverter
    fun aRol(valor: String?): RolUsuario {
        val limpio = valor?.trim().orEmpty()
        return RolUsuario.entries.firstOrNull { it.name.equals(limpio, ignoreCase = true) }
            ?: RolUsuario.MAESTRO
    }

    @TypeConverter
    fun desdeListaString(lista: List<String>?): String {
        val array = JSONArray()
        lista.orEmpty().forEach { elemento ->
            val limpio = elemento.trim()
            if (limpio.isNotEmpty()) {
                array.put(limpio)
            }
        }
        return array.toString()
    }

    @TypeConverter
    fun aListaString(texto: String?): List<String> {
        val contenido = texto.orEmpty()
        if (contenido.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(contenido)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val item = array.optString(i, "").trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        }.getOrElse {
            contenido.split("||").map { it.trim() }.filter { it.isNotEmpty() }
        }
    }
}