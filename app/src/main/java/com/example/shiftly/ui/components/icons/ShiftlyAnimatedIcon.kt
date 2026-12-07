package com.example.shiftly.ui.components.icons

import android.content.Context
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.shiftly.R
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.launch

internal fun isSystemAnimationEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    ) > 0f
}.getOrDefault(true)

internal fun parseLucidePath(pathData: String): Path =
    PathParser().parsePathString(pathData).toPath()

internal class LucideDrawContext(
    val tint: Color,
    val progress: Float,
    val isAnimating: Boolean,
    val scratchPath: Path,
    val pathMeasure: PathMeasure
)

internal val LUCIDE_STROKE = Stroke(
    width = 2f,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round
)

internal val LUCIDE_SELECTED_FILL_STROKE = Stroke(
    width = 1.6f,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round
)

internal fun DrawScope.drawLucide24(block: DrawScope.() -> Unit) {
    val sx = size.width / 24f
    val sy = size.height / 24f
    withTransform({ scale(sx, sy, Offset.Zero) }) {
        block()
    }
}

internal fun DrawScope.drawTrimmed(
    source: Path,
    ctx: LucideDrawContext,
    stopFraction: Float,
    startFraction: Float = 0f,
    stroke: Stroke = LUCIDE_STROKE
) {
    val start = startFraction.coerceIn(0f, 1f)
    val stop = stopFraction.coerceIn(start, 1f)
    if (stop <= start) return
    if (start <= 0f && stop >= 1f) {
        drawPath(source, color = ctx.tint, style = stroke)
        return
    }
    ctx.pathMeasure.setPath(source, false)
    val length = ctx.pathMeasure.length
    if (length <= 0f) return
    ctx.scratchPath.reset()
    ctx.pathMeasure.getSegment(
        startDistance = length * start,
        stopDistance = length * stop,
        destination = ctx.scratchPath,
        startWithMoveTo = true
    )
    drawPath(ctx.scratchPath, color = ctx.tint, style = stroke)
}

internal fun archEnvelope(ctx: LucideDrawContext): Float =
    if (!ctx.isAnimating) 0f else sin(ctx.progress * PI).toFloat()

internal fun dampedWave(ctx: LucideDrawContext, halfCycles: Float = 3f): Float {
    if (!ctx.isAnimating) return 0f
    val decay = (1f - ctx.progress * 0.85f).coerceAtLeast(0f)
    return (sin(ctx.progress * halfCycles * PI) * decay).toFloat()
}

internal fun stagger(ctx: LucideDrawContext, start: Float, end: Float): Float {
    if (!ctx.isAnimating) return 1f
    val span = (end - start).coerceAtLeast(0.01f)
    return ((ctx.progress - start) / span).coerceIn(0f, 1f)
}

internal fun bounceGrow(ctx: LucideDrawContext, start: Float, end: Float): Float {
    if (!ctx.isAnimating) return 1f
    val t = stagger(ctx, start, end)
    val c1 = 2.15f
    val c3 = c1 + 1f
    val u = t - 1f
    return (1f + c3 * u * u * u + c1 * u * u).coerceIn(0.12f, 1.25f)
}

private enum class IconMicroMotion {
    POP,
    RING,
    SPIN
}

private fun microMotionFor(@DrawableRes iconRes: Int): IconMicroMotion = when (iconRes) {
    R.drawable.ic_lucide_bell,
    R.drawable.ic_tabler_bell -> IconMicroMotion.RING

    R.drawable.ic_lucide_rotate_ccw,
    R.drawable.ic_tabler_rotate_clockwise,
    R.drawable.ic_lucide_repeat,
    R.drawable.ic_tabler_repeat,
    R.drawable.ic_lucide_settings,
    R.drawable.ic_tabler_settings -> IconMicroMotion.SPIN

    else -> IconMicroMotion.POP
}

