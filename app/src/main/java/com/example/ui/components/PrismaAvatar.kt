package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AvatarConfig
import kotlin.math.cos
import kotlin.math.sin

object AvatarPalettes {
    val skinTones = listOf(
        Color(0xFFFBE1D0), Color(0xFFF5CBAE), Color(0xFFEAB38E), Color(0xFFD99A72), Color(0xFFC68158),
        Color(0xFFAB6842), Color(0xFF8E5233), Color(0xFF723E25), Color(0xFF562D1B), Color(0xFF3E2014),
    )

    val hairColors = listOf(
        Color(0xFF1D1821), Color(0xFF4A2E20), Color(0xFF8C5634), Color(0xFFD4A259),
        Color(0xFFF2DFB6), Color(0xFFC94B2B), Color(0xFFFF6CA8), Color(0xFFA26DFF),
        Color(0xFF3358B8), Color(0xFFFF7A59), Color(0xFF58D7FF), Color(0xFF48E5B8),
    )

    val eyeColors = listOf(
        Color(0xFF2E1E16), Color(0xFF6B4226), Color(0xFF2F7A5D), Color(0xFF3A7BD5),
        Color(0xFF8E5CE6), Color(0xFFC97828), Color(0xFFE0488D),
    )

    val outfitColors = listOf(
        Color(0xFF241B36), Color(0xFFFF5D9E), Color(0xFF4CE8C2), Color(0xFF7C5CFF),
        Color(0xFFFFB84D), Color(0xFF4DB8FF), Color(0xFFE84C6F), Color(0xFF5EE87B),
        Color(0xFFF4ECFF), Color(0xFFFF8040),
    )

    val backgrounds: List<List<Color>> = listOf(
        listOf(Color(0xFF2D194D), Color(0xFF5B2064)),
        listOf(Color(0xFF4E1A4A), Color(0xFFFF5D9E)),
        listOf(Color(0xFF2C1E55), Color(0xFFFFA857)),
        listOf(Color(0xFF3B1B6E), Color(0xFF9B4DFF)),
        listOf(Color(0xFF26557D), Color(0xFF75D8FF)),
        listOf(Color(0xFF134E4A), Color(0xFF4CE8C2)),
        listOf(Color(0xFF1D1538), Color(0xFF3E63A8)),
        listOf(Color(0xFF471B44), Color(0xFF2A6F77)),
        listOf(Color(0xFF591F38), Color(0xFF8E3B8A)),
        listOf(Color(0xFF2D233D), Color(0xFF171124)),
    )

    val prideFlags: List<Pair<String, List<Color>>> = listOf(
        "Sin pin" to emptyList(),
        "Arcoíris" to listOf(Color(0xFFE40303), Color(0xFFFF8C00), Color(0xFFFFED00), Color(0xFF008026), Color(0xFF24408E), Color(0xFF732982)),
        "Progreso" to listOf(Color(0xFF5BCEFA), Color(0xFFF5A9B8), Color(0xFFFFFFFF), Color(0xFFE40303), Color(0xFFFFED00), Color(0xFF24408E)),
        "Trans" to listOf(Color(0xFF5BCEFA), Color(0xFFF5A9B8), Color(0xFFFFFFFF), Color(0xFFF5A9B8), Color(0xFF5BCEFA)),
        "Bi" to listOf(Color(0xFFD60270), Color(0xFFD60270), Color(0xFF9B4F96), Color(0xFF0038A8), Color(0xFF0038A8)),
        "Pan" to listOf(Color(0xFFFF218C), Color(0xFFFFD800), Color(0xFF21B1FF)),
        "Lesbiana" to listOf(Color(0xFFD52D00), Color(0xFFFF9A56), Color(0xFFFFFFFF), Color(0xFFD362A4), Color(0xFFA30262)),
        "No binarie" to listOf(Color(0xFFFCF434), Color(0xFFFFFFFF), Color(0xFF9C59D1), Color(0xFF2C2C2C)),
        "Ace" to listOf(Color(0xFF000000), Color(0xFFA3A3A3), Color(0xFFFFFFFF), Color(0xFF800080)),
        "Aro" to listOf(Color(0xFF3DA542), Color(0xFFA7D379), Color(0xFFFFFFFF), Color(0xFFA9A9A9), Color(0xFF000000)),
        "Fluido" to listOf(Color(0xFFFF75A2), Color(0xFFFFFFFF), Color(0xFFBE18D6), Color(0xFF000000), Color(0xFF333EBD)),
        "Intersex" to listOf(Color(0xFFFFD800), Color(0xFF7902AA), Color(0xFFFFD800)),
    )

