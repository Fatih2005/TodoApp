package com.flokin.todoapp.repository

import com.flokin.todoapp.model.Todo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class TodoRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db: DatabaseReference = FirebaseDatabase.getInstance().reference

    // Mengambil referensi path database khusus untuk user yang sedang login
    private fun getUserRef() = auth.currentUser?.uid?.let { uid ->
        db.child("users").child(uid).child("todos")
    }

    // Mengambil daftar Todo secara real-time menggunakan Kotlin Flow
    fun getTodos(): Flow<List<Todo>> = callbackFlow {
        val ref = getUserRef()
        if (ref == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { it.getValue(Todo::class.java) }
                trySend(items)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    // Membuat Todo baru
    fun createTodo(title: String, priority: String) {
        val ref = getUserRef() ?: return
        val newTodoRef = ref.push() // Menghasilkan ID unik otomatis dari Firebase
        val todo = Todo(
            id = newTodoRef.key ?: "",
            title = title,
            priority = priority
        )
        newTodoRef.setValue(todo)
    }

    // Mengubah status selesai/belum selesai
    fun toggleDone(todoId: String, done: Boolean) {
        // Menggunakan "done" karena Firebase otomatis memotong kata "is" dari "isDone"
        getUserRef()?.child(todoId)?.child("done")?.setValue(done)
    }

    // Memperbarui judul Todo (untuk fitur Edit)
    fun updateTitle(todoId: String, title: String) {
        getUserRef()?.child(todoId)?.child("title")?.setValue(title)
    }

    // Menghapus Todo secara permanen
    fun deleteTodo(todoId: String) {
        getUserRef()?.child(todoId)?.removeValue()
    }
}