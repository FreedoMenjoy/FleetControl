package com.fleetcontrol.app.ui.theme

import androidx.compose.ui.graphics.Color

object SceneColors {
    val cargo = listOf(
        Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFFFB8C00),
        Color(0xFF8E24AA), Color(0xFF00ACC1), Color(0xFFFDD835), Color(0xFF6D4C41),
    )
    val cargoColorBlind = listOf(
        Color(0xFF0072B2), Color(0xFFE69F00), Color(0xFF009E73), Color(0xFFCC79A7),
        Color(0xFF56B4E9), Color(0xFFF0E442), Color(0xFFD55E00), Color(0xFF999999),
    )
    val outline = Color.Black.copy(alpha = 0.45f)
    val glassOutline = Color.Black.copy(alpha = 0.5f)
    val wheelOutline = Color.Black.copy(alpha = 0.4f)
    val hubOutline = Color.Black.copy(alpha = 0.3f)
    val selectedPallet = Color(0xFFFFC107)
    val exportBackground = Color.White
}

data class SceneStyle(
    val ground: Color,
    val edge: Color,
    val wall: Color,
    val slab: Color,
    val frame: Color,
    val cab: Color,
    val glass: Color,
    val headlight: Color,
    val bumper: Color,
    val tire: Color,
    val hub: Color,
    val overload: Color,
) {
    fun forColorBlind(enabled: Boolean) = if (enabled) copy(overload = Color(0xFFD55E00)) else this
    fun forUnderside() = copy(slab = Color(0xFFB0BEC5), frame = Color(0xFF78909C), tire = Color(0xFF455A64))

    companion object {
        val Light = SceneStyle(
            ground = Color(0x1F000000), edge = Color(0xFF0B3D91), wall = Color(0xFF2F80ED),
            slab = Color(0xFF546E7A), frame = Color(0xFF37474F), cab = Color(0xFF2F80ED),
            glass = Color(0xFF16263D), headlight = Color(0xFFFFF3B0), bumper = Color(0xFF263238),
            tire = Color(0xFF1C2833), hub = Color(0xFFB0BEC5), overload = Color(0xFFD32F2F),
        )
        val Dark = SceneStyle(
            ground = Color(0x33FFFFFF), edge = Color(0xFF90CAF9), wall = Color(0xFF64B5F6),
            slab = Color(0xFF78909C), frame = Color(0xFF546E7A), cab = Color(0xFF42A5F5),
            glass = Color(0xFF0B1A2E), headlight = Color(0xFFFFF3B0), bumper = Color(0xFF37474F),
            tire = Color(0xFF26323B), hub = Color(0xFF90A4AE), overload = Color(0xFFFF6E40),
        )
    }
}