private fun materialIconFor(@DrawableRes iconRes: Int): ImageVector? = when (iconRes) {
    // Bottom Navigation (Outlined unselected, Rounded filled selected)
    R.drawable.ic_lucide_house, R.drawable.ic_tabler_home -> Icons.Outlined.Home
    R.drawable.ic_lucide_house_selected -> Icons.Rounded.Home
    R.drawable.ic_lucide_layout_grid, R.drawable.ic_tabler_layout_grid -> Icons.Outlined.GridView
    R.drawable.ic_lucide_layout_grid_selected -> Icons.Rounded.GridView
    R.drawable.ic_lucide_user, R.drawable.ic_tabler_user -> Icons.Outlined.Person
    R.drawable.ic_lucide_user_selected -> Icons.Rounded.Person
    R.drawable.ic_lucide_chart_column, R.drawable.ic_tabler_chart_bar -> Icons.Outlined.BarChart
    R.drawable.ic_lucide_chart_column_selected -> Icons.Rounded.BarChart

    // Header & Controls
    R.drawable.ic_lucide_plus, R.drawable.ic_tabler_plus -> Icons.Rounded.Add
    R.drawable.ic_lucide_minus, R.drawable.ic_tabler_minus -> Icons.Rounded.Remove
    R.drawable.ic_lucide_x, R.drawable.ic_tabler_x -> Icons.Rounded.Close
    R.drawable.ic_lucide_bell, R.drawable.ic_tabler_bell -> Icons.Rounded.Notifications
    R.drawable.ic_lucide_settings, R.drawable.ic_tabler_settings -> Icons.Rounded.Settings
    R.drawable.ic_lucide_eye, R.drawable.ic_tabler_eye -> Icons.Rounded.Visibility
    R.drawable.ic_lucide_eye_off, R.drawable.ic_tabler_eye_off -> Icons.Rounded.VisibilityOff
    R.drawable.ic_lucide_lock, R.drawable.ic_tabler_lock -> Icons.Rounded.Lock
    R.drawable.ic_lucide_fingerprint, R.drawable.ic_tabler_fingerprint -> Icons.Rounded.Fingerprint
    R.drawable.ic_lucide_info, R.drawable.ic_tabler_info_circle -> Icons.Rounded.Info
    R.drawable.ic_lucide_circle_help, R.drawable.ic_tabler_help_circle -> Icons.AutoMirrored.Rounded.HelpOutline

    // Actions & Navigation
    R.drawable.ic_lucide_check, R.drawable.ic_tabler_check -> Icons.Rounded.Check
    R.drawable.ic_lucide_circle_check, R.drawable.ic_tabler_circle_check -> Icons.Rounded.CheckCircle
    R.drawable.ic_lucide_trash_2, R.drawable.ic_tabler_trash -> Icons.Rounded.Delete
    R.drawable.ic_lucide_delete, R.drawable.ic_tabler_backspace -> Icons.AutoMirrored.Rounded.Backspace
    R.drawable.ic_lucide_pencil, R.drawable.ic_tabler_pencil,
    R.drawable.ic_lucide_square_pen, R.drawable.ic_tabler_edit -> Icons.Rounded.Edit
    R.drawable.ic_lucide_rotate_ccw, R.drawable.ic_tabler_rotate_clockwise -> Icons.Rounded.Refresh
    R.drawable.ic_lucide_arrow_left, R.drawable.ic_tabler_arrow_left -> Icons.AutoMirrored.Rounded.ArrowBack
    R.drawable.ic_lucide_arrow_right, R.drawable.ic_tabler_arrow_right -> Icons.AutoMirrored.Rounded.ArrowForward
    R.drawable.ic_lucide_chevron_left, R.drawable.ic_tabler_chevron_left -> Icons.Rounded.ChevronLeft
    R.drawable.ic_lucide_chevron_right, R.drawable.ic_tabler_chevron_right -> Icons.Rounded.ChevronRight

    // Core Finance, Shifts & Tools
    R.drawable.ic_lucide_clock, R.drawable.ic_tabler_clock -> Icons.Rounded.Schedule
    R.drawable.ic_lucide_receipt, R.drawable.ic_tabler_receipt -> Icons.Rounded.Receipt
    R.drawable.ic_lucide_receipt_text, R.drawable.ic_tabler_receipt_2 -> Icons.AutoMirrored.Rounded.ReceiptLong
    R.drawable.ic_lucide_split, R.drawable.ic_tabler_arrows_split -> Icons.Rounded.CallSplit
    R.drawable.ic_lucide_circle_dollar_sign, R.drawable.ic_tabler_coin -> Icons.Rounded.MonetizationOn
    R.drawable.ic_lucide_file_text, R.drawable.ic_tabler_file_text -> Icons.Rounded.Description
    R.drawable.ic_lucide_file_spreadsheet, R.drawable.ic_tabler_file_spreadsheet -> Icons.Rounded.TableChart
    R.drawable.ic_lucide_tags, R.drawable.ic_tabler_tags -> Icons.Rounded.LocalOffer
    R.drawable.ic_lucide_piggy_bank, R.drawable.ic_tabler_piggy_bank -> Icons.Rounded.Savings
    R.drawable.ic_lucide_repeat, R.drawable.ic_tabler_repeat -> Icons.Rounded.Repeat
    R.drawable.ic_lucide_wallet, R.drawable.ic_tabler_wallet -> Icons.Rounded.AccountBalanceWallet
    R.drawable.ic_lucide_banknote, R.drawable.ic_tabler_cash -> Icons.Rounded.Payments
    R.drawable.ic_lucide_calendar, R.drawable.ic_tabler_calendar -> Icons.Rounded.CalendarToday
    R.drawable.ic_lucide_trending_up, R.drawable.ic_tabler_trending_up -> Icons.AutoMirrored.Rounded.TrendingUp
    R.drawable.ic_lucide_trending_down, R.drawable.ic_tabler_trending_down -> Icons.AutoMirrored.Rounded.TrendingDown
    R.drawable.ic_lucide_flame, R.drawable.ic_tabler_flame -> Icons.Rounded.LocalFireDepartment

    // Categories, Media, Backup & Misc
    R.drawable.ic_lucide_briefcase, R.drawable.ic_tabler_briefcase -> Icons.Rounded.Work
    R.drawable.ic_lucide_camera, R.drawable.ic_tabler_camera -> Icons.Rounded.PhotoCamera
    R.drawable.ic_lucide_car, R.drawable.ic_tabler_car -> Icons.Rounded.DirectionsCar
    R.drawable.ic_lucide_cloud_upload, R.drawable.ic_tabler_cloud_upload -> Icons.Rounded.CloudUpload
    R.drawable.ic_lucide_download, R.drawable.ic_tabler_download -> Icons.Rounded.Download
    R.drawable.ic_lucide_folder_archive, R.drawable.ic_tabler_archive -> Icons.Rounded.FolderZip
    R.drawable.ic_lucide_image, R.drawable.ic_tabler_photo -> Icons.Rounded.Image
    R.drawable.ic_lucide_message_square, R.drawable.ic_tabler_message -> Icons.Rounded.ChatBubbleOutline
    R.drawable.ic_lucide_package, R.drawable.ic_tabler_package -> Icons.Rounded.Inventory2
    R.drawable.ic_lucide_palette, R.drawable.ic_tabler_palette -> Icons.Rounded.Palette
    R.drawable.ic_lucide_paperclip, R.drawable.ic_tabler_paperclip -> Icons.Rounded.AttachFile
    R.drawable.ic_lucide_shopping_bag, R.drawable.ic_tabler_shopping_bag -> Icons.Rounded.ShoppingBag
    R.drawable.ic_lucide_sparkles, R.drawable.ic_tabler_sparkles -> Icons.Rounded.AutoAwesome
    R.drawable.ic_lucide_utensils, R.drawable.ic_tabler_tools_kitchen_2 -> Icons.Rounded.Restaurant

    else -> null
}

