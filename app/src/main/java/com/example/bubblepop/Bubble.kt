package com.example.bubblepop

data class Bubble(
    val id: Int,
    var x: Float,
    var y: Float,
    val radius: Float,
    val color: Int,
    var speedX: Float,
    var speedY: Float,
    val alpha: Int = 200,
    var phase: Float = Math.random().toFloat() * 6.28f // For wobble animation
)
