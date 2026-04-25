package com.danp.lab01

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.danp.lab01.component.BotonPrimario
import com.danp.lab01.component.CampoTexto
import com.danp.lab01.component.FiltroCards
import com.danp.lab01.component.ListaTareas
import com.danp.lab01.component.TituloApp
import com.danp.lab01.data.Tarea
import com.danp.lab01.data.TareasRepository
import kotlinx.coroutines.launch
import kotlin.collections.plus

@Composable
fun AppTareas() {
    // para datastore
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { TareasRepository(context) }
    val focusManager = LocalFocusManager.current // quitar el cursor
    // informacion
    var tareas by remember { mutableStateOf<Map<Int, Tarea>>(emptyMap()) } // Cambiado a map
    var texto by remember { mutableStateOf("") }
    var contadorId by remember { mutableStateOf(0) }
    var editarId by remember { mutableStateOf(-1) } //para el editar
    var filtro by remember { mutableStateOf<Boolean?>(null) } //para el filtro
    // Carga inicial
    LaunchedEffect(Unit) {
        launch {
            repo.obtenerTareas().collect { nuevas ->
                tareas = nuevas
            }
        }
        launch {
            repo.obtenerContadorId().collect { valor ->
                contadorId = valor
            }
        }
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            TituloApp()
            Spacer(modifier = Modifier.height(16.dp))
            CampoTexto(
                valor = texto,
                onValorChange = { texto = it },
                label = if (editarId == -1) "Nueva tarea" else "Editar tarea" //cambiar segun el modo
            )
            Spacer(modifier = Modifier.height(8.dp))
            BotonPrimario(texto = if (editarId == -1) "Agregar tarea" else "Guardar tarea") { // cambiar segun el modo
                if (texto.isNotBlank()) {
                    // Para crear / editar
                    if (editarId == -1) {
                        val id = contadorId
                        contadorId++
                        val nuevaTarea = Tarea(id = id, titulo = texto)
                        tareas = tareas + (id to nuevaTarea)
                        // guardar data
                        scope.launch {
                            repo.guardarTodo(tareas, contadorId)
                        }
                    } else {
                        tareas[editarId]?.let { tarea ->
                            val editada = tarea.copy(titulo = texto)
                            tareas = tareas + (editarId to editada)
                            // guardar data
                            scope.launch {
                                repo.guardarTodo(tareas, contadorId)
                            }
                        }
                        editarId = -1 // cambiar a crear
                    }
                    texto = "" // limpiar texto
                    focusManager.clearFocus()
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            FiltroCards(
                filtro = filtro,
                onChange = { filtro = it }
            )
            Spacer(modifier = Modifier.height(16.dp))
            ListaTareas(
                tareas = tareas.values.sortedBy { it.id }.filter { filtro == null || it.completada == filtro },
                onToggle = { id ->
                    tareas[id]?.let { tarea ->
                        val editada = tarea.copy(completada = !tarea.completada)
                        tareas = tareas + (id to editada)
                        // guardar data
                        scope.launch {
                            repo.guardarTodo(tareas, contadorId)
                        }
                    }
                },
                onDelete = { id ->
                    tareas[id]?.let {
                        tareas = tareas - id
                        // guardar data
                        scope.launch {
                            repo.guardarTodo(tareas, contadorId)
                        }
                    }
                },
                onEdit = { id ->
                    tareas[id]?.let { tarea ->
                        editarId = tarea.id
                        texto = tarea.titulo
                    }
                }
            )
        }
    }
}