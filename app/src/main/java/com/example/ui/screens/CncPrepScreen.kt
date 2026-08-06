package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CncGCodeGenerator
import com.example.domain.CncParameters
import com.example.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CncPrepScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val cncParams by viewModel.cncParams.collectAsState()
    val parts by viewModel.partsToOptimize.collectAsState()
    val context = LocalContext.current

    var selectedTab by remember { mutableStateOf(0) } // 0: G-Code, 1: DXF Code

    var toolDiameterStr by remember { mutableStateOf(cncParams.toolDiameterMm.toString()) }
    var feedRateStr by remember { mutableStateOf(cncParams.feedRateMmMin.toString()) }
    var spindleSpeedStr by remember { mutableStateOf(cncParams.spindleSpeedRpm.toString()) }
    var passDepthStr by remember { mutableStateOf(cncParams.passDepthMm.toString()) }

    val generatedGCode = remember(parts, cncParams) {
        CncGCodeGenerator.generateGCode(parts, cncParams)
    }

    val generatedDxfCode = remember(parts) {
        CncGCodeGenerator.generateDxfPreview(parts)
    }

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
                text = "إعدادات مكائن CNC وبرمجة G-Code",
                color = Color(0xFFD48C46),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "توليد ملفات التشغيل التلقائي واختبار المسارات لمكائن الراوتر CNC",
                color = Color(0xFFD3C5B7),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // CNC Tool Parameters Form
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1813)),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "معلمات أداة القطع والسرعة (CNC Tool Parameters)",
                        color = Color(0xFF38BDF8),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = toolDiameterStr,
                            onValueChange = {
                                toolDiameterStr = it
                                val d = it.toDoubleOrNull() ?: 6.0
                                viewModel.cncParams.value = viewModel.cncParams.value.copy(toolDiameterMm = d)
                            },
                            label = { Text("قطر البنط/الريشة (مم)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )

                        OutlinedTextField(
                            value = feedRateStr,
                            onValueChange = {
                                feedRateStr = it
                                val f = it.toIntOrNull() ?: 3500
                                viewModel.cncParams.value = viewModel.cncParams.value.copy(feedRateMmMin = f)
                            },
                            label = { Text("سرعة التغذية F") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = spindleSpeedStr,
                            onValueChange = {
                                spindleSpeedStr = it
                                val s = it.toIntOrNull() ?: 18000
                                viewModel.cncParams.value = viewModel.cncParams.value.copy(spindleSpeedRpm = s)
                            },
                            label = { Text("سرعة السبندل RPM") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )

                        OutlinedTextField(
                            value = passDepthStr,
                            onValueChange = {
                                passDepthStr = it
                                val p = it.toDoubleOrNull() ?: 6.0
                                viewModel.cncParams.value = viewModel.cncParams.value.copy(passDepthMm = p)
                            },
                            label = { Text("عمق الشوط (Pass) مم") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Output Format Selector Tabs (G-Code vs DXF)
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF1E1813),
                contentColor = Color(0xFFD48C46)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("ملف G-Code (.tap/.nc)", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("ملف DXF Vector", fontWeight = FontWeight.Bold) }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Code Output Viewer Block
        item {
            val codeText = if (selectedTab == 0) generatedGCode else generatedDxfCode

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedTab == 0) "برنامج G-Code للمكينة" else "هيكل متجهات DXF",
                            color = Color(0xFF38BDF8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("CNC Code", codeText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "تم نسخ الكود بنجاح لمحافظتك!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("نسخ الكود", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = codeText,
                        color = Color(0xFFF1F5F9),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(Color(0xFF020617), shape = RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    )
                }
            }
        }
    }
}
