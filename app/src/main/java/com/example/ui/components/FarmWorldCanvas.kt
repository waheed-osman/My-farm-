package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AnimalType
import com.example.game.CropId
import com.example.game.CropsData
import com.example.game.FarmAnimal
import com.example.game.FarmWorldState
import com.example.game.GameLogic
import com.example.game.SoilPlot
import com.example.game.WorldFloatingPopup
import com.example.ui.theme.CrispCream
import com.example.ui.theme.DeepForest
import com.example.ui.theme.InkBrown
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.MeadowGlow
import com.example.ui.theme.SoftSunbeam
import com.example.ui.theme.SunbeamGold
import com.example.ui.theme.WarmParchment
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val WORLD_WIDTH_DP = 1040.dp
private val WORLD_HEIGHT_DP = 1320.dp

@Composable
fun FarmWorldCanvas(
    world: FarmWorldState,
    floatingPopups: List<WorldFloatingPopup>,
    onPlotTapped: (Int) -> Unit,
    onAnimalTapped: (String) -> Unit,
    onBarnTapped: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val worldWidthPx = with(density) { WORLD_WIDTH_DP.toPx() }
    val worldHeightPx = with(density) { WORLD_HEIGHT_DP.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF63AA52))
    ) {
        val viewW = with(density) { maxWidth.toPx() }
        val viewH = with(density) { maxHeight.toPx() }

        var zoom by remember { mutableFloatStateOf(0.92f) }
        var panX by remember { mutableFloatStateOf(-220f) }
        var panY by remember { mutableFloatStateOf(-140f) }
        var initialized by remember { mutableStateOf(false) }

        LaunchedEffect(viewW, viewH) {
            if (!initialized && viewW > 0f && viewH > 0f) {
                panX = -((worldWidthPx * zoom - viewW) * 0.48f).coerceAtLeast(0f)
                panY = -((worldHeightPx * zoom - viewH) * 0.24f).coerceAtLeast(0f)
                initialized = true
            }
        }

        fun clampPan(nx: Float, ny: Float, targetZoom: Float): Pair<Float, Float> {
            val scaledW = worldWidthPx * targetZoom
            val scaledH = worldHeightPx * targetZoom
            val minX = (viewW - scaledW).coerceAtMost(0f)
            val minY = (viewH - scaledH).coerceAtMost(0f)
            return Pair(nx.coerceIn(minX, 0f), ny.coerceIn(minY, 0f))
        }

        val infinite = rememberInfiniteTransition(label = "worldLiving")
        val ripplePhase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ripple"
        )
        val readyBounce by infinite.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650),
                repeatMode = RepeatMode.Reverse
            ),
            label = "readyBounce"
        )

        // Pannable & Zoomable World Viewport
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(viewW, viewH) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val nextZoom = (zoom * gestureZoom).coerceIn(0.65f, 1.45f)
                        val (cx, cy) = clampPan(panX + pan.x, panY + pan.y, nextZoom)
                        zoom = nextZoom
                        panX = cx
                        panY = cy
                    }
                }
        ) {
            Box(
                modifier = Modifier
                    .size(WORLD_WIDTH_DP, WORLD_HEIGHT_DP)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0f)
                        translationX = panX
                        translationY = panY
                        scaleX = zoom
                        scaleY = zoom
                    }
            ) {
                // 1. Lush Terrain, Dirt Paths, Pond, Trees, Fences
                WorldTerrainLayer(ripplePhase = ripplePhase)

                // 2. Red Barn Building (Tap to open Barn & Market!)
                RedBarnBuilding(
                    itemCount = world.barn.totalItems(),
                    onClick = onBarnTapped,
                    modifier = Modifier
                        .offset(x = 395.dp, y = 95.dp)
                        .testTag("world_barn_building")
                )

                // 3. Crop Field Zone (20 plots: 12 starter + 8 expandable)
                CropFieldZone(
                    plots = world.plots,
                    expandMode = world.expandMode,
                    readyBounce = readyBounce,
                    floatingPopups = floatingPopups,
                    onPlotTapped = onPlotTapped,
                    modifier = Modifier.offset(x = 135.dp, y = 345.dp)
                )

                // 4. Fenced Chicken Coop (قن الدجاج)
                AnimalEnclosureZone(
                    titleArabic = "قن الدجاج",
                    widthDp = 340.dp,
                    heightDp = 235.dp,
                    isCoop = true,
                    animals = world.animals.filter { it.type == AnimalType.CHICKEN },
                    readyBounce = readyBounce,
                    ripplePhase = ripplePhase,
                    floatingPopups = floatingPopups,
                    onAnimalTapped = onAnimalTapped,
                    modifier = Modifier.offset(x = 130.dp, y = 785.dp)
                )

                // 5. Fenced Cow & Sheep Pasture (مرعى الأبقار والأغنام)
                AnimalEnclosureZone(
                    titleArabic = "مرعى الأبقار والأغنام",
                    widthDp = 420.dp,
                    heightDp = 255.dp,
                    isCoop = false,
                    animals = world.animals.filter { it.type == AnimalType.COW || it.type == AnimalType.SHEEP },
                    readyBounce = readyBounce,
                    ripplePhase = ripplePhase,
                    floatingPopups = floatingPopups,
                    onAnimalTapped = onAnimalTapped,
                    modifier = Modifier.offset(x = 515.dp, y = 770.dp)
                )
            }
        }

        // Optional Zoom Controls (+/- and Recenter) floating cleanly on the side
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ZoomPillButton(
                icon = Icons.Rounded.Add,
                contentDesc = "تكبير الخريطة",
                onClick = {
                    val next = (zoom + 0.16f).coerceAtMost(1.45f)
                    val (cx, cy) = clampPan(panX, panY, next)
                    zoom = next
                    panX = cx
                    panY = cy
                }
            )
            ZoomPillButton(
                icon = Icons.Rounded.Remove,
                contentDesc = "تصغير الخريطة",
                onClick = {
                    val next = (zoom - 0.16f).coerceAtLeast(0.65f)
                    val (cx, cy) = clampPan(panX, panY, next)
                    zoom = next
                    panX = cx
                    panY = cy
                }
            )
            ZoomPillButton(
                icon = Icons.Rounded.MyLocation,
                contentDesc = "وسط المزرعة",
                onClick = {
                    val targetZoom = 0.92f
                    val tx = -((worldWidthPx * targetZoom - viewW) * 0.48f).coerceAtLeast(0f)
                    val ty = -((worldHeightPx * targetZoom - viewH) * 0.24f).coerceAtLeast(0f)
                    val (cx, cy) = clampPan(tx, ty, targetZoom)
                    zoom = targetZoom
                    panX = cx
                    panY = cy
                }
            )
        }
    }
}

