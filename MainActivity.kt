package com.example.projeto4bimpdm

import android.app.DatePickerDialog
import android.database.Cursor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.example.projeto4bimpdm.ui.theme.Projeto4bimPDMTheme
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = DBHelper(this)

        setContent {
            Projeto4bimPDMTheme {
                AppScreen(db)
            }
        }
    }
}

data class Tarefa(
    val id: Int,
    val title: String,
    val category: String?,
    val dueAt: Long?,
    val done: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScreen(db: DBHelper) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(TextFieldValue("")) }
    var category by remember { mutableStateOf(TextFieldValue("")) }
    var dueDate by remember { mutableStateOf<Long?>(null) }
    var tarefas by remember { mutableStateOf(carregarTarefas(db)) }

    val halloweenDate = remember {
        Calendar.getInstance().apply {
            val nowYear = get(Calendar.YEAR)
            set(Calendar.YEAR, nowYear)
            set(Calendar.MONTH, Calendar.OCTOBER)
            set(Calendar.DAY_OF_MONTH, 31)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis
    }.let { if (it < System.currentTimeMillis()) {
        // Se já passou, seta para 31 de outubro do próximo ano
        Calendar.getInstance().apply {
            val nextYear = get(Calendar.YEAR) + 1
            set(Calendar.YEAR, nextYear)
            set(Calendar.MONTH, Calendar.OCTOBER)
            set(Calendar.DAY_OF_MONTH, 31)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis
    } else it }


    val now = System.currentTimeMillis()
    val millisRestantes = max(0, halloweenDate - now) // tempo restante em milissegundos
    val diasRestantes = (millisRestantes / (1000 * 60 * 60 * 24)).toInt()
    val horasRestantes = ((millisRestantes % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)).toInt()


    Box(modifier = Modifier.fillMaxSize()) {

        // --- Fundo Halloween ---
        Image(
            painter = painterResource(id = R.drawable.halloween_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            containerColor = Color.Transparent, // para o fundo aparecer
            topBar = {
                TopAppBar(
                    title = { Text("🎃 Haunted To-Do", color = Color(0xFFAB6C00)) },
                    colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = Color(
                        0x45000000
                    )
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    "Faltam $diasRestantes dias e $horasRestantes horas para o Halloween!",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFFFA500)
                )


                Spacer(modifier = Modifier.height(16.dp))

                // Campo para o título da tarefa
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título da tarefa") },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFFFFA500),
                        unfocusedBorderColor = Color.White,
                        cursorColor = Color(0xFFFFA500),
                        focusedLabelColor = Color(0xFFFFA500),
                        unfocusedLabelColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

// Campo para a categoria da tarefa
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Categoria (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFFFFA500),
                        unfocusedBorderColor = Color.White,
                        cursorColor = Color(0xFFFFA500),
                        focusedLabelColor = Color(0xFFFFA500),
                        unfocusedLabelColor = Color.White
                    )
                )


                Spacer(modifier = Modifier.height(8.dp))

                val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val dataTexto = dueDate?.let { dateFormatter.format(Date(it)) } ?: "Selecionar data"

                Button(
                    onClick = {
                        val cal = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                cal.set(year, month, day, 0, 0, 0)
                                dueDate = cal.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800080)), // roxo
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(dataTexto, color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val t = title.text.trim()
                        if (t.isNotEmpty()) {
                            db.inserirTarefa(t, category.text.ifEmpty { null }, dueDate, 0)
                            title = TextFieldValue("")
                            category = TextFieldValue("")
                            dueDate = null
                            tarefas = carregarTarefas(db)
                            Toast.makeText(context, "Tarefa adicionada!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Digite um título", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA500)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Adicionar Tarefa", color = Color.Black)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Suas Tarefas", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFFA500))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    items(tarefas) { tarefa ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xAA000000)) // semi-transparente
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(tarefa.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                tarefa.category?.let {
                                    Text("Categoria: $it", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                }
                                tarefa.dueAt?.let {
                                    Text(
                                        "Prazo: ${dateFormatter.format(Date(it))}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White
                                    )
                                }
                                Spacer(Modifier.height(8.dp))

                                if (tarefa.done == 0) {
                                    Button(
                                        onClick = {
                                            db.atualizarStatus(tarefa.id, 1)
                                            tarefas = carregarTarefas(db)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800080)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Marcar como concluída ✅", color = Color.White)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            db.deletarTarefa(tarefa.id)
                                            tarefas = carregarTarefas(db)
                                            Toast.makeText(context, "Tarefa removida!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0000)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Excluir tarefa ❌", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Função auxiliar ---
fun carregarTarefas(db: DBHelper): List<Tarefa> {
    val lista = mutableListOf<Tarefa>()
    val cursor: Cursor = db.listarTarefas()
    while (cursor.moveToNext()) {
        val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
        val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
        val category = cursor.getString(cursor.getColumnIndexOrThrow("category"))
        val dueAt = cursor.getLong(cursor.getColumnIndexOrThrow("due_at"))
        val done = cursor.getInt(cursor.getColumnIndexOrThrow("done"))
        lista.add(Tarefa(id, title, category, dueAt, done))
    }
    cursor.close()
    return lista
}
