package com.kinya.marketpricetracker.ui.theme.screens.Splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.kinya.marketpricetracker.Navigation.Screen
import com.kinya.marketpricetracker.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    
    val primaryGreen = PrimaryDarkGreen
    val secondaryGreen = PrimaryGreen
    val accentGreen = TertiaryGreen
    val glowColor = SecondaryGreen

    // Animation states
    val scale = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val subTitleAlpha = remember { Animatable(0f) }
    val bottomAlpha = remember { Animatable(0f) }
    
    // Continuous floating/pulsing animation
    val infiniteTransition = rememberInfiniteTransition(label = "infinite")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    LaunchedEffect(Unit) {
        // Entrance animations
        launch {
            scale.animateTo(
                targetValue = 1.1f,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(800))
            delay(150)
            titleAlpha.animateTo(1f, animationSpec = tween(800))
            delay(150)
            subTitleAlpha.animateTo(1f, animationSpec = tween(800))
            delay(200)
            bottomAlpha.animateTo(1f, animationSpec = tween(800))
        }
        
        // Ensure we navigate after a reasonable time
        delay(3000)
        
        val targetScreen = if (auth.currentUser != null) Screen.Home.route else Screen.Login.route
        navController.navigate(targetScreen) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(primaryGreen, secondaryGreen, primaryGreen)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Background Decorative Elements (Circles)
        Canvas(modifier = Modifier.fillMaxSize().alpha(0.12f)) {
            drawCircle(
                color = accentGreen,
                radius = 450f,
                center = center.copy(x = size.width * 1.1f, y = size.height * 0.15f)
            )
            drawCircle(
                color = accentGreen,
                radius = 350f,
                center = center.copy(x = -size.width * 0.1f, y = size.height * 0.85f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glow and Logo
            Box(contentAlignment = Alignment.Center) {
                // Glow effect using radial gradient (compatible with all API levels)
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(scale.value * pulseScale)
                        .alpha(logoAlpha.value * 0.3f)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(glowColor, Color.Transparent)
                            ),
                            shape = CircleShape
                        )
                )
                
                // Glass Logo Card
                Surface(
                    modifier = Modifier
                        .size(130.dp)
                        .scale(scale.value * pulseScale)
                        .alpha(logoAlpha.value),
                    shape = RoundedCornerShape(36.dp),
                    color = Color.White.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "🛒",
                            fontSize = 75.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // App Name with spaced letters and custom font style
            Text(
                text = "M A R K E T P R I C E",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.alpha(titleAlpha.value),
                letterSpacing = 4.sp
            )
            Text(
                text = "T R A C K E R",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.alpha(titleAlpha.value),
                letterSpacing = 8.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Know the prices. Sell smarter",
                color = AccentOrange,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.alpha(subTitleAlpha.value)
            )
        }
        
        // Bottom Version Info
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .alpha(bottomAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(3.dp)
                    .background(TertiaryGreen.copy(alpha = 0.3f), CircleShape)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "v1.0.1",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