@Composable
private fun ZoomPillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = CrispCream.copy(alpha = 0.88f),
        shadowElevation = 4.dp,
        modifier = Modifier.size(38.dp)
    ) {
        IconButton(onClick = onClick, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = DeepForest,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun WorldTerrainLayer(ripplePhase: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Base lush meadow grass gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF83CA67),
                    Color(0xFF6BB756),
                    Color(0xFF5BA74A)
                )
            )
        )

        // Soft sunlit meadow patches
        drawCircle(
            color = Color(0xFF96D977).copy(alpha = 0.45f),
            radius = 340f,
            center = Offset(w * 0.48f, h * 0.36f)
        )
        drawCircle(
            color = Color(0xFF89CE6A).copy(alpha = 0.40f),
            radius = 320f,
            center = Offset(w * 0.65f, h * 0.72f)
        )

        // Winding warm dirt roads connecting Barn -> Crop Field -> Animal Zones -> Pond
        val mainRoad = Path().apply {
            moveTo(w * 0.48f, h * 0.22f)
            quadraticTo(w * 0.56f, h * 0.32f, w * 0.69f, h * 0.44f)
            quadraticTo(w * 0.72f, h * 0.56f, w * 0.46f, h * 0.60f)
            quadraticTo(w * 0.26f, h * 0.63f, w * 0.28f, h * 0.72f)
        }
        drawPath(
            path = mainRoad,
            color = Color(0xFFC59E6E),
            style = Stroke(width = 62f, cap = StrokeCap.Round)
        )
        drawPath(
            path = mainRoad,
            color = Color(0xFFD9B684),
            style = Stroke(width = 44f, cap = StrokeCap.Round)
        )

        // Branch road to Cow & Sheep Pasture
        val pastureRoad = Path().apply {
            moveTo(w * 0.46f, h * 0.59f)
            quadraticTo(w * 0.64f, h * 0.61f, w * 0.68f, h * 0.66f)
        }
        drawPath(
            path = pastureRoad,
            color = Color(0xFFC59E6E),
            style = Stroke(width = 52f, cap = StrokeCap.Round)
        )
        drawPath(
            path = pastureRoad,
            color = Color(0xFFD9B684),
            style = Stroke(width = 36f, cap = StrokeCap.Round)
        )

        // Small Shimmering Pond (upper right of the farm)
        val pondCenter = Offset(w * 0.80f, h * 0.23f)
        drawOval(
            color = Color(0xFFA0855B),
            topLeft = Offset(pondCenter.x - 142f, pondCenter.y - 86f),
            size = Size(284f, 172f)
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF5DC4EC), Color(0xFF3396C7)),
                center = pondCenter,
                radius = 150f
            ),
            topLeft = Offset(pondCenter.x - 130f, pondCenter.y - 76f),
            size = Size(260f, 152f)
        )
        // Animated water ripples & lily pads
        val rScale = 0.7f + 0.3f * sin(ripplePhase.toDouble()).toFloat()
        drawOval(
            color = Color.White.copy(alpha = 0.28f),
            topLeft = Offset(pondCenter.x - 50f * rScale, pondCenter.y - 22f * rScale),
            size = Size(100f * rScale, 44f * rScale),
            style = Stroke(width = 3f)
        )
        drawCircle(color = Color(0xFF47A447), radius = 16f, center = Offset(pondCenter.x - 65f, pondCenter.y + 20f))
        drawCircle(color = Color(0xFFFFD1DC), radius = 6f, center = Offset(pondCenter.x - 65f, pondCenter.y + 18f))
        drawCircle(color = Color(0xFF47A447), radius = 13f, center = Offset(pondCenter.x + 62f, pondCenter.y - 18f))

        // Lush Trees framing the farm edges
        val treePositions = listOf(
            Offset(w * 0.08f, h * 0.12f),
            Offset(w * 0.16f, h * 0.18f),
            Offset(w * 0.07f, h * 0.36f),
            Offset(w * 0.08f, h * 0.62f),
            Offset(w * 0.90f, h * 0.11f),
            Offset(w * 0.92f, h * 0.42f),
            Offset(w * 0.91f, h * 0.60f),
            Offset(w * 0.12f, h * 0.92f),
            Offset(w * 0.88f, h * 0.92f),
            Offset(w * 0.50f, h * 0.95f)
        )
        treePositions.forEachIndexed { idx, pos ->
            drawCozyTree(pos, scale = if (idx % 2 == 0) 1.0f else 0.86f, hasApples = idx % 3 == 0)
        }

        // Tiny scattered wildflowers
        val flowers = listOf(
            Offset(w * 0.25f, h * 0.14f) to Color(0xFFFFF1A8),
            Offset(w * 0.65f, h * 0.15f) to Color(0xFFFFC9B5),
            Offset(w * 0.85f, h * 0.38f) to Color(0xFFFFF1A8),
            Offset(w * 0.10f, h * 0.50f) to Color(0xFFFFFFFF),
            Offset(w * 0.44f, h * 0.86f) to Color(0xFFFFC9B5),
            Offset(w * 0.72f, h * 0.92f) to Color(0xFFFFF1A8)
        )
        flowers.forEach { (pt, col) ->
            drawCircle(color = Color(0xFF3E7F34), radius = 8f, center = pt)
            drawCircle(color = col, radius = 5f, center = pt.copy(y = pt.y - 3f))
        }
    }
}

