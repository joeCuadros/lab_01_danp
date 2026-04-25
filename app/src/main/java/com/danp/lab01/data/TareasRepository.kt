package com.danp.lab01.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "app_data")
class TareasRepository(private val context: Context) {
    private val dataStore = context.dataStore
    private val tareasKey = stringPreferencesKey("tareas")
    private val contadorKey = intPreferencesKey("contador_id")

    suspend fun guardarTodo(tareas: Map<Int, Tarea>, contadorId: Int) {
        val data = tareas.values.joinToString("|") {
            "${it.id},${it.titulo},${it.completada}"
        }

        dataStore.edit {
            it[tareasKey] = data
            it[contadorKey] = contadorId
        }
    }

    fun obtenerTareas(): Flow<Map<Int, Tarea>> {
        return dataStore.data.map { prefs ->
            val data = prefs[tareasKey] ?: return@map emptyMap()

            data.split("|").mapNotNull { item ->
                val partes = item.split(",")

                if (partes.size == 3) {
                    val tarea = Tarea(
                        id = partes[0].toInt(),
                        titulo = partes[1],
                        completada = partes[2].toBoolean()
                    )
                    tarea.id to tarea
                } else null
            }.toMap()
        }
    }

    fun obtenerContadorId(): Flow<Int> {
        return dataStore.data.map { prefs ->
            prefs[contadorKey] ?: 0
        }
    }
}