package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StudioDepartment
import com.example.data.StudioDepartments
import com.example.ui.components.AmbientLuxuryBackdrop
import com.example.ui.components.DepartmentArtworkOverlay
import com.example.ui.components.GlassShimmerDivider
import com.example.ui.components.LiquidGoldWordmark
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.MetallicPillBadge
import com.example.ui.components.ThemeMorphStrip
import com.example.ui.theme.LocalLuxuryPalette
import com.example.ui.theme.LuxuryTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StudioShowcaseScreen(
    selectedTheme: LuxuryTheme,
    onSelectTheme: (LuxuryTheme) -> Unit,
    onLaunchBrandFilm: () -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { StudioDepartments.size })
    val scope = rememberCoroutineScope()
    val currentDept = StudioDepartments[pagerState.currentPage]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                MetallicPillBadge(text = "NINE DEPARTMENTS GALLERY", leadingIcon = Icons.Outlined.AutoAwesome)
                Spacer(Modifier.height(8.dp))
                LiquidGoldWordmark(
                    text = "DS GLOBAL STUDIO",
                    fontSize = 24f,
                    letterSpacing = 3.8f,
                    textAlign = TextAlign.Start,
                )
                Text(
                    text = "Explore our floating worlds and morph between three luxury palettes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onLaunchBrandFilm,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("studio_play_brand_film_button"),
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Play Cinematic Brand Film", style = MaterialTheme.typography.labelLarge)
                }
                ThemeMorphStrip(
                    selectedTheme = selectedTheme,
                    onSelectTheme = onSelectTheme,
                )
            }
        }

        // Floating 9-Department Parallax Gallery Pager
        item {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 24.dp),
                pageSpacing = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(352.dp),
            ) { page ->
                val dept = StudioDepartments[page]
                DepartmentGalleryCard(
                    department = dept,
                    onApplyMood = { onSelectTheme(dept.recommendedTheme) },
                )
            }
        }

        // Roman Numeral Quick Jump Rail
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StudioDepartments.forEachIndexed { idx, dept ->
                    val active = idx == pagerState.currentPage
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) MaterialTheme.colorScheme.primary else palette.cardSurface,
                        border = BorderStroke(0.9.dp, if (active) palette.metallicStart else palette.cardBorder.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                            .testTag("dept_pill_${dept.index}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = dept.romanNumeral,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else palette.textPrimary,
                            )
                        }
                    }
                }
            }
        }

        // Selected Department Poetic Narrative Card
        item {
            LuxuryGlassCard(modifier = Modifier.padding(horizontal = 18.dp)) {
                Text(
                    text = "DEPARTMENT ${currentDept.romanNumeral} OF IX",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.metallicStart,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = currentDept.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = currentDept.poeticLine,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.accentGlow,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = currentDept.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { onSelectTheme(currentDept.recommendedTheme) },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Morph to ${currentDept.recommendedTheme.title}")
                }
            }
        }

        // Finale Preview Horizon Card
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(190.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { onLaunchBrandFilm() },
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_brand_finale),
                        contentDescription = "DS Global Studio finale horizon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(palette.bgTop.copy(alpha = 0.52f)),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "THE FINALE",
                            style = MaterialTheme.typography.labelMedium,
                            color = com.example.ui.theme.WarmIvory.copy(alpha = 0.85f),
                        )
                        Spacer(Modifier.height(6.dp))
                        LiquidGoldWordmark("DS GLOBAL STUDIO", fontSize = 22f, letterSpacing = 4f)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Nine visual worlds converging in champagne gold and white pearl light.",
                            style = MaterialTheme.typography.bodySmall,
                            color = com.example.ui.theme.MutedChampagne,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DepartmentGalleryCard(
    department: StudioDepartment,
    onApplyMood: () -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    Surface(
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        color = palette.cardSurface,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .clickable { onApplyMood() },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = department.backdropRes),
                contentDescription = department.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.bgTop.copy(alpha = 0.25f),
                                palette.bgTop.copy(alpha = 0.55f),
                                palette.bgTop.copy(alpha = 0.90f),
                            ),
                        ),
                    ),
            )
            DepartmentArtworkOverlay(
                motif = department.motif,
                modifier = Modifier.fillMaxSize(),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MetallicPillBadge(text = "DEPT · ${department.romanNumeral}")
                    Text(
                        text = "${department.index} / 9",
                        style = MaterialTheme.typography.labelLarge,
                        color = com.example.ui.theme.WarmIvory,
                    )
                }
                Column {
                    Text(
                        text = department.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = com.example.ui.theme.WarmIvory,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = department.poeticLine,
                        style = MaterialTheme.typography.bodyMedium,
                        color = com.example.ui.theme.MutedChampagne,
                    )
                }
            }
        }
    }
}

/**
 * Full-screen auto-playing cinematic Brand Film sequence:
 * Step 0 = Opening liquid-gold title sequence
 * Steps 1..9 = All 9 DS Global Studio departments (smoothly morphing themes every 3 chapters)
 * Step 10 = Grand Nebula Finale converging into DS GLOBAL STUDIO emblem over twilight horizon
 */
