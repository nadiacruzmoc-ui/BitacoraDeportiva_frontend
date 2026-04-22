package com.example.biometricos.dominios

data class EntradaBitacora(
    val _id: String? = null,
    val fecha: String,
    val hora: String,
    val titulo: String,
    val resumen: String,
    val kilometros: Double = 0.0,
    val minutos: Int = 0
)


val listaEntradaEjemplo = listOf(
    EntradaBitacora(
        fecha = "2024-06-01",
        hora = "08:30",
        titulo = "Reunión con el equipo de desarrollo",
        resumen = "Discutimos los avances del proyecto y asignamos nuevas tareas."
    ),
    EntradaBitacora(
        fecha = "2024-06-02",
        hora = "14:00",
        titulo = "Presentación del proyecto al cliente",
        resumen = "Mostramos el progreso del proyecto y recibimos feedback positivo."
    ),
    EntradaBitacora(
        fecha = "2024-06-03",
        hora = "10:15",
        titulo = "Revisión de código",
        resumen = "Realizamos una revisión de código para mejorar la calidad del software."
    )
)