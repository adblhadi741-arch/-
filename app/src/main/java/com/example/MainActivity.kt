package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.*
import com.example.data.repository.VideoProject
import com.example.ui.components.CustomAvatarView
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudioViewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_activity_scaffold"),
                    containerColor = Slate950
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Background dynamic glowing meshes
                        BackgroundGlows()

                        // Main Content Interface
                        StudioWorkspace()
                    }
                }
            }
        }
    }
}

@Composable
fun BackgroundGlows() {
    val infiniteTransition = rememberInfiniteTransition(label = "glow_movement")
    
    // Smooth shifting offsets to make the frosted glass backgrounds look alive
    val glow1X by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow1_x"
    )
    val glow2Y by infiniteTransition.animateFloat(
        initialValue = 400f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow2_y"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Deep Fuchsia Light Top/Left
        Box(
            modifier = Modifier
                .size(350.dp)
                .offset(x = glow1X.dp, y = (-80).dp)
                .blur(120.dp)
                .background(Fuchsia500.copy(alpha = 0.22f), shape = CircleShape)
        )

        // Cosmic Indigo Light Mid/Right
        Box(
            modifier = Modifier
                .size(400.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 100.dp, y = glow2Y.dp)
                .blur(140.dp)
                .background(Indigo600.copy(alpha = 0.25f), shape = CircleShape)
        )
    }
}

