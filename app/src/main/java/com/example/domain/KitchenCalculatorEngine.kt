package com.example.domain

import kotlin.math.ceil

data class KitchenCalculationRequest(
    val lengthMeters: Double = 4.0,
    val widthMeters: Double = 3.0,
    val heightMeters: Double = 2.4,
    val mdfSheetPrice: Double = 45.0, // USD or Local currency per sheet
    val mdfThicknessMm: Int = 18,
    val finishType: String = "MDF أبيض ميلامين",
    val pvcMeterPrice: Double = 1.2,
    val hingePrice: Double = 2.5,
    val drawerSlidePrice: Double = 8.0,
    val laborDailyRate: Double = 50.0,
    val daysRequired: Int = 3,
    val profitMarginPercent: Double = 30.0
)

data class KitchenCostBreakdown(
    val totalLinearMeters: Double,
    val estimatedMdfSheets: Int,
    val mdfTotalCost: Double,
    val pvcMeters: Int,
    val pvcTotalCost: Double,
    val hingesCount: Int,
    val hingesTotalCost: Double,
    val drawerSlidesCount: Int,
    val drawerSlidesCost: Double,
    val screwsAndAccessoriesCost: Double,
    val totalMaterialCost: Double,
    val totalLaborCost: Double,
    val netCost: Double,
    val profitAmount: Double,
    val finalQuotationPrice: Double,
    val economyPrice: Double,
    val standardPrice: Double,
    val luxuryPrice: Double
)

object KitchenCalculatorEngine {

    fun calculate(request: KitchenCalculationRequest): KitchenCostBreakdown {
        // Calculate total linear meters (Upper + Base cabinets)
        val linearMeters = (request.lengthMeters + request.widthMeters)
        
        // Approx 1.8 sheets of MDF per linear meter of full kitchen (base + upper + doors)
        val sheetsNeeded = ceil(linearMeters * 1.85).toInt().coerceAtLeast(2)
        val mdfCost = sheetsNeeded * request.mdfSheetPrice

        // PVC Edge banding: approx 22 meters per MDF sheet
        val pvcMetersNeeded = sheetsNeeded * 22
        val pvcCost = pvcMetersNeeded * request.pvcMeterPrice

        // Hinges: 2-3 hinges per door, approx 4 doors per linear meter
        val hingesCount = ceil(linearMeters * 4 * 2.2).toInt()
        val hingesCost = hingesCount * request.hingePrice

        // Drawers: approx 1 bank of 3-4 drawers per 2 linear meters
        val drawerSlidesCount = ceil((linearMeters / 2.0) * 3).toInt().coerceAtLeast(3)
        val drawerCost = drawerSlidesCount * request.drawerSlidePrice

        // Screws, legs, shelf supports, wall hangers
        val accessoriesCost = linearMeters * 18.0

        val materialTotal = mdfCost + pvcCost + hingesCost + drawerCost + accessoriesCost
        val laborTotal = request.laborDailyRate * request.daysRequired * 2 // 2 carpenters

        val netCost = materialTotal + laborTotal
        val profit = netCost * (request.profitMarginPercent / 100.0)
        val finalPrice = netCost + profit

        // 3 Tiers for Quote Engine
        val economyPrice = finalPrice * 0.85
        val standardPrice = finalPrice
        val luxuryPrice = finalPrice * 1.45 // Acrylic High Gloss + Blum Motion Blumtion

        return KitchenCostBreakdown(
            totalLinearMeters = linearMeters,
            estimatedMdfSheets = sheetsNeeded,
            mdfTotalCost = mdfCost,
            pvcMeters = pvcMetersNeeded,
            pvcTotalCost = pvcCost,
            hingesCount = hingesCount,
            hingesTotalCost = hingesCost,
            drawerSlidesCount = drawerSlidesCount,
            drawerSlidesCost = drawerCost,
            screwsAndAccessoriesCost = accessoriesCost,
            totalMaterialCost = materialTotal,
            totalLaborCost = laborTotal,
            netCost = netCost,
            profitAmount = profit,
            finalQuotationPrice = finalPrice,
            economyPrice = economyPrice,
            standardPrice = standardPrice,
            luxuryPrice = luxuryPrice
        )
    }

    fun generateDefaultCutListForCabinet(
        cabinetType: String,
        widthMm: Int = 800,
        heightMm: Int = 720,
        depthMm: Int = 560
    ): List<PartItem> {
        val parts = mutableListOf<PartItem>()
        when (cabinetType) {
            "خزانة سفلية (Base Cabinet)" -> {
                parts.add(PartItem("side_l", "جوانب جانب أيسر", heightMm, depthMm, 1))
                parts.add(PartItem("side_r", "جوانب جانب أيمن", heightMm, depthMm, 1))
                parts.add(PartItem("bottom", "قاع الخزانة", widthMm - 36, depthMm, 1))
                parts.add(PartItem("back", "ظهر خشب 4 مم", heightMm, widthMm - 4, 1))
                parts.add(PartItem("shelf", "رف داخلي", widthMm - 36, depthMm - 20, 1))
                parts.add(PartItem("door_1", "درفة باب أيسر", heightMm - 4, (widthMm / 2) - 3, 1))
                parts.add(PartItem("door_2", "درفة باب أيمن", heightMm - 4, (widthMm / 2) - 3, 1))
            }
            "خزانة علوية (Wall Cabinet)" -> {
                parts.add(PartItem("side_l", "جانب أيسر علوي", heightMm, depthMm, 1))
                parts.add(PartItem("side_r", "جانب أيمن علوي", heightMm, depthMm, 1))
                parts.add(PartItem("top", "سقف الخزانة", widthMm - 36, depthMm, 1))
                parts.add(PartItem("bottom", "قاع الخزانة", widthMm - 36, depthMm, 1))
                parts.add(PartItem("shelf", "رف داخلي علوي", widthMm - 36, depthMm - 10, 2))
                parts.add(PartItem("door_1", "درفة علوية", heightMm - 4, (widthMm / 2) - 3, 2))
            }
            "وحدة أدراج (Drawer Unit)" -> {
                parts.add(PartItem("side_l", "جانب أيسر", heightMm, depthMm, 1))
                parts.add(PartItem("side_r", "جانب أيمن", heightMm, depthMm, 1))
                parts.add(PartItem("bottom", "قاع الأدراج", widthMm - 36, depthMm, 1))
                parts.add(PartItem("drawer_front", "واجهة درج", (heightMm / 3) - 6, widthMm - 4, 3))
                parts.add(PartItem("drawer_side", "جوانب درج داخلية", depthMm - 50, 140, 6))
                parts.add(PartItem("drawer_back", "ظهر درج داخلي", widthMm - 100, 140, 3))
            }
            else -> {
                parts.add(PartItem("panel_1", "لوح رئيسي", heightMm, widthMm, 2))
                parts.add(PartItem("panel_2", "قاع وسقف", widthMm - 36, depthMm, 2))
            }
        }
        return parts
    }
}
