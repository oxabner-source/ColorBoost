package com.example.colorboost

import android.os.Parcel
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper

/**
 * Envía una matriz de color a SurfaceFlinger (transacción de depuración 1015),
 * equivalente a: adb shell service call SurfaceFlinger 1015 i32 1 f ... (16 floats).
 * Requiere Shizuku en ejecución. El efecto se pierde al reiniciar el móvil.
 * Nota: esta transacción no usa interface token.
 */
object SurfaceFlingerColor {
    fun apply(m: Array<FloatArray>?) {
        val binder = ShizukuBinderWrapper(SystemServiceHelper.getSystemService("SurfaceFlinger"))
        val data = Parcel.obtain()
        try {
            if (m == null) {
                data.writeInt(0) // restablecer
            } else {
                data.writeInt(1)
                // Orden columna-mayor
                for (col in 0..3) for (row in 0..3) data.writeFloat(m[row][col])
            }
            binder.transact(1015, data, null, 0)
        } finally {
            data.recycle()
        }
    }
}
