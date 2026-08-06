package com.example.domain

import kotlin.math.max

data class PartItem(
    val id: String,
    val name: String,
    val lengthMm: Int,
    val widthMm: Int,
    val quantity: Int = 1,
    val canRotate: Boolean = true
)

data class PlacedPart(
    val name: String,
    val sheetIndex: Int,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val isRotated: Boolean
)

data class SheetResult(
    val sheetIndex: Int,
    val sheetWidth: Int = 2440,
    val sheetHeight: Int = 1220,
    val placedParts: List<PlacedPart>,
    val usedAreaPercentage: Float,
    val wasteAreaMm2: Long
)

data class OptimizationResult(
    val totalSheetsRequired: Int,
    val totalPartsCount: Int,
    val overallEfficiencyPercentage: Float,
    val sheets: List<SheetResult>
)

object CutListOptimizer {

    fun optimize(
        parts: List<PartItem>,
        sheetWidthMm: Int = 2440,
        sheetHeightMm: Int = 1220,
        kerfMm: Int = 3
    ): OptimizationResult {
        val expandedParts = mutableListOf<PartItem>()
        parts.forEach { part ->
            repeat(part.quantity) { idx ->
                expandedParts.add(
                    part.copy(id = "${part.id}_$idx")
                )
            }
        }

        // Sort parts by area descending for MaxRects heuristic
        val sortedParts = expandedParts.sortedByDescending { max(it.lengthMm, it.widthMm) * max(it.lengthMm, it.widthMm) }

        val sheets = mutableListOf<SheetResult>()
        val unplaced = sortedParts.toMutableList()
        var currentSheetIdx = 0

        while (unplaced.isNotEmpty()) {
            val placedInThisSheet = mutableListOf<PlacedPart>()
            val freeRectangles = mutableListOf(Rectangle(0, 0, sheetWidthMm, sheetHeightMm))
            val it = unplaced.iterator()

            while (it.hasNext()) {
                val part = it.next()
                val (placed, bestRect, rotated) = findBestPosition(part, freeRectangles, kerfMm)

                if (placed && bestRect != null) {
                    val actualW = if (rotated) part.widthMm else part.lengthMm
                    val actualH = if (rotated) part.lengthMm else part.widthMm

                    val placedPart = PlacedPart(
                        name = part.name,
                        sheetIndex = currentSheetIdx,
                        x = bestRect.x,
                        y = bestRect.y,
                        width = actualW,
                        height = actualH,
                        isRotated = rotated
                    )
                    placedInThisSheet.add(placedPart)

                    // Split free space
                    splitFreeSpace(freeRectangles, Rectangle(bestRect.x, bestRect.y, actualW + kerfMm, actualH + kerfMm))
                    it.remove()
                }
            }

            if (placedInThisSheet.isEmpty()) {
                // Force place remaining single oversized part or break
                val forcePart = unplaced.first()
                placedInThisSheet.add(
                    PlacedPart(
                        name = forcePart.name,
                        sheetIndex = currentSheetIdx,
                        x = 0,
                        y = 0,
                        width = forcePart.lengthMm.coerceAtMost(sheetWidthMm),
                        height = forcePart.widthMm.coerceAtMost(sheetHeightMm),
                        isRotated = false
                    )
                )
                unplaced.removeAt(0)
            }

            val totalSheetArea = sheetWidthMm.toLong() * sheetHeightMm.toLong()
            val usedPartArea = placedInThisSheet.sumOf { it.width.toLong() * it.height.toLong() }
            val efficiency = (usedPartArea.toFloat() / totalSheetArea.toFloat()) * 100f
            val waste = totalSheetArea - usedPartArea

            sheets.add(
                SheetResult(
                    sheetIndex = currentSheetIdx,
                    sheetWidth = sheetWidthMm,
                    sheetHeight = sheetHeightMm,
                    placedParts = placedInThisSheet,
                    usedAreaPercentage = efficiency.coerceIn(0f, 100f),
                    wasteAreaMm2 = max(0L, waste)
                )
            )

            currentSheetIdx++
        }

        val overallEfficiency = if (sheets.isNotEmpty()) {
            sheets.map { it.usedAreaPercentage }.average().toFloat()
        } else 0f

        return OptimizationResult(
            totalSheetsRequired = sheets.size,
            totalPartsCount = expandedParts.size,
            overallEfficiencyPercentage = overallEfficiency,
            sheets = sheets
        )
    }

    private data class Rectangle(val x: Int, val y: Int, val w: Int, val h: Int)

    private fun findBestPosition(
        part: PartItem,
        freeRects: List<Rectangle>,
        kerf: Int
    ): Triple<Boolean, Rectangle?, Boolean> {
        var bestRect: Rectangle? = null
        var bestRotated = false
        var minShortSide = Int.MAX_VALUE

        for (rect in freeRects) {
            // Normal orientation
            if (part.lengthMm <= rect.w && part.widthMm <= rect.h) {
                val leftoverW = rect.w - part.lengthMm
                val leftoverH = rect.h - part.widthMm
                val shortSide = minOf(leftoverW, leftoverH)
                if (shortSide < minShortSide) {
                    minShortSide = shortSide
                    bestRect = rect
                    bestRotated = false
                }
            }

            // Rotated orientation
            if (part.canRotate && part.widthMm <= rect.w && part.lengthMm <= rect.h) {
                val leftoverW = rect.w - part.widthMm
                val leftoverH = rect.h - part.lengthMm
                val shortSide = minOf(leftoverW, leftoverH)
                if (shortSide < minShortSide) {
                    minShortSide = shortSide
                    bestRect = rect
                    bestRotated = true
                }
            }
        }

        return Triple(bestRect != null, bestRect, bestRotated)
    }

    private fun splitFreeSpace(freeRects: MutableList<Rectangle>, usedRect: Rectangle) {
        val nextFree = mutableListOf<Rectangle>()
        for (free in freeRects) {
            // Check intersection
            if (usedRect.x >= free.x + free.w || usedRect.x + usedRect.w <= free.x ||
                usedRect.y >= free.y + free.h || usedRect.y + usedRect.h <= free.y
            ) {
                nextFree.add(free)
                continue
            }

            // Top slice
            if (usedRect.y > free.y && usedRect.y < free.y + free.h) {
                nextFree.add(Rectangle(free.x, free.y, free.w, usedRect.y - free.y))
            }
            // Bottom slice
            if (usedRect.y + usedRect.h < free.y + free.h) {
                nextFree.add(Rectangle(free.x, usedRect.y + usedRect.h, free.w, (free.y + free.h) - (usedRect.y + usedRect.h)))
            }
            // Left slice
            if (usedRect.x > free.x && usedRect.x < free.x + free.w) {
                nextFree.add(Rectangle(free.x, free.y, usedRect.x - free.x, free.h))
            }
            // Right slice
            if (usedRect.x + usedRect.w < free.x + free.w) {
                nextFree.add(Rectangle(usedRect.x + usedRect.w, free.y, (free.x + free.w) - (usedRect.x + usedRect.w), free.h))
            }
        }
        freeRects.clear()
        // Filter out tiny rects
        freeRects.addAll(nextFree.filter { it.w >= 50 && it.h >= 50 })
    }
}
