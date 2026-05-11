package com.example.desafio3.models

import com.google.gson.annotations.SerializedName

data class JobOffer(
    @SerializedName("id")
    val id: Int,

    @SerializedName("empresa")
    val empresa: String,

    @SerializedName("puesto")
    val puesto: String,

    @SerializedName("descripcion")
    val descripcion: String,

    @SerializedName("salario")
    val salario: Int
)