    val hairStyleLabels = listOf(
        "Rapado", "Bob", "Rizos", "Tupé", "Moños",
        "Ondas", "Wolf Cut", "Afro", "Pixie", "Topknot"
    )
    val eyeStyleLabels = listOf("Clásicos", "Almendrados", "Felinos", "Soñadores", "Alegres", "Guiño")
    val mouthStyleLabels = listOf("Sonrisa", "Risa", "Coqueta", "Pícara", "Serena", "Asombro", "Brillo")
    val glassesStyleLabels = listOf("Sin gafas", "Redondas", "Cat-Eye", "Retro", "Corazón", "Visor")
    val earringStyleLabels = listOf("Ninguno", "Aros", "Prismas", "Estrellas", "Helix")
    val outfitStyleLabels = listOf("Camiseta", "Mezclilla", "Hoodie", "Tank", "Cuello alto", "Bomber")
    val auraLabels = listOf("Sin aura", "Anillo Prisma", "Destellos", "Corona", "Corazones", "Rayos")
}

@Composable
fun PrismaAvatar(
    config: AvatarConfig,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    circular: Boolean = true,
    showPrismBorder: Boolean = false,
    contentDescriptionText: String = "Avatar personalizado de Prisma"
) {
    val shape = if (circular) CircleShape else RoundedCornerShape(24.dp)
    val borderModifier = if (showPrismBorder) {
        Modifier.border(
            width = 3.dp,
            brush = Brush.sweepGradient(
                listOf(
                    Color(0xFFFF5D9E),
                    Color(0xFFFFBE55),
                    Color(0xFF4CE8C2),
                    Color(0xFFA78BFA),
                    Color(0xFFFF5D9E),
                )
            ),
            shape = shape
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .then(borderModifier)
            .clip(shape)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPrismaAvatar(config)
        }
    }
}

private fun DrawScope.drawPrismaAvatar(config: AvatarConfig) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    val bgPair = AvatarPalettes.backgrounds[config.bgStyleIndex.coerceIn(0, AvatarPalettes.backgrounds.lastIndex)]
    val skin = AvatarPalettes.skinTones[config.skinToneIndex.coerceIn(0, AvatarPalettes.skinTones.lastIndex)]
    val skinShadow = Color(
        red = (skin.red * 0.84f).coerceIn(0f, 1f),
        green = (skin.green * 0.80f).coerceIn(0f, 1f),
        blue = (skin.blue * 0.82f).coerceIn(0f, 1f),
    )
    val hairSolid = AvatarPalettes.hairColors[config.hairColorIndex.coerceIn(0, AvatarPalettes.hairColors.lastIndex)]
    val isRainbowHair = config.hairColorIndex == 11
    val hairBrush = if (isRainbowHair) {
        Brush.linearGradient(
            listOf(Color(0xFFFF5D9E), Color(0xFFFFBE55), Color(0xFF4CE8C2), Color(0xFF5BCEFA), Color(0xFFA78BFA)),
            start = Offset(w * 0.2f, h * 0.1f),
            end = Offset(w * 0.8f, h * 0.7f)
        )
    } else {
        val highlight = Color(
            red = (hairSolid.red + 0.14f).coerceIn(0f, 1f),
            green = (hairSolid.green + 0.14f).coerceIn(0f, 1f),
            blue = (hairSolid.blue + 0.16f).coerceIn(0f, 1f),
        )
        Brush.verticalGradient(listOf(highlight, hairSolid))
    }
    val eyeColor = AvatarPalettes.eyeColors[config.eyeColorIndex.coerceIn(0, AvatarPalettes.eyeColors.lastIndex)]
    val outfitColor = AvatarPalettes.outfitColors[config.outfitColorIndex.coerceIn(0, AvatarPalettes.outfitColors.lastIndex)]

    // 1. Backdrop gradient
    drawRect(
        brush = Brush.linearGradient(
            colors = bgPair,
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )
    // Soft inner spotlight
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(cx, h * 0.42f),
            radius = w * 0.56f
        ),
        radius = w * 0.56f,
        center = Offset(cx, h * 0.42f)
    )

    // 2. Back Aura
    drawAuraBack(config.auraIndex, cx, cy, w, h)

    // 3. Back Hair Layer
    drawHairBack(config.hairStyleIndex, hairBrush, cx, cy, w, h)

    // 4. Neck & Shoulders / Outfit
    val neckW = w * 0.18f
    val neckTop = h * 0.58f
    drawRoundRect(
        color = skinShadow,
        topLeft = Offset(cx - neckW / 2f, neckTop),
        size = Size(neckW, h * 0.20f),
        cornerRadius = CornerRadius(neckW * 0.3f, neckW * 0.3f)
    )
    drawOutfit(config.outfitStyleIndex, outfitColor, skin, cx, h, w)

    // 5. Pride badge pin on outfit chest
    drawPrideBadge(config.prideBadgeIndex, cx + w * 0.15f, h * 0.85f, w * 0.12f)

    // 6. Ears & Earrings
    val earY = h * 0.47f
    val earRx = w * 0.055f
    val earRy = h * 0.07f
    drawOval(skinShadow, Offset(cx - w * 0.275f, earY - earRy), Size(earRx * 2f, earRy * 2f))
    drawOval(skinShadow, Offset(cx + w * 0.275f - earRx * 2f, earY - earRy), Size(earRx * 2f, earRy * 2f))
    drawOval(skin, Offset(cx - w * 0.268f, earY - earRy * 0.85f), Size(earRx * 1.75f, earRy * 1.7f))
    drawOval(skin, Offset(cx + w * 0.268f - earRx * 1.75f, earY - earRy * 0.85f), Size(earRx * 1.75f, earRy * 1.7f))
    drawEarrings(config.earringStyleIndex, cx, earY + earRy * 0.65f, w)

    // 7. Head Base
    val headW = w * 0.46f
    val headH = h * 0.50f
    drawOval(
        color = skin,
        topLeft = Offset(cx - headW / 2f, h * 0.20f),
        size = Size(headW, headH)
    )

    // Soft blush cheeks
    val cheekY = h * 0.515f
    drawOval(
        color = Color(0xFFFF6B95).copy(alpha = 0.26f),
        topLeft = Offset(cx - w * 0.19f, cheekY),
        size = Size(w * 0.11f, h * 0.055f)
    )
    drawOval(
        color = Color(0xFFFF6B95).copy(alpha = 0.26f),
        topLeft = Offset(cx + w * 0.08f, cheekY),
        size = Size(w * 0.11f, h * 0.055f)
    )

    // 8. Eyes & Eyebrows
    drawEyesAndBrows(config.eyeStyleIndex, eyeColor, hairSolid, cx, h, w)

    // 9. Cute Nose
    val nosePath = Path().apply {
        moveTo(cx, h * 0.455f)
        quadraticTo(cx - w * 0.025f, h * 0.505f, cx + w * 0.015f, h * 0.515f)
    }
    drawPath(nosePath, skinShadow.copy(alpha = 0.72f), style = Stroke(width = w * 0.016f, cap = StrokeCap.Round))

    // 10. Mouth
    drawMouth(config.mouthStyleIndex, cx, h * 0.58f, w)

    // 11. Front Hair Layer
    drawHairFront(config.hairStyleIndex, hairBrush, cx, h, w)

    // 12. Glasses / Eyewear
    drawGlasses(config.glassesStyleIndex, cx, h * 0.44f, w)

    // 13. Front Aura sparkles
    drawAuraFront(config.auraIndex, cx, cy, w, h)
}

