package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.preferences.AddressBarPosition
import com.example.data.preferences.TabStyle
import com.example.ui.components.SirTimLeeAvatar
import com.example.ui.components.SirTimLeeSecurityState
import com.example.ui.theme.DancingScriptFontFamily
import com.example.ui.theme.NetWaveThemeTokens
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun OnboardingFlow(
    initialPosition: AddressBarPosition,
    initialTabStyle: TabStyle,
    onQuickStart: () -> Unit,
    onApplyCustom: (AddressBarPosition, TabStyle) -> Unit
) {
    var customizing by remember { mutableStateOf(false) }

    AnimatedContent(
        targetState = customizing,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "onboarding_step"
    ) { showCustom ->
        if (!showCustom) {
            WelcomeStep(
                onQuickStart = onQuickStart,
                onCustomize = { customizing = true }
            )
        } else {
            LayoutCustomizerScreen(
                initialPosition = initialPosition,
                initialTabStyle = initialTabStyle,
                title = "Customize Curio",
                confirmLabel = "Start browsing",
                onApply = onApplyCustom,
                onBack = { customizing = false }
            )
        }
    }
}

@Composable
private fun WelcomeStep(
    onQuickStart: () -> Unit,
    onCustomize: () -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(chrome.frame)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_ntp_ocean_wave_1797650985731),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF070C17).copy(alpha = 0.72f),
                            Color(0xFF070C17).copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
        ) {

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SirTimLeeAvatar(
                    state = SirTimLeeSecurityState.READY,
                    size = 112.dp,
                    modifier = Modifier.testTag("onboarding_sir_tim_lee_hero")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Welcome to Curio",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    letterSpacing = (-0.6).sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Proudly designed and developed in Michigan",
                    style = TextStyle(
                        fontFamily = DancingScriptFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        lineHeight = 29.sp,
                        textAlign = TextAlign.Center,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF60A5FA),
                                Color(0xFFFFCB05),
                                Color(0xFF3B82F6),
                                Color(0xFFFFCB05)
                            )
                        )
                    ),
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .testTag("onboarding_michigan_credit")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Fast Chromium browsing with built-in ad blocking, night mode, Chrome themes, and instant one-tap cleanup.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Quick feature pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OnboardingMiniBadge(Icons.Rounded.Shield, "Ad Shield", SafeGreen, Modifier.weight(1f))
                    OnboardingMiniBadge(Icons.Rounded.CleaningServices, "Quick Clean", chrome.accent, Modifier.weight(1f))
                    OnboardingMiniBadge(Icons.Rounded.Tab, "Tab Styles", Color(0xFFA78BFA), Modifier.weight(1f))
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onQuickStart,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = chrome.accent,
                        contentColor = Color(0xFF071019)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("onboarding_quick_start_button")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = "Quick Start",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Bottom address bar & Tab Bar",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF071019).copy(alpha = 0.78f)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onCustomize,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("onboarding_customize_button")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Customize it",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingMiniBadge(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LayoutCustomizerScreen(
    initialPosition: AddressBarPosition,
    initialTabStyle: TabStyle,
    title: String = "Layout & Tabs",
    confirmLabel: String = "Apply layout",
    onApply: (AddressBarPosition, TabStyle) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val chrome = NetWaveThemeTokens.chrome
    var selectedPosition by remember(initialPosition) { mutableStateOf(initialPosition) }
    var selectedTabStyle by remember(initialTabStyle) { mutableStateOf(initialTabStyle) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(chrome.frame)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("customizer_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = chrome.ntpText)
                }
                Text(title, style = MaterialTheme.typography.titleLarge, color = chrome.ntpText)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Live interactive phone layout preview
                BrowserLayoutPreviewCard(
                    position = selectedPosition,
                    tabStyle = selectedTabStyle
                )

                // Address bar position selector
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Address bar position",
                        style = MaterialTheme.typography.titleMedium,
                        color = chrome.ntpText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LayoutOptionCard(
                            title = "Top",
                            subtitle = "Classic desktop feel",
                            icon = Icons.Rounded.VerticalAlignTop,
                            selected = selectedPosition == AddressBarPosition.TOP,
                            accent = chrome.accent,
                            surface = chrome.toolbar,
                            textColor = chrome.tabText,
                            onClick = { selectedPosition = AddressBarPosition.TOP },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customizer_pos_top")
                        )
                        LayoutOptionCard(
                            title = "Bottom",
                            subtitle = "Easy thumb reach",
                            icon = Icons.Rounded.VerticalAlignBottom,
                            selected = selectedPosition == AddressBarPosition.BOTTOM,
                            accent = chrome.accent,
                            surface = chrome.toolbar,
                            textColor = chrome.tabText,
                            onClick = { selectedPosition = AddressBarPosition.BOTTOM },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customizer_pos_bottom")
                        )
                    }
                }

                // Tab style selector
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Tab style",
                        style = MaterialTheme.typography.titleMedium,
                        color = chrome.ntpText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LayoutOptionCard(
                            title = "Tab Bar",
                            subtitle = "Always-visible strip",
                            icon = Icons.Rounded.Tab,
                            selected = selectedTabStyle == TabStyle.TAB_BAR,
                            accent = chrome.accent,
                            surface = chrome.toolbar,
                            textColor = chrome.tabText,
                            onClick = { selectedTabStyle = TabStyle.TAB_BAR },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customizer_tab_bar")
                        )
                        LayoutOptionCard(
                            title = "Tab Switcher",
                            subtitle = "Compact card grid",
                            icon = Icons.Rounded.GridView,
                            selected = selectedTabStyle == TabStyle.TAB_SWITCHER,
                            accent = chrome.accent,
                            surface = chrome.toolbar,
                            textColor = chrome.tabText,
                            onClick = { selectedTabStyle = TabStyle.TAB_SWITCHER },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customizer_tab_switcher")
                        )
                    }
                }

                Text(
                    text = "Tip: Scrolling down automatically hides the address bar and status bar. Tap the bottom edge anytime to bring them back.",
                    style = MaterialTheme.typography.bodySmall,
                    color = chrome.ntpText.copy(alpha = 0.65f)
                )
            }

            Button(
                onClick = { onApply(selectedPosition, selectedTabStyle) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = chrome.accent,
                    contentColor = Color(0xFF071019)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .heightIn(min = 54.dp)
                    .testTag("customizer_apply_button")
            ) {
                Text(
                    text = confirmLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LayoutOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    surface: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else textColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick),
        color = if (selected) accent.copy(alpha = 0.14f) else surface
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = if (selected) accent else textColor.copy(alpha = 0.72f), modifier = Modifier.size(22.dp))
                if (selected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = accent, modifier = Modifier.size(18.dp))
                }
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = textColor)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.65f))
            }
        }
    }
}

