package com.flokin.todoapp.repository

import com.flokin.todoapp.model.UserProfile
import com.flokin.todoapp.util.Result
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * AuthRepository - mengelola semua operasi autentikasi pengguna
 *
 * Tanggung jawab:
 * 1. Registrasi pengguna baru dengan email/password
 * 2. Login pengguna yang sudah terdaftar
 * 3. Logout pengguna
 * 4. Manajemen sesi (mengecek status login)
 * 5. Menyimpan profil pengguna di Realtime Database
 */
class AuthRepository {

    // Instance FirebaseAuth untuk operasi autentikasi
    private val auth = FirebaseAuth.getInstance()

    // Menambahkan tipe data eksplisit untuk mengatasi warning nullability
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance()

    /**
     * Mendaftarkan pengguna baru
     */
    suspend fun register(
        name: String,
        email: String,
        password: String
    ): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return@withContext Result.Error("Registrasi gagal")

            val profile = UserProfile(
                uid   = user.uid,
                name  = name,
                email = email
            )

            db.getReference("users").child(user.uid).setValue(profile).await()

            Result.Success(user)

        } catch (e: FirebaseAuthException) {
            val errorMessage = when (e.errorCode) {
                "ERROR_EMAIL_ALREADY_IN_USE" -> "Email sudah terdaftar"
                "ERROR_WEAK_PASSWORD"        -> "Password minimal 6 karakter"
                "ERROR_INVALID_EMAIL"        -> "Format email tidak valid"
                else                         -> e.message ?: "Registrasi gagal"
            }
            Result.Error(errorMessage)

        } catch (e: Exception) {
            Result.Error(e.message ?: "Terjadi kesalahan")
        }
    }

    /**
     * Login pengguna yang sudah terdaftar
     */
    suspend fun login(
        email: String,
        password: String
    ): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.Success(result.user!!)
        } catch (e: Exception) {
            Result.Error("Email atau password salah")
        }
    }

    fun logout() = auth.signOut()

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    fun isLoggedIn(): Boolean = auth.currentUser != null
}