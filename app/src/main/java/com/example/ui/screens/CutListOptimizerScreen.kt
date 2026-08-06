package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.ui.MainViewModel
import com.example.ui.components.SheetOptimizerCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CutListOptimizerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val parts by viewModel.partsToOptimize.collectAsState()
    val optResult by viewModel.optimizationResult.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var newPartName by remember { mutableStateOf("") }
    var newLength by remember { mutableStateOf("720") }
    var newWidth by remember { mutableStateOf("560") }
    var newQty by remember { mutableStateOf("2") }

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
                text = "قائمة القص وتحسين التقطيع Cut List Optimizer",
                color = Color(0xFFD48C46),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "خوارزمية رص أجزاء الخشب وتقليل الهدر على ألواح 2440 × 1220 مم",
                color = Color(0xFFD3C5B7),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Summary Statistics Banner
        optResult?.let { res ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1813)),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("عدد الألواح المطلوبة", color = Color(0xFFD3C5B7), fontSize = 11.sp)
                            Text("${res.totalSheetsRequired} ألواح", color = Color(0xFFD48C46), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1813)),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("معدل الاستغلال الكلي", color = Color(0xFFD3C5B7), fontSize = 11.sp)
                            Text("${String.format("%.1f", res.overallEfficiencyPercentage)}%", color = Color(0xFF4ADE80), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1813)),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("إجمالي القطع المرصوصة", color = Color(0xFFD3C5B7), fontSize = 11.sp)
                            Text("${res.totalPartsCount} قطعة", color = Color(0xFF38BDF8), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Visual Sheet Canvases
            items(res.sheets) { sheetRes ->
                SheetOptimizerCanvas(sheetResult = sheetRes)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Action Buttons Row
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD48C46), contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إضافة قطعة جديدة", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { viewModel.runOptimizer() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF38BDF8))
                ) {
                    Icon(Icons.Default.Autorenew, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إعادة الترتيب Optimizer")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Parts Input Table Section
        item {
            Text(
                text = "جدول القطع والأبعاد المعتمدة (Cut List):",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(parts) { part ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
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
                        Text(part.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "الأبعاد: ${part.lengthMm} × ${part.widthMm} مم | الكمية: ${part.quantity} قطعة",
                            color = Color(0xFFD3C5B7),
                            fontSize = 12.sp
                        )
                    }

                    IconButton(onClick = { viewModel.removePartFromOptimize(part.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة قطعة لجدول القص", color = Color.White) },
            text = {
                Column {
                    OutlinedTextField(
                        value = newPartName,
                        onValueChange = { newPartName = it },
                        label = { Text("اسم القطعة (مثال: درفة باب)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = newLength,
                            onValueChange = { newLength = it },
                            label = { Text("الطول مم") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newWidth,
                            onValueChange = { newWidth = it },
                            label = { Text("العرض مم") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newQty,
                        onValueChange = { newQty = it },
                        label = { Text("الكمية") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val l = newLength.toIntOrNull() ?: 500
                        val w = newWidth.toIntOrNull() ?: 400
                        val q = newQty.toIntOrNull() ?: 1
                        val name = newPartName.ifBlank { "قطعة مخصصة" }
                        viewModel.addPartToOptimize(name, l, w, q)
                        showAddDialog = false
                        newPartName = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD48C46))
                ) {
                    Text("إضافة", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("إلغاء", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF1E1813)
        )
    }
}
