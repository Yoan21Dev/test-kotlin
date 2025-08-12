package com.example.myapplicationtest.android

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplicationtest.android.data.SimpleResponse
import com.example.myapplicationtest.android.repository.ApiRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ArcadiaScreen()
                }
            }
        }
    }
}

@Composable
fun ArcadiaScreen() {
    val repository = remember { ApiRepository() }
    val scope = rememberCoroutineScope()

    var arcadiaResult by remember { mutableStateOf("Presiona el botón para probar Arcadia Viajes") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Arcadia Viajes API",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Botón para probar Arcadia
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    arcadiaResult = "Probando conexión..."
                    
                    try {
                        val response = repository.getArcadiaGreeting()
                        response.onSuccess {
                            arcadiaResult = "✅ Éxito: ${it.message}"
                        }.onFailure { exception ->
                            arcadiaResult = "❌ Error: ${exception.message}"
                        }
                    } catch (e: Exception) {
                        arcadiaResult = "❌ Excepción: ${e.message}"
                    }
                    
                    isLoading = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(if (isLoading) "Probando..." else "Probar Arcadia Viajes")
        }

        // Mostrar resultado
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Resultado:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = arcadiaResult,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Preview
@Composable
fun DefaultPreview() {
    MyApplicationTheme {
        ArcadiaScreen()
    }
}
