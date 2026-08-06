package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.KitchenCalculationRequest
import com.example.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitchenCalculatorScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val req by viewModel.calcRequest.collectAsState()
    val breakdown by viewModel.calcBreakdown.collectAsState()

    var lengthStr by remember { mutableStateOf(req.lengthMeters.toString()) }
    var widthStr by remember { mutableStateOf(req.widthMeters.toString()) }
    var sheetPriceStr by remember { mutableStateOf(req.mdfSheetPrice.toString()) }
    var mdfThicknessStr by remember { mutableStateOf(req.mdfThicknessMm.toString()) }
    var laborRateStr by remember { mutableStateOf(req.laborDailyRate.toString()) }

    var saveProjectTitle by remember { mutableStateOf("") }
    var saveClientName by remember { mutableStateOf("") }
    var showSaveDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF14100C))
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp)
    ) {
        // Title Header
        item {
            Text(
                text = "حاسبة المطابخ والمواد الشاملة",
                color = Color(0xFFD48C46),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "حساب كمية ألواح MDF وشريط PVC والإكسسوارات مع التسعير",
                color = Color(0xFFD3C5B7),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Input Parameters Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1813)),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "قياسات المكان وخامات MDF",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = lengthStr,
                            onValueChange = {
                                lengthStr = it
                                val l = it.toDoubleOrNull() ?: 0.0
                                viewModel.calcRequest.value = viewModel.calcRequest.value.copy(lengthMeters = l)
                            },
                            label = { Text("الطول (متر)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = widthStr,
                            onValueChange = {
                                widthStr = it
                                val w = it.toDoubleOrNull() ?: 0.0
                                viewModel.calcRequest.value = viewModel.calcRequest.value.copy(widthMeters = w)
                            },
                            label = { Text("العرض (متر)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = sheetPriceStr,
                            onValueChange = {
                                sheetPriceStr = it
                                val p = it.toDoubleOrNull() ?: 0.0
                                viewModel.calcRequest.value = viewModel.calcRequest.value.copy(mdfSheetPrice = p)
                            },
                            label = { Text("سعر لوح MDF ($)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = laborRateStr,
                            onValueChange = {
                                laborRateStr = it
                                val lr = it.toDoubleOrNull() ?: 0.0
                                viewModel.calcRequest.value = viewModel.calcRequest.value.copy(laborDailyRate = lr)
                            },
                            label = { Text("أجرة النجار اليومية ($)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Summary Statistics Cards
        item {
            Text(
                text = "نتائج حساب المواد والكميات المطلوب شراؤها:",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ResultMetricCard(
                    label = "ألواح MDF",
                    value = "${breakdown.estimatedMdfSheets} ألواح",
                    sub = "122 × 244 سم",
                    icon = Icons.Default.Layers,
                    color = Color(0xFFD48C46),
                    modifier = Modifier.weight(1f)
                )
                ResultMetricCard(
                    label = "شريط PVC",
                    value = "${breakdown.pvcMeters} متر",
                    sub = "حماية أطراف الخشب",
                    icon = Icons.Default.LinearScale,
                    color = Color(0xFF38BDF8),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ResultMetricCard(
                    label = "المفصلات الهيدروليك",
                    value = "${breakdown.hingesCount} قطعة",
                    sub = "Blum / Soft-Close",
                    icon = Icons.Default.Build,
                    color = Color(0xFF4ADE80),
                    modifier = Modifier.weight(1f)
                )
                ResultMetricCard(
                    label = "سحابات الأدراج",
                    value = "${breakdown.drawerSlidesCount} طقم",
                    sub = "مجاري سحاب 50سم",
                    icon = Icons.Default.ViewStream,
                    color = Color(0xFFFB923C),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Cost Breakdown Details
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1813)),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "تفاصيل التكلفة والتسعير النهائي",
                        color = Color(0xFFD48C46),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    CostLineItem("تكلفة ألواح MDF", "${breakdown.mdfTotalCost} $")
                    CostLineItem("تكلفة شريط PVC", "${breakdown.pvcTotalCost} $")
                    CostLineItem("تكلفة المفصلات والسحابات", "${breakdown.hingesTotalCost + breakdown.drawerSlidesCost} $")
                    CostLineItem("البراغي والإكسسوارات الثانوية", "${breakdown.screwsAndAccessoriesCost} $")
                    Divider(color = Color(0xFF3D3228), modifier = Modifier.padding(vertical = 8.dp))
                    CostLineItem("إجمالي تكلفة المواد", "${breakdown.totalMaterialCost} $", isBold = true)
                    CostLineItem("أجور العمال والنجارين", "${breakdown.totalLaborCost} $", isBold = true)
                    Divider(color = Color(0xFF3D3228), modifier = Modifier.padding(vertical = 8.dp))
                    CostLineItem("صافي التكلفة المباشرة", "${breakdown.netCost} $", isBold = true, highlightColor = Color(0xFF38BDF8))
                    CostLineItem("هامش الربح التقديري (30%)", "${breakdown.profitAmount} $", isBold = true, highlightColor = Color(0xFF4ADE80))

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF33200F),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("السعر المقترح للعميل:", color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${String.format("%.1f", breakdown.finalQuotationPrice)} $",
                                color = Color(0xFFD48C46),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD48C46), contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("حفظ الحسبة كمشروع جديد", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("حفظ المشروع", color = Color.White) },
            text = {
                Column {
                    OutlinedTextField(
                        value = saveProjectTitle,
                        onValueChange = { saveProjectTitle = it },
                        label = { Text("اسم المشروع") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = saveClientName,
                        onValueChange = { saveClientName = it },
                        label = { Text("اسم العميل") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (saveProjectTitle.isNotBlank()) {
                            viewModel.saveNewProject(
                                title = saveProjectTitle,
                                clientName = saveClientName,
                                phone = "0500000000",
                                finalPrice = breakdown.finalQuotationPrice,
                                status = "جديد"
                            )
                            showSaveDialog = false
                            saveProjectTitle = ""
                            saveClientName = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD48C46))
                ) {
                    Text("حفظ", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("إلغاء", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF1E1813)
        )
    }
}

@Composable
fun ResultMetricCard(
    label: String,
    value: String,
    sub: String,
    icon: ImageVector? = null,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1813)),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, color = Color(0xFFD3C5B7), fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = Color.Gray, fontSize = 10.sp)
        }
    }
}

@Composable
fun CostLineItem(
    title: String,
    value: String,
    isBold: Boolean = false,
    highlightColor: Color = Color.White
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = if (isBold) Color.White else Color(0xFFD3C5B7),
            fontSize = if (isBold) 13.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            color = highlightColor,
            fontSize = if (isBold) 13.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
        )
    }
}
