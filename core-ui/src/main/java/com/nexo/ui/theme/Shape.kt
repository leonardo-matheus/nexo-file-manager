package com.nexo.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val NexoShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val NexoRadius = RoundedCornerShape(
    topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp
)

val NexoRadiusLarge = RoundedCornerShape(
    topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp
)

val NexoRadiusFull = RoundedCornerShape(percent = 50)

val NexoPadding = androidx.compose.ui.unit.DpSize(20.dp, 20.dp)
val NexoPaddingSmall = androidx.compose.ui.unit.DpSize(12.dp, 12.dp)
