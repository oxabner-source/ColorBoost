package com.example.colorboost

/** Construye una matriz 4x4 (fila-mayor) combinando saturación, calidez, contraste y brillo. */
object ColorMatrixBuilder {
    private const val LR = 0.2126f
    private const val LG = 0.7152f
    private const val LB = 0.0722f

    /**
     * sat: 1 = normal, 1.3 = más color. con: 1 = normal. bri: 0 = normal (-0.2..0.2).
     * warm: 0 = neutro, + más cálido, - más frío (-0.2..0.2).
     */
    fun build(sat: Float, con: Float, bri: Float, warm: Float): Array<FloatArray> {
        val s = sat
        val saturation = arrayOf(
            floatArrayOf(LR * (1 - s) + s, LG * (1 - s), LB * (1 - s), 0f),
            floatArrayOf(LR * (1 - s), LG * (1 - s) + s, LB * (1 - s), 0f),
            floatArrayOf(LR * (1 - s), LG * (1 - s), LB * (1 - s) + s, 0f),
            floatArrayOf(0f, 0f, 0f, 1f)
        )
        val warmth = diag(1 + warm, 1f, 1 - warm)
        val t = 0.5f * (1 - con) + bri
        val contrast = arrayOf(
            floatArrayOf(con, 0f, 0f, t),
            floatArrayOf(0f, con, 0f, t),
            floatArrayOf(0f, 0f, con, t),
            floatArrayOf(0f, 0f, 0f, 1f)
        )
        return mul(contrast, mul(warmth, saturation))
    }

    private fun diag(r: Float, g: Float, b: Float) = arrayOf(
        floatArrayOf(r, 0f, 0f, 0f),
        floatArrayOf(0f, g, 0f, 0f),
        floatArrayOf(0f, 0f, b, 0f),
        floatArrayOf(0f, 0f, 0f, 1f)
    )

    private fun mul(a: Array<FloatArray>, b: Array<FloatArray>) =
        Array(4) { i -> FloatArray(4) { j -> (0..3).sumOf { k -> (a[i][k] * b[k][j]).toDouble() }.toFloat() } }
}
