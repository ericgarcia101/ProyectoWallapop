package com.example.simarropop.api

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UsuarioResponseDto(
    var id:Int,
    var nombre: String,
    var apellidos: String,
    var localidad: String,
    val correo: String,
    var contrasenya: String,
    var fechaNacimiento: String
): Parcelable