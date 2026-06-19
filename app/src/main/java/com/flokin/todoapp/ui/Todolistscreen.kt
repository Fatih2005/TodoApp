package com.flokin.todoapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flokin.todoapp.model.Todo
import com.flokin.todoapp.viewmodel.AuthViewModel
import com.flokin.todoapp.viewmodel.TodoViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun TodoListScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit,
    todoViewModel: TodoViewModel = viewModel()
) {
    val todos by todoViewModel.todos.collectAsState()

    // State untuk Input Todo Baru
    var newTodoTitle by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("MEDIUM") }

    // State untuk Dialog Edit
    var showEditDialog by remember { mutableStateOf(false) }
    var editTodo by remember { mutableStateOf<Todo?>(null) }
    var editTitle by remember { mutableStateOf("") }

    // State untuk Dialog Hapus
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteTodo by remember { mutableStateOf<Todo?>(null) }

    // Mengambil email user yang sedang aktif
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "User"

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { /* Opsional: Tambahkan logika refresh jika perlu */ }) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {

            // Header (Judul & Logout)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Todo List - $userEmail",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f) // Memastikan teks tidak menabrak tombol
                )

                // Tombol Logout di Kanan Atas
                IconButton(onClick = { authViewModel.logout(onLogout) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Form Input (Card Abu-abu muda)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = newTodoTitle,
                        onValueChange = { newTodoTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Todo baru...") }
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Prioritas", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)

                    // Barisan Chip Prioritas
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("LOW", "MEDIUM", "HIGH").forEach { prio ->
                            FilterChip(
                                selected = selectedPriority == prio,
                                onClick = { selectedPriority = prio },
                                label = { Text(prio) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            if (newTodoTitle.isNotBlank()) {
                                todoViewModel.createTodo(newTodoTitle, selectedPriority)
                                newTodoTitle = ""
                                selectedPriority = "MEDIUM" // Reset ke default
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = newTodoTitle.isNotBlank()
                    ) {
                        Text("+ Tambah")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Teks Ringkasan (Misal: "1 todo (1 selesai)")
            val completedCount = todos.count { it.done }
            Text(
                text = "${todos.size} todo ($completedCount selesai)",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Daftar Todo atau Teks Kosong
            if (todos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada todo. Tambahkan yang pertama!", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(todos) { todo ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = todo.done,
                                    onCheckedChange = { todoViewModel.toggleDone(todo.id, it) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = todo.title,
                                        fontSize = 16.sp,
                                        textDecoration = if (todo.done) TextDecoration.LineThrough else null
                                    )
                                    // Warna teks prioritas sesuai tingkatannya
                            val prioColor = when (todo.priority) {
                                        "HIGH" -> Color(0xFFD32F2F) // Merah
                                        "MEDIUM" -> Color(0xFFF57C00) // Oranye
                                        else -> Color.Gray
                                    }
                                    Text(
                                        text = todo.priority,
                                        color = prioColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = {
                                    editTodo = todo
                                    editTitle = todo.title
                                    showEditDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                                }
                                IconButton(onClick = {
                                    deleteTodo = todo
                                    showDeleteDialog = true
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFD32F2F))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ================= DIALOG EDIT =================
    if (showEditDialog && editTodo != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Todo") },
            text = {
                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    label = { Text("Judul") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    todoViewModel.updateTitle(editTodo!!.id, editTitle)
                    showEditDialog = false
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // ================= DIALOG HAPUS =================
    if (showDeleteDialog && deleteTodo != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Todo?") },
            text = { Text("'${deleteTodo?.title}' akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    todoViewModel.deleteTodo(deleteTodo!!.id)
                    showDeleteDialog = false
                }) {
                    Text("Hapus", color = Color(0xFFD32F2F)) // Merah
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}