@Composable
fun StudioWorkspace(
    viewModel: StudioViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentAvatar by viewModel.currentAvatar.collectAsState()
    val scriptText by viewModel.scriptText.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    
    val isGeminiLoading by viewModel.isGeminiLoading.collectAsState()
    val geminiError by viewModel.geminiError.collectAsState()
    
    val isRenderingVideo by viewModel.isRenderingVideo.collectAsState()
    val renderingStep by viewModel.renderingStep.collectAsState()
    
    val activeProject by viewModel.activePlayingProject.collectAsState()
    val savedAvatars by viewModel.savedAvatars.collectAsState()
    val videoProjects by viewModel.videoProjects.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Character, 1: Script & AI, 2: Soundtrack & Render

    // Video Generator Options
    var projectTitleInput by remember { mutableStateOf("") }
    var backgroundMusicSelection by remember { mutableStateOf("موجة الكترونية") }
    
    // Preset Avatar Config Box State
    var newAvatarNameInput by remember { mutableStateOf("") }
    
    // AI Creator Script Generator prompts
    var promptTopicInput by remember { mutableStateOf("") }
    var promptStyleSelection by remember { mutableStateOf("إخباري فخم") }

    // Render flow or Playback overlay dialogs
    if (isRenderingVideo) {
        RenderVideoDialog(stepDescription = renderingStep)
    }

    if (activeProject != null) {
        VideoPlaybackOverlay(
            project = activeProject!!,
            isSpeaking = isSpeaking,
            onClose = { viewModel.stopVideoPlayback() }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. HEADER (Styled Arabic Typography & Studio Glass Icon)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "رواي - استوديو الفن الإبداعي",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.testTag("app_title")
                )
                Text(
                    text = "صانع الفيديوهات بالذكاء الاصطناعي مع الشخصيات الافتراضية",
                    color = Slate300,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Start
                )
            }
            
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(12.dp))
                    .background(Color(0x1BFFFFFF))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Emerald500, shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "جاهز للإلقاء", color = Color.White, fontSize = 10.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 2. LIVE AVATAR MONITOR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(26.dp))
                .border(1.dp, GlassBorderWhite, RoundedCornerShape(26.dp))
                .background(GlassWhite10)
                .testTag("avatar_preview_container"),
            contentAlignment = Alignment.Center
        ) {
            CustomAvatarView(
                config = currentAvatar,
                isSpeaking = isSpeaking,
                modifier = Modifier.fillMaxSize()
            )

            // Subtitle overlay during active live testing
            if (isSpeaking && activeProject == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 16.dp, start = 12.dp, end = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = scriptText,
                        color = Color.White,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Quick Floating Control Panel Action
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                IconButton(
                    onClick = {
                        if (isSpeaking) viewModel.stopSpeaking() else viewModel.speakCurrentScript()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(GlassBlack40, shape = CircleShape)
                        .testTag("speak_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Close else Icons.Default.PlayArrow,
                        contentDescription = "تشغيل الإلقاء الصوتي",
                        tint = Color.White
                    )
                }
            }

            // Overlay caption for Voice metrics
            val activeGenderLabel = when (currentAvatar.gender) {
                GenderType.MALE -> "ذكر"
                GenderType.FEMALE -> "أنثى"
                GenderType.ROBOT -> "روبوت ذكي"
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$activeGenderLabel | السرعة: ${currentAvatar.voiceSpeed}x",
                    color = Color.White,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. SELECTION WORKSPACE TABS (Material Glass look)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassWhite10)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val tabs = listOf("خصائص الشخصية", "كتابة النص بالذكاء", "الموسيقى والتصدير")
            tabs.forEachIndexed { index, label ->
                val isSelected = activeTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) GlassWhite20 else Color.Transparent)
                        .clickable { activeTab = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else Slate400,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. TAB DETAILS MAIN PANEL
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, GlassBorderWhite, RoundedCornerShape(22.dp))
                .background(GlassWhite10)
                .padding(16.dp)
        ) {
            when (activeTab) {
                0 -> {
                    // TAB 1: AVATAR CUSTOMIZER SLIDERS
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "تخصيص الهوية المظهرية والرقمية",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // A. GENDER CONTROL
                        Text("الجنس والهيكل الافتراضي:", color = Slate300, fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (gender in GenderType.values()) {
                                val selected = currentAvatar.gender == gender
                                val genderLabel = when (gender) {
                                    GenderType.MALE -> "ذكر"
                                    GenderType.FEMALE -> "أنثى"
                                    GenderType.ROBOT -> "روبوت ذكي"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) Indigo600.copy(alpha = 0.8f) else GlassWhite10)
                                        .border(1.dp, if (selected) Indigo400 else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateAvatar { it.copy(gender = gender) } },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = genderLabel, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // B. HAIRSTYLE
                        Text("غطاء الرأس وتصفيفة الشعر:", color = Slate300, fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (hair in Hairstyle.values()) {
                                val selected = currentAvatar.hairstyle == hair
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) Fuchsia500.copy(alpha = 0.8f) else GlassWhite10)
                                        .border(1.dp, if (selected) Fuchsia600 else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateAvatar { it.copy(hairstyle = hair) } }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(text = hair.displayName, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // C. SKIN TONES
                        Text("ملون البشرة الأصيل:", color = Slate300, fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (tone in SkinTone.values()) {
                                val selected = currentAvatar.skinTone == tone
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(tone.hexColor)))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.updateAvatar { it.copy(skinTone = tone) } }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // D. OUTFIT DESIGNS
                        Text("قالب الزي العربي والعالمي:", color = Slate300, fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (outfit in OutfitType.values()) {
                                val selected = currentAvatar.outfit == outfit
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) Indigo600.copy(alpha = 0.8f) else GlassWhite10)
                                        .border(1.dp, if (selected) Indigo400 else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable { viewModel.updateAvatar { it.copy(outfit = outfit) } },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = outfit.displayName, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // E. OUTFIT COLOR SELECTOR
                        Text("درجة لون الزي المختار:", color = Slate300, fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val presetColors = listOf("#FFFFFF", "#1E293B", "#10B981", "#EF4444", "#3B82F6", "#D946EF", "#F59E0B")
                            for (colorHex in presetColors) {
                                val selected = currentAvatar.outfitColorHex == colorHex
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(colorHex)))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) Color.White else Color.Gray,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.updateAvatar { it.copy(outfitColorHex = colorHex) } }
                                )
                            }
                        }

                        // F. ACCESSORIES
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ارتداء نظارة ذهبية كلاسيكية:", color = Slate300, fontSize = 11.sp)
                            Switch(
                                checked = currentAvatar.wearGlasses,
                                onCheckedChange = { checked ->
                                    viewModel.updateAvatar { config -> config.copy(wearGlasses = checked) }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Fuchsia500,
                                    checkedTrackColor = Fuchsia500.copy(alpha = 0.4f)
                                )
                            )
                        }

                        if (currentAvatar.gender == GenderType.MALE) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("كثافة وموديل اللحية:", color = Slate300, fontSize = 11.sp)
                                }
                                val styles = listOf("NONE" to "أملس", "LIGHT" to "خفيفة", "FULL" to "كاملة")
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for ((key, label) in styles) {
                                        val active = currentAvatar.beardStyle == key
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (active) Fuchsia500.copy(alpha = 0.8f) else GlassWhite10)
                                                .clickable { viewModel.updateAvatar { it.copy(beardStyle = key) } }
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(text = label, color = Color.White, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // G. PITCH & SPEED
                        Text(
                            "طبقة الصوت المخصصة والسرعة (TTS):",
                            color = Slate300,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("الدرجة (Pitch): ${"%.1f".format(currentAvatar.voicePitch)}", color = Slate400, fontSize = 10.sp)
                                Slider(
                                    value = currentAvatar.voicePitch,
                                    onValueChange = { value -> viewModel.updateAvatar { a -> a.copy(voicePitch = value) } },
                                    valueRange = 0.5f..2.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Indigo400,
                                        activeTrackColor = Indigo400
                                    )
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("السرعة (Speed): ${"%.2f".format(currentAvatar.voiceSpeed)}x", color = Slate400, fontSize = 10.sp)
                                Slider(
                                    value = currentAvatar.voiceSpeed,
                                    onValueChange = { value -> viewModel.updateAvatar { a -> a.copy(voiceSpeed = value) } },
                                    valueRange = 0.5f..2.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Fuchsia500,
                                        activeTrackColor = Fuchsia500
                                    )
                                )
                            }
                        }

                        // H. THEME BACKGROUND LIGHTING SELECTOR
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("سمة الخلفية الضوئية:", color = Slate300, fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (bg in BackgroundTheme.values()) {
                                val selected = currentAvatar.backgroundTheme == bg
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color(android.graphics.Color.parseColor(bg.startHex)),
                                                    Color(android.graphics.Color.parseColor(bg.endHex))
                                                )
                                            )
                                        )
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.updateAvatar { it.copy(backgroundTheme = bg) } }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(text = bg.displayName, color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // SAVE CHARACTER MODULE WITH GENTLE NAME CARD INPUT
                        Divider(color = GlassBorderWhite)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newAvatarNameInput,
                                onValueChange = { newAvatarNameInput = it },
                                placeholder = { Text("أدخل اسم رداء الشخصية...", color = Slate400, fontSize = 11.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("avatar_name_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Indigo400,
                                    unfocusedBorderColor = GlassBorderWhite,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                textStyle = TextStyle(fontSize = 12.sp, textAlign = TextAlign.Right)
                            )

                            Button(
                                onClick = {
                                    if (newAvatarNameInput.isBlank()) {
                                        Toast.makeText(context, "يرجى كتابة اسم لحفظ تعديلات الشخصية", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.saveCurrentAvatar(newAvatarNameInput)
                                        Toast.makeText(context, "تم حفظ الشخصية بنجاح!", Toast.LENGTH_SHORT).show()
                                        newAvatarNameInput = "" // Clear
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                                modifier = Modifier.testTag("save_avatar_button")
                            ) {
                                Text("حفظ الثوب", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }
                1 -> {
                    // TAB 2: TEXT EDITOR & GEMINI SCRIPT CREATOR
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "صانع وسيناريو المحتوى الإبداعي",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // Raw Text Editor
                        OutlinedTextField(
                            value = scriptText,
                            onValueChange = { viewModel.updateScriptText(it) },
                            label = { Text("مضمون النص الإلقائي للشخصية الافتراضية", color = Slate300, fontSize = 11.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .testTag("script_text_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Fuchsia500,
                                unfocusedBorderColor = GlassBorderWhite,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            textStyle = TextStyle(fontSize = 12.sp, textAlign = TextAlign.Right)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Dynamic Gemini Writing Assistant Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, GlassBorderWhite, RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "مساعد كتابة Gemini AI",
                                        tint = Fuchsia500,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "مساعد الكتابة الذكي (Gemini Web API):",
                                        color = Fuchsia500,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = promptTopicInput,
                                    onValueChange = { promptTopicInput = it },
                                    placeholder = { Text("مثال: فوائد التمر والقهوة العربية للأجسام...", color = Slate400, fontSize = 11.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_topic_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Indigo400,
                                        unfocusedBorderColor = GlassBorderWhite,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    textStyle = TextStyle(fontSize = 11.sp, textAlign = TextAlign.Right)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("أسلوب الإلقاء الفني:", color = Slate300, fontSize = 11.sp)

                                    val styles = listOf("إخباري فخم", "حكيم هادئ", "قصصي دافئ", "تقني حماسي")
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        for (s in styles) {
                                            val current = promptStyleSelection == s
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (current) Indigo600 else GlassWhite10)
                                                    .clickable { promptStyleSelection = s }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                            ) {
                                                Text(text = s, color = Color.White, fontSize = 9.sp)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                if (geminiError != null) {
                                    Text(
                                        text = geminiError!!,
                                        color = Color(0xFFEF4444),
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                Button(
                                    onClick = {
                                        if (promptTopicInput.isBlank()) {
                                            Toast.makeText(context, "أدخل فكرة أو موضوعاً ليقوم الذكاء الاصطناعي بكتابتها!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            viewModel.generateScriptWithAi(promptTopicInput, promptStyleSelection)
                                        }
                                    },
                                    enabled = !isGeminiLoading,
                                    colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_write_button")
                                ) {
                                    if (isGeminiLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("جاري تفريغ فكرتك من العقل السحابي...", fontSize = 11.sp, color = Color.White)
                                    } else {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("صياغة النص السحرية بالذكاء الاصطناعي ✨", fontSize = 11.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // TAB 3: VIDEOGRAPHY GRAPHICS SOUND & RENDER COMPOSITE
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "موسيقى الصوت وإنتاج المشهد",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // Output Project Title Title
                        OutlinedTextField(
                            value = projectTitleInput,
                            onValueChange = { projectTitleInput = it },
                            label = { Text("ضع عنواناً للفيديو الجديد", color = Slate300, fontSize = 11.sp) },
                            placeholder = { Text("مثال: التقرير الإخباري الفاخر", color = Slate400, fontSize = 11.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("project_title_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Indigo400,
                                unfocusedBorderColor = GlassBorderWhite,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            textStyle = TextStyle(fontSize = 11.sp, textAlign = TextAlign.Right)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Audio track options
                        Text("مساق الموسيقى الخلفية المدمجة:", color = Slate300, fontSize = 11.sp)
                        val tracks = listOf("أجواء دبي المستقبلية", "دقات الأخبار الوثائقية", "كلاسيكيات البيانو", "تقنية الكترونية هادئة", "بدون مؤثرات")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (t in tracks) {
                                val active = backgroundMusicSelection == t
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) Fuchsia500.copy(alpha = 0.8f) else GlassWhite10)
                                        .border(1.dp, if (active) Fuchsia600 else Color.Transparent, RoundedCornerShape(8.dp))
                                        .clickable { backgroundMusicSelection = t }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(text = t, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Final Magic Button to Render the video projects
                        Button(
                            onClick = {
                                viewModel.renderVideoProject(projectTitleInput, backgroundMusicSelection)
                                projectTitleInput = "" // reset
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Fuchsia500),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("render_video_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "رندرة وتحويل النص للفيديو",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "بناء ومونتاج مشهد الفيديو السحري 🎬",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5. SAVED AVATAR PRESET CARDS PANEL (Horizontal row)
        if (savedAvatars.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "الدواليب المحفوظة للأشكال السابقة:",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (av in savedAvatars) {
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassWhite10)
                                .border(1.dp, GlassBorderWhite, RoundedCornerShape(12.dp))
                                .clickable { viewModel.loadAvatarIntoStudio(av) }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color(android.graphics.Color.parseColor(av.backgroundTheme.startHex)),
                                                    Color(android.graphics.Color.parseColor(av.backgroundTheme.endHex))
                                                )
                                            )
                                        )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = av.name,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "حذف شخص",
                                    color = Color(0xFFEF4444),
                                    fontSize = 9.sp,
                                    modifier = Modifier
                                        .clickable { viewModel.deleteAvatar(av) }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 6. RENDERED OUTPUTS SECTION ("أعمالي وفيديوهاتي المكتملة") (List of rendered videos)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = "مكتبة أعمالي ومقاطعي الجاهزة:",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (videoProjects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, GlassBorderWhite, RoundedCornerShape(16.dp))
                        .background(GlassWhite10),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد فيديوهات مكتملة حتى الآن. صمّم شخصيتك واضغط على 'بناء ومونتاج المشهد' بالأعلى!",
                        color = Slate400,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (proj in videoProjects) {
                        VideoProjectRowItem(
                            project = proj,
                            onPlay = { viewModel.playVideoProject(proj) },
                            onDelete = { viewModel.deleteVideoProject(proj.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoProjectRowItem(
    project: VideoProject,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    val formattedDate = remember(project.timestamp) { formatter.format(Date(project.timestamp)) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, GlassBorderWhite, RoundedCornerShape(16.dp))
            .background(GlassWhite15)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle avatar preview
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(android.graphics.Color.parseColor(project.avatarConfig.backgroundTheme.startHex)),
                                Color(android.graphics.Color.parseColor(project.avatarConfig.backgroundTheme.endHex))
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Micro Avatar rendering scale
                CustomAvatarView(
                    config = project.avatarConfig,
                    isSpeaking = false,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text Details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
            ) {
                Text(
                    text = project.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "الخلفية: ${project.backgroundMusicName} | المدة المقدرة: ${project.durationSeconds} ثانية",
                    color = Slate300,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "تاريخ البناء: $formattedDate",
                    color = Slate400,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onPlay,
                    modifier = Modifier
                        .size(40.dp)
                        .background(Indigo600, shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "تشغيل وعرض الفيديو",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.Black.copy(alpha = 0.3f), shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "حذف الفيديو",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// Staged Loader Rendering Screen
@Composable
fun RenderVideoDialog(stepDescription: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(80.dp),
                    color = Fuchsia500,
                    strokeWidth = 4.dp
                )
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Fuchsia500,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "جاري دمج ومونتاج الفيديو السحري...",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stepDescription,
                color = Slate300,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.animateContentSize()
            )
        }
    }
}

// Playback video player overlay
@Composable
fun VideoPlaybackOverlay(
    project: VideoProject,
    isSpeaking: Boolean,
    onClose: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val waveHeight1 by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave1"
    )
    val waveHeight2 by infiniteTransition.animateFloat(
        initialValue = 40f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .border(2.dp, Indigo400, RoundedCornerShape(26.dp))
                .background(GlassBlack40)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = project.title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .background(GlassWhite10, shape = CircleShape)
                        .size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إغلاق المشهد",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, GlassBorderWhite, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                CustomAvatarView(
                    config = project.avatarConfig,
                    isSpeaking = isSpeaking,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 16.dp, start = 12.dp, end = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.8f))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = project.arabicText,
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "آلة العزف الكرتونية",
                    tint = Fuchsia500,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "المسار الموسيقي النشط في الخلفية: ${project.backgroundMusicName}",
                    color = Slate300,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .height(60.dp)
                    .fillMaxWidth(0.8f),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val heights = listOf(waveHeight1, waveHeight2, waveHeight1 * 1.2f, waveHeight2 * 0.8f, waveHeight1 * 0.4f, waveHeight2 * 1.4f)
                val visualHeights = if (isSpeaking) heights else listOf(4f, 4f, 4f, 4f, 4f, 4f)
                
                for (rh in visualHeights) {
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(rh.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Fuchsia500, Indigo400)
                                )
                            )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isSpeaking) "جاري إلقاء نصوص المحتوى الإبداعي..." else "انتهى إلقاء المشهد",
                color = if (isSpeaking) Indigo400 else Slate400,
                fontSize = 11.sp
            )
        }
    }
}
