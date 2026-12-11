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
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.example.ui.theme.MeadowGlow
import com.example.ui.theme.SoftSunbeam
import com.example.ui.theme.SunbeamGold
import com.example.ui.theme.WarmParchment
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val WORLD_WIDTH_DP = 1080.dp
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
        val isLandscape = viewW > viewH

        val defaultZoom = if (isLandscape) 0.85f else 0.90f
        var zoom by remember { mutableFloatStateOf(defaultZoom) }
        var panX by remember { mutableFloatStateOf(0f) }
        var panY by remember { mutableFloatStateOf(0f) }
        var initialized by remember { mutableStateOf(false) }

        fun clampPan(nx: Float, ny: Float, targetZoom: Float): Pair<Float, Float> {
            val scaledW = worldWidthPx * targetZoom
            val scaledH = worldHeightPx * targetZoom
            val minX = (viewW - scaledW).coerceAtMost(0f)
            val minY = (viewH - scaledH).coerceAtMost(0f)
            val maxX = if (scaledW < viewW) (viewW - scaledW) / 2f else 0f
            val maxY = if (scaledH < viewH) (viewH - scaledH) / 2f else 0f
            return Pair(nx.coerceIn(minX, maxX), ny.coerceIn(minY, maxY))
        }

        LaunchedEffect(viewW, viewH) {
            if (viewW > 0f && viewH > 0f) {
                if (!initialized) {
                    zoom = defaultZoom
                    val tx = -((worldWidthPx * zoom - viewW) * 0.45f).coerceAtLeast(0f)
                    val ty = -((worldHeightPx * zoom - viewH) * 0.28f).coerceAtLeast(0f)
                    val (cx, cy) = clampPan(tx, ty, zoom)
                    panX = cx
                    panY = cy
                    initialized = true
                } else {
                    val (cx, cy) = clampPan(panX, panY, zoom)
                    panX = cx
                    panY = cy
                }
            }
        }

        val infinite = rememberInfiniteTransition(label = "worldLiving")
        val ripplePhase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ripple"
        )
        val swayPhase by infinite.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800),
                repeatMode = RepeatMode.Reverse
            ),
            label = "treeSway"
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

        // Pannable & Zoomable 2.5D Farm World Viewport
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(viewW, viewH) {
                    detectTransformGestures { centroid, pan, gestureZoom, _ ->
                        val nextZoom = (zoom * gestureZoom).coerceIn(0.60f, 1.48f)
                        val zoomFactor = nextZoom / zoom
                        val newPanX = centroid.x - (centroid.x - panX) * zoomFactor + pan.x
                        val newPanY = centroid.y - (centroid.y - panY) * zoomFactor + pan.y
                        val (cx, cy) = clampPan(newPanX, newPanY, nextZoom)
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
                // 1. Lush Terrain, Dirt Paths, Pond with Swimming Ducks, Swaying Trees & Bushes
                WorldTerrainLayer(
                    ripplePhase = ripplePhase,
                    swayPhase = swayPhase
                )

                // 2. Classic Red Wooden Barn + Tall Silo (tap either to open Barn & Market)
                FarmBarnAndSiloCluster(
                    itemCount = world.barn.totalItems(),
                    onClick = onBarnTapped,
                    modifier = Modifier
                        .offset(x = 345.dp, y = 70.dp)
                        .testTag("world_barn_building")
                )

                // 3. Organic Plowed Earth Crop Field Zone
                CropFieldZone(
                    plots = world.plots,
                    expandMode = world.expandMode,
                    readyBounce = readyBounce,
                    floatingPopups = floatingPopups,
                    onPlotTapped = onPlotTapped,
                    modifier = Modifier.offset(x = 135.dp, y = 345.dp)
                )

                // 4. Real Post-and-Rail Fenced Chicken Coop (house + straw nests + grain feeder)
                AnimalEnclosureZone(
                    titleArabic = "قن الدجاج",
                    widthDp = 355.dp,
                    heightDp = 245.dp,
                    isCoop = true,
                    animals = world.animals.filter { it.type == AnimalType.CHICKEN },
                    readyBounce = readyBounce,
                    ripplePhase = ripplePhase,
                    floatingPopups = floatingPopups,
                    onAnimalTapped = onAnimalTapped,
                    modifier = Modifier.offset(x = 120.dp, y = 795.dp)
                )

                // 5. Real Post-and-Rail Fenced Cow & Sheep Pasture (hay bales + water trough + grass)
                AnimalEnclosureZone(
                    titleArabic = "مرعى الأبقار والأغنام",
                    widthDp = 440.dp,
                    heightDp = 260.dp,
                    isCoop = false,
                    animals = world.animals.filter { it.type == AnimalType.COW || it.type == AnimalType.SHEEP },
                    readyBounce = readyBounce,
                    ripplePhase = ripplePhase,
                    floatingPopups = floatingPopups,
                    onAnimalTapped = onAnimalTapped,
                    modifier = Modifier.offset(x = 515.dp, y = 780.dp)
                )
            }
        }

        // Compact Floating Zoom Controls (+/- and Recenter)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ZoomPillButton(
                icon = Icons.Rounded.Add,
                contentDesc = "تكبير الخريطة",
                onClick = {
                    val next = (zoom + 0.16f).coerceAtMost(1.48f)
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
                    val next = (zoom - 0.16f).coerceAtLeast(0.60f)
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
                    val targetZoom = defaultZoom
                    val tx = -((worldWidthPx * targetZoom - viewW) * 0.45f).coerceAtLeast(0f)
                    val ty = -((worldHeightPx * targetZoom - viewH) * 0.28f).coerceAtLeast(0f)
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
        modifier = Modifier.size(34.dp)
    ) {
        IconButton(onClick = onClick, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = DeepForest,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun WorldTerrainLayer(
    ripplePhase: Float,
    swayPhase: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Base lush meadow grass gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF83CA67),
                    Color(0xFF6AB855),
                    Color(0xFF58A447)
                )
            )
        )

        // Soft organic grass texture patches
        val patches = listOf(
            Triple(0.24f, 0.22f, 220f) to Color(0xFF96DA77),
            Triple(0.52f, 0.40f, 340f) to Color(0xFF91D572),
            Triple(0.75f, 0.68f, 290f) to Color(0xFF7ECB61),
            Triple(0.22f, 0.78f, 240f) to Color(0xFF79C65C)
        )
        patches.forEach { (geom, col) ->
            drawCircle(
                color = col.copy(alpha = 0.42f),
                radius = geom.third,
                center = Offset(w * geom.first, h * geom.second)
            )
        }

        // Winding sandy dirt footpaths with warm borders connecting zones
        val mainRoad = Path().apply {
            moveTo(w * 0.44f, h * 0.21f)
            quadraticTo(w * 0.56f, h * 0.30f, w * 0.71f, h * 0.43f)
            quadraticTo(w * 0.74f, h * 0.56f, w * 0.46f, h * 0.60f)
            quadraticTo(w * 0.25f, h * 0.63f, w * 0.27f, h * 0.73f)
        }
        drawPath(mainRoad, Color(0xFFB58C5A), style = Stroke(width = 66f, cap = StrokeCap.Round))
        drawPath(mainRoad, Color(0xFFD8B583), style = Stroke(width = 48f, cap = StrokeCap.Round))

        // Footpath branch to Cow & Sheep Pasture
        val pastureRoad = Path().apply {
            moveTo(w * 0.46f, h * 0.59f)
            quadraticTo(w * 0.65f, h * 0.61f, w * 0.70f, h * 0.66f)
        }
        drawPath(pastureRoad, Color(0xFFB58C5A), style = Stroke(width = 54f, cap = StrokeCap.Round))
        drawPath(pastureRoad, Color(0xFFD8B583), style = Stroke(width = 38f, cap = StrokeCap.Round))

        // Footpath branch to Pond
        val pondPath = Path().apply {
            moveTo(w * 0.56f, h * 0.28f)
            quadraticTo(w * 0.68f, h * 0.26f, w * 0.75f, h * 0.24f)
        }
        drawPath(pondPath, Color(0xFFD8B583), style = Stroke(width = 28f, cap = StrokeCap.Round))

        // Stepping stones along the path
        listOf(
            Offset(w * 0.50f, h * 0.26f),
            Offset(w * 0.63f, h * 0.36f),
            Offset(w * 0.67f, h * 0.53f),
            Offset(w * 0.37f, h * 0.61f)
        ).forEach { stone ->
            drawOval(Color(0xFFBCA98E), stone, Size(18f, 12f))
        }

        // Shimmering Blue Pond with Swimming Ducks & Animated Ripples
        val pondCenter = Offset(w * 0.81f, h * 0.22f)
        drawOval(
            color = Color(0xFF9C845D),
            topLeft = Offset(pondCenter.x - 150f, pondCenter.y - 92f),
            size = Size(300f, 184f)
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF66CEFA), Color(0xFF2D93C7)),
                center = pondCenter,
                radius = 160f
            ),
            topLeft = Offset(pondCenter.x - 138f, pondCenter.y - 82f),
            size = Size(276f, 164f)
        )
        // Ripples
        val rScale = 0.65f + 0.35f * sin(ripplePhase.toDouble()).toFloat()
        drawOval(
            color = Color.White.copy(alpha = 0.32f),
            topLeft = Offset(pondCenter.x - 56f * rScale, pondCenter.y - 24f * rScale),
            size = Size(112f * rScale, 48f * rScale),
            style = Stroke(width = 3f)
        )
        // Lily pads
        drawCircle(Color(0xFF47A649), radius = 16f, center = Offset(pondCenter.x - 74f, pondCenter.y + 24f))
        drawCircle(Color(0xFFFFC5D6), radius = 6f, center = Offset(pondCenter.x - 74f, pondCenter.y + 22f))
        drawCircle(Color(0xFF47A649), radius = 14f, center = Offset(pondCenter.x + 76f, pondCenter.y - 24f))

        // Two Cute Swimming Ducks gliding on the pond!
        val duck1X = pondCenter.x + cos(ripplePhase.toDouble()).toFloat() * 44f
        val duck1Y = pondCenter.y + sin(ripplePhase.toDouble()).toFloat() * 18f
        drawPondDuck(Offset(duck1X, duck1Y), facingRight = sin(ripplePhase.toDouble()) < 0)

        val duck2X = pondCenter.x - 24f + sin(ripplePhase.toDouble()).toFloat() * 28f
        val duck2Y = pondCenter.y + 24f + cos(ripplePhase.toDouble()).toFloat() * 12f
        drawPondDuck(Offset(duck2X, duck2Y), facingRight = cos(ripplePhase.toDouble()) > 0)

        // Leafy Bushes around the scenery
        val bushes = listOf(
            Offset(w * 0.25f, h * 0.14f),
            Offset(w * 0.64f, h * 0.14f),
            Offset(w * 0.87f, h * 0.36f),
            Offset(w * 0.08f, h * 0.72f),
            Offset(w * 0.48f, h * 0.88f),
            Offset(w * 0.93f, h * 0.74f)
        )
        bushes.forEach { b -> drawLeafyBush(b) }

        // Animated Swaying Trees framing the farm
        val treePositions = listOf(
            Offset(w * 0.08f, h * 0.11f),
            Offset(w * 0.17f, h * 0.17f),
            Offset(w * 0.07f, h * 0.36f),
            Offset(w * 0.08f, h * 0.58f),
            Offset(w * 0.91f, h * 0.10f),
            Offset(w * 0.92f, h * 0.42f),
            Offset(w * 0.92f, h * 0.59f),
            Offset(w * 0.11f, h * 0.92f),
            Offset(w * 0.88f, h * 0.92f),
            Offset(w * 0.52f, h * 0.95f)
        )
        treePositions.forEachIndexed { idx, pos ->
            val swayDeg = swayPhase * (if (idx % 2 == 0) 2.2f else -1.8f)
            drawSwayingTree(
                base = pos,
                scale = if (idx % 2 == 0) 1.05f else 0.88f,
                hasApples = idx % 3 == 0,
                swayDeg = swayDeg
            )
        }

        // Wildflowers & grass tufts
        val flowers = listOf(
            Offset(w * 0.23f, h * 0.20f) to Color(0xFFFFF1A8),
            Offset(w * 0.63f, h * 0.19f) to Color(0xFFFFC9B5),
            Offset(w * 0.84f, h * 0.40f) to Color(0xFFFFF1A8),
            Offset(w * 0.10f, h * 0.49f) to Color(0xFFFFFFFF),
            Offset(w * 0.45f, h * 0.84f) to Color(0xFFFFC9B5),
            Offset(w * 0.73f, h * 0.92f) to Color(0xFFFFF1A8)
        )
        flowers.forEach { (pt, col) ->
            drawCircle(Color(0xFF3E7F34), radius = 8f, center = pt)
            drawCircle(col, radius = 5f, center = pt.copy(y = pt.y - 3f))
        }
    }
}

