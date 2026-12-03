package com.kinoteka.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kinoteka.app.R
import com.kinoteka.app.data.AppTheme
import kotlin.math.roundToInt

// Украшения темы «Змея». Картинки готовит art/tools/clean_theme.py.

val SerpentCream = Color(0xFFEDE6C8)
private val SerpentGold = Color(0xFFB9AE82)
private val SerpentGlow = Color(0xFF9BD587)
private val SerpentBar = Color(0xFF040805)

/** Граница в верхней картинке: левее — змея с листьями, правее — дым. */
private const val TOP_SPLIT = 0.61f

private val BAR_TOP = 14.dp
private val BAR_HEIGHT = 66.dp
private val BAR_BOTTOM = 6.dp

/** Середина нижнего меню в нижней картинке, доля её высоты. */
private const val BAR_CENTER_IN_ART = 312f / 615f

@Composable
fun isSerpent(): Boolean = LocalAppTheme.current == AppTheme.SERPENT

/** Фон экранов-вкладок: в теме «Змея» прозрачный, чтобы был виден общий фон с дымом. */
@Composable
fun tabContainerColor(): Color = if (isSerpent()) Color.Transparent else MaterialTheme.colorScheme.background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun tabTopBarColors(): TopAppBarColors =
    if (isSerpent()) TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent, scrolledContainerColor = Color.Transparent)
    else TopAppBarDefaults.topAppBarColors()

private val LocalArtWidth = compositionLocalOf { 0f }

/**
 * Считает ширину арта (px) по реальному размеру приложения: на телефоне — весь экран,
 * на планшете и боком — меньше, чтобы шапка не съедала место.
 */
@Composable
fun SerpentArtScope(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cap = with(LocalDensity.current) { 500.dp.toPx() }
        val width = minOf(constraints.maxWidth.toFloat(), cap, constraints.maxHeight * 0.6f)
        CompositionLocalProvider(LocalArtWidth provides width, content = content)
    }
}

private fun DrawScope.drawPart(image: ImageBitmap, fromX: Float, toX: Float, left: Float, top: Float, k: Float, alpha: Float = 1f) {
    val x0 = (image.width * fromX).roundToInt()
    val x1 = (image.width * toX).roundToInt()
    drawImage(
        image,
        srcOffset = IntOffset(x0, 0),
        srcSize = IntSize(x1 - x0, image.height),
        dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
        dstSize = IntSize(((x1 - x0) * k).roundToInt(), (image.height * k).roundToInt()),
        alpha = alpha,
    )
}

/** На широком экране картинка не доходит до середины — её внутренний край плавно гаснет. */
private fun DrawScope.fadeInnerEdge(x: Float, towardsRight: Boolean, top: Float, height: Float) {
    val w = 70.dp.toPx()
    val left = if (towardsRight) x - w else x
    val colors = listOf(Color(0x00030604), Color(0xFF030604))
    drawRect(
        Brush.horizontalGradient(if (towardsRight) colors else colors.reversed(), left, left + w),
        // Пиксель запаса, чтобы не осталось тонкой линии по краю.
        topLeft = Offset(if (towardsRight) left else left - 2f, top),
        size = Size(w + 2f, height),
    )
}

/** Общий фон: дым сверху и сбоку, листья вокруг нижнего меню. [barHeight] — высота меню вместе с кнопками телефона. */
@Composable
fun SerpentBackground(barHeight: Dp) {
    val top = ImageBitmap.imageResource(R.drawable.serpent_top)
    val bottom = ImageBitmap.imageResource(R.drawable.serpent_bottom)
    val art = LocalArtWidth.current
    Canvas(Modifier.fillMaxSize()) {
        val k = art / top.width
        val wide = size.width > art + 2f
        val smokeW = top.width * (1 - TOP_SPLIT) * k
        drawPart(top, TOP_SPLIT, 1f, size.width - smokeW, 0f, k)
        fadeInnerEdge(size.width - smokeW, false, 0f, top.height * k)
        // Тот же дым зеркально — у левого края посередине экрана.
        scale(-1f, 1f, pivot = Offset(size.width / 2, 0f)) {
            drawPart(top, TOP_SPLIT, 1f, size.width - smokeW, size.height * 0.42f, k, alpha = 0.7f)
            fadeInnerEdge(size.width - smokeW, false, size.height * 0.42f, top.height * k)
        }
        val center = size.height - (barHeight - BAR_TOP - BAR_HEIGHT / 2).toPx()
        val y = center - bottom.height * k * BAR_CENTER_IN_ART
        drawPart(bottom, 0f, 0.5f, 0f, y, k)
        drawPart(bottom, 0.5f, 1f, size.width - bottom.width * 0.5f * k, y, k)
        if (wide) {
            fadeInnerEdge(bottom.width * 0.5f * k, true, y, bottom.height * k)
            fadeInnerEdge(size.width - bottom.width * 0.5f * k, false, y, bottom.height * k)
        }
    }
}

/** Шапка главной: змея в листьях слева, [actions] — кнопки справа. */
@Composable
fun SerpentHeader(actions: @Composable BoxScope.() -> Unit) {
    val top = ImageBitmap.imageResource(R.drawable.serpent_top)
    val art = LocalArtWidth.current
    val height = with(LocalDensity.current) { (art * top.height / top.width * 0.97f).toDp() }
    Box(Modifier.fillMaxWidth().height(height)) {
        Canvas(Modifier.fillMaxSize()) {
            val k = art / top.width
            val smokeX = size.width - top.width * (1 - TOP_SPLIT) * k
            drawPart(top, 0f, TOP_SPLIT, 0f, 0f, k)
            drawPart(top, TOP_SPLIT, 1f, smokeX, 0f, k)
            if (size.width > art + 2f) {
                fadeInnerEdge(top.width * TOP_SPLIT * k, true, 0f, top.height * k)
                fadeInnerEdge(smokeX, false, 0f, top.height * k)
            }
        }
        actions()
    }
}

