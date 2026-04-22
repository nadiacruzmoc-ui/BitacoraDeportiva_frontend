package com.example.biometricos.activitys

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biometricos.components.NewEntryFAB
import com.example.biometricos.dominios.EntradaBitacora
import com.example.biometricos.dominios.RetrofitClient
import com.example.biometricos.ui.theme.BiometricosTheme
import java.text.SimpleDateFormat
import java.util.*
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import androidx.compose.ui.viewinterop.AndroidView

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BiometricosTheme { HomeContent() } }
    }
}

@Composable
fun HomeContent() {
    val context = LocalContext.current
    var textoDictado by remember { mutableStateOf("Esperando dictado...") }
    val historial = remember { mutableStateListOf<EntradaBitacora>() }
    var entradaParaEditar by remember { mutableStateOf<EntradaBitacora?>(null) }
    var mostrarDialogoEdicion by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        RetrofitClient.instancia.obtenerEntrenamientos().enqueue(object : retrofit2.Callback<List<EntradaBitacora>> {
            override fun onResponse(call: retrofit2.Call<List<EntradaBitacora>>, response: retrofit2.Response<List<EntradaBitacora>>) {
                if (response.isSuccessful) {
                    historial.clear()
                    response.body()?.let { historial.addAll(it) }
                }
            }
            override fun onFailure(call: retrofit2.Call<List<EntradaBitacora>>, t: Throwable) {
                Toast.makeText(context, "Error al sincronizar con la nube", Toast.LENGTH_SHORT).show()
            }
        })
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val resultado = data?.get(0) ?: ""
        if (resultado.isNotEmpty()) {
            textoDictado = resultado
            extraerMetricasYEnviar(resultado, context) { nuevaEntrada ->
                historial.add(0, nuevaEntrada)
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            NewEntryFAB(onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                }
                speechLauncher.launch(intent)
            })
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text("BITÁCORA DE ENTRENAMIENTO", style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
            Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), thickness = 2.dp, modifier = Modifier.padding(vertical = 8.dp))

            Text("Último dictado:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Text(textoDictado, style = MaterialTheme.typography.bodyMedium, color = Color.White)

            if (historial.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth().height(280.dp).padding(vertical = 12.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        factory = { ctx -> BarChart(ctx).apply {
                            setFitBars(true)
                            description.isEnabled = false
                            xAxis.textColor = android.graphics.Color.WHITE
                            axisLeft.textColor = android.graphics.Color.WHITE
                            legend.textColor = android.graphics.Color.WHITE
                        } },
                        update = { chart ->
                            val entriesKm = mutableListOf<BarEntry>()
                            val entriesMin = mutableListOf<BarEntry>()


                            val datosGrafica = historial.take(5).reversed()

                            datosGrafica.forEachIndexed { index, entrada ->

                                entriesKm.add(BarEntry(index.toFloat(), entrada.kilometros.toFloat()))
                                entriesMin.add(BarEntry(index.toFloat(), entrada.minutos.toFloat()))
                            }

                            val setKm = BarDataSet(entriesKm, "Km").apply { color = android.graphics.Color.GREEN }
                            val setMin = BarDataSet(entriesMin, "Min").apply { color = android.graphics.Color.CYAN }

                            val data = BarData(setKm, setMin)


                            data.barWidth = 0.3f
                            chart.data = data


                            val groupSpace = 0.3f
                            val barSpace = 0.05f

                            if (datosGrafica.isNotEmpty()) {

                                chart.groupBars(-0.5f, groupSpace, barSpace)

                                chart.xAxis.axisMinimum = -0.7f
                                chart.xAxis.axisMaximum = if (datosGrafica.size <= 1) 1.2f else datosGrafica.size.toFloat()

                                chart.setFitBars(true)
                            }

                            chart.invalidate()
                        }
                    )
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(historial) { item ->
                    Card(modifier = Modifier.clickable {
                        println("ID del item: ${item._id}")
                        entradaParaEditar = item;
                        mostrarDialogoEdicion = true
                    }){
                        Row(modifier = Modifier.padding(16.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${item.fecha} • ${item.hora}", style = MaterialTheme.typography.bodySmall)
                                Text("🏃 ${item.kilometros} km | ⏱️ ${item.minutos} min", fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }
        }

     }
        if (mostrarDialogoEdicion && entradaParaEditar != null) {
            var kmEditado by remember { mutableStateOf(entradaParaEditar!!.kilometros.toString()) }
            var minEditado by remember { mutableStateOf(entradaParaEditar!!.minutos.toString()) }

            AlertDialog(
                onDismissRequest = { mostrarDialogoEdicion = false },
                title = { Text("Editar Registro") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = kmEditado,
                            onValueChange = { kmEditado = it },
                            label = { Text("Kilómetros") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = minEditado,
                            onValueChange = { minEditado = it },
                            label = { Text("Minutos") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val index = historial.indexOf(entradaParaEditar)
                            if (index != -1) {
                                val entradaActualizada = entradaParaEditar!!.copy(
                                    kilometros = kmEditado.toDoubleOrNull() ?: entradaParaEditar!!.kilometros,
                                    minutos = minEditado.toIntOrNull() ?: entradaParaEditar!!.minutos
                                )

                                historial[index] = entradaActualizada
                                entradaActualizada._id?.let { id ->
                                    RetrofitClient.instancia.editarEntrenamiento(id, entradaActualizada)
                                        .enqueue(object : retrofit2.Callback<Void> {
                                            override fun onResponse(call: retrofit2.Call<Void>, response: retrofit2.Response<Void>) {
                                                if (response.isSuccessful) {
                                                    Toast.makeText(context, " Sincronizado en la nube", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            override fun onFailure(call: retrofit2.Call<Void>, t: Throwable) {
                                                Toast.makeText(context, " Error al guardar en Atlas", Toast.LENGTH_SHORT).show()
                                            }
                                        })
                                }
                            }
                            mostrarDialogoEdicion = false
                        }
                    ) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoEdicion = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }



fun extraerMetricasYEnviar(texto: String, context: android.content.Context, onResult: (EntradaBitacora) -> Unit) {
    val textoL = texto.lowercase()


    val numeros = "\\d+".toRegex().findAll(texto).map { it.value }.toList()

    var km = 0.0
    var min = 0

    if (numeros.isNotEmpty()) {
        km = numeros[0].toDouble()

        if (textoL.contains("hora y media")) {
            min = 90
        } else if (textoL.contains("media hora")) {
            min = 30
        }

        else if (numeros.size >= 2) {
            val segundoNumero = numeros[1]
            val indexSegundoNum = textoL.indexOf(segundoNumero)

            val fragmentoPost = textoL.substring(indexSegundoNum + segundoNumero.length)

            if (fragmentoPost.trim().startsWith("hora")) {
                // Si dice "2 horas", multiplicamos por 60
                min = segundoNumero.toInt() * 60
            } else {
                // Si no dice hora, asumimos que son minutos (ej: "10 minutos")
                min = segundoNumero.toInt()
            }
        }
        // 3. Caso especial: "5 km en una hora" (donde "una" no es un número 1)
        else if (textoL.contains("una hora")) {
            min = 60
        }
    }

    val nuevaEntrada = EntradaBitacora(
        fecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
        hora = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
        titulo = "Entrenamiento",
        resumen = texto,
        kilometros = km,
        minutos = min
    )

    onResult(nuevaEntrada)


    RetrofitClient.instancia.guardarEntrenamiento(nuevaEntrada).enqueue(object : retrofit2.Callback<Void> {
        override fun onResponse(call: retrofit2.Call<Void>, response: retrofit2.Response<Void>) {
            if (response.isSuccessful) {
                Toast.makeText(context, "Sincronizado con Atlas", Toast.LENGTH_SHORT).show()
            }
        }
        override fun onFailure(call: retrofit2.Call<Void>, t: Throwable) {
            Toast.makeText(context, " Error: Revisa conexión y Firewall", Toast.LENGTH_LONG).show()
        }
    })
}