@Composable
fun BrandFilmOverlay(
    initialTheme: LuxuryTheme,
    onMorphTheme: (LuxuryTheme) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    val palette = LocalLuxuryPalette.current
    val totalChapters = 11 // 0 intro, 1..9 departments, 10 finale
    var chapter by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }

    val zoomInfinite = rememberInfiniteTransition(label = "film_ken_burns")
    val kenBurnsScale by zoomInfinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ken_burns",
    )

    // Auto-advance chapters and morph between all 3 luxury themes seamlessly
    LaunchedEffect(chapter, isPlaying) {
        val targetTheme = when (chapter) {
            0, 1, 2, 3 -> LuxuryTheme.OBSIDIAN_GOLD
            4, 5, 6 -> LuxuryTheme.PEARL_SILK
            7, 8, 9 -> LuxuryTheme.SAPPHIRE_PLATINUM
            else -> initialTheme
        }
        onMorphTheme(targetTheme)

        if (isPlaying && chapter < totalChapters - 1) {
            val dwellMs = if (chapter == 0) 3200L else 3600L
            delay(dwellMs)
            chapter += 1
        } else if (isPlaying && chapter == totalChapters - 1) {
            isPlaying = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = chapter,
            transitionSpec = {
                fadeIn(tween(850, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(850, easing = FastOutSlowInEasing))
            },
            label = "brand_film_chapter",
        ) { currentChapter ->
            val backdropRes = when (currentChapter) {
                0, 10 -> R.drawable.img_brand_finale
                else -> StudioDepartments[currentChapter - 1].backdropRes
            }
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = backdropRes),
                    contentDescription = "Brand film chapter visual",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = kenBurnsScale
                            scaleY = kenBurnsScale
                        },
                )
                AmbientLuxuryBackdrop(
                    modifier = Modifier.alpha(0.55f),
                    intensity = 1.25f,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    palette.bgTop.copy(alpha = 0.52f),
                                    palette.bgTop.copy(alpha = 0.34f),
                                    palette.bgBottom.copy(alpha = 0.88f),
                                ),
                            ),
                        ),
                )

                when (currentChapter) {
                    0 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 28.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            MetallicPillBadge(text = "A CINEMATIC EXPERIENCE")
                            Spacer(Modifier.height(22.dp))
                            LiquidGoldWordmark("DS GLOBAL STUDIO", fontSize = 32f, letterSpacing = 5.5f)
                            Spacer(Modifier.height(16.dp))
                            GlassShimmerDivider()
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Surreal elegance, luminous craft, and nine timeless creative worlds.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    in 1..9 -> {
                        val dept = StudioDepartments[currentChapter - 1]
                        Box(modifier = Modifier.fillMaxSize()) {
                            DepartmentArtworkOverlay(motif = dept.motif)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 28.dp, vertical = 120.dp),
                                verticalArrangement = Arrangement.Bottom,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                MetallicPillBadge(text = "CHAPTER ${dept.romanNumeral} OF IX · ${palette.theme.title.uppercase()}")
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = dept.title,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(10.dp))
                                GlassShimmerDivider()
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = dept.poeticLine,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.accentGlow,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = dept.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 28.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = BorderStroke(1.5.dp, palette.cardBorder),
                                modifier = Modifier.size(116.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_art),
                                    contentDescription = "DS Global Studio Finale Emblem",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                )
                            }
                            Spacer(Modifier.height(26.dp))
                            LiquidGoldWordmark("DS GLOBAL STUDIO", fontSize = 30f, letterSpacing = 5.2f)
                            Spacer(Modifier.height(14.dp))
                            GlassShimmerDivider()
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Nine Worlds. One Timeless Signature.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(26.dp))
                            Button(
                                onClick = onClose,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("film_enter_sanctuary_button"),
                            ) {
                                Text("Return to Sanctuary")
                            }
                        }
                    }
                }
            }
        }

        // Top controls & chapter progress
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
        ) {
            LinearProgressIndicator(
                progress = { (chapter + 1).toFloat() / totalChapters },
                color = palette.metallicStart,
                trackColor = palette.cardBorder.copy(alpha = 0.25f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(50)),
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = when (chapter) {
                        0 -> "OVERTURE"
                        10 -> "FINALE"
                        else -> "DEPARTMENT ${StudioDepartments[chapter - 1].romanNumeral}"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                    color = palette.metallicStart,
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_brand_film_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close brand film",
                        tint = palette.textPrimary,
                    )
                }
            }
        }

        // Bottom playback bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 18.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    chapter = 0
                    isPlaying = true
                },
                modifier = Modifier.testTag("film_replay_button"),
            ) {
                Icon(Icons.Outlined.Replay, contentDescription = "Replay film", tint = palette.textPrimary)
            }

            Surface(
                shape = CircleShape,
                color = palette.cardElevated,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(54.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (chapter == totalChapters - 1 && !isPlaying) {
                            chapter = 0
                            isPlaying = true
                        } else {
                            isPlaying = !isPlaying
                        }
                    }
                    .testTag("film_play_pause_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = palette.metallicStart,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    chapter = totalChapters - 1
                    isPlaying = false
                },
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.9.dp, palette.cardBorder),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("film_skip_finale_button"),
            ) {
                Text("Finale", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
            }
        }
    }
}
