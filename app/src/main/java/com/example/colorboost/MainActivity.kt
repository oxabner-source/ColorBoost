package com.example.colorboost

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private lateinit var status: TextView
    private val bars = mutableMapOf<String, SeekBar>()

    // nombre -> (min, max, valor por defecto)
    private val params = linkedMapOf(
        "Saturación" to Triple(0.5f, 1.8f, 1.0f),
        "Contraste" to Triple(0.7f, 1.4f, 1.0f),
        "Brillo" to Triple(-0.2f, 0.2f, 0.0f),
        "Calidez" to Triple(-0.2f, 0.2f, 0.0f)
    )

    private val permListener = Shizuku.OnRequestPermissionResultListener { _, result ->
        runOnUiThread { updateStatus(result == PackageManager.PERMISSION_GRANTED) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }
        status = TextView(this).apply { textSize = 16f }
        root.addView(status)

        params.forEach { (name, p) ->
            root.addView(TextView(this).apply { text = name; setPadding(0, 32, 0, 0) })
            val bar = SeekBar(this).apply {
                max = 1000
                progress = (((p.third - p.first) / (p.second - p.first)) * 1000).toInt()
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, v: Int, user: Boolean) { if (user) applyColor() }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            }
            bars[name] = bar
            root.addView(bar, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        root.addView(Button(this).apply {
            text = "Restablecer"
            setOnClickListener {
                params.forEach { (n, p) ->
                    bars[n]!!.progress = (((p.third - p.first) / (p.second - p.first)) * 1000).toInt()
                }
                runCatching { SurfaceFlingerColor.apply(null) }
            }
        })
        setContentView(ScrollView(this).apply { addView(root) })

        Shizuku.addRequestPermissionResultListener(permListener)
        if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(0)
        }
        updateStatus(Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED)
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permListener)
        super.onDestroy()
    }

    private fun value(name: String): Float {
        val (min, max, _) = params[name]!!
        return min + (max - min) * bars[name]!!.progress / 1000f
    }

    private fun applyColor() {
        val m = ColorMatrixBuilder.build(value("Saturación"), value("Contraste"), value("Brillo"), value("Calidez"))
        runCatching { SurfaceFlingerColor.apply(m) }
            .onFailure { status.text = "Error: " + android.util.Log.getStackTraceString(it).take(500) }
    }

    private fun updateStatus(ok: Boolean) {
        status.text = when {
            !Shizuku.pingBinder() -> "Shizuku no está en ejecución. Ábrelo y actívalo con depuración inalámbrica."
            !ok -> "Falta el permiso de Shizuku."
            else -> "Shizuku listo. Mueve los controles y abre tu juego."
        }
    }
}
