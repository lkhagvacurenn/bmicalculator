package com.example.bmicalculator

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.bmicalculator.ui.theme.BMICalculatorTheme

class Result : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val bmi = intent.getDoubleExtra("BMI", 0.0)
        val age = intent.getStringExtra("AGE") ?: ""
        val sex = intent.getStringExtra("SEX") ?: "Male"
        setContent {
            BMICalculatorTheme {
                ResultScreen(bmi = bmi, age = age, sex = sex)
            }
        }
    }
}

/* ----------------------- DATA ----------------------- */

data class Advice(
    val rangeLabel: String,       // e.g. "18 - 24.5"
    val description: String,
    val healthStatus: String,
    val statusColor: Color,
    val detailsUrl: String
)

fun getBMIAdvice(bmi: Double, age: Int, sex: String): Advice {
    // Children / teens have different BMI interpretations
    if (age in 2..17) {
        return Advice(
            rangeLabel = "varies by age",
            description = "BMI in children and teenagers is assessed differently using age- and sex-specific percentile charts. Please consult a paediatrician for an accurate evaluation.",
            healthStatus = "Consult a Doctor",
            statusColor = Color(0xFF9C7B00),
            detailsUrl = "https://www.cdc.gov/healthyweight/bmi/childrens_bmi/about_childrens_bmi.html"
        )
    }

    // Seniors (65+) — slightly higher healthy range
    val isElderly = age >= 65

    return when {
        bmi < 18.5 -> Advice(
            rangeLabel = "< 18.5",
            description = if (sex == "Female")
                "A BMI below 18.5 suggests you may be underweight. Women in this range can experience hormonal imbalances and bone-density loss. Consider speaking with a nutritionist."
            else
                "A BMI below 18.5 suggests you may be underweight. This can affect energy levels and immune function. A balanced, calorie-sufficient diet is recommended.",
            healthStatus = "Underweight",
            statusColor = Color(0xFF2196F3),
            detailsUrl = "https://my.clevelandclinic.org/health/diseases/underweight"
        )

        bmi < 25.0 -> Advice(
            rangeLabel = "18.5 - 24.9",
            description = if (isElderly)
                "A BMI of 18.5 – 24.9 is generally healthy. For adults over 65, maintaining a BMI closer to 24 can help preserve muscle mass and bone strength. Keep up the great work!"
            else if (sex == "Female")
                "A BMI of 18.5 – 24.9 indicates a healthy weight. Keep maintaining your balanced lifestyle with regular activity and a nutritious diet!"
            else
                "A BMI of 18.5 – 24.9 indicates a healthy weight. Keep up your healthy habits and stay active!",
            healthStatus = "Healthy",
            statusColor = Color(0xFF4CAF50),
            detailsUrl = "https://www.who.int/news-room/fact-sheets/detail/healthy-diet"
        )

        bmi < 30.0 -> Advice(
            rangeLabel = "25 - 29.9",
            description = if (sex == "Female")
                "A BMI of 25 – 29.9 is considered overweight. Women in this range have a moderately increased risk for conditions like heart disease and type 2 diabetes. Small lifestyle changes can make a big difference."
            else
                "A BMI of 25 – 29.9 is considered overweight. This is associated with a moderately increased health risk. Incorporating regular exercise and mindful eating can help.",
            healthStatus = "Overweight",
            statusColor = Color(0xFFFF9800),
            detailsUrl = "https://www.who.int/news-room/fact-sheets/detail/obesity-and-overweight"
        )

        bmi < 35.0 -> Advice(
            rangeLabel = "30 - 34.9",
            description = "A BMI of 30 – 34.9 falls in the Obese Class I range. This is associated with a higher risk of cardiovascular disease, sleep apnea, and joint problems. Speaking with a healthcare professional is strongly advised.",
            healthStatus = "Obese (Class I)",
            statusColor = Color(0xFFE53935),
            detailsUrl = "https://www.who.int/news-room/fact-sheets/detail/obesity-and-overweight"
        )

        else -> Advice(
            rangeLabel = "> 35",
            description = "A BMI above 35 indicates severe obesity, which significantly increases health risks. Please consult a doctor or healthcare provider to discuss a safe, personalised plan.",
            healthStatus = "Severely Obese",
            statusColor = Color(0xFF880E4F),
            detailsUrl = "https://www.who.int/news-room/fact-sheets/detail/obesity-and-overweight"
        )
    }
}

/* ----------------------- BMI PROGRESS BAR ----------------------- */

@Composable
fun BMIProgressBar(bmi: Double) {
    val minBMI = 15f
    val maxBMI = 40f
    val progress = ((bmi.toFloat() - minBMI) / (maxBMI - minBMI)).coerceIn(0f, 1f)

    val trackBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF90CAF9), // light blue (underweight)
            Color(0xFF7986CB), // indigo (healthy)
            Color(0xFF7E57C2), // purple (overweight)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        // Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(trackBrush)
        )
        // Thumb
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(18.dp)
                    .offset(y = (-5).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF1A237E))
            )
        }
    }
}

/* ----------------------- RESULT SCREEN ----------------------- */

@Composable
fun ResultScreen(bmi: Double, age: String, sex: String) {
    val ageInt = age.toIntOrNull() ?: 30
    val advice = getBMIAdvice(bmi, ageInt, sex)
    val context = LocalContext.current
    val primaryBlue = Color(0xFF7986CB)
    val bgColor = Color(0xFFF0F2F8)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {

        // Title
        Text(
            text = "Your Result",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A2E)
        )

        // BMI Card
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(20.dp))
                .padding(24.dp)
        ) {
            Text(
                text = "Your BMI is:",
                fontSize = 16.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = String.format("%.1f", bmi),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A2E)
            )

            BMIProgressBar(bmi)

            Text(
                text = advice.healthStatus,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = advice.statusColor
            )
        }

        // Advice Card
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    append("A BMI of ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(advice.rangeLabel)
                    }
                    append(" indicates that\n")
                    append(advice.description)
                },
                fontSize = 14.sp,
                color = Color(0xFF3D3D3D),
                lineHeight = 22.sp
            )

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, advice.detailsUrl.toUri())
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Full Details  →", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Bottom action buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Share button
            IconButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "My BMI is ${String.format("%.1f", bmi)} — ${advice.healthStatus}. Calculated with BMI Calculator."
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share your BMI"))
                },
                modifier = Modifier
                    .size(56.dp)
                    .border(1.5.dp, primaryBlue.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = primaryBlue
                )
            }

            // Recalculate button
            val activity = (context as? ComponentActivity)
            IconButton(
                onClick = { activity?.finish() },
                modifier = Modifier
                    .size(56.dp)
                    .border(1.5.dp, primaryBlue.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Recalculate",
                    tint = primaryBlue
                )
            }
        }
    }
}