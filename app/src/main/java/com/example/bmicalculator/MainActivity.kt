package com.example.bmicalculator

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bmicalculator.ui.theme.BMICalculatorTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Female
import androidx.compose.material3.Icon
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BMICalculatorTheme {
                HomeScreen()
            }
        }
    }
}

/* ----------------------- HOME SCREEN ----------------------- */

@Composable
fun HomeScreen() {

    var sex by remember { mutableStateOf("Male") }
    var heightInCm by remember { mutableFloatStateOf(170f) }
    var weightInput by remember { mutableStateOf("") }
    var weightUnit by remember { mutableStateOf("kg") }
    var age by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.background_color))
            .padding(16.dp)
    ) {

        Text("BMI Calculator", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        GenderSelector(
            sex = sex,
            onSexChange = { sex = it }
        )

        HeightPicker(
            onHeightChange = { heightInCm = it }
        )

        WeightAndAgeSection(
            weight = weightInput,
            onWeightChange = { weightInput = it },
            unit = weightUnit,
            onUnitChange = { weightUnit = it },
            age = age,
            onAgeChange = { age = it }
        )

        Button(
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.primary_blue)
            ),
            onClick = {
                val bmi = calculateBmi(weightInput, weightUnit, heightInCm)
                val intent = Intent(context, Result::class.java)
                intent.putExtra("BMI", bmi)
                intent.putExtra("AGE", age)
                intent.putExtra("SEX", sex)
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate BMI")
        }
    }
}

/* ----------------------- GENDER ----------------------- */

@Composable
fun GenderSelector(
    sex: String,
    onSexChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GenderItem(
            modifier = Modifier.weight(1f),
            text = "Male",
            isSelected = sex == "Male",
            onClick = { onSexChange("Male") }
        )
        GenderItem(
            modifier = Modifier.weight(1f),
            text = "Female",
            isSelected = sex == "Female",
            onClick = { onSexChange("Female") }
        )
    }
}

@Composable
fun GenderItem(
    modifier: Modifier,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon = if (text == "Male") Icons.Default.Male else Icons.Default.Female

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.card_color))
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) colorResource(R.color.primary_blue) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = if (isSelected) colorResource(R.color.primary_blue) else Color.Gray,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/* ----------------------- HEIGHT ----------------------- */

@Composable
fun HeightPicker(
    onHeightChange: (Float) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedUnit by remember { mutableStateOf("ft") }

    var selectedFeet by remember { mutableIntStateOf(5) }
    var selectedInches by remember { mutableIntStateOf(3) }

    var selectedMeter by remember { mutableIntStateOf(1) }
    var selectedCm by remember { mutableIntStateOf(70) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.white), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Box {
            TextButton(onClick = { expanded = true }) {
                Text(if (selectedUnit == "ft") "Height (ft/in)" else "Height (m/cm)")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("Height (ft/in)") },
                    onClick = { selectedUnit = "ft"; expanded = false }
                )
                DropdownMenuItem(
                    text = { Text("Height (m/cm)") },
                    onClick = { selectedUnit = "cm"; expanded = false }
                )
            }
        }

        if (selectedUnit == "ft") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NumberWheel(
                    modifier = Modifier.weight(1f),
                    range = (3..8).toList(),
                    selectedValue = selectedFeet,
                    onValueChange = { selectedFeet = it },
                    label = "ft"
                )
                NumberWheel(
                    modifier = Modifier.weight(1f),
                    range = (0..11).toList(),
                    selectedValue = selectedInches,
                    onValueChange = { selectedInches = it },
                    label = "in"
                )
            }

            val totalCm = ((selectedFeet * 12) + selectedInches) * 2.54f
            onHeightChange(totalCm)
            Text("$selectedFeet ft $selectedInches in (${totalCm.toInt()} cm)")

        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NumberWheel(
                    modifier = Modifier.weight(1f),
                    range = (0..2).toList(),
                    selectedValue = selectedMeter,
                    onValueChange = { selectedMeter = it },
                    label = "m"
                )
                NumberWheel(
                    modifier = Modifier.weight(1f),
                    range = (0..99).toList(),
                    selectedValue = selectedCm,
                    onValueChange = { selectedCm = it },
                    label = "cm"
                )
            }

            val totalCm = selectedMeter * 100 + selectedCm
            onHeightChange(totalCm.toFloat())
            val totalInches = totalCm / 2.54
            val feet = (totalInches / 12).toInt()
            val inches = (totalInches % 12).toInt()
            Text("$totalCm cm ($feet ft $inches in)")
        }
    }
}

