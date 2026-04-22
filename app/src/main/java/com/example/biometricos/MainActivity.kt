package com.example.biometricos

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.example.biometricos.activitys.LoginActivity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Saltamos de inmediato al Login que está en la carpeta activitys
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}