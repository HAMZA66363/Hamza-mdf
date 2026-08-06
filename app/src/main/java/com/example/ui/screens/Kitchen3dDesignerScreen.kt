package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.KitchenCalculatorEngine
import com.example.ui.MainViewModel
import com.example.ui.components.Kitchen3dPreviewCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Kitchen3dDesignerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var finishName by remember { mutableStateOf("أكريليك رمادي فاخر") }
    var finishColor by remember { mutableStateOf(Color(0xFF475569)) }
    var hasTallOven by remember { mutableStateOf(true) }
    var hasIsland by remember { mutableStateOf(false) }

    var selectedCabinetType by remember { mutableStateOf("خزانة سفلية (Base Cabinet)") }
    var widthMm by remember { mutableStateOf("800") }
    var heightMm by remember { mutableStateOf("720") }
    var depthMm by remember { mutableStateOf("560") }

    var generatedCutList by remember { mutableStateOf(KitchenCalculatorEngine.generateDefaultCutListForCabinet(selectedCabinetType, 800, 720, 560)) }
    var showSuccessSnackbar by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF14100C))
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp)
    ) {
        // Header
        item {
            Text(
                text = "نظام تصميم المطابخ والخزائن 3D",
                color = Color(0xFFD48C46),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "معاينة تفاعلية وتحويل التصميم مباشرة لـ Cut List وقائمة تصنيع",
                color = Color(0xFFD3C5B7),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 3D Canvas Preview Card Component
        item {
            Kitchen3dPreviewCanvas(
                finishName = finishName,
                finishColor = finishColor,
                hasTallOven = hasTallOven,
                hasIsland = hasIsland
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Finish Options & Customization Row
        item {
            Text(
                text = "نوع خامة MDF ولون الواجهات",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FinishOptionChip(
                    label = "أكريليك رمادي",
                    color = Color(0xFF475569),
                    isSelected = finishName == "أكريليك رمادي فاخر",
                    onClick = {
                        finishName = "أكريليك رمادي فاخر"
                        finishColor = Color(0xFF475569)
                    },
                    modifier = Modifier.weight(1f)
                )
                FinishOptionChip(
                    label = "خشب جوز دافئ",
                    color = Color(0xFF8C5A2B),
                    isSelected = finishName == "خشب جوز دافئ",
                    onClick = {
                        finishName = "خشب جوز دافئ"
                        finishColor = Color(0xFF8C5A2B)
                    },
                    modifier = Modifier.weight(1f)
                )
                FinishOptionChip(
                    label = "أبيض لمعان عالي",
                    color = Color(0xFFE2E8F0),
                    isSelected = finishName == "أبيض لمعان عالي High-Gloss",
                    onClick = {
                        finishName = "أبيض لمعان عالي High-Gloss"
                        finishColor = Color(0xFFCBD5E1)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Layout Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = hasTallOven,
                        onCheckedChange = { hasTallOven = it },
                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFFD48C46))
                    )
                    Text("إضافة عمود فرن وثلاجة", color = Color.White, fontSize = 13.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = hasIsland,
                        onCheckedChange = { hasIsland = it },
                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFFD48C46))
                    )
                    Text("جزيرة وسطية (Island)", color = Color.White, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Cabinet Unit Generator Form
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1813)),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "منشئ مقاسات الوحدات والتفصيل",
                        color = Color(0xFFD48C46),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("نوع الوحدة:", color = Color(0xFFD3C5B7), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))

                    val cabinetTypes = listOf(
                        "خزانة سفلية (Base Cabinet)",
                        "خزانة علوية (Wall Cabinet)",
                        "وحدة أدراج (Drawer Unit)"
                    )

                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCabinetType,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFD48C46)
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            cabinetTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        selectedCabinetType = type
                                        expanded = false
                                        generatedCutList = KitchenCalculatorEngine.generateDefaultCutListForCabinet(
                                            type,
                                            widthMm.toIntOrNull() ?: 800,
                                            heightMm.toIntOrNull() ?: 720,
                                            depthMm.toIntOrNull() ?: 560
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Dimensions Row (mm)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = widthMm,
                            onValueChange = {
                                widthMm = it
                                generatedCutList = KitchenCalculatorEngine.generateDefaultCutListForCabinet(
                                    selectedCabinetType,
                                    it.toIntOrNull() ?: 800,
                                    heightMm.toIntOrNull() ?: 720,
                                    depthMm.toIntOrNull() ?: 560
                                )
                            },
                            label = { Text("العرض مم") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        OutlinedTextField(
                            value = heightMm,
                            onValueChange = {
                                heightMm = it
                                generatedCutList = KitchenCalculatorEngine.generateDefaultCutListForCabinet(
                                    selectedCabinetType,
                                    widthMm.toIntOrNull() ?: 800,
                                    it.toIntOrNull() ?: 720,
                                    depthMm.toIntOrNull() ?: 560
                                )
                            },
                            label = { Text("الارتفاع مم") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        OutlinedTextField(
                            value = depthMm,
                            onValueChange = {
                                depthMm = it
                                generatedCutList = KitchenCalculatorEngine.generateDefaultCutListForCabinet(
                                    selectedCabinetType,
                                    widthMm.toIntOrNull() ?: 800,
                                    heightMm.toIntOrNull() ?: 720,
                                    it.toIntOrNull() ?: 560
                                )
                            },
                            label = { Text("العمق مم") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            generatedCutList.forEach { part ->
                                viewModel.addPartToOptimize(
                                    name = part.name,
                                    length = part.lengthMm,
                                    width = part.widthMm,
                                    quantity = part.quantity
                                )
                            }
                            showSuccessSnackbar = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD48C46), contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.ContentCut, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إرسال القطع الناتجة إلى Cut List Optimizer", fontWeight = FontWeight.Bold)
                    }

                    if (showSuccessSnackbar) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✓ تم تحويل القطع بنجاح إلى جدول القص وقوائم Optimizer!",
                            color = Color(0xFF4ADE80),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Generated Cut Parts Table Header
        item {
            Text(
                text = "قائمة الألواح والقطع المستخرجة للوحدة الحاليّة:",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(generatedCutList) { part ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1813)),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(part.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("العدد: ${part.quantity} قطعة | المادة: MDF 18mm", color = Color(0xFFD3C5B7), fontSize = 11.sp)
                    }
                    Text(
                        text = "${part.lengthMm} × ${part.widthMm} مم",
                        color = Color(0xFF38BDF8),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FinishOptionChip(
    label: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = if (isSelected) Color(0xFF33200F) else Color(0xFF1E1813),
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFFD48C46) else Color(0xFF3D3228),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(color, shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = Color.White, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}
