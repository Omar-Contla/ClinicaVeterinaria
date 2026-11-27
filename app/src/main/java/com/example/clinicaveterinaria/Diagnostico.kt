package com.example.clinicaveterinaria

class Diagnostico(
    val id_diagnostico: Int,
    val id_mascota: Int,
    val tipo: String,
    val sintomas: String,
    val temperatura: String,
    val peso: String,
    val gravedad: String,
    val fecha: String,
    val personal: String = "",
    val diagnostico: String = "",
    val hora: String = "",
    val estado: String = ""
)