private fun DrawScope.drawHairBack(style: Int, brush: Brush, cx: Float, cy: Float, w: Float, h: Float) {
    when (style) {
        1 -> { // Bob
            drawRoundRect(
                brush = brush,
                topLeft = Offset(cx - w * 0.29f, h * 0.20f),
                size = Size(w * 0.58f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
            )
        }
        2 -> { // Bouncy curls
            val centers = listOf(
                Offset(cx - w * 0.25f, h * 0.30f), Offset(cx + w * 0.25f, h * 0.30f),
                Offset(cx - w * 0.27f, h * 0.44f), Offset(cx + w * 0.27f, h * 0.44f),
                Offset(cx - w * 0.22f, h * 0.56f), Offset(cx + w * 0.22f, h * 0.56f),
                Offset(cx - w * 0.14f, h * 0.18f), Offset(cx + w * 0.14f, h * 0.18f),
            )
            centers.forEach { drawCircle(brush, radius = w * 0.12f, center = it) }
        }
        4 -> { // Space buns
            drawCircle(brush, radius = w * 0.125f, center = Offset(cx - w * 0.22f, h * 0.17f))
            drawCircle(brush, radius = w * 0.125f, center = Offset(cx + w * 0.22f, h * 0.17f))
        }
        5 -> { // Long flowing waves
            drawRoundRect(
                brush = brush,
                topLeft = Offset(cx - w * 0.31f, h * 0.20f),
                size = Size(w * 0.62f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
            )
        }
        6 -> { // Wolf cut
            val path = Path().apply {
                moveTo(cx - w * 0.28f, h * 0.26f)
                lineTo(cx - w * 0.34f, h * 0.56f)
                lineTo(cx - w * 0.24f, h * 0.52f)
                lineTo(cx - w * 0.28f, h * 0.70f)
                lineTo(cx + w * 0.28f, h * 0.70f)
                lineTo(cx + w * 0.24f, h * 0.52f)
                lineTo(cx + w * 0.34f, h * 0.56f)
                lineTo(cx + w * 0.28f, h * 0.26f)
                close()
            }
            drawPath(path, brush)
        }
        7 -> { // Afro halo
            drawCircle(brush, radius = w * 0.36f, center = Offset(cx, h * 0.32f))
        }
        9 -> { // Topknot
            drawCircle(brush, radius = w * 0.135f, center = Offset(cx, h * 0.12f))
        }
    }
}

private fun DrawScope.drawHairFront(style: Int, brush: Brush, cx: Float, h: Float, w: Float) {
    when (style) {
        0 -> { // Buzzcut fade
            drawArc(
                brush = brush,
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.23f, h * 0.18f),
                size = Size(w * 0.46f, h * 0.28f)
            )
        }
        1 -> { // Sleek Bob bangs
            val path = Path().apply {
                moveTo(cx - w * 0.27f, h * 0.35f)
                quadraticTo(cx - w * 0.24f, h * 0.14f, cx, h * 0.14f)
                quadraticTo(cx + w * 0.24f, h * 0.14f, cx + w * 0.27f, h * 0.35f)
                lineTo(cx + w * 0.20f, h * 0.36f)
                quadraticTo(cx + w * 0.05f, h * 0.31f, cx - w * 0.20f, h * 0.36f)
                close()
            }
            drawPath(path, brush)
        }
        2 -> { // Curls crown
            for (i in -2..2) {
                drawCircle(
                    brush = brush,
                    radius = w * 0.095f,
                    center = Offset(cx + i * w * 0.095f, h * 0.22f + kotlin.math.abs(i) * h * 0.025f)
                )
            }
        }
        3 -> { // Pompadour
            val path = Path().apply {
                moveTo(cx - w * 0.24f, h * 0.34f)
                quadraticTo(cx - w * 0.24f, h * 0.08f, cx + w * 0.12f, h * 0.12f)
                quadraticTo(cx + w * 0.30f, h * 0.15f, cx + w * 0.25f, h * 0.34f)
                quadraticTo(cx + w * 0.05f, h * 0.27f, cx - w * 0.24f, h * 0.34f)
                close()
            }
            drawPath(path, brush)
        }
        4, 9 -> { // Side-part bangs (space buns / topknot)
            val path = Path().apply {
                moveTo(cx - w * 0.24f, h * 0.37f)
                quadraticTo(cx - w * 0.24f, h * 0.16f, cx, h * 0.16f)
                quadraticTo(cx + w * 0.24f, h * 0.16f, cx + w * 0.24f, h * 0.37f)
                quadraticTo(cx + w * 0.08f, h * 0.28f, cx, h * 0.33f)
                quadraticTo(cx - w * 0.10f, h * 0.27f, cx - w * 0.24f, h * 0.37f)
                close()
            }
            drawPath(path, brush)
        }
        5 -> { // Flowing waves curtain
            val path = Path().apply {
                moveTo(cx - w * 0.25f, h * 0.40f)
                quadraticTo(cx - w * 0.26f, h * 0.15f, cx, h * 0.15f)
                quadraticTo(cx + w * 0.26f, h * 0.15f, cx + w * 0.25f, h * 0.40f)
                quadraticTo(cx + w * 0.10f, h * 0.29f, cx, h * 0.25f)
                quadraticTo(cx - w * 0.10f, h * 0.29f, cx - w * 0.25f, h * 0.40f)
                close()
            }
            drawPath(path, brush)
        }
        6 -> { // Edgy wolf cut fringe
            val path = Path().apply {
                moveTo(cx - w * 0.26f, h * 0.38f)
                quadraticTo(cx - w * 0.24f, h * 0.14f, cx, h * 0.14f)
                quadraticTo(cx + w * 0.24f, h * 0.14f, cx + w * 0.26f, h * 0.38f)
                lineTo(cx + w * 0.16f, h * 0.30f)
                lineTo(cx + w * 0.08f, h * 0.37f)
                lineTo(cx, h * 0.29f)
                lineTo(cx - w * 0.08f, h * 0.37f)
                lineTo(cx - w * 0.16f, h * 0.30f)
                close()
            }
            drawPath(path, brush)
        }
        7 -> { // Afro hairline soft arc
            drawArc(
                brush = brush,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.24f, h * 0.17f),
                size = Size(w * 0.48f, h * 0.28f)
            )
        }
        8 -> { // Pixie asymmetric sweep
            val path = Path().apply {
                moveTo(cx - w * 0.24f, h * 0.35f)
                quadraticTo(cx - w * 0.22f, h * 0.13f, cx + w * 0.04f, h * 0.14f)
                quadraticTo(cx + w * 0.26f, h * 0.16f, cx + w * 0.26f, h * 0.39f)
                lineTo(cx + w * 0.10f, h * 0.32f)
                lineTo(cx - w * 0.12f, h * 0.34f)
                close()
            }
            drawPath(path, brush)
        }
    }
}

