package com.example.utils

import android.graphics.Point

enum class CardAnswer { A, B, C, D }

object QROrientationSolver {
    /**
     * Determines which side of the physical QR code is facing "UP" in the camera frame.
     * ML Kit returns corner points in clockwise order starting from the symbol's
     * internal Top-Left (Point 0 -> TL, Point 1 -> TR, Point 2 -> BR, Point 3 -> BL).
     * 
     * In Android image/screen coordinates, y = 0 is at the top and y increases downwards.
     * The edge midpoint with the SMALLEST Y coordinate is pointing "UP".
     */
    fun determineAnswer(cornerPoints: Array<Point>?): CardAnswer {
        if (cornerPoints == null || cornerPoints.size < 4) {
            return CardAnswer.A // Default fallback
        }

        val p0 = cornerPoints[0] // Top-Left of symbol
        val p1 = cornerPoints[1] // Top-Right of symbol
        val p2 = cornerPoints[2] // Bottom-Right of symbol
        val p3 = cornerPoints[3] // Bottom-Left of symbol

        // Calculate Y-midpoints for the 4 physical sides
        val topY = (p0.y + p1.y) / 2f
        val rightY = (p1.y + p2.y) / 2f
        val bottomY = (p2.y + p3.y) / 2f
        val leftY = (p3.y + p0.y) / 2f

        // Find the side closest to y = 0 (top of the image)
        val minY = minOf(topY, rightY, bottomY, leftY)

        return when (minY) {
            topY -> CardAnswer.A
            rightY -> CardAnswer.B
            bottomY -> CardAnswer.C
            leftY -> CardAnswer.D
            else -> CardAnswer.A
        }
    }
}