/* ----------------------- NUMBER WHEEL ----------------------- */
// FIX: Replaced LazyColumn (which conflicts with parent scroll) with a custom
// drag-gesture-based wheel that works reliably in any layout.

@Composable
fun NumberWheel(
    modifier: Modifier,
    range: List<Int>,
    selectedValue: Int,
    onValueChange: (Int) -> Unit,
    label: String
) {
    // Track drag offset to determine when to snap to next/prev value
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    // Pixel threshold per item step (lower = more sensitive)
    val itemHeightPx = 60f

    Box(
        modifier = modifier
            .aspectRatio(5f / 6f)
            .background(colorResource(R.color.card_color), RoundedCornerShape(16.dp))
            .pointerInput(range, selectedValue) {
                detectVerticalDragGestures(
                    onDragEnd = { dragAccumulator = 0f },
                    onDragCancel = { dragAccumulator = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumulator += dragAmount
                        // Dragging UP (negative) = increase value
                        // Dragging DOWN (positive) = decrease value
                        val steps = (-dragAccumulator / itemHeightPx).roundToInt()
                        if (steps != 0) {
                            val currentIndex = range.indexOf(selectedValue)
                            val newIndex = (currentIndex + steps).coerceIn(0, range.lastIndex)
                            onValueChange(range[newIndex])
                            dragAccumulator += steps * itemHeightPx
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            // Show prev, selected, next values for visual context
            val currentIndex = range.indexOf(selectedValue)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                // Item above
                Text(
                    text = if (currentIndex > 0) range[currentIndex - 1].toString() else "",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier
                        .padding(4.dp)
                        .clickable {
                            if (currentIndex > 0) onValueChange(range[currentIndex - 1])
                        }
                )
                // Selected item
                Text(
                    text = selectedValue.toString(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.primary_blue),
                    modifier = Modifier.padding(4.dp)
                )
                // Item below
                Text(
                    text = if (currentIndex < range.lastIndex) range[currentIndex + 1].toString() else "",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier
                        .padding(4.dp)
                        .clickable {
                            if (currentIndex < range.lastIndex) onValueChange(range[currentIndex + 1])
                        }
                )
            }

            Text(label, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }

        // Top and bottom divider lines to show selection zone
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Spacer(modifier = Modifier.weight(1f))
            HorizontalDivider(color = colorResource(R.color.primary_blue).copy(alpha = 0.4f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(40.dp))
            HorizontalDivider(color = colorResource(R.color.primary_blue).copy(alpha = 0.4f), thickness = 1.dp)
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/* ----------------------- WEIGHT + AGE ----------------------- */

@Composable
fun WeightAndAgeSection(
    weight: String,
    onWeightChange: (String) -> Unit,
    unit: String,
    onUnitChange: (String) -> Unit,
    age: String,
    onAgeChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .aspectRatio(5f / 6f)
                .background(colorResource(R.color.white), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "Weight ($unit)",
                modifier = Modifier.clickable { expanded = true }
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("kg") },
                    onClick = { onUnitChange("kg"); expanded = false }
                )
                DropdownMenuItem(
                    text = { Text("lbs") },
                    onClick = { onUnitChange("lbs"); expanded = false }
                )
            }
            OutlinedTextField(
                value = weight,
                onValueChange = onWeightChange,
                singleLine = true,
                textStyle = TextStyle(
                    textAlign = TextAlign.Center,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.width(80.dp)
            )
            Box(
                modifier = Modifier
                    .height(1.dp)
                    .border(1.dp, colorResource(R.color.primary_blue))
                    .width(100.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .aspectRatio(5f / 6f)
                .background(colorResource(R.color.white), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Text("Age")
            OutlinedTextField(
                value = age,
                onValueChange = onAgeChange,
                singleLine = true,
                textStyle = TextStyle(
                    textAlign = TextAlign.Center,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.width(80.dp)
            )
            Box(
                modifier = Modifier
                    .height(1.dp)
                    .border(1.dp, colorResource(R.color.primary_blue))
                    .width(100.dp)
            )
        }
    }
}

/* ----------------------- BMI CALCULATION ----------------------- */

fun calculateBmi(
    weightInput: String,
    weightUnit: String,
    heightCm: Float
): Double {
    val weightFloat = weightInput.toFloatOrNull() ?: 0f
    val weightInKg = if (weightUnit == "kg") weightFloat else weightFloat * 0.453592f
    val heightMeters = heightCm / 100f
    return (weightInKg / (heightMeters * heightMeters)).toDouble()
}