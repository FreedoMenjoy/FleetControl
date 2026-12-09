package com.fleetcontrol.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object FcRadius {
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val full = 999.dp
}

object FcShapes {
    val sm = RoundedCornerShape(FcRadius.sm)
    val md = RoundedCornerShape(FcRadius.md)
    val lg = RoundedCornerShape(FcRadius.lg)
    val xl = RoundedCornerShape(FcRadius.xl)
    val full = RoundedCornerShape(FcRadius.full)
}

val FcMaterialShapes = Shapes(
    extraSmall = FcShapes.sm,
    small = FcShapes.sm,
    medium = FcShapes.md,
    large = FcShapes.lg,
    extraLarge = FcShapes.xl,
)

object FcSpace {
    val s4 = 4.dp
    val s8 = 8.dp
    val s12 = 12.dp
    val s16 = 16.dp
    val s20 = 20.dp
    val s24 = 24.dp
    val s32 = 32.dp
}