@Composable
private fun BrowserLayoutPreviewCard(
    position: AddressBarPosition,
    tabStyle: TabStyle
) {
    val chrome = NetWaveThemeTokens.chrome
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .border(1.dp, chrome.tabText.copy(alpha = 0.16f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = chrome.toolbar
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (position == AddressBarPosition.TOP) {
                PreviewChromeBars(tabStyle = tabStyle, accent = chrome.accent, omniboxBg = chrome.omniboxBg, textColor = chrome.tabText)
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Miniature web content placeholder
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(chrome.tabText.copy(alpha = 0.16f))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(chrome.tabText.copy(alpha = 0.09f))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(chrome.tabText.copy(alpha = 0.09f))
                )
            }

            if (position == AddressBarPosition.BOTTOM) {
                PreviewChromeBars(tabStyle = tabStyle, accent = chrome.accent, omniboxBg = chrome.omniboxBg, textColor = chrome.tabText)
            }
        }
    }
}

@Composable
private fun PreviewChromeBars(
    tabStyle: TabStyle,
    accent: Color,
    omniboxBg: Color,
    textColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (tabStyle == TabStyle.TAB_BAR) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.25f))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(textColor.copy(alpha = 0.08f))
                )
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(textColor.copy(alpha = 0.1f))
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(omniboxBg)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(textColor.copy(alpha = 0.35f))
                )
            }
            // Broom quick-clean indicator in preview
            Icon(
                imageVector = Icons.Rounded.CleaningServices,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            if (tabStyle == TabStyle.TAB_SWITCHER) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .border(1.5.dp, textColor.copy(alpha = 0.65f), RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "3",
                        style = TextStyle(
                            fontSize = 9.sp,
                            lineHeight = 9.sp,
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                }
            }
        }
    }
}
