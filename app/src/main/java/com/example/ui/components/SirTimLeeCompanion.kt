package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.FrontHand
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.browser.UrlSafetyHelper
import com.example.data.preferences.BrowserSettings
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NetWaveThemeTokens
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.WarnAmber
import com.example.ui.viewmodel.BrowserTab
import com.example.ui.viewmodel.BrowserViewModel
import com.example.ui.viewmodel.SirTimLeeAlert
import com.example.ui.viewmodel.SirTimLeeAlertKind
import java.util.Locale

private val HighMemoryOrange = Color(0xFFF97316)
private val IntrusionRose = Color(0xFFE11D48)
private val GeniusGold = Color(0xFFFBBF24)
private val VideoBreakViolet = Color(0xFF8B5CF6)

enum class SirTimLeeSecurityState {
    READY,       // New Tab Page — calm, cute waving Hi
    CHECKING,    // Loading & verifying connection
    SECURE,      // Verified HTTPS — proud serene smile
    CAUTION,     // Plain unencrypted HTTP
    HIGH_MEMORY, // Active RAM crossed 500 MB
    INTRUSION,   // Blocked more than 50 trackers/ads
    VIDEO_BREAK, // Friendly reminder after every 10 short videos
    UNSAFE       // SSL error, Safe Browsing threat, or suspicious URL
}

fun evaluateSirTimLeeState(
    tab: BrowserTab,
    activeAlert: SirTimLeeAlert? = null,
    isSiteExcepted: Boolean = false
): SirTimLeeSecurityState {
    val warning = tab.securityWarning
    if (warning != null) {
        val looksLikeSecurityIssue = warning.isSafeBrowsingThreat ||
            warning.title.contains("private", ignoreCase = true) ||
            warning.title.contains("Dangerous", ignoreCase = true) ||
            warning.title.contains("Deceptive", ignoreCase = true) ||
            warning.title.contains("unsafe", ignoreCase = true)
        return if (looksLikeSecurityIssue) SirTimLeeSecurityState.UNSAFE else SirTimLeeSecurityState.CAUTION
    }
    if (!isSiteExcepted && activeAlert != null && activeAlert.tabId == tab.id) {
        return when (activeAlert.kind) {
            SirTimLeeAlertKind.INTRUSION -> SirTimLeeSecurityState.INTRUSION
            SirTimLeeAlertKind.HIGH_MEMORY -> SirTimLeeSecurityState.HIGH_MEMORY
            SirTimLeeAlertKind.VIDEO_BREAK -> SirTimLeeSecurityState.VIDEO_BREAK
        }
    }
    if (tab.url == UrlSafetyHelper.NEW_TAB_URL) return SirTimLeeSecurityState.READY
    if (tab.isLoading) return SirTimLeeSecurityState.CHECKING
    if (!isSiteExcepted && UrlSafetyHelper.looksSuspicious(tab.url)) return SirTimLeeSecurityState.UNSAFE
    if (!isSiteExcepted && tab.adsBlocked + tab.trackersBlocked > BrowserViewModel.TRACKER_ALERT_THRESHOLD) {
        return SirTimLeeSecurityState.INTRUSION
    }
    return if (UrlSafetyHelper.isSecureUrl(tab.url)) {
        SirTimLeeSecurityState.SECURE
    } else {
        SirTimLeeSecurityState.CAUTION
    }
}