private fun DrawScope.drawCozyTree(center: Offset, scale: Float, hasApples: Boolean) {
    // Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.14f),
        topLeft = Offset(center.x - 42f * scale, center.y + 18f * scale),
        size = Size(84f * scale, 28f * scale)
    )
    // Trunk
    drawRoundRect(
        color = Color(0xFF7B4E2D),
        topLeft = Offset(center.x - 10f * scale, center.y - 6f * scale),
        size = Size(20f * scale, 40f * scale),
        cornerRadius = CornerRadius(6f, 6f)
    )
    // Foliage puffs
    drawCircle(color = Color(0xFF2D6E33), radius = 36f * scale, center = Offset(center.x, center.y - 26f * scale))
    drawCircle(color = Color(0xFF3E8B42), radius = 30f * scale, center = Offset(center.x - 20f * scale, center.y - 16f * scale))
    drawCircle(color = Color(0xFF479A4A), radius = 28f * scale, center = Offset(center.x + 20f * scale, center.y - 16f * scale))
    drawCircle(color = Color(0xFF5BB257), radius = 24f * scale, center = Offset(center.x, center.y - 34f * scale))

    if (hasApples) {
        drawCircle(color = Color(0xFFE64A3B), radius = 5f * scale, center = Offset(center.x - 14f * scale, center.y - 22f * scale))
        drawCircle(color = Color(0xFFE64A3B), radius = 5f * scale, center = Offset(center.x + 15f * scale, center.y - 18f * scale))
        drawCircle(color = Color(0xFFE64A3B), radius = 4.5f * scale, center = Offset(center.x + 2f * scale, center.y - 38f * scale))
    }
}

