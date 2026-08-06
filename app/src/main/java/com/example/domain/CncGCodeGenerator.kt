package com.example.domain

data class CncParameters(
    val toolDiameterMm: Double = 6.0,
    val feedRateMmMin: Int = 3500,
    val spindleSpeedRpm: Int = 18000,
    val passDepthMm: Double = 6.0,
    val totalDepthMm: Double = 18.0,
    val safeZHeightMm: Double = 10.0
)

object CncGCodeGenerator {

    fun generateGCode(
        parts: List<PartItem>,
        params: CncParameters = CncParameters()
    ): String {
        val sb = StringBuilder()
        sb.appendLine("(--------------------------------------------------)")
        sb.appendLine("(  MDF MASTER AI - CNC G-CODE GENERATOR            )")
        sb.appendLine("(  TOOL DIAMETER: ${params.toolDiameterMm} mm      )")
        sb.appendLine("(  FEED RATE: ${params.feedRateMmMin} mm/min        )")
        sb.appendLine("(  SPINDLE SPEED: ${params.spindleSpeedRpm} RPM     )")
        sb.appendLine("(--------------------------------------------------)")
        sb.appendLine("G90 (Absolute Positioning)")
        sb.appendLine("G21 (Units in Millimeters)")
        sb.appendLine("G17 (XY Plane Selection)")
        sb.appendLine("M03 S${params.spindleSpeedRpm} (Spindle ON Clockwise)")
        sb.appendLine("G00 Z${params.safeZHeightMm} (Move to Safe Height)")
        sb.appendLine()

        var currentX = 20.0
        var currentY = 20.0

        parts.forEachIndexed { index, part ->
            sb.appendLine("(--- PART #${index + 1}: ${part.name} [${part.lengthMm}x${part.widthMm}mm] ---)")
            
            val w = part.lengthMm.toDouble()
            val h = part.widthMm.toDouble()

            // Rapid to start point
            sb.appendLine("G00 X${currentX} Y${currentY}")
            
            // Plunge passes
            var currentZ = 0.0
            while (currentZ > -params.totalDepthMm) {
                currentZ -= params.passDepthMm
                if (currentZ < -params.totalDepthMm) currentZ = -params.totalDepthMm

                sb.appendLine("G01 Z${currentZ} F800 (Plunge pass)")
                // Cut rectangle contour
                sb.appendLine("G01 X${currentX + w} Y${currentY} F${params.feedRateMmMin}")
                sb.appendLine("G01 X${currentX + w} Y${currentY + h}")
                sb.appendLine("G01 X${currentX} Y${currentY + h}")
                sb.appendLine("G01 X${currentX} Y${currentY}")
            }

            // Retract Z
            sb.appendLine("G00 Z${params.safeZHeightMm}")
            sb.appendLine()

            // Next position layout preview
            currentX += w + 15.0
            if (currentX > 2000) {
                currentX = 20.0
                currentY += 1300.0
            }
        }

        sb.appendLine("G00 Z${params.safeZHeightMm}")
        sb.appendLine("M05 (Spindle OFF)")
        sb.appendLine("M30 (Program End & Reset)")
        return sb.toString()
    }

    fun generateDxfPreview(parts: List<PartItem>): String {
        val sb = StringBuilder()
        sb.appendLine("0\nSECTION\n2\nHEADER\n0\nENDSEC")
        sb.appendLine("0\nSECTION\n2\nTABLES\n0\nENDSEC")
        sb.appendLine("0\nSECTION\n2\nBLOCKS\n0\nENDSEC")
        sb.appendLine("0\nSECTION\n2\nENTITIES")

        var x = 10.0
        var y = 10.0
        parts.forEach { part ->
            val w = part.lengthMm.toDouble()
            val h = part.widthMm.toDouble()

            // DXF LWPOLYLINE rectangle
            sb.appendLine("0\nLWPOLYLINE")
            sb.appendLine("8\nCUT_PARTS_MDF")
            sb.appendLine("90\n4")
            sb.appendLine("70\n1") // Closed
            
            // Point 1
            sb.appendLine("10\n$x\n20\n$y")
            // Point 2
            sb.appendLine("10\n${x + w}\n20\n$y")
            // Point 3
            sb.appendLine("10\n${x + w}\n20\n${y + h}")
            // Point 4
            sb.appendLine("10\n$x\n20\n${y + h}")

            x += w + 20.0
            if (x > 2200) {
                x = 10.0
                y += 1250.0
            }
        }

        sb.appendLine("0\nENDSEC\n0\nEOF")
        return sb.toString()
    }
}