/**
 * Centralized Material Icon renderer with lightweight tactile micro-interactions.
 * Automatically maps Shiftly icon resources to crisp Material Rounded/Outlined vectors
 * and runs a subtle spring micro-motion whenever [triggerKey] changes or [animateOnMount] is true.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ShiftlyAnimatedIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    triggerKey: Any? = null,
    animateOnMount: Boolean = false,
    repeatIntervalMillis: Long = 0L,
    onAnimationEnd: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val animationsEnabled = remember(context) { isSystemAnimationEnabled(context) }
    val motion = remember(iconRes) { microMotionFor(iconRes) }
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    var hasMounted by remember { mutableStateOf(false) }

    LaunchedEffect(triggerKey, iconRes) {
        val isInitialMount = !hasMounted
        hasMounted = true
        if (!animationsEnabled) return@LaunchedEffect
        if (isInitialMount && !animateOnMount) return@LaunchedEffect
        if (!isInitialMount && triggerKey == null) return@LaunchedEffect

        when (motion) {
            IconMicroMotion.RING -> {
                val scaleJob = launch {
                    scale.snapTo(0.90f)
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                val rotJob = launch {
                    rotation.animateTo(14f, tween(70, easing = FastOutSlowInEasing))
                    rotation.animateTo(-12f, tween(80, easing = FastOutSlowInEasing))
                    rotation.animateTo(7f, tween(70, easing = FastOutSlowInEasing))
                    rotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                scaleJob.join()
                rotJob.join()
            }

            IconMicroMotion.SPIN -> {
                val scaleJob = launch {
                    scale.snapTo(0.88f)
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                val rotJob = launch {
                    rotation.snapTo(-45f)
                    rotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                scaleJob.join()
                rotJob.join()
            }

            IconMicroMotion.POP -> {
                scale.snapTo(0.84f)
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
        onAnimationEnd?.invoke()
    }

    val motionModifier = modifier.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
        rotationZ = rotation.value
    }

    val materialVector = remember(iconRes) { materialIconFor(iconRes) }
    if (materialVector != null) {
        Icon(
            imageVector = materialVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = motionModifier
        )
    } else {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = motionModifier
        )
    }
}