private fun DrawScope.drawEyesAndBrows(
    style: Int,
    eyeColor: Color,
    hairColor: Color,
    cx: Float,
    h: Float,
    w: Float
) {
    val eyeY = h * 0.44f
    val eyeOffsetX = w * 0.105f
    val browColor = Color(
        red = (hairColor.red * 0.72f).coerceIn(0f, 1f),
        green = (hairColor.green * 0.72f).coerceIn(0f, 1f),
        blue = (hairColor.blue * 0.72f).coerceIn(0f, 1f),
    )

    // Eyebrows
    drawLine(
        color = browColor,
        start = Offset(cx - eyeOffsetX - w * 0.055f, eyeY - h * 0.068f),
        end = Offset(cx - eyeOffsetX + w * 0.05f, eyeY - h * 0.078f),
        strokeWidth = w * 0.022f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = browColor,
        start = Offset(cx + eyeOffsetX - w * 0.05f, eyeY - h * 0.078f),
        end = Offset(cx + eyeOffsetX + w * 0.055f, eyeY - h * 0.068f),
        strokeWidth = w * 0.022f,
        cap = StrokeCap.Round
    )

    val drawSingleEye = { ex: Float, wink: Boolean ->
        if (wink) {
            val arc = Path().apply {
                moveTo(ex - w * 0.045f, eyeY + h * 0.006f)
                quadraticTo(ex, eyeY - h * 0.028f, ex + w * 0.045f, eyeY + h * 0.006f)
            }
            drawPath(arc, Color(0xFF1F1627), style = Stroke(width = w * 0.024f, cap = StrokeCap.Round))
        } else {
            val rX = when (style) {
                1 -> w * 0.048f
                2 -> w * 0.050f
                else -> w * 0.043f
            }
            val rY = when (style) {
                3 -> h * 0.032f
                1 -> h * 0.038f
                else -> h * 0.044f
            }
            drawOval(Color.White, Offset(ex - rX, eyeY - rY), Size(rX * 2f, rY * 2f))
            drawCircle(eyeColor, radius = rY * 0.72f, center = Offset(ex, eyeY))
            drawCircle(Color(0xFF150E1C), radius = rY * 0.36f, center = Offset(ex, eyeY))
            drawCircle(Color.White, radius = rY * 0.22f, center = Offset(ex - rY * 0.24f, eyeY - rY * 0.28f))
            if (style == 2) { // Cat-eye winged liner
                drawLine(
                    Color(0xFF1A1023),
                    Offset(ex - rX * 0.9f, eyeY - rY * 0.4f),
                    Offset(ex + rX * 1.15f, eyeY - rY * 0.85f),
                    strokeWidth = w * 0.018f,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    if (style == 4) { // Cheerful closed arcs
        drawSingleEye(cx - eyeOffsetX, true)
        drawSingleEye(cx + eyeOffsetX, true)
    } else if (style == 5) { // Wink
        drawSingleEye(cx - eyeOffsetX, false)
        drawSingleEye(cx + eyeOffsetX, true)
    } else {
        drawSingleEye(cx - eyeOffsetX, false)
        drawSingleEye(cx + eyeOffsetX, false)
    }
}

private fun DrawScope.drawMouth(style: Int, cx: Float, my: Float, w: Float) {
    val lip = Color(0xFF9A3555)
    when (style) {
        0 -> { // Warm smile
            val path = Path().apply {
                moveTo(cx - w * 0.08f, my)
                quadraticTo(cx, my + w * 0.068f, cx + w * 0.08f, my)
            }
            drawPath(path, lip, style = Stroke(width = w * 0.022f, cap = StrokeCap.Round))
        }
        1 -> { // Big laugh
            val path = Path().apply {
                moveTo(cx - w * 0.095f, my - w * 0.01f)
                quadraticTo(cx, my + w * 0.115f, cx + w * 0.095f, my - w * 0.01f)
                close()
            }
            drawPath(path, Color(0xFF7D1E42))
            drawLine(
                Color.White,
                Offset(cx - w * 0.068f, my + w * 0.008f),
                Offset(cx + w * 0.068f, my + w * 0.008f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round
            )
        }
        2 -> { // Playful smirk
            val path = Path().apply {
                moveTo(cx - w * 0.07f, my + w * 0.01f)
                quadraticTo(cx + w * 0.02f, my + w * 0.045f, cx + w * 0.09f, my - w * 0.015f)
            }
            drawPath(path, lip, style = Stroke(width = w * 0.022f, cap = StrokeCap.Round))
        }
        3 -> { // Heart/kissy
            drawCircle(Color(0xFFFF5D9E), radius = w * 0.028f, center = Offset(cx, my + w * 0.018f))
            drawCircle(Color(0xFFFF8EC0), radius = w * 0.011f, center = Offset(cx - w * 0.007f, my + w * 0.01f))
        }
        4 -> { // Serene smile
            drawLine(
                lip,
                Offset(cx - w * 0.06f, my + w * 0.015f),
                Offset(cx + w * 0.06f, my + w * 0.015f),
                strokeWidth = w * 0.02f,
                cap = StrokeCap.Round
            )
        }
        5 -> { // Excited O
            drawOval(Color(0xFF8E244D), Offset(cx - w * 0.038f, my - w * 0.015f), Size(w * 0.076f, w * 0.062f))
        }
        else -> { // Confident grin
            val path = Path().apply {
                moveTo(cx - w * 0.088f, my + w * 0.005f)
                quadraticTo(cx, my + w * 0.065f, cx + w * 0.088f, my - w * 0.005f)
            }
            drawPath(path, Color(0xFFFF5D9E), style = Stroke(width = w * 0.025f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawGlasses(style: Int, cx: Float, gy: Float, w: Float) {
    if (style == 0) return
    val offsetX = w * 0.108f
    when (style) {
        1 -> { // Round wire glasses
            val r = w * 0.082f
            drawCircle(Color(0xFFFFD885), r, Offset(cx - offsetX, gy), style = Stroke(w * 0.016f))
            drawCircle(Color(0xFFFFD885), r, Offset(cx + offsetX, gy), style = Stroke(w * 0.016f))
            drawLine(Color(0xFFFFD885), Offset(cx - offsetX + r, gy), Offset(cx + offsetX - r, gy), w * 0.016f)
        }
        2 -> { // Cat-eye frames
            val frame = Color(0xFF1D132B)
            drawRoundRect(frame, Offset(cx - offsetX - w * 0.092f, gy - w * 0.056f), Size(w * 0.178f, w * 0.11f), CornerRadius(w * 0.045f, w * 0.045f), Stroke(w * 0.022f))
            drawRoundRect(frame, Offset(cx + offsetX - w * 0.086f, gy - w * 0.056f), Size(w * 0.178f, w * 0.11f), CornerRadius(w * 0.045f, w * 0.045f), Stroke(w * 0.022f))
            drawLine(frame, Offset(cx - w * 0.02f, gy - w * 0.01f), Offset(cx + w * 0.02f, gy - w * 0.01f), w * 0.022f)
        }
        3 -> { // Chunky retro tinted
            val lens = Color(0xFF4CE8C2).copy(alpha = 0.25f)
            val frame = Color(0xFFFA5D9E)
            drawRoundRect(lens, Offset(cx - offsetX - w * 0.085f, gy - w * 0.052f), Size(w * 0.17f, w * 0.106f), CornerRadius(w * 0.03f, w * 0.03f))
            drawRoundRect(lens, Offset(cx + offsetX - w * 0.085f, gy - w * 0.052f), Size(w * 0.17f, w * 0.106f), CornerRadius(w * 0.03f, w * 0.03f))
            drawRoundRect(frame, Offset(cx - offsetX - w * 0.085f, gy - w * 0.052f), Size(w * 0.17f, w * 0.106f), CornerRadius(w * 0.03f, w * 0.03f), Stroke(w * 0.022f))
            drawRoundRect(frame, Offset(cx + offsetX - w * 0.085f, gy - w * 0.052f), Size(w * 0.17f, w * 0.106f), CornerRadius(w * 0.03f, w * 0.03f), Stroke(w * 0.022f))
            drawLine(frame, Offset(cx - w * 0.022f, gy), Offset(cx + w * 0.022f, gy), w * 0.02f)
        }
        4 -> { // Heart tinted sunglasses
            listOf(cx - offsetX, cx + offsetX).forEach { hx ->
                val s = w * 0.085f
                drawCircle(Color(0xFFFF4D94).copy(alpha = 0.72f), s * 0.55f, Offset(hx - s * 0.42f, gy - s * 0.18f))
                drawCircle(Color(0xFFFF4D94).copy(alpha = 0.72f), s * 0.55f, Offset(hx + s * 0.42f, gy - s * 0.18f))
                val p = Path().apply {
                    moveTo(hx - s * 0.92f, gy - s * 0.02f)
                    lineTo(hx, gy + s * 0.85f)
                    lineTo(hx + s * 0.92f, gy - s * 0.02f)
                    close()
                }
                drawPath(p, Color(0xFFFF4D94).copy(alpha = 0.72f))
            }
            drawLine(Color(0xFFFFD885), Offset(cx - w * 0.025f, gy - w * 0.01f), Offset(cx + w * 0.025f, gy - w * 0.01f), w * 0.016f)
        }
        5 -> { // Futuristic star visor
            val visorBrush = Brush.horizontalGradient(
                listOf(Color(0xFF4CE8C2).copy(alpha = 0.78f), Color(0xFFA78BFA).copy(alpha = 0.78f), Color(0xFFFF5D9E).copy(alpha = 0.78f))
            )
            drawRoundRect(
                brush = visorBrush,
                topLeft = Offset(cx - w * 0.24f, gy - w * 0.058f),
                size = Size(w * 0.48f, w * 0.116f),
                cornerRadius = CornerRadius(w * 0.058f, w * 0.058f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(cx - w * 0.24f, gy - w * 0.058f),
                size = Size(w * 0.48f, w * 0.116f),
                cornerRadius = CornerRadius(w * 0.058f, w * 0.058f),
                style = Stroke(w * 0.014f)
            )
        }
    }
}

private fun DrawScope.drawEarrings(style: Int, cx: Float, ey: Float, w: Float) {
    if (style == 0) return
    val exLeft = cx - w * 0.245f
    val exRight = cx + w * 0.245f
    when (style) {
        1 -> { // Gold hoops
            drawCircle(Color(0xFFFFCE66), w * 0.032f, Offset(exLeft, ey + w * 0.022f), style = Stroke(w * 0.013f))
            drawCircle(Color(0xFFFFCE66), w * 0.032f, Offset(exRight, ey + w * 0.022f), style = Stroke(w * 0.013f))
        }
        2 -> { // Prism studs
            drawCircle(Color(0xFF4CE8C2), w * 0.022f, Offset(exLeft, ey))
            drawCircle(Color(0xFFFF5D9E), w * 0.022f, Offset(exRight, ey))
        }
        3 -> { // Dangling stars
            listOf(exLeft, exRight).forEach { x ->
                drawLine(Color(0xFFFFD885), Offset(x, ey), Offset(x, ey + w * 0.055f), w * 0.01f)
                drawStar(Offset(x, ey + w * 0.068f), w * 0.032f, Color(0xFFFFBE55))
            }
        }
        4 -> { // Silver helix cuffs
            drawCircle(Color(0xFFD6DCFF), w * 0.018f, Offset(exLeft - w * 0.012f, ey - w * 0.04f))
            drawCircle(Color(0xFFD6DCFF), w * 0.018f, Offset(exRight + w * 0.012f, ey - w * 0.04f))
            drawCircle(Color(0xFFD6DCFF), w * 0.018f, Offset(exLeft, ey))
            drawCircle(Color(0xFFD6DCFF), w * 0.018f, Offset(exRight, ey))
        }
    }
}

private fun DrawScope.drawOutfit(style: Int, color: Color, skin: Color, cx: Float, h: Float, w: Float) {
    val bodyTop = h * 0.72f
    val bodyPath = Path().apply {
        moveTo(cx - w * 0.42f, h)
        lineTo(cx - w * 0.36f, bodyTop + h * 0.06f)
        quadraticTo(cx - w * 0.24f, bodyTop - h * 0.02f, cx, bodyTop)
        quadraticTo(cx + w * 0.24f, bodyTop - h * 0.02f, cx + w * 0.36f, bodyTop + h * 0.06f)
        lineTo(cx + w * 0.42f, h)
        close()
    }
    drawPath(bodyPath, color)

    when (style) {
        0 -> { // Crew tee scoop neck
            drawOval(skin, Offset(cx - w * 0.13f, bodyTop - h * 0.05f), Size(w * 0.26f, h * 0.11f))
        }
        1 -> { // Denim jacket lapels
            drawRect(Color.White.copy(alpha = 0.85f), Offset(cx - w * 0.09f, bodyTop), Size(w * 0.18f, h * 0.30f))
            val accent = color.copy(alpha = 0.85f)
            drawLine(accent, Offset(cx - w * 0.11f, bodyTop), Offset(cx - w * 0.14f, h), w * 0.028f)
            drawLine(accent, Offset(cx + w * 0.11f, bodyTop), Offset(cx + w * 0.14f, h), w * 0.028f)
        }
        2 -> { // Hoodie drawstrings
            drawArc(
                Color.Black.copy(alpha = 0.16f),
                0f, 180f, false,
                Offset(cx - w * 0.16f, bodyTop - h * 0.02f),
                Size(w * 0.32f, h * 0.11f),
                style = Stroke(w * 0.03f, cap = StrokeCap.Round)
            )
            drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - w * 0.08f, bodyTop + h * 0.07f), Offset(cx - w * 0.08f, h * 0.90f), w * 0.016f, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(cx + w * 0.08f, bodyTop + h * 0.07f), Offset(cx + w * 0.08f, h * 0.90f), w * 0.016f, StrokeCap.Round)
        }
        3 -> { // Ribbed tank
            drawOval(skin, Offset(cx - w * 0.16f, bodyTop - h * 0.06f), Size(w * 0.32f, h * 0.15f))
            drawLine(Color.White.copy(alpha = 0.15f), Offset(cx - w * 0.08f, h * 0.80f), Offset(cx - w * 0.08f, h), w * 0.01f)
            drawLine(Color.White.copy(alpha = 0.15f), Offset(cx + w * 0.08f, h * 0.80f), Offset(cx + w * 0.08f, h), w * 0.01f)
        }
        4 -> { // Turtleneck
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - w * 0.125f, h * 0.65f),
                size = Size(w * 0.25f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            drawLine(Color.White.copy(alpha = 0.18f), Offset(cx - w * 0.11f, h * 0.71f), Offset(cx + w * 0.11f, h * 0.71f), w * 0.012f)
        }
        5 -> { // Varsity bomber stripe
            drawLine(Color.White.copy(alpha = 0.8f), Offset(cx, bodyTop), Offset(cx, h), w * 0.02f)
            drawCircle(Color.White.copy(alpha = 0.85f), w * 0.016f, Offset(cx, bodyTop + h * 0.08f))
            drawCircle(Color.White.copy(alpha = 0.85f), w * 0.016f, Offset(cx, bodyTop + h * 0.16f))
        }
    }
}

private fun DrawScope.drawPrideBadge(badgeIndex: Int, bx: Float, by: Float, size: Float) {
    val flag = AvatarPalettes.prideFlags.getOrNull(badgeIndex) ?: return
    if (flag.second.isEmpty()) return
    val stripes = flag.second
    val r = size / 2f
    val left = bx - r
    val top = by - r * 0.72f
    val badgeH = size * 0.72f
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(left - 2f, top - 2f),
        size = Size(size + 4f, badgeH + 4f),
        cornerRadius = CornerRadius(size * 0.22f, size * 0.22f)
    )
    val stripeH = badgeH / stripes.size
    stripes.forEachIndexed { idx, col ->
        drawRect(
            color = col,
            topLeft = Offset(left, top + idx * stripeH),
            size = Size(size, stripeH + 0.5f)
        )
    }
}

private fun DrawScope.drawAuraBack(auraIndex: Int, cx: Float, cy: Float, w: Float, h: Float) {
    when (auraIndex) {
        1 -> { // Prism ring
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(Color(0xFFFF5D9E), Color(0xFFFFBE55), Color(0xFF4CE8C2), Color(0xFFA78BFA), Color(0xFFFF5D9E))
                ),
                radius = w * 0.42f,
                center = Offset(cx, h * 0.43f),
                style = Stroke(width = w * 0.028f)
            )
        }
        5 -> { // Aurora rays
            for (i in 0 until 8) {
                rotate(degrees = i * 45f, pivot = Offset(cx, h * 0.43f)) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.14f),
                        start = Offset(cx, h * 0.04f),
                        end = Offset(cx, h * 0.82f),
                        strokeWidth = w * 0.045f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawAuraFront(auraIndex: Int, cx: Float, cy: Float, w: Float, h: Float) {
    when (auraIndex) {
        2 -> { // Floating sparkles
            drawStar(Offset(w * 0.16f, h * 0.20f), w * 0.055f, Color(0xFFFFD885))
            drawStar(Offset(w * 0.84f, h * 0.24f), w * 0.045f, Color(0xFF4CE8C2))
            drawStar(Offset(w * 0.14f, h * 0.62f), w * 0.036f, Color(0xFFFF5D9E))
            drawStar(Offset(w * 0.86f, h * 0.66f), w * 0.040f, Color.White.copy(alpha = 0.9f))
        }
        3 -> { // Star halo
            drawOval(
                color = Color(0xFFFFD466),
                topLeft = Offset(cx - w * 0.20f, h * 0.06f),
                size = Size(w * 0.40f, h * 0.075f),
                style = Stroke(width = w * 0.022f)
            )
        }
        4 -> { // Heart confetti
            listOf(
                Triple(w * 0.16f, h * 0.22f, Color(0xFFFF5D9E)),
                Triple(w * 0.84f, h * 0.20f, Color(0xFFFFBE55)),
                Triple(w * 0.86f, h * 0.54f, Color(0xFF4CE8C2)),
            ).forEach { (x, y, c) ->
                val s = w * 0.032f
                drawCircle(c, s * 0.55f, Offset(x - s * 0.4f, y))
                drawCircle(c, s * 0.55f, Offset(x + s * 0.4f, y))
                val p = Path().apply {
                    moveTo(x - s * 0.92f, y + s * 0.1f)
                    lineTo(x, y + s * 1.15f)
                    lineTo(x + s * 0.92f, y + s * 0.1f)
                    close()
                }
                drawPath(p, c)
            }
        }
    }
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    val path = Path()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) radius else radius * 0.34f
        val angle = Math.toRadians((i * 45 - 90).toDouble())
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}
