// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Ubah versi di baris ini dari 9.2.1 menjadi 9.0.0
    id("com.android.application") version "9.0.0" apply false

    // Plugin untuk Jetpack Compose
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.0" apply false

    // Plugin Google Services - WAJIB untuk Firebase
    id("com.google.gms.google-services") version "4.4.4" apply false
}