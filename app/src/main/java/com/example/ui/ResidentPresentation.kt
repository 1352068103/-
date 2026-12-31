package com.example.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

internal fun DrawScope.drawPaperCharacter(
    x: Float,
    y: Float,
    scale: Float,
    coat: Color,
    hair: Color,
    zombie: Boolean = false,
    facing: Float = 1f,
    walkPhase: Float = 0f,
    attackPose: Boolean = false,
    catEars: Boolean = false,
    eyeColor: Color = Color(0xFF493C3B),
    actionPose: Int = 0,
    variant: Int = 0
) {
    val s = scale
    val cx = x
    val cy = y
    // Soft ground shadow and tiny boots.
    drawOval(Color(0x550F1714), Offset(cx - 13f*s, cy + 15f*s), androidx.compose.ui.geometry.Size(26f*s, 6f*s))
    val step = if (actionPose == 6) 0f else walkPhase * 2.2f * s
    val restDrop = if (actionPose == 6) 3f*s else 0f
    drawRoundRect(Color(0xFF24262A), Offset(cx - 8f*s - step, cy + 7f*s + restDrop), androidx.compose.ui.geometry.Size(6f*s, 10f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
    drawRoundRect(Color(0xFF24262A), Offset(cx + 2f*s + step, cy + 7f*s + restDrop), androidx.compose.ui.geometry.Size(6f*s, 10f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
    // Distinct work poses and animated tool gestures.
    drawRoundRect(coat, Offset(cx - 9f*s, cy - 7f*s + restDrop), androidx.compose.ui.geometry.Size(18f*s, 17f*s), androidx.compose.ui.geometry.CornerRadius(5f*s))
    val working = actionPose in 2..5
    val swing = if (working && walkPhase >= 0f) 7f*s else if (working) -4f*s else 0f
    val armReach = if (attackPose) 8f*s else if (working) 5f*s else 0f
    drawRoundRect(hair, Offset(cx - 13f*s - (armReach + swing) * facing, cy - 6f*s + restDrop), androidx.compose.ui.geometry.Size(6f*s + armReach, 14f*s), androidx.compose.ui.geometry.CornerRadius(3f*s))
    drawRoundRect(hair, Offset(cx + 7f*s + swing, cy - 6f*s + restDrop), androidx.compose.ui.geometry.Size(6f*s + armReach, 14f*s), androidx.compose.ui.geometry.CornerRadius(3f*s))
    if (working) {
        val toolColor = Color(0xFFE5C17A)
        drawLine(toolColor, Offset(cx + 11f*s + swing, cy - 4f*s), Offset(cx + 15f*s + swing, cy + 9f*s), 2f*s)
        when (actionPose) {
            2 -> drawLine(Color(0xFF7C9F55), Offset(cx + 11f*s + swing, cy - 5f*s), Offset(cx + 18f*s + swing, cy - 9f*s), 3f*s)
            3, 5 -> drawRoundRect(Color(0xFF9A7650), Offset(cx + 12f*s + swing, cy - 8f*s), androidx.compose.ui.geometry.Size(8f*s, 5f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
            4 -> drawCircle(Color(0xFFFFD36E), 3f*s, Offset(cx + 15f*s + swing, cy - 8f*s))
        }
    }
    drawRoundRect(Color(0xFFE8DCC8), Offset(cx - 4f*s, cy - 8f*s), androidx.compose.ui.geometry.Size(8f*s, 5f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
    // Oversized head, fringe and face details.
    drawCircle(Color(0xFFE8CDBB), 9f*s, Offset(cx, cy - 15f*s))
    drawCircle(hair, 9.5f*s, Offset(cx, cy - 18f*s))
    if (catEars && !zombie) {
        val leftEar = androidx.compose.ui.graphics.Path().apply { moveTo(cx - 8f*s, cy - 22f*s); lineTo(cx - 12f*s, cy - 34f*s); lineTo(cx - 1f*s, cy - 25f*s); close() }
        val rightEar = androidx.compose.ui.graphics.Path().apply { moveTo(cx + 8f*s, cy - 22f*s); lineTo(cx + 12f*s, cy - 34f*s); lineTo(cx + 1f*s, cy - 25f*s); close() }
        drawPath(leftEar, hair); drawPath(rightEar, hair)
        drawCircle(Color(0xFFFFA0A8), 1.8f*s, Offset(cx - 8f*s, cy - 26f*s))
        drawCircle(Color(0xFFFFA0A8), 1.8f*s, Offset(cx + 8f*s, cy - 26f*s))
    }
    drawRoundRect(Color(0xFFE8CDBB), Offset(cx - 7f*s, cy - 16f*s), androidx.compose.ui.geometry.Size(14f*s, 10f*s), androidx.compose.ui.geometry.CornerRadius(5f*s))
    drawCircle(hair, 3f*s, Offset(cx - 7f*s, cy - 20f*s))
    drawCircle(hair, 3f*s, Offset(cx + 7f*s, cy - 20f*s))
    // Six stable identity accents: hair clips, headbands and ornaments.
    when (variant % 6) {
        0 -> drawRoundRect(Color(0xFFE8C56A), Offset(cx - 8f*s, cy - 25f*s), androidx.compose.ui.geometry.Size(5f*s, 2.5f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
        1 -> drawRoundRect(Color(0xFFB8D9E8), Offset(cx + 5f*s, cy - 25f*s), androidx.compose.ui.geometry.Size(4f*s, 3f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
        2 -> drawRoundRect(Color(0xFF9B7658), Offset(cx - 7f*s, cy - 25f*s), androidx.compose.ui.geometry.Size(14f*s, 3f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
        3 -> drawCircle(Color(0xFFD98B83), 2.5f*s, Offset(cx + 8f*s, cy - 23f*s))
        4 -> drawRoundRect(Color(0xFFDAE6C7), Offset(cx - 2f*s, cy - 27f*s), androidx.compose.ui.geometry.Size(5f*s, 4f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
        else -> drawRoundRect(Color(0xFF8A6C9F), Offset(cx - 9f*s, cy - 24f*s), androidx.compose.ui.geometry.Size(4f*s, 4f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
    }
    if (zombie) {
        drawCircle(Color(0xFFE9F4A4), 1.7f*s, Offset(cx - 3f*s, cy - 15f*s))
        drawCircle(Color(0xFFE9F4A4), 1.7f*s, Offset(cx + 3f*s, cy - 15f*s))
        drawRoundRect(Color(0xFF542F35), Offset(cx - 3f*s, cy - 10f*s), androidx.compose.ui.geometry.Size(6f*s, 2.5f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
    } else {
        drawCircle(eyeColor, 1.35f*s, Offset(cx - 3f*s + facing, cy - 14f*s))
        drawCircle(eyeColor, 1.35f*s, Offset(cx + 3f*s + facing, cy - 14f*s))
    }
}
 
internal enum class ResidentAction { IDLE, WALK, HAUL, FARM, FARM_PLANT, FARM_WATER, FARM_HARVEST, CRAFT, COOK, BUILD, REST, INJURED }
internal data class SurvivorResident(
    val id: Int, val name: String, val role: Int,
    val level: Int = 1, val hp: Int = 100, val gear: Int = 0, val skill: Int = 0,
    val onDuty: Boolean = true, val loyalty: Int = 60, val bond: Int = 0,
    val origin: String = "地球", val assignment: Int = -1,
    val x: Float = 0.5f, val y: Float = 0.55f,
    val action: ResidentAction = ResidentAction.IDLE, val facing: Float = 1f
)
