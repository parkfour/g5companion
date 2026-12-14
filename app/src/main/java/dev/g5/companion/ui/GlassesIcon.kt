package dev.g5.companion.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Eyeglasses outline in Material's 24dp grid and 2dp stroke; the icon set has no glasses glyph. */
val GlassesIcon: ImageVector = ImageVector.Builder("Glasses", 24.dp, 24.dp, 24f, 24f).path(
    stroke = SolidColor(Color.Black),
    strokeLineWidth = 2f,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round,
) {
    // lenses
    moveTo(2.5f, 14f); arcTo(3.75f, 3.75f, 0f, true, true, 10f, 14f); arcTo(3.75f, 3.75f, 0f, true, true, 2.5f, 14f); close()
    moveTo(14f, 14f); arcTo(3.75f, 3.75f, 0f, true, true, 21.5f, 14f); arcTo(3.75f, 3.75f, 0f, true, true, 14f, 14f); close()
    // bridge
    moveTo(10f, 13.5f); quadTo(12f, 12f, 14f, 13.5f)
    // temples
    moveTo(2.8f, 12.5f); lineTo(4.5f, 7f)
    moveTo(21.2f, 12.5f); lineTo(19.5f, 7f)
}.build()
