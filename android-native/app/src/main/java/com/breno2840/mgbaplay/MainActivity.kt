package com.breno2840.mgbaplay

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Temporary native diagnostic screen. The final Material UI comes later. */
class MainActivity : Activity() {
    private lateinit var reportView: TextView
    private lateinit var runButton: Button
    private var lastReport: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        val title = TextView(this).apply {
            text = "mGBA-Play — Diagnóstico"
            textSize = 22f
            setPadding(0, 0, 0, 16)
        }
        val subtitle = TextView(this).apply {
            text = "Execute o teste e copie o relatório para enviar."
            textSize = 14f
            setPadding(0, 0, 0, 16)
        }
        reportView = TextView(this).apply {
            text = "Aguardando diagnóstico..."
            textSize = 14f
            setTextIsSelectable(true)
            setPadding(12, 12, 12, 12)
        }
        val scroll = ScrollView(this).apply {
            addView(reportView)
        }
        runButton = Button(this).apply {
            text = "Executar diagnóstico novamente"
            setOnClickListener { runDiagnostics() }
        }
        val copyButton = Button(this).apply {
            text = "Copiar relatório"
            setOnClickListener { copyReport() }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(runButton)
        root.addView(copyButton)
        setContentView(root)
        runDiagnostics()
    }

    private fun runDiagnostics() {
        runButton.isEnabled = false
        reportView.text = "Executando diagnóstico nativo..."
        lastReport = try {
            NativeBridge.backendDiagnostics()
        } catch (error: Throwable) {
            "FALHA JNI / carregamento nativo\n" +
                "Tipo: ${error.javaClass.name}\n" +
                "Mensagem: ${error.message}\n" +
                error.stackTraceToString()
        }
        reportView.text = lastReport
        runButton.isEnabled = true
    }

    private fun copyReport() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("mGBA-Play diagnóstico", lastReport))
        Toast.makeText(this, "Relatório copiado.", Toast.LENGTH_SHORT).show()
    }
}