private fun DrawScope.drawPondDuck(center: Offset, facingRight: Boolean) {
    val dir = if (facingRight) 1f else -1f
    // Ripple ring under duck
    drawOval(
        color = Color.White.copy(alpha = 0.40f),
        topLeft = Offset(center.x - 18f, center.y + 4f),
        size = Size(36f, 12f),
        style = Stroke(width = 2f)
    )
    // Duck body & head
    drawOval(Color(0xFFFFFBF2), Offset(center.x - 13f, center.y - 6f), Size(26f, 16f))
    drawCircle(Color(0xFFFFFBF2), radius = 8f, center = Offset(center.x + 9f * dir, center.y - 9f))
    // Orange beak & eye
    drawOval(Color(0xFFFF9800), Offset(center.x + (14f * dir) - 4f, center.y - 10f), Size(8f, 5f))
    drawCircle(Color(0xFF2B2118), radius = 1.8f, center = Offset(center.x + 11f * dir, center.y - 11f))
}

private fun DrawScope.drawLeafyBush(center: Offset) {
    drawOval(Color.Black.copy(alpha = 0.12f), Offset(center.x - 28f, center.y + 6f), Size(56f, 16f))
    drawCircle(Color(0xFF347C39), radius = 19f, center = Offset(center.x - 14f, center.y))
    drawCircle(Color(0xFF3F9143), radius = 21f, center = Offset(center.x + 12f, center.y))
    drawCircle(Color(0xFF53AD54), radius = 18f, center = Offset(center.x, center.y - 8f))
    drawCircle(Color(0xFFFFD56B), radius = 3.5f, center = Offset(center.x - 8f, center.y - 8f))
    drawCircle(Color(0xFFFFB5B5), radius = 3.5f, center = Offset(center.x + 10f, center.y - 4f))
}