@Composable
fun SirTimLeeToolbarButton(
    state: SirTimLeeSecurityState,
    videoCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseDescription = when (state) {
        SirTimLeeSecurityState.READY -> "Tim ready to guard your browsing"
        SirTimLeeSecurityState.CHECKING -> "Tim is checking site security"
        SirTimLeeSecurityState.SECURE -> "Tim confirms this connection is secure"
        SirTimLeeSecurityState.CAUTION -> "Tim notes this connection is not encrypted"
        SirTimLeeSecurityState.HIGH_MEMORY -> "Tim alerts that memory crossed 500 MB"
        SirTimLeeSecurityState.INTRUSION -> "Tim blocked more than 50 trackers or ads"
        SirTimLeeSecurityState.VIDEO_BREAK -> "Tim reminds you to take a short video break"
        SirTimLeeSecurityState.UNSAFE -> "Tim warns this site is not safe to browse"
    }
    val description = if (videoCount > 0) "$baseDescription. $videoCount short videos watched." else baseDescription

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
            .testTag("toolbar_sir_tim_lee_button")
    ) {
        SirTimLeeAvatar(
            state = state,
            size = 36.dp,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(
                    bottom = if (videoCount > 0) 2.dp else 0.dp,
                    end = if (videoCount > 0) 2.dp else 0.dp
                )
        )
        if (videoCount > 0) {
            val badgeBg = if (videoCount % 10 == 0) GeniusGold else VideoBreakViolet
            val badgeFg = if (videoCount % 10 == 0) Color(0xFF0F172A) else Color.White
            val badgeLabel = if (videoCount > 99) "99+" else "$videoCount"
            val badgeShape = RoundedCornerShape(50)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .defaultMinSize(minWidth = 22.dp, minHeight = 16.dp)
                    .background(badgeBg, badgeShape)
                    .border(1.4.dp, Color(0xFF0F172A), badgeShape)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
                    .testTag("sir_tim_lee_video_count_badge")
            ) {
                Text(
                    text = badgeLabel,
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 10.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        color = badgeFg,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Cute, calm, scholarly-genius portrait of Sir Tim Lee.
 * Minimal gentle breathing & blinking so he stays soothing and never distracting.
 */
@Composable
fun SirTimLeeAvatar(
    state: SirTimLeeSecurityState,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val chrome = NetWaveThemeTokens.chrome
    val accentColor by animateColorAsState(
        targetValue = when (state) {
            SirTimLeeSecurityState.READY, SirTimLeeSecurityState.CHECKING -> chrome.accent
            SirTimLeeSecurityState.SECURE -> SafeGreen
            SirTimLeeSecurityState.CAUTION -> WarnAmber
            SirTimLeeSecurityState.HIGH_MEMORY -> HighMemoryOrange
            SirTimLeeSecurityState.INTRUSION -> IntrusionRose
            SirTimLeeSecurityState.VIDEO_BREAK -> VideoBreakViolet
            SirTimLeeSecurityState.UNSAFE -> DangerRed
        },
        animationSpec = tween(320),
        label = "sir_tim_lee_halo"
    )

    val isAlert = state == SirTimLeeSecurityState.UNSAFE ||
        state == SirTimLeeSecurityState.INTRUSION ||
        state == SirTimLeeSecurityState.HIGH_MEMORY

    val infinite = rememberInfiniteTransition(label = "sir_tim_lee_calm")

    // Very subtle calm breathing motion (no jarring bouncing or shaking)
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    // Gentle subtle wave for the Hi hand only (calm & friendly)
    val gentleWave by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gentle_wave"
    )

    // Natural calm blinking driven by the infinite transition (4200ms open, ~130ms blink)
    val blinkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4330),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink_phase"
    )
    val isBlinking = blinkPhase >= 0.97f

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = -(breath - 0.5f) * 1.0f * density
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.43f

            // Soft luminous scholarly backdrop gradient
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isAlert) 0.34f else 0.28f),
                        Color(0xFF172038),
                        Color(0xFF0C1224)
                    ),
                    center = Offset(cx, cy - r * 0.22f),
                    radius = r * 1.15f
                ),
                radius = r,
                center = Offset(cx, cy)
            )

            // Elegant steady double-rimmed border (calm — zero spinning)
            val strokeW = (w * 0.056f).coerceAtLeast(1.8f)
            drawCircle(
                color = if (state == SirTimLeeSecurityState.CHECKING) {
                    accentColor.copy(alpha = 0.65f + breath * 0.35f)
                } else {
                    accentColor
                },
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(strokeW)
            )
            drawCircle(
                color = GeniusGold.copy(alpha = 0.38f),
                radius = r - strokeW * 0.95f,
                center = Offset(cx, cy),
                style = Stroke((strokeW * 0.35f).coerceAtLeast(0.7f))
            )

            // Scholarly tailored navy vest & blazer shoulders
            val shoulderPath = Path().apply {
                moveTo(cx - r * 0.60f, cy + r * 0.80f)
                quadraticTo(cx - r * 0.56f, cy + r * 0.36f, cx, cy + r * 0.32f)
                quadraticTo(cx + r * 0.56f, cy + r * 0.36f, cx + r * 0.60f, cy + r * 0.80f)
                close()
            }
            drawPath(shoulderPath, color = Color(0xFF1E3254))

            // Crisp white shirt collar V
            val collarPath = Path().apply {
                moveTo(cx - r * 0.22f, cy + r * 0.34f)
                lineTo(cx, cy + r * 0.60f)
                lineTo(cx + r * 0.22f, cy + r * 0.34f)
                close()
            }
            drawPath(collarPath, color = Color(0xFFF8FAFC))

            // Satin bow tie
            val bowColor = when (state) {
                SirTimLeeSecurityState.UNSAFE -> DangerRed
                SirTimLeeSecurityState.INTRUSION -> IntrusionRose
                SirTimLeeSecurityState.HIGH_MEMORY -> HighMemoryOrange
                SirTimLeeSecurityState.VIDEO_BREAK -> VideoBreakViolet
                SirTimLeeSecurityState.CAUTION -> WarnAmber
                else -> Color(0xFF14B8A6)
            }
            drawOval(bowColor, Offset(cx - r * 0.17f, cy + r * 0.42f), Size(r * 0.16f, r * 0.105f))
            drawOval(bowColor, Offset(cx + r * 0.01f, cy + r * 0.42f), Size(r * 0.16f, r * 0.105f))
            drawCircle(GeniusGold, r * 0.036f, Offset(cx, cy + r * 0.472f))

            // Tiny golden genius lapel pin
            drawCircle(GeniusGold, r * 0.042f, Offset(cx + r * 0.28f, cy + r * 0.54f))

            // Cute soft ears
            val faceCenter = Offset(cx, cy - r * 0.04f)
            val faceRadius = r * 0.46f
            drawCircle(Color(0xFFF5CCA8), faceRadius * 0.20f, Offset(cx - faceRadius * 0.96f, faceCenter.y + faceRadius * 0.08f))
            drawCircle(Color(0xFFF5CCA8), faceRadius * 0.20f, Offset(cx + faceRadius * 0.96f, faceCenter.y + faceRadius * 0.08f))

            // Soft chibi-genius face with gentle radial skin shading
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFEFE0), Color(0xFFFBD9BE), Color(0xFFF2C29E)),
                    center = Offset(cx - faceRadius * 0.16f, faceCenter.y - faceRadius * 0.22f),
                    radius = faceRadius * 1.25f
                ),
                radius = faceRadius,
                center = faceCenter
            )

            // Styled silky silver-pearl genius hair swoop (soft layered tufts)
            val hairBack = Path().apply {
                moveTo(cx - faceRadius * 1.06f, faceCenter.y - faceRadius * 0.02f)
                cubicTo(
                    cx - faceRadius * 1.18f, faceCenter.y - faceRadius * 0.95f,
                    cx - faceRadius * 0.48f, faceCenter.y - faceRadius * 1.28f,
                    cx + faceRadius * 0.08f, faceCenter.y - faceRadius * 1.18f
                )
                cubicTo(
                    cx + faceRadius * 0.65f, faceCenter.y - faceRadius * 1.24f,
                    cx + faceRadius * 1.20f, faceCenter.y - faceRadius * 0.92f,
                    cx + faceRadius * 1.06f, faceCenter.y - faceRadius * 0.02f
                )
                // Soft genius side-part bangs sweeping gracefully across forehead
                cubicTo(
                    cx + faceRadius * 0.72f, faceCenter.y - faceRadius * 0.54f,
                    cx + faceRadius * 0.18f, faceCenter.y - faceRadius * 0.58f,
                    cx - faceRadius * 0.22f, faceCenter.y - faceRadius * 0.44f
                )
                cubicTo(
                    cx - faceRadius * 0.58f, faceCenter.y - faceRadius * 0.60f,
                    cx - faceRadius * 0.88f, faceCenter.y - faceRadius * 0.36f,
                    cx - faceRadius * 1.06f, faceCenter.y - faceRadius * 0.02f
                )
                close()
            }
            drawPath(
                path = hairBack,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF94A3B8)),
                    startY = faceCenter.y - faceRadius * 1.25f,
                    endY = faceCenter.y
                )
            )
            // Soft hair shine highlight arc
            val shine = Path().apply {
                moveTo(cx - faceRadius * 0.52f, faceCenter.y - faceRadius * 0.86f)
                quadraticTo(cx - faceRadius * 0.08f, faceCenter.y - faceRadius * 1.06f, cx + faceRadius * 0.36f, faceCenter.y - faceRadius * 0.86f)
            }
            drawPath(shine, Color.White.copy(alpha = 0.7f), style = Stroke((w * 0.03f).coerceAtLeast(1f), cap = StrokeCap.Round))

            // Rosy soft blush cheeks
            val cheekColor = if (state == SirTimLeeSecurityState.HIGH_MEMORY) Color(0xFFFB7185).copy(alpha = 0.62f) else Color(0xFFFDA4AF).copy(alpha = 0.52f)
            drawOval(cheekColor, Offset(cx - faceRadius * 0.72f, faceCenter.y + faceRadius * 0.18f), Size(faceRadius * 0.32f, faceRadius * 0.18f))
            drawOval(cheekColor, Offset(cx + faceRadius * 0.40f, faceCenter.y + faceRadius * 0.18f), Size(faceRadius * 0.32f, faceRadius * 0.18f))

            // Iconic slim gold-rimmed round spectacles
            val lensOffset = faceRadius * 0.36f
            val lensY = faceCenter.y + faceRadius * 0.02f
            val lensR = faceRadius * 0.27f
            val glassesStroke = (w * 0.028f).coerceAtLeast(1.1f)
            val goldFrame = Color(0xFFD9A441)

            // Soft clear glass tint + tiny specular gleam
            drawCircle(Color.White.copy(alpha = 0.45f), lensR, Offset(cx - lensOffset, lensY))
            drawCircle(Color.White.copy(alpha = 0.45f), lensR, Offset(cx + lensOffset, lensY))
            // Frame rings & bridge
            drawCircle(goldFrame, lensR, Offset(cx - lensOffset, lensY), style = Stroke(glassesStroke))
            drawCircle(goldFrame, lensR, Offset(cx + lensOffset, lensY), style = Stroke(glassesStroke))
            drawLine(goldFrame, Offset(cx - lensOffset + lensR, lensY), Offset(cx + lensOffset - lensR, lensY), glassesStroke)
            drawLine(goldFrame, Offset(cx - lensOffset - lensR, lensY), Offset(cx - faceRadius * 0.94f, lensY - faceRadius * 0.04f), glassesStroke)
            drawLine(goldFrame, Offset(cx + lensOffset + lensR, lensY), Offset(cx + faceRadius * 0.94f, lensY - faceRadius * 0.04f), glassesStroke)

            // Big cute luminous genius eyes
            val irisColor = Color(0xFF1E3A8A)
            val pupilColor = Color(0xFF0F172A)
            if (isBlinking && !isAlert) {
                val eyeStroke = (w * 0.032f).coerceAtLeast(1.2f)
                val leftBlink = Path().apply {
                    moveTo(cx - lensOffset - lensR * 0.46f, lensY)
                    quadraticTo(cx - lensOffset, lensY + lensR * 0.24f, cx - lensOffset + lensR * 0.46f, lensY)
                }
                val rightBlink = Path().apply {
                    moveTo(cx + lensOffset - lensR * 0.46f, lensY)
                    quadraticTo(cx + lensOffset, lensY + lensR * 0.24f, cx + lensOffset + lensR * 0.46f, lensY)
                }
                drawPath(leftBlink, pupilColor, style = Stroke(eyeStroke, cap = StrokeCap.Round))
                drawPath(rightBlink, pupilColor, style = Stroke(eyeStroke, cap = StrokeCap.Round))
            } else {
                val eyeR = lensR * 0.48f
                for (ex in listOf(cx - lensOffset, cx + lensOffset)) {
                    drawCircle(irisColor, eyeR, Offset(ex, lensY + eyeR * 0.06f))
                    drawCircle(pupilColor, eyeR * 0.62f, Offset(ex, lensY + eyeR * 0.08f))
                    // Multi-dot starry catchlights for cute expressive warmth
                    drawCircle(Color.White, eyeR * 0.34f, Offset(ex - eyeR * 0.28f, lensY - eyeR * 0.24f))
                    drawCircle(Color.White.copy(alpha = 0.85f), eyeR * 0.16f, Offset(ex + eyeR * 0.26f, lensY + eyeR * 0.24f))
                }
            }

            // Gentle expressive eyebrows
            val browY = lensY - lensR * 1.24f
            val browColor = Color(0xFF64748B)
            when (state) {
                SirTimLeeSecurityState.INTRUSION, SirTimLeeSecurityState.UNSAFE -> {
                    drawLine(browColor, Offset(cx - lensOffset - lensR * 0.48f, browY - 1.4f), Offset(cx - lensOffset + lensR * 0.48f, browY + 2.2f), glassesStroke, StrokeCap.Round)
                    drawLine(browColor, Offset(cx + lensOffset - lensR * 0.48f, browY + 2.2f), Offset(cx + lensOffset + lensR * 0.48f, browY - 1.4f), glassesStroke, StrokeCap.Round)
                }
                SirTimLeeSecurityState.HIGH_MEMORY, SirTimLeeSecurityState.CAUTION -> {
                    drawLine(browColor, Offset(cx - lensOffset - lensR * 0.45f, browY + 1.4f), Offset(cx - lensOffset + lensR * 0.45f, browY - 1.0f), glassesStroke, StrokeCap.Round)
                    drawLine(browColor, Offset(cx + lensOffset - lensR * 0.45f, browY - 1.0f), Offset(cx + lensOffset + lensR * 0.45f, browY + 1.4f), glassesStroke, StrokeCap.Round)
                }
                else -> {}
            }

            // Sweet refined smile / concerned expression
            val mouthY = faceCenter.y + faceRadius * 0.50f
            val mouthW = faceRadius * 0.34f
            val mouthPath = Path()
            val mouthStroke = (w * 0.028f).coerceAtLeast(1.1f)
            when (state) {
                SirTimLeeSecurityState.SECURE, SirTimLeeSecurityState.READY, SirTimLeeSecurityState.VIDEO_BREAK -> {
                    mouthPath.moveTo(cx - mouthW * 0.78f, mouthY - faceRadius * 0.02f)
                    mouthPath.quadraticTo(cx, mouthY + faceRadius * 0.24f, cx + mouthW * 0.78f, mouthY - faceRadius * 0.02f)
                    drawPath(mouthPath, Color(0xFF9A3412), style = Stroke(mouthStroke, cap = StrokeCap.Round))
                }
                SirTimLeeSecurityState.INTRUSION, SirTimLeeSecurityState.UNSAFE -> {
                    mouthPath.moveTo(cx - mouthW * 0.55f, mouthY + faceRadius * 0.14f)
                    mouthPath.quadraticTo(cx, mouthY - faceRadius * 0.08f, cx + mouthW * 0.55f, mouthY + faceRadius * 0.14f)
                    drawPath(mouthPath, Color(0xFF991B1B), style = Stroke(mouthStroke, cap = StrokeCap.Round))
                }
                SirTimLeeSecurityState.HIGH_MEMORY, SirTimLeeSecurityState.CAUTION -> {
                    drawLine(Color(0xFF92400E), Offset(cx - mouthW * 0.50f, mouthY + faceRadius * 0.05f), Offset(cx + mouthW * 0.50f, mouthY + faceRadius * 0.05f), mouthStroke, StrokeCap.Round)
                }
                SirTimLeeSecurityState.CHECKING -> {
                    drawCircle(Color(0xFF9A3412), faceRadius * 0.085f, Offset(cx, mouthY + faceRadius * 0.04f), style = Stroke(mouthStroke))
                }
            }

            // Still golden 4-point genius star resting softly on top-right when READY / SECURE / VIDEO_BREAK
            if (state == SirTimLeeSecurityState.READY || state == SirTimLeeSecurityState.SECURE || state == SirTimLeeSecurityState.VIDEO_BREAK) {
                drawGeniusStar(
                    center = Offset(cx + r * 0.74f, cy - r * 0.70f),
                    outerRadius = w * 0.135f,
                    color = when (state) {
                        SirTimLeeSecurityState.SECURE -> SafeGreen
                        SirTimLeeSecurityState.VIDEO_BREAK -> VideoBreakViolet
                        else -> GeniusGold
                    }
                )
            }

            // Expressive hand gestures: gentle waving "Hi" hand at start/secure, steady raised STOP hand on bad sites
            when (state) {
                SirTimLeeSecurityState.READY, SirTimLeeSecurityState.SECURE -> {
                    val handPivot = Offset(cx - r * 0.72f, cy + r * 0.50f)
                    rotate(degrees = gentleWave * 10f - 8f, pivot = handPivot) {
                        drawOpenHand(
                            center = Offset(cx - r * 0.76f, cy + r * 0.24f),
                            handHeight = r * 0.46f,
                            fillColor = Color(0xFFFDE5CE),
                            outlineColor = Color(0xFF334155)
                        )
                    }
                }
                SirTimLeeSecurityState.UNSAFE, SirTimLeeSecurityState.INTRUSION, SirTimLeeSecurityState.CAUTION -> {
                    drawOpenHand(
                        center = Offset(cx - r * 0.64f, cy + r * 0.16f),
                        handHeight = r * 0.58f,
                        fillColor = Color(0xFFFFF1F2),
                        outlineColor = accentColor
                    )
                }
                SirTimLeeSecurityState.HIGH_MEMORY -> {
                    // Calm blue sweat droplet neatly at temple
                    drawCircle(
                        color = Color(0xFF38BDF8),
                        radius = faceRadius * 0.14f,
                        center = Offset(cx + faceRadius * 0.78f, faceCenter.y - faceRadius * 0.20f)
                    )
                }
                else -> {}
            }

            // Crisp top-right badge for alert states (STOP palm on unsafe/intrusion/caution, ! on high memory)
            if (isAlert || state == SirTimLeeSecurityState.CAUTION) {
                val badgeR = w * 0.175f
                val bx = cx + r * 0.72f
                val by = cy - r * 0.68f
                drawCircle(Color(0xFF0F172A), badgeR + 2f, Offset(bx, by))
                drawCircle(accentColor, badgeR, Offset(bx, by))
                if (state == SirTimLeeSecurityState.HIGH_MEMORY) {
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(bx - badgeR * 0.14f, by - badgeR * 0.52f),
                        size = Size(badgeR * 0.28f, badgeR * 0.60f),
                        cornerRadius = CornerRadius(badgeR * 0.14f, badgeR * 0.14f)
                    )
                    drawCircle(Color.White, badgeR * 0.14f, Offset(bx, by + badgeR * 0.42f))
                } else {
                    drawOpenHand(
                        center = Offset(bx, by + badgeR * 0.04f),
                        handHeight = badgeR * 1.28f,
                        fillColor = Color.White,
                        outlineColor = accentColor
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawGeniusStar(
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val inner = outerRadius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - outerRadius)
        quadraticTo(center.x + inner * 0.5f, center.y - inner * 0.5f, center.x + outerRadius, center.y)
        quadraticTo(center.x + inner * 0.5f, center.y + inner * 0.5f, center.x, center.y + outerRadius)
        quadraticTo(center.x - inner * 0.5f, center.y + inner * 0.5f, center.x - outerRadius, center.y)
        quadraticTo(center.x - inner * 0.5f, center.y - inner * 0.5f, center.x, center.y - outerRadius)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawOpenHand(
    center: Offset,
    handHeight: Float,
    fillColor: Color,
    outlineColor: Color
) {
    val strokeW = (handHeight * 0.08f).coerceAtLeast(1f)
    val palmW = handHeight * 0.54f
    val palmH = handHeight * 0.46f
    val palmTop = center.y - palmH * 0.08f
    val palmLeft = center.x - palmW / 2f

    val fingerW = palmW * 0.20f
    val fingerGap = palmW * 0.045f
    val fingerHeights = listOf(0.42f, 0.50f, 0.46f, 0.35f)
    val startX = palmLeft + (palmW - (fingerW * 4 + fingerGap * 3)) / 2f

    for (i in 0..3) {
        val fx = startX + i * (fingerW + fingerGap)
        val fh = handHeight * fingerHeights[i]
        val fTop = palmTop - fh + fingerW * 0.5f
        val rectTopLeft = Offset(fx, fTop)
        val rectSize = Size(fingerW, fh)
        val corner = CornerRadius(fingerW / 2f, fingerW / 2f)
        drawRoundRect(fillColor, rectTopLeft, rectSize, corner)
        drawRoundRect(outlineColor, rectTopLeft, rectSize, corner, style = Stroke(strokeW))
    }

    val thumbPivot = Offset(palmLeft + palmW * 0.12f, palmTop + palmH * 0.55f)
    rotate(degrees = -34f, pivot = thumbPivot) {
        val tw = fingerW * 1.05f
        val th = handHeight * 0.36f
        val tTopLeft = Offset(thumbPivot.x - tw * 0.55f, thumbPivot.y - th)
        val tSize = Size(tw, th)
        val tCorner = CornerRadius(tw / 2f, tw / 2f)
        drawRoundRect(fillColor, tTopLeft, tSize, tCorner)
        drawRoundRect(outlineColor, tTopLeft, tSize, tCorner, style = Stroke(strokeW))
    }

    val palmCorner = CornerRadius(palmW * 0.30f, palmW * 0.30f)
    drawRoundRect(fillColor, Offset(palmLeft, palmTop), Size(palmW, palmH), palmCorner)
    drawRoundRect(outlineColor, Offset(palmLeft, palmTop), Size(palmW, palmH), palmCorner, style = Stroke(strokeW))
}

@Composable
fun SirTimLeeGreetingBubble(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = NetWaveThemeTokens.chrome
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A),
            shadowElevation = 8.dp,
            modifier = Modifier
                .widthIn(max = 360.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .border(1.2.dp, chrome.accent.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .clickable(onClick = onDismiss)
                .testTag("sir_tim_lee_hi_bubble")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SirTimLeeAvatar(state = SirTimLeeSecurityState.READY, size = 34.dp)
                Column {
                    Text(
                        text = "Hi! I'm Tim",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = chrome.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "I'll alert you if a site is unsafe.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE2E8F0),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SirTimLeeAlertBanner(
    visible: Boolean,
    state: SirTimLeeSecurityState,
    host: String,
    activeAlert: SirTimLeeAlert?,
    onInspect: () -> Unit,
    onCleanMemory: () -> Unit,
    onBackToSafety: () -> Unit,
    onAddException: () -> Unit = {},
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when (state) {
        SirTimLeeSecurityState.INTRUSION -> IntrusionRose
        SirTimLeeSecurityState.UNSAFE -> DangerRed
        SirTimLeeSecurityState.HIGH_MEMORY -> HighMemoryOrange
        SirTimLeeSecurityState.VIDEO_BREAK -> VideoBreakViolet
        else -> WarnAmber
    }
    val bg = when (state) {
        SirTimLeeSecurityState.INTRUSION, SirTimLeeSecurityState.UNSAFE -> Color(0xFF2E0D16)
        SirTimLeeSecurityState.HIGH_MEMORY -> Color(0xFF2D1607)
        SirTimLeeSecurityState.VIDEO_BREAK -> Color(0xFF1E1436)
        else -> Color(0xFF2A200B)
    }
    val headline = activeAlert?.headline ?: when (state) {
        SirTimLeeSecurityState.UNSAFE -> "Tim warns: Not safe!"
        SirTimLeeSecurityState.HIGH_MEMORY -> "Tim: Over 500 MB RAM!"
        SirTimLeeSecurityState.INTRUSION -> "Tim: Over 50 trackers blocked!"
        SirTimLeeSecurityState.VIDEO_BREAK -> "Tim: Short video break!"
        else -> "Tim: Notice"
    }
    val body = activeAlert?.message ?: when (state) {
        SirTimLeeSecurityState.UNSAFE -> "${host.ifBlank { "This page" }} may be risky or have a certificate issue."
        SirTimLeeSecurityState.VIDEO_BREAK -> "You've watched another 10 short videos. Rest your eyes for a moment!"
        else -> "${host.ifBlank { "This site" }} triggered a protection alert."
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = bg,
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .border(1.4.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                .testTag("sir_tim_lee_alert_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SirTimLeeAvatar(state = state, size = 48.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headline,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp,
                        color = accent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                        color = Color(0xFFF8FAFC).copy(alpha = 0.92f),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TextButton(
                            onClick = onInspect,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 36.dp)
                        ) {
                            Text(
                                "Inspect",
                                color = Color(0xFFF8FAFC),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        when (state) {
                            SirTimLeeSecurityState.HIGH_MEMORY -> {
                                Button(
                                    onClick = onCleanMemory,
                                    colors = ButtonDefaults.buttonColors(containerColor = HighMemoryOrange, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 36.dp)
                                ) {
                                    Text(
                                        "Clean memory",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            SirTimLeeSecurityState.UNSAFE, SirTimLeeSecurityState.INTRUSION -> {
                                Button(
                                    onClick = onBackToSafety,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 36.dp)
                                ) {
                                    Icon(Icons.Rounded.FrontHand, contentDescription = "Stop", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "Stop & Leave",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            else -> {}
                        }
                        if (host.isNotBlank()) {
                            OutlinedButton(
                                onClick = onAddException,
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF8FAFC).copy(alpha = 0.35f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 36.dp)
                                    .testTag("tim_alert_exception_button")
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsOff,
                                    contentDescription = "Allow without alerts",
                                    tint = Color(0xFFF8FAFC),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Don't alert",
                                    color = Color(0xFFF8FAFC),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Dismiss Tim alert",
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SirTimLeeDialog(
    tab: BrowserTab,
    settings: BrowserSettings,
    state: SirTimLeeSecurityState,
    memoryUsageMb: Float,
    videoCount: Int = 0,
    isSiteExcepted: Boolean = false,
    onToggleException: () -> Unit = {},
    onResetVideoCount: () -> Unit = {},
    onOpenSiteInfo: () -> Unit,
    onCleanMemory: () -> Unit,
    onBackToSafety: () -> Unit,
    onDismiss: () -> Unit
) {
    val host = UrlSafetyHelper.extractDisplayHost(tab.url)
    val accent = when (state) {
        SirTimLeeSecurityState.READY, SirTimLeeSecurityState.CHECKING -> NetWaveThemeTokens.chrome.accent
        SirTimLeeSecurityState.SECURE -> SafeGreen
        SirTimLeeSecurityState.CAUTION -> WarnAmber
        SirTimLeeSecurityState.HIGH_MEMORY -> HighMemoryOrange
        SirTimLeeSecurityState.INTRUSION -> IntrusionRose
        SirTimLeeSecurityState.VIDEO_BREAK -> VideoBreakViolet
        SirTimLeeSecurityState.UNSAFE -> DangerRed
    }
    val title = when (state) {
        SirTimLeeSecurityState.READY -> "Tim is on watch"
        SirTimLeeSecurityState.CHECKING -> "Inspecting connection..."
        SirTimLeeSecurityState.SECURE -> "Connection looks secure"
        SirTimLeeSecurityState.CAUTION -> "Caution: Not encrypted"
        SirTimLeeSecurityState.HIGH_MEMORY -> "Memory crossed 500 MB!"
        SirTimLeeSecurityState.INTRUSION -> "Over 50 trackers blocked!"
        SirTimLeeSecurityState.VIDEO_BREAK -> "$videoCount short videos watched"
        SirTimLeeSecurityState.UNSAFE -> "Unsafe site detected!"
    }
    val memStr = String.format(Locale.US, "%.1f", memoryUsageMb)
    val message = when (state) {
        SirTimLeeSecurityState.READY ->
            "I alert you when active RAM crosses 500 MB, a page fires over 50 trackers/ads, or every 10 short videos."
        SirTimLeeSecurityState.CHECKING ->
            "Checking TLS encryption, memory usage, and safety shields for ${host.ifBlank { "this page" }}..."
        SirTimLeeSecurityState.SECURE ->
            "${host.ifBlank { "This page" }} is encrypted over HTTPS and safe to browse."
        SirTimLeeSecurityState.CAUTION ->
            "${host.ifBlank { "This site" }} uses unencrypted HTTP. Avoid entering sensitive information."
        SirTimLeeSecurityState.HIGH_MEMORY ->
            "Active RAM reached $memStr MB. Tap Clean memory to close tabs and clear cache."
        SirTimLeeSecurityState.INTRUSION ->
            tab.intrusionReasons.lastOrNull()?.let { "Stopped: $it" }
                ?: "Wave Shield blocked more than 50 trackers or ads on this page."
        SirTimLeeSecurityState.VIDEO_BREAK ->
            "You've watched $videoCount short videos in this session. Remember to blink and stretch!"
        SirTimLeeSecurityState.UNSAFE ->
            tab.securityWarning?.message
                ?: "This address triggered safety checks. I recommend going back to safety."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SirTimLeeAvatar(state = state, size = 94.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isHttps = UrlSafetyHelper.isSecureUrl(tab.url)
                        val isNewTab = tab.url == UrlSafetyHelper.NEW_TAB_URL
                        SecurityCheckRow(
                            icon = when {
                                state == SirTimLeeSecurityState.UNSAFE -> Icons.Rounded.GppBad
                                isNewTab -> Icons.Rounded.Info
                                isHttps -> Icons.Rounded.Lock
                                else -> Icons.Rounded.Warning
                            },
                            label = "Connection",
                            value = when {
                                isNewTab -> "Local New Tab"
                                state == SirTimLeeSecurityState.UNSAFE -> "Unsafe"
                                state == SirTimLeeSecurityState.CHECKING -> "Verifying..."
                                isHttps -> "HTTPS Encrypted"
                                else -> "HTTP (Unencrypted)"
                            },
                            tint = when {
                                state == SirTimLeeSecurityState.UNSAFE -> DangerRed
                                isNewTab -> NetWaveThemeTokens.chrome.accent
                                isHttps -> SafeGreen
                                else -> WarnAmber
                            }
                        )
                        SecurityCheckRow(
                            icon = Icons.Rounded.Memory,
                            label = "Active Memory",
                            value = "$memStr MB",
                            tint = when {
                                memoryUsageMb >= BrowserViewModel.HIGH_MEMORY_THRESHOLD_MB -> HighMemoryOrange
                                memoryUsageMb >= 350f -> WarnAmber
                                else -> SafeGreen
                            }
                        )
                        SecurityCheckRow(
                            icon = Icons.Rounded.Info,
                            label = "Short Videos",
                            value = if (videoCount > 0) "$videoCount watched" else "0 watched",
                            tint = if (videoCount >= 10) VideoBreakViolet else SafeGreen
                        )
                        SecurityCheckRow(
                            icon = Icons.Rounded.Security,
                            label = "Intrusions Blocked",
                            value = if (tab.intrusionsBlocked > 0) "${tab.intrusionsBlocked} stopped" else "None detected",
                            tint = if (tab.intrusionsBlocked > 0) IntrusionRose else SafeGreen
                        )
                        SecurityCheckRow(
                            icon = if (settings.safeBrowsingEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                            label = "Safe Browsing",
                            value = if (settings.safeBrowsingEnabled) "Active" else "Off",
                            tint = if (settings.safeBrowsingEnabled) SafeGreen else WarnAmber
                        )
                        SecurityCheckRow(
                            icon = Icons.Rounded.Shield,
                            label = "Wave Shield",
                            value = if (settings.adBlockEnabled) {
                                val blocked = tab.adsBlocked + tab.trackersBlocked
                                if (blocked > 0) "Active ($blocked blocked)" else "Active"
                            } else "Paused",
                            tint = if (settings.adBlockEnabled) SafeGreen else WarnAmber
                        )
                    }
                }
                if (tab.intrusionReasons.isNotEmpty()) {
                    Text(
                        text = tab.intrusionReasons.takeLast(3).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = IntrusionRose,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (tab.url != UrlSafetyHelper.NEW_TAB_URL && host.isNotBlank()) {
                    OutlinedButton(
                        onClick = onToggleException,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("tim_dialog_exception_button")
                    ) {
                        Icon(
                            imageVector = if (isSiteExcepted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSiteExcepted) "Resume Tim alerts for $host" else "Don't alert again for $host",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (state) {
                SirTimLeeSecurityState.HIGH_MEMORY -> {
                    Button(
                        onClick = {
                            onDismiss()
                            onCleanMemory()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HighMemoryOrange, contentColor = Color.White)
                    ) {
                        Text("Clean memory")
                    }
                }
                SirTimLeeSecurityState.UNSAFE, SirTimLeeSecurityState.INTRUSION, SirTimLeeSecurityState.CAUTION -> {
                    Button(
                        onClick = {
                            onDismiss()
                            onBackToSafety()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                    ) {
                        Text("Back to safety")
                    }
                }
                SirTimLeeSecurityState.VIDEO_BREAK -> {
                    Button(
                        onClick = {
                            onResetVideoCount()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VideoBreakViolet, contentColor = Color.White)
                    ) {
                        Text("Reset count")
                    }
                }
                else -> {
                    Button(onClick = onDismiss) {
                        Text("Thanks, Tim!")
                    }
                }
            }
        },
        dismissButton = {
            if (videoCount > 0 && state != SirTimLeeSecurityState.VIDEO_BREAK) {
                OutlinedButton(onClick = onResetVideoCount) {
                    Text("Reset videos")
                }
            } else if (tab.url != UrlSafetyHelper.NEW_TAB_URL) {
                OutlinedButton(onClick = {
                    onDismiss()
                    onOpenSiteInfo()
                }) {
                    Text("Site info")
                }
            }
        }
    )
}

@Composable
private fun SecurityCheckRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(max = 148.dp)
        )
    }
}