private fun star(c: Offset, r: Float) = Path().apply {
    val n = r * 0.16f
    moveTo(c.x, c.y - r)
    quadraticTo(c.x + n, c.y - n, c.x + r * 0.8f, c.y)
    quadraticTo(c.x + n, c.y + n, c.x, c.y + r)
    quadraticTo(c.x - n, c.y + n, c.x - r * 0.8f, c.y)
    quadraticTo(c.x - n, c.y - n, c.x, c.y - r)
    close()
}

private fun DrawScope.drawStar(c: Offset, r: Float) {
    drawPath(star(c, r), SerpentBar)
    drawPath(star(c, r), SerpentCream, style = Stroke(1.2.dp.toPx()))
}

/** Тонкая золотая линия со звёздочкой посередине — над каждой подборкой. */
@Composable
fun SerpentDivider(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(18.dp)) {
        val c = center
        val gap = 12.dp.toPx()
        val w = 1.dp.toPx()
        drawLine(Brush.horizontalGradient(listOf(Color.Transparent, SerpentGold), 0f, c.x - gap), Offset(0f, c.y), Offset(c.x - gap, c.y), w)
        drawLine(Brush.horizontalGradient(listOf(SerpentGold, Color.Transparent), c.x + gap, size.width), Offset(c.x + gap, c.y), Offset(size.width, c.y), w)
        drawStar(c, 8.dp.toPx())
    }
}

/** Рамка постеров. */
val SerpentPosterBorder = BorderStroke(1.dp, Brush.verticalGradient(listOf(SerpentGold.copy(alpha = 0.55f), SerpentGold.copy(alpha = 0.2f))))

/** Мягкое зелёное свечение вокруг выбранной кнопки. */
private fun DrawScope.drawGlow(radius: Float) {
    for (i in 1..6) {
        val grow = i * 1.6.dp.toPx()
        drawRoundRect(
            SerpentGlow.copy(alpha = 0.16f * (1f - i / 7f)),
            topLeft = Offset(-grow, -grow),
            size = Size(size.width + grow * 2, size.height + grow * 2),
            cornerRadius = CornerRadius(radius + grow),
        )
    }
}

/** Кнопка раздела: тонкая золотая рамка, выбранная светится. */
@Composable
fun SerpentChip(label: String, icon: ImageVector?, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        Modifier
            .padding(vertical = 6.dp)
            .height(40.dp)
            .drawBehind {
                val r = size.height / 2
                if (selected) drawGlow(r)
                drawRoundRect(SerpentBar, cornerRadius = CornerRadius(r))
                drawRoundRect(
                    if (selected) SerpentCream else SerpentGold.copy(alpha = 0.55f),
                    cornerRadius = CornerRadius(r),
                    style = Stroke((if (selected) 1.6.dp else 1.dp).toPx()),
                )
            }
            .clip(shape)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp), tint = if (selected) SerpentCream else SerpentGold)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = SerpentCream, maxLines = 1)
    }
}

class SerpentTab(val label: String, val icon: ImageVector, val selected: Boolean, val onClick: () -> Unit)

/** Нижнее меню: «таблетка» с золотой рамкой и звёздочкой, выбранная вкладка подсвечена. */
@Composable
fun SerpentNavBar(tabs: List<SerpentTab>) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 10.dp, end = 10.dp, top = BAR_TOP, bottom = BAR_BOTTOM)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(BAR_HEIGHT)
                .drawBehind {
                    val r = CornerRadius(size.height / 2)
                    drawRoundRect(SerpentBar, cornerRadius = r)
                    drawRoundRect(SerpentGold.copy(alpha = 0.75f), cornerRadius = r, style = Stroke(1.dp.toPx()))
                    // Звёздочка посередине сверху, под ней рамка прерывается.
                    val c = Offset(size.width / 2, 0f)
                    drawLine(SerpentBar, Offset(c.x - 13.dp.toPx(), 0f), Offset(c.x + 13.dp.toPx(), 0f), 3.dp.toPx())
                    drawStar(c, 8.dp.toPx())
                }
                .padding(horizontal = 8.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            tabs.forEach { tab ->
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = 5.dp)
                        .drawBehind {
                            if (!tab.selected) return@drawBehind
                            val r = CornerRadius(size.height / 2)
                            val ring = Size(minOf(size.width, 132.dp.toPx()), size.height)
                            val at = Offset((size.width - ring.width) / 2, 0f)
                            drawRoundRect(Brush.radialGradient(listOf(SerpentGlow.copy(alpha = 0.28f), SerpentGlow.copy(alpha = 0.04f)), center, ring.width * 0.6f), at, ring, r)
                            drawRoundRect(SerpentGlow.copy(alpha = 0.4f), at, ring, r, style = Stroke(1.dp.toPx()))
                        }
                        .selectable(tab.selected, remember { MutableInteractionSource() }, indication = null, role = Role.Tab, onClick = tab.onClick),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(tab.icon, null, Modifier.size(24.dp), tint = if (tab.selected) SerpentCream else SerpentGold)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (tab.selected) SerpentGlow else SerpentGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