private fun DrawScope.drawSwayingTree(
    base: Offset,
    scale: Float,
    hasApples: Boolean,
    swayDeg: Float
) {
    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.15f),
        topLeft = Offset(base.x - 44f * scale, base.y + 18f * scale),
        size = Size(88f * scale, 28f * scale)
    )
    // Trunk
    drawRoundRect(
        color = Color(0xFF7B4E2D),
        topLeft = Offset(base.x - 10f * scale, base.y - 6f * scale),
        size = Size(20f * scale, 40f * scale),
        cornerRadius = CornerRadius(6f, 6f)
    )
    // Swaying Canopy
    rotate(degrees = swayDeg, pivot = Offset(base.x, base.y)) {
        drawCircle(Color(0xFF2D6E33), radius = 38f * scale, center = Offset(base.x, base.y - 28f * scale))
        drawCircle(Color(0xFF3E8B42), radius = 31f * scale, center = Offset(base.x - 21f * scale, base.y - 16f * scale))
        drawCircle(Color(0xFF479A4A), radius = 29f * scale, center = Offset(base.x + 21f * scale, base.y - 16f * scale))
        drawCircle(Color(0xFF5DB658), radius = 25f * scale, center = Offset(base.x, base.y - 36f * scale))

        if (hasApples) {
            drawCircle(Color(0xFFE64A3B), radius = 5f * scale, center = Offset(base.x - 15f * scale, base.y - 22f * scale))
            drawCircle(Color(0xFFE64A3B), radius = 5f * scale, center = Offset(base.x + 15f * scale, base.y - 18f * scale))
            drawCircle(Color(0xFFE64A3B), radius = 4.5f * scale, center = Offset(base.x + 2f * scale, base.y - 40f * scale))
        }
    }
}