@Composable
private fun RedBarnBuilding(
    itemCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(165.dp, 140.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Ground shadow
                drawOval(
                    color = Color.Black.copy(alpha = 0.16f),
                    topLeft = Offset(w * 0.08f, h * 0.84f),
                    size = Size(w * 0.84f, h * 0.14f)
                )
                // Barn body
                drawRoundRect(
                    color = Color(0xFFC53B2B),
                    topLeft = Offset(w * 0.14f, h * 0.42f),
                    size = Size(w * 0.72f, h * 0.48f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Barn Roof
                val roof = Path().apply {
                    moveTo(w * 0.06f, h * 0.46f)
                    lineTo(w * 0.24f, h * 0.18f)
                    lineTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.76f, h * 0.18f)
                    lineTo(w * 0.94f, h * 0.46f)
                    close()
                }
                drawPath(roof, Color(0xFF7D3422))
                drawPath(
                    path = roof,
                    color = Color(0xFFF6E9D7),
                    style = Stroke(width = 4f)
                )
                // Hay loft window
                drawRoundRect(
                    color = Color(0xFF472816),
                    topLeft = Offset(w * 0.42f, h * 0.24f),
                    size = Size(w * 0.16f, h * 0.14f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                // Big Barn Double Doors with white X
                drawRoundRect(
                    color = Color(0xFFA02B1E),
                    topLeft = Offset(w * 0.34f, h * 0.54f),
                    size = Size(w * 0.32f, h * 0.36f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRect(
                    color = Color(0xFFF9F1E4),
                    topLeft = Offset(w * 0.34f, h * 0.54f),
                    size = Size(w * 0.32f, h * 0.36f),
                    style = Stroke(width = 4f)
                )
                drawLine(Color(0xFFF9F1E4), Offset(w * 0.50f, h * 0.54f), Offset(w * 0.50f, h * 0.90f), strokeWidth = 3f)
                drawLine(Color(0xFFF9F1E4), Offset(w * 0.34f, h * 0.54f), Offset(w * 0.66f, h * 0.90f), strokeWidth = 3f)
                drawLine(Color(0xFFF9F1E4), Offset(w * 0.66f, h * 0.54f), Offset(w * 0.34f, h * 0.90f), strokeWidth = 3f)
            }
        }
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = CrispCream.copy(alpha = 0.94f),
            shadowElevation = 4.dp
        ) {
            Text(
                text = "المخزن ($itemCount)",
                style = MaterialTheme.typography.labelLarge,
                color = DeepForest,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun CropFieldZone(
    plots: List<SoilPlot>,
    expandMode: Boolean,
    readyBounce: Float,
    floatingPopups: List<WorldFloatingPopup>,
    onPlotTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = CrispCream.copy(alpha = 0.88f),
            shadowElevation = 2.dp
        ) {
            Text(
                text = "منطقة الزراعة",
                style = MaterialTheme.typography.labelLarge,
                color = DeepForest,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (r in 0 until GameLogic.FIELD_ROWS) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0 until GameLogic.FIELD_COLS) {
                        val plot = plots.find { it.row == r && it.col == c }
                        if (plot != null) {
                            WorldSoilPlotTile(
                                plot = plot,
                                expandMode = expandMode,
                                readyBounce = readyBounce,
                                popups = floatingPopups.filter { it.plotId == plot.id },
                                onClick = { onPlotTapped(plot.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldSoilPlotTile(
    plot: SoilPlot,
    expandMode: Boolean,
    readyBounce: Float,
    popups: List<WorldFloatingPopup>,
    onClick: () -> Unit
) {
    val crop = plot.plantedCropId?.let(CropsData::crop)
    val isReady = GameLogic.isPlotReady(plot)
    val progress = if (crop != null && crop.growthDurationSec > 0) {
        (plot.elapsedGrowthSec.toFloat() / crop.growthDurationSec).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = Modifier
            .size(width = 86.dp, height = 78.dp)
            .testTag("world_plot_${plot.id}")
    ) {
        if (!plot.isUnlocked) {
            // Expandable grassy patch with corner stakes
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (expandMode) Color(0xFF9DE07E).copy(alpha = 0.72f)
                        else Color(0xFF6AB455).copy(alpha = 0.45f)
                    )
                    .border(
                        width = if (expandMode) 2.dp else 1.dp,
                        color = if (expandMode) SunbeamGold else Color(0xFF4C8E3D).copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "أرض مقفلة",
                        tint = if (expandMode) InkBrown else DeepForest.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp)
                    )
                    if (expandMode) {
                        Text(
                            text = "${plot.unlockCost}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkBrown
                        )
                    }
                }
            }
        } else {
            // Rich isometric-feel tilled earth plot (NO cluttering numbers!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(3.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF4E311D)) // 3D earth lip
                    .border(
                        width = if (isReady) 2.dp else 1.dp,
                        color = if (isReady) SunbeamGold else Color(0xFF3E2616),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(onClick = onClick)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 5.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF815636), Color(0xFF6A4328))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Tilled soil ridges
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        for (i in 1..3) {
                            val y = h * (0.20f * i + 0.12f)
                            drawLine(
                                color = Color(0xFF53331C),
                                start = Offset(w * 0.14f, y),
                                end = Offset(w * 0.86f, y),
                                strokeWidth = 4f,
                                cap = StrokeCap.Round
                            )
                        }
                        if (isReady) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(SunbeamGold.copy(alpha = 0.35f), Color.Transparent)
                                ),
                                radius = w * 0.6f,
                                center = Offset(w / 2f, h / 2f)
                            )
                        }
                    }

                    if (crop != null) {
                        val stage = when {
                            isReady -> 3
                            progress >= 0.40f -> 2
                            else -> 1
                        }
                        val bounceOffset = if (isReady) readyBounce.roundToInt() else 0
                        Box(
                            modifier = Modifier
                                .fillMaxSize(0.84f)
                                .offset { IntOffset(0, bounceOffset) },
                            contentAlignment = Alignment.Center
                        ) {
                            CropFieldArt(cropId = crop.id, stage = stage)
                        }
                    }
                }
            }
        }

        // Floating "+1" / "+Coins" popup
        popups.forEach { popup ->
            WorldFloatingBadge(text = popup.text, effectKey = popup.id)
        }
    }
}

@Composable
private fun CropFieldArt(cropId: CropId, stage: Int) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        when (stage) {
            1 -> {
                // Stage 1: Seed & tiny baby sprout
                drawOval(Color(0xFF452815), Offset(cx - w * 0.24f, h * 0.68f), Size(w * 0.48f, h * 0.18f))
                drawLine(Color(0xFF83DF7D), Offset(cx, h * 0.72f), Offset(cx, h * 0.46f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawOval(Color(0xFF96ED8E), Offset(cx - 12f, h * 0.42f), Size(12f, 8f))
                drawOval(Color(0xFF6DD16A), Offset(cx, h * 0.42f), Size(12f, 8f))
            }
            2 -> {
                // Stage 2: Growing leafy plant
                drawLine(Color(0xFF4EA94F), Offset(cx, h * 0.80f), Offset(cx, h * 0.32f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawOval(Color(0xFF6CD36B), Offset(cx - w * 0.28f, h * 0.42f), Size(w * 0.28f, h * 0.18f))
                drawOval(Color(0xFF56BD57), Offset(cx, h * 0.36f), Size(w * 0.28f, h * 0.18f))
                drawCircle(Color(0xFF83E57F), radius = w * 0.14f, center = Offset(cx, h * 0.30f))
            }
            else -> {
                // Stage 3: Ripe Harvestable Crop!
                when (cropId) {
                    CropId.WHEAT -> {
                        // Golden wheat sheaves
                        for (dx in listOf(-14f, 0f, 14f)) {
                            drawLine(Color(0xFFD8A033), Offset(cx + dx * 0.4f, h * 0.84f), Offset(cx + dx, h * 0.22f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                            drawOval(Color(0xFFF6CA53), Offset(cx + dx - 6f, h * 0.16f), Size(12f, 20f))
                        }
                    }
                    CropId.CORN -> {
                        // Tall green stalks + bright yellow corn cobs
                        drawLine(Color(0xFF48A24A), Offset(cx - 10f, h * 0.84f), Offset(cx - 10f, h * 0.22f), strokeWidth = 5.5f, cap = StrokeCap.Round)
                        drawLine(Color(0xFF48A24A), Offset(cx + 10f, h * 0.84f), Offset(cx + 10f, h * 0.26f), strokeWidth = 5.5f, cap = StrokeCap.Round)
                        drawOval(Color(0xFFFAD03E), Offset(cx - 17f, h * 0.34f), Size(13f, 24f))
                        drawOval(Color(0xFFFAD03E), Offset(cx + 4f, h * 0.40f), Size(13f, 24f))
                    }
                    CropId.CARROT -> {
                        // Lush green tops + bright orange carrot crowns peeking out
                        drawOval(Color(0xFF43A447), Offset(cx - 20f, h * 0.16f), Size(18f, 28f))
                        drawOval(Color(0xFF59BD59), Offset(cx + 2f, h * 0.18f), Size(18f, 28f))
                        drawOval(Color(0xFFFA7E28), Offset(cx - 18f, h * 0.46f), Size(16f, 28f))
                        drawOval(Color(0xFFFA7E28), Offset(cx + 3f, h * 0.50f), Size(16f, 26f))
                    }
                    CropId.TOMATO -> {
                        // Lush green bush + glossy red tomatoes
                        drawCircle(Color(0xFF469E4A), radius = w * 0.28f, center = Offset(cx, h * 0.48f))
                        drawCircle(Color(0xFFE74232), radius = 8.5f, center = Offset(cx - 12f, h * 0.42f))
                        drawCircle(Color(0xFFE74232), radius = 9.5f, center = Offset(cx + 11f, h * 0.54f))
                        drawCircle(Color(0xFFE74232), radius = 8f, center = Offset(cx - 2f, h * 0.62f))
                        drawCircle(Color(0xFFFFD54F), radius = 3.5f, center = Offset(cx + 5f, h * 0.32f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimalEnclosureZone(
    titleArabic: String,
    widthDp: Dp,
    heightDp: Dp,
    isCoop: Boolean,
    animals: List<FarmAnimal>,
    readyBounce: Float,
    ripplePhase: Float,
    floatingPopups: List<WorldFloatingPopup>,
    onAnimalTapped: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = CrispCream.copy(alpha = 0.90f),
            shadowElevation = 2.dp
        ) {
            Text(
                text = titleArabic,
                style = MaterialTheme.typography.labelLarge,
                color = DeepForest,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        BoxWithConstraints(
            modifier = Modifier.size(widthDp, heightDp)
        ) {
            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()

            // Fenced enclosure artwork + Coop/Trough props
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Pasture ground
                drawRoundRect(
                    color = if (isCoop) Color(0xFFAED473).copy(alpha = 0.65f) else Color(0xFF7BC864).copy(alpha = 0.65f),
                    topLeft = Offset(8f, 8f),
                    size = Size(w - 16f, h - 16f),
                    cornerRadius = CornerRadius(28f, 28f)
                )

                // Wooden fence rails
                drawRoundRect(
                    color = Color(0xFF8C5A37),
                    topLeft = Offset(6f, 6f),
                    size = Size(w - 12f, h - 12f),
                    cornerRadius = CornerRadius(28f, 28f),
                    style = Stroke(width = 10f)
                )
                drawRoundRect(
                    color = Color(0xFFB57C4E),
                    topLeft = Offset(6f, 4f),
                    size = Size(w - 12f, h - 12f),
                    cornerRadius = CornerRadius(28f, 28f),
                    style = Stroke(width = 6f)
                )

                if (isCoop) {
                    // Cozy small Chicken Coop shelter in upper-left corner
                    drawRoundRect(
                        color = Color(0xFFD6783C),
                        topLeft = Offset(22f, 20f),
                        size = Size(86f, 64f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    val roof = Path().apply {
                        moveTo(14f, 34f)
                        lineTo(65f, 8f)
                        lineTo(116f, 34f)
                        close()
                    }
                    drawPath(roof, Color(0xFF8E3B28))
                    drawRoundRect(
                        color = Color(0xFF472716),
                        topLeft = Offset(52f, 52f),
                        size = Size(24f, 32f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                } else {
                    // Golden Hay Bale & Water Trough inside Cow/Sheep Pasture
                    drawRoundRect(
                        color = Color(0xFFE6BE4B),
                        topLeft = Offset(w - 92f, 22f),
                        size = Size(64f, 44f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = Color(0xFF6D4529),
                        topLeft = Offset(24f, 22f),
                        size = Size(72f, 30f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = Color(0xFF53B6E4),
                        topLeft = Offset(30f, 27f),
                        size = Size(60f, 18f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }

            // Wandering Animated Animals inside the fenced yard
            animals.forEach { animal ->
                val animX by animateFloatAsState(
                    targetValue = animal.posX,
                    animationSpec = tween(durationMillis = 950, easing = LinearEasing),
                    label = "animalX_${animal.id}"
                )
                val animY by animateFloatAsState(
                    targetValue = animal.posY,
                    animationSpec = tween(durationMillis = 950, easing = LinearEasing),
                    label = "animalY_${animal.id}"
                )

                val animalSizeDp = if (animal.type == AnimalType.CHICKEN) 54.dp else 68.dp
                val animalSizePx = with(LocalDensity.current) { animalSizeDp.toPx() }
                val px = (animX * (wPx - animalSizePx)).roundToInt()
                val py = (animY * (hPx - animalSizePx)).roundToInt()

                val bob = sin((ripplePhase * 2f + animal.posX * 6f).toDouble()).toFloat() * 2.5f
                val isReady = GameLogic.isAnimalReady(animal)
                val def = CropsData.animal(animal.type)

                Box(
                    modifier = Modifier
                        .offset { IntOffset(px, (py + bob).roundToInt()) }
                        .size(animalSizeDp)
                        .clickable { onAnimalTapped(animal.id) }
                        .testTag("world_animal_${animal.id}")
                ) {
                    CuteAnimalIllustration(
                        type = animal.type,
                        facingRight = animal.facingRight,
                        isFed = animal.isFed,
                        isReady = isReady,
                        modifier = Modifier
                            .fillMaxSize()
                            .offset { IntOffset(0, if (isReady) readyBounce.roundToInt() else 0) }
                    )

                    // Status bubble above animal (Ready product OR hungry prompt)
                    if (isReady) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-14).dp),
                            shape = RoundedCornerShape(99.dp),
                            color = SoftSunbeam,
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = def.productArabicName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = DeepForest,
                                modifier = Modifier
                                    .border(1.dp, SunbeamGold, RoundedCornerShape(99.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (!animal.isFed) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(WarmParchment)
                                .border(1.dp, Color(0xFFD97736), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "!",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFFB34716)
                            )
                        }
                    }

                    floatingPopups.filter { it.animalId == animal.id }.forEach { popup ->
                        WorldFloatingBadge(text = popup.text, effectKey = popup.id)
                    }
                }
            }
        }
    }
}

@Composable
private fun CuteAnimalIllustration(
    type: AnimalType,
    facingRight: Boolean,
    isFed: Boolean,
    isReady: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.graphicsLayer {
            scaleX = if (facingRight) 1f else -1f
        }
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Soft grass shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.16f),
            topLeft = Offset(cx - w * 0.30f, h * 0.78f),
            size = Size(w * 0.60f, h * 0.14f)
        )

        if (isReady) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SunbeamGold.copy(alpha = 0.40f), Color.Transparent)
                ),
                radius = w * 0.48f,
                center = Offset(cx, h * 0.55f)
            )
        } else if (isFed) {
            drawCircle(
                color = MeadowGlow.copy(alpha = 0.25f),
                radius = w * 0.40f,
                center = Offset(cx, h * 0.55f)
            )
        }

        when (type) {
            AnimalType.CHICKEN -> {
                // Cute plump white/cream hen
                drawOval(Color(0xFFFFF8EC), Offset(cx - w * 0.26f, h * 0.40f), Size(w * 0.52f, h * 0.42f))
                drawCircle(Color(0xFFFFF8EC), radius = w * 0.16f, center = Offset(cx + w * 0.12f, h * 0.38f))
                // Red comb & beak
                drawCircle(Color(0xFFE03E2D), radius = w * 0.06f, center = Offset(cx + w * 0.12f, h * 0.22f))
                drawOval(Color(0xFFF6A623), Offset(cx + w * 0.24f, h * 0.36f), Size(w * 0.12f, h * 0.08f))
                // Eye & Wing
                drawCircle(Color(0xFF2B2118), radius = 2.8f, center = Offset(cx + w * 0.17f, h * 0.35f))
                drawOval(Color(0xFFEDE0C8), Offset(cx - w * 0.16f, h * 0.48f), Size(w * 0.26f, h * 0.20f))
            }
            AnimalType.COW -> {
                // Cute spotted dairy cow
                drawRoundRect(Color(0xFFFFFDF9), Offset(cx - w * 0.34f, h * 0.36f), Size(w * 0.66f, h * 0.44f), CornerRadius(22f, 22f))
                // Cow spots
                drawCircle(Color(0xFF3E312B), radius = w * 0.11f, center = Offset(cx - w * 0.12f, h * 0.52f))
                drawCircle(Color(0xFF3E312B), radius = w * 0.08f, center = Offset(cx + w * 0.06f, h * 0.64f))
                // Legs
                drawRoundRect(Color(0xFFEEE4D6), Offset(cx - w * 0.24f, h * 0.72f), Size(w * 0.10f, h * 0.14f), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFFEEE4D6), Offset(cx + w * 0.12f, h * 0.72f), Size(w * 0.10f, h * 0.14f), CornerRadius(4f, 4f))
                // Head + Pink snout + Ears
                drawCircle(Color(0xFFFFFDF9), radius = w * 0.19f, center = Offset(cx + w * 0.24f, h * 0.42f))
                drawOval(Color(0xFFF6B6C1), Offset(cx + w * 0.18f, h * 0.44f), Size(w * 0.22f, h * 0.14f))
                drawCircle(Color(0xFF2B2118), radius = 3f, center = Offset(cx + w * 0.28f, h * 0.37f))
                drawOval(Color(0xFFD5B895), Offset(cx + w * 0.14f, h * 0.21f), Size(w * 0.09f, h * 0.07f))
            }
            AnimalType.SHEEP -> {
                // Fluffy cloud sheep
                drawCircle(Color(0xFFFFFBF4), radius = w * 0.22f, center = Offset(cx - w * 0.10f, h * 0.54f))
                drawCircle(Color(0xFFFFFBF4), radius = w * 0.22f, center = Offset(cx + w * 0.08f, h * 0.52f))
                drawCircle(Color(0xFFFFFBF4), radius = w * 0.20f, center = Offset(cx, h * 0.42f))
                // Dark face & legs
                drawRoundRect(Color(0xFF4A3B32), Offset(cx - w * 0.16f, h * 0.70f), Size(w * 0.08f, h * 0.14f), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFF4A3B32), Offset(cx + w * 0.08f, h * 0.70f), Size(w * 0.08f, h * 0.14f), CornerRadius(4f, 4f))
                drawCircle(Color(0xFF4A3B32), radius = w * 0.15f, center = Offset(cx + w * 0.22f, h * 0.46f))
                drawCircle(Color.White, radius = 3f, center = Offset(cx + w * 0.26f, h * 0.43f))
            }
        }
    }
}

@Composable
private fun WorldFloatingBadge(text: String, effectKey: Long) {
    val anim = remember(effectKey) { Animatable(0f) }
    LaunchedEffect(effectKey) {
        anim.animateTo(1f, animationSpec = tween(durationMillis = 950))
    }
    val p = anim.value
    val alpha = if (p < 0.72f) 1f else ((1f - p) / 0.28f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset(y = (-32f * p).dp)
            .alpha(alpha),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = SoftSunbeam,
            shadowElevation = 4.dp
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = DeepForest,
                modifier = Modifier
                    .border(1.dp, SunbeamGold, RoundedCornerShape(99.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}