@Composable
private fun FarmBarnAndSiloCluster(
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
        Box(modifier = Modifier.size(265.dp, 175.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // ---- TALL SILO (الصومعة) on the right side of the Barn ----
                val siloX = w * 0.64f
                val siloW = w * 0.24f
                // Silo shadow
                drawOval(Color.Black.copy(alpha = 0.16f), Offset(siloX - 6f, h * 0.85f), Size(siloW + 12f, h * 0.12f))
                // Silo cylinder body
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFD6CFC7), Color(0xFFF3EFEA), Color(0xFFB5ACA2)),
                        startX = siloX,
                        endX = siloX + siloW
                    ),
                    topLeft = Offset(siloX, h * 0.25f),
                    size = Size(siloW, h * 0.65f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // Silo metallic bands
                for (bandY in listOf(0.42f, 0.58f, 0.74f)) {
                    drawLine(
                        color = Color(0xFF8C8278),
                        start = Offset(siloX + 2f, h * bandY),
                        end = Offset(siloX + siloW - 2f, h * bandY),
                        strokeWidth = 3.5f
                    )
                }
                // Silo red dome roof
                drawArc(
                    color = Color(0xFFC83D2D),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(siloX - 3f, h * 0.10f),
                    size = Size(siloW + 6f, h * 0.32f)
                )
                drawCircle(Color(0xFFE0B45A), radius = 6f, center = Offset(siloX + siloW / 2f, h * 0.10f))
                // Silo side ladder
                val ladderX = siloX + siloW * 0.22f
                drawLine(Color(0xFF6B472D), Offset(ladderX, h * 0.30f), Offset(ladderX, h * 0.88f), strokeWidth = 2.5f)
                drawLine(Color(0xFF6B472D), Offset(ladderX + 12f, h * 0.30f), Offset(ladderX + 12f, h * 0.88f), strokeWidth = 2.5f)

                // ---- CLASSIC RED WOODEN BARN (المخزن) ----
                val barnW = w * 0.62f
                // Ground shadow
                drawOval(Color.Black.copy(alpha = 0.18f), Offset(w * 0.03f, h * 0.84f), Size(barnW + 10f, h * 0.13f))
                // Red barn body
                drawRoundRect(
                    color = Color(0xFFC83B2B),
                    topLeft = Offset(w * 0.07f, h * 0.44f),
                    size = Size(barnW - 20f, h * 0.46f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Subtle horizontal wood plank lines
                for (py in listOf(0.55f, 0.67f, 0.79f)) {
                    drawLine(
                        color = Color(0xFF9F2A1D),
                        start = Offset(w * 0.08f, h * py),
                        end = Offset(w * 0.07f + barnW - 22f, h * py),
                        strokeWidth = 2f
                    )
                }
                // Gabled Roof
                val roof = Path().apply {
                    moveTo(w * 0.02f, h * 0.48f)
                    lineTo(w * 0.17f, h * 0.20f)
                    lineTo(w * 0.34f, h * 0.09f)
                    lineTo(w * 0.51f, h * 0.20f)
                    lineTo(w * 0.66f, h * 0.48f)
                    close()
                }
                drawPath(roof, Color(0xFF7B3321))
                drawPath(roof, Color(0xFFF6EAD7), style = Stroke(width = 4.5f))
                // Hay loft window
                drawRoundRect(Color(0xFF472716), Offset(w * 0.28f, h * 0.24f), Size(w * 0.12f, h * 0.14f), CornerRadius(4f, 4f))
                drawRect(Color(0xFFF6EAD7), Offset(w * 0.28f, h * 0.24f), Size(w * 0.12f, h * 0.14f), style = Stroke(width = 2.5f))
                // Double Barn Doors with white X trim
                drawRoundRect(Color(0xFFA02B1E), Offset(w * 0.22f, h * 0.55f), Size(w * 0.24f, h * 0.35f), CornerRadius(4f, 4f))
                drawRect(Color(0xFFF9F1E4), Offset(w * 0.22f, h * 0.55f), Size(w * 0.24f, h * 0.35f), style = Stroke(width = 3.5f))
                drawLine(Color(0xFFF9F1E4), Offset(w * 0.34f, h * 0.55f), Offset(w * 0.34f, h * 0.90f), strokeWidth = 3f)
                drawLine(Color(0xFFF9F1E4), Offset(w * 0.22f, h * 0.55f), Offset(w * 0.46f, h * 0.90f), strokeWidth = 2.5f)
                drawLine(Color(0xFFF9F1E4), Offset(w * 0.46f, h * 0.55f), Offset(w * 0.22f, h * 0.90f), strokeWidth = 2.5f)
            }
        }

        Surface(
            shape = RoundedCornerShape(99.dp),
            color = CrispCream.copy(alpha = 0.94f),
            shadowElevation = 4.dp
        ) {
            Text(
                text = "المخزن والصومعة ($itemCount)",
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
            color = CrispCream.copy(alpha = 0.90f),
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
                            OrganicSoilPlotTile(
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
private fun OrganicSoilPlotTile(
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
            .size(width = 90.dp, height = 80.dp)
            .testTag("world_plot_${plot.id}")
    ) {
        if (!plot.isUnlocked) {
            // Wild grass expansion patch with wooden stakes
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRoundRect(
                        color = if (expandMode) Color(0xFF9BE17A).copy(alpha = 0.78f)
                        else Color(0xFF5EAA4B).copy(alpha = 0.50f),
                        topLeft = Offset(4f, 4f),
                        size = Size(w - 8f, h - 8f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    // Corner wooden stakes
                    val stakeCol = Color(0xFF8B5A36)
                    drawCircle(stakeCol, 5f, Offset(12f, 12f))
                    drawCircle(stakeCol, 5f, Offset(w - 12f, 12f))
                    drawCircle(stakeCol, 5f, Offset(12f, h - 12f))
                    drawCircle(stakeCol, 5f, Offset(w - 12f, h - 12f))
                }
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
            // Organic Plowed Earth Bed with Wooden Log Borders & 2.5D Shadow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Soft drop shadow on grass
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.16f),
                        topLeft = Offset(3f, 7f),
                        size = Size(w - 4f, h - 4f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )

                    // Wooden log frame border around the soil mound
                    drawRoundRect(
                        color = Color(0xFF7D4F2D),
                        topLeft = Offset(2f, 3f),
                        size = Size(w - 4f, h - 6f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    drawRoundRect(
                        color = if (isReady) SunbeamGold else Color(0xFFA97246),
                        topLeft = Offset(2f, 1f),
                        size = Size(w - 4f, h - 8f),
                        cornerRadius = CornerRadius(24f, 24f),
                        style = Stroke(width = 5f)
                    )

                    // Plowed rich earth bed inside the timber border
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF7F5333), Color(0xFF633E24))
                        ),
                        topLeft = Offset(7f, 6f),
                        size = Size(w - 14f, h - 14f),
                        cornerRadius = CornerRadius(19f, 19f)
                    )

                    // Rounded plowed dirt ridges
                    for (i in 0..2) {
                        val ry = h * (0.24f + i * 0.22f)
                        drawRoundRect(
                            color = Color(0xFF4F2F19),
                            topLeft = Offset(w * 0.16f, ry),
                            size = Size(w * 0.68f, 7f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawRoundRect(
                            color = Color(0xFF91613E).copy(alpha = 0.5f),
                            topLeft = Offset(w * 0.16f, ry - 2f),
                            size = Size(w * 0.68f, 3f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }

                    if (isReady) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(SunbeamGold.copy(alpha = 0.36f), Color.Transparent)
                            ),
                            radius = w * 0.56f,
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
                drawOval(Color(0xFF452815), Offset(cx - w * 0.24f, h * 0.68f), Size(w * 0.48f, h * 0.18f))
                drawLine(Color(0xFF83DF7D), Offset(cx, h * 0.72f), Offset(cx, h * 0.46f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawOval(Color(0xFF96ED8E), Offset(cx - 12f, h * 0.42f), Size(12f, 8f))
                drawOval(Color(0xFF6DD16A), Offset(cx, h * 0.42f), Size(12f, 8f))
            }
            2 -> {
                drawLine(Color(0xFF4EA94F), Offset(cx, h * 0.80f), Offset(cx, h * 0.32f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawOval(Color(0xFF6CD36B), Offset(cx - w * 0.28f, h * 0.42f), Size(w * 0.28f, h * 0.18f))
                drawOval(Color(0xFF56BD57), Offset(cx, h * 0.36f), Size(w * 0.28f, h * 0.18f))
                drawCircle(Color(0xFF83E57F), radius = w * 0.14f, center = Offset(cx, h * 0.30f))
            }
            else -> {
                when (cropId) {
                    CropId.WHEAT -> {
                        for (dx in listOf(-14f, 0f, 14f)) {
                            drawLine(Color(0xFFD8A033), Offset(cx + dx * 0.4f, h * 0.84f), Offset(cx + dx, h * 0.22f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                            drawOval(Color(0xFFF6CA53), Offset(cx + dx - 6f, h * 0.16f), Size(12f, 20f))
                        }
                    }
                    CropId.CORN -> {
                        drawLine(Color(0xFF48A24A), Offset(cx - 10f, h * 0.84f), Offset(cx - 10f, h * 0.22f), strokeWidth = 5.5f, cap = StrokeCap.Round)
                        drawLine(Color(0xFF48A24A), Offset(cx + 10f, h * 0.84f), Offset(cx + 10f, h * 0.26f), strokeWidth = 5.5f, cap = StrokeCap.Round)
                        drawOval(Color(0xFFFAD03E), Offset(cx - 17f, h * 0.34f), Size(13f, 24f))
                        drawOval(Color(0xFFFAD03E), Offset(cx + 4f, h * 0.40f), Size(13f, 24f))
                    }
                    CropId.CARROT -> {
                        drawOval(Color(0xFF43A447), Offset(cx - 20f, h * 0.16f), Size(18f, 28f))
                        drawOval(Color(0xFF59BD59), Offset(cx + 2f, h * 0.18f), Size(18f, 28f))
                        drawOval(Color(0xFFFA7E28), Offset(cx - 18f, h * 0.46f), Size(16f, 28f))
                        drawOval(Color(0xFFFA7E28), Offset(cx + 3f, h * 0.50f), Size(16f, 26f))
                    }
                    CropId.TOMATO -> {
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

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Organic pasture ground inside fence
                drawRoundRect(
                    color = if (isCoop) Color(0xFFB5D877).copy(alpha = 0.72f) else Color(0xFF7BC864).copy(alpha = 0.72f),
                    topLeft = Offset(14f, 14f),
                    size = Size(w - 28f, h - 28f),
                    cornerRadius = CornerRadius(30f, 30f)
                )

                // Habitat props inside Coop or Pasture
                if (isCoop) {
                    // Wooden Coop House with pitched roof + ramp
                    drawOval(Color.Black.copy(alpha = 0.14f), Offset(22f, 84f), Size(102f, 20f))
                    drawRoundRect(Color(0xFFD6783C), Offset(26f, 30f), Size(88f, 62f), CornerRadius(8f, 8f))
                    val coopRoof = Path().apply {
                        moveTo(16f, 40f)
                        lineTo(70f, 12f)
                        lineTo(124f, 40f)
                        close()
                    }
                    drawPath(coopRoof, Color(0xFF8C3A27))
                    drawRoundRect(Color(0xFF4B2816), Offset(56f, 58f), Size(24f, 34f), CornerRadius(8f, 8f))
                    // Wooden ramp
                    drawRoundRect(Color(0xFFAB7448), Offset(60f, 90f), Size(18f, 18f), CornerRadius(3f, 3f))

                    // Golden Straw Nests (with tiny eggs!)
                    drawOval(Color(0xFFE7C259), Offset(w - 98f, 30f), Size(68f, 38f))
                    drawOval(Color(0xFFD2A83E), Offset(w - 90f, 36f), Size(52f, 24f))
                    drawOval(Color(0xFFFFFDF7), Offset(w - 76f, 40f), Size(12f, 15f))
                    drawOval(Color(0xFFFFFDF7), Offset(w - 60f, 42f), Size(12f, 15f))

                    // Wooden Grain Feeder
                    drawRoundRect(Color(0xFF8D5734), Offset(w - 94f, h - 58f), Size(62f, 26f), CornerRadius(8f, 8f))
                    drawOval(Color(0xFFF3C64F), Offset(w - 88f, h - 54f), Size(50f, 14f))
                } else {
                    // Stacked Golden Hay Bales
                    drawOval(Color.Black.copy(alpha = 0.14f), Offset(w - 114f, 68f), Size(92f, 20f))
                    drawRoundRect(Color(0xFFE6BE4B), Offset(w - 112f, 30f), Size(56f, 40f), CornerRadius(10f, 10f))
                    drawRoundRect(Color(0xFFD6AC3B), Offset(w - 76f, 42f), Size(50f, 36f), CornerRadius(10f, 10f))
                    drawLine(Color(0xFF9C7621), Offset(w - 94f, 30f), Offset(w - 94f, 70f), strokeWidth = 3f)
                    drawLine(Color(0xFF9C7621), Offset(w - 58f, 42f), Offset(w - 58f, 78f), strokeWidth = 3f)

                    // Wooden Water Trough with blue water
                    drawOval(Color.Black.copy(alpha = 0.14f), Offset(24f, 52f), Size(86f, 18f))
                    drawRoundRect(Color(0xFF6D4529), Offset(24f, 24f), Size(82f, 34f), CornerRadius(10f, 10f))
                    drawRoundRect(Color(0xFF4BB4E6), Offset(31f, 30f), Size(68f, 20f), CornerRadius(7f, 7f))

                    // Lush Grass Tufts inside pasture
                    listOf(
                        Offset(w * 0.46f, h * 0.38f),
                        Offset(w * 0.25f, h * 0.72f),
                        Offset(w * 0.74f, h * 0.76f)
                    ).forEach { tuft ->
                        drawLine(Color(0xFF428B37), tuft, Offset(tuft.x - 6f, tuft.y - 12f), strokeWidth = 3f, cap = StrokeCap.Round)
                        drawLine(Color(0xFF53A645), tuft, Offset(tuft.x + 1f, tuft.y - 15f), strokeWidth = 3f, cap = StrokeCap.Round)
                        drawLine(Color(0xFF428B37), tuft, Offset(tuft.x + 7f, tuft.y - 11f), strokeWidth = 3f, cap = StrokeCap.Round)
                    }
                }

                // Real Post-and-Rail Wooden Fence with drop shadows (NOT a plain thin-border box!)
                drawPostAndRailFence(w, h)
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

private fun DrawScope.drawPostAndRailFence(w: Float, h: Float) {
    val railDark = Color(0xFF774A2B)
    val railLight = Color(0xFFB57C4F)
    val postDark = Color(0xFF633B20)
    val postLight = Color(0xFFA26A3F)
    val postTop = Color(0xFFC48C5E)
    val shadow = Color.Black.copy(alpha = 0.14f)

    // Shadow under fence
    drawRoundRect(shadow, Offset(10f, 14f), Size(w - 16f, h - 16f), CornerRadius(26f, 26f), style = Stroke(width = 14f))

    // Double horizontal/perimeter wooden rails
    drawRoundRect(railDark, Offset(10f, 10f), Size(w - 20f, h - 20f), CornerRadius(26f, 26f), style = Stroke(width = 10f))
    drawRoundRect(railLight, Offset(10f, 8f), Size(w - 20f, h - 20f), CornerRadius(26f, 26f), style = Stroke(width = 5f))

    // Individual fence posts around top, bottom, left, right
    val postW = 13f
    val postH = 19f
    val hPosts = 7
    for (i in 0 until hPosts) {
        val x = 6f + (w - 12f - postW) * (i.toFloat() / (hPosts - 1))
        drawSinglePost(x, 2f, postW, postH, postDark, postLight, postTop)
        drawSinglePost(x, h - postH - 2f, postW, postH, postDark, postLight, postTop)
    }
    val vPosts = 4
    for (i in 1..vPosts) {
        val y = (h - postH) * (i.toFloat() / (vPosts + 1))
        drawSinglePost(3f, y, postW - 1f, postH, postDark, postLight, postTop)
        drawSinglePost(w - postW - 2f, y, postW - 1f, postH, postDark, postLight, postTop)
    }
}

private fun DrawScope.drawSinglePost(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    dark: Color,
    light: Color,
    cap: Color
) {
    drawRoundRect(dark, Offset(x, y + 2f), Size(w, h), CornerRadius(5f, 5f))
    drawRoundRect(light, Offset(x, y), Size(w - 2f, h - 3f), CornerRadius(5f, 5f))
    drawRoundRect(cap, Offset(x + 2f, y + 1f), Size(w - 6f, 4f), CornerRadius(3f, 3f))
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

        drawOval(Color.Black.copy(alpha = 0.16f), Offset(cx - w * 0.30f, h * 0.78f), Size(w * 0.60f, h * 0.14f))

        if (isReady) {
            drawCircle(
                brush = Brush.radialGradient(listOf(SunbeamGold.copy(alpha = 0.40f), Color.Transparent)),
                radius = w * 0.48f,
                center = Offset(cx, h * 0.55f)
            )
        } else if (isFed) {
            drawCircle(MeadowGlow.copy(alpha = 0.25f), radius = w * 0.40f, center = Offset(cx, h * 0.55f))
        }

        when (type) {
            AnimalType.CHICKEN -> {
                drawOval(Color(0xFFFFF8EC), Offset(cx - w * 0.26f, h * 0.40f), Size(w * 0.52f, h * 0.42f))
                drawCircle(Color(0xFFFFF8EC), radius = w * 0.16f, center = Offset(cx + w * 0.12f, h * 0.38f))
                drawCircle(Color(0xFFE03E2D), radius = w * 0.06f, center = Offset(cx + w * 0.12f, h * 0.22f))
                drawOval(Color(0xFFF6A623), Offset(cx + w * 0.24f, h * 0.36f), Size(w * 0.12f, h * 0.08f))
                drawCircle(Color(0xFF2B2118), radius = 2.8f, center = Offset(cx + w * 0.17f, h * 0.35f))
                drawOval(Color(0xFFEDE0C8), Offset(cx - w * 0.16f, h * 0.48f), Size(w * 0.26f, h * 0.20f))
            }
            AnimalType.COW -> {
                drawRoundRect(Color(0xFFFFFDF9), Offset(cx - w * 0.34f, h * 0.36f), Size(w * 0.66f, h * 0.44f), CornerRadius(22f, 22f))
                drawCircle(Color(0xFF3E312B), radius = w * 0.11f, center = Offset(cx - w * 0.12f, h * 0.52f))
                drawCircle(Color(0xFF3E312B), radius = w * 0.08f, center = Offset(cx + w * 0.06f, h * 0.64f))
                drawRoundRect(Color(0xFFEEE4D6), Offset(cx - w * 0.24f, h * 0.72f), Size(w * 0.10f, h * 0.14f), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFFEEE4D6), Offset(cx + w * 0.12f, h * 0.72f), Size(w * 0.10f, h * 0.14f), CornerRadius(4f, 4f))
                drawCircle(Color(0xFFFFFDF9), radius = w * 0.19f, center = Offset(cx + w * 0.24f, h * 0.42f))
                drawOval(Color(0xFFF6B6C1), Offset(cx + w * 0.18f, h * 0.44f), Size(w * 0.22f, h * 0.14f))
                drawCircle(Color(0xFF2B2118), radius = 3f, center = Offset(cx + w * 0.28f, h * 0.37f))
                drawOval(Color(0xFFD5B895), Offset(cx + w * 0.14f, h * 0.21f), Size(w * 0.09f, h * 0.07f))
            }
            AnimalType.SHEEP -> {
                drawCircle(Color(0xFFFFFBF4), radius = w * 0.22f, center = Offset(cx - w * 0.10f, h * 0.54f))
                drawCircle(Color(0xFFFFFBF4), radius = w * 0.22f, center = Offset(cx + w * 0.08f, h * 0.52f))
                drawCircle(Color(0xFFFFFBF4), radius = w * 0.20f, center = Offset(cx, h * 0.42f))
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
