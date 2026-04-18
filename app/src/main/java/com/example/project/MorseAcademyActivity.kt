package com.example.project

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.MotionEvent
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MorseAcademyActivity : AppCompatActivity() {

    private val morseMap = mapOf(
        'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
        'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
        'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
        'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
        'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--", 'Z' to "--..",
        '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-", '5' to ".....",
        '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.", '0' to "-----"
    )

    private val reverseMorseMap = morseMap.entries.associate { (k, v) -> v to k }
    private var tapStartTime = 0L
    private var decodedMessage = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_morse_academy)

        val tvSequence = findViewById<TextView>(R.id.tvSequence)
        val tvDecoded = findViewById<TextView>(R.id.tvDecoded)
        val btnPractice = findViewById<Button>(R.id.btnPractice)
        val btnDecrypt = findViewById<Button>(R.id.btnDecrypt)
        val btnSpace = findViewById<Button>(R.id.btnSpace)
        val btnBackspace = findViewById<Button>(R.id.btnBackspace)
        val btnClear = findViewById<Button>(R.id.btnClear)
        val tlMorseTable = findViewById<TableLayout>(R.id.tlMorseTable)

        populateMorseTable(tlMorseTable)
        updateDisplays(tvDecoded, tvSequence, "")

        btnPractice.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    tapStartTime = System.currentTimeMillis()
                    vibrate(60)
                    v.isPressed = true
                    true
                }
                MotionEvent.ACTION_UP -> {
                    v.isPressed = false
                    v.performClick()
                    val duration = System.currentTimeMillis() - tapStartTime
                    val signal = if (duration < 250) "." else "-"
                    val currentCode = tvSequence.text.toString().replace(getString(R.string.current_code_prefix, "").trim(), "").trim()
                    updateDisplays(tvDecoded, tvSequence, currentCode + signal)
                    true
                }
                else -> false
            }
        }

        btnDecrypt.setOnClickListener {
            val symbols = tvSequence.text.toString().replace(getString(R.string.current_code_prefix, "").trim(), "").trim()
            val character = reverseMorseMap[symbols]
            if (character != null) {
                decodedMessage += character
                updateDisplays(tvDecoded, tvSequence, "")
            } else if (symbols.isNotEmpty()) {
                Toast.makeText(this, R.string.invalid_morse, Toast.LENGTH_SHORT).show()
            }
        }

        btnSpace.setOnClickListener {
            decodedMessage += " "
            updateDisplays(tvDecoded, tvSequence, "")
        }

        btnBackspace.setOnClickListener {
            if (decodedMessage.isNotEmpty()) {
                decodedMessage = decodedMessage.substring(0, decodedMessage.length - 1)
                updateDisplays(tvDecoded, tvSequence, "")
            }
        }

        btnClear.setOnClickListener {
            decodedMessage = ""
            updateDisplays(tvDecoded, tvSequence, "")
        }
    }

    private fun updateDisplays(tvDecoded: TextView, tvSequence: TextView, currentCode: String) {
        tvDecoded.text = getString(R.string.message_prefix, decodedMessage)
        tvSequence.text = getString(R.string.current_code_prefix, currentCode)
    }

    private fun populateMorseTable(tableLayout: TableLayout) {
        val sortedEntries = morseMap.entries.sortedBy { it.key }
        var tableRow: TableRow? = null
        for ((index, entry) in sortedEntries.withIndex()) {
            if (index % 3 == 0) {
                tableRow = TableRow(this).apply {
                    layoutParams = TableLayout.LayoutParams(
                        TableLayout.LayoutParams.MATCH_PARENT,
                        TableLayout.LayoutParams.WRAP_CONTENT
                    )
                }
                tableLayout.addView(tableRow)
            }
            val tv = TextView(this).apply {
                text = "${entry.key} ${entry.value}"
                setPadding(8, 16, 8, 16)
                gravity = Gravity.CENTER
                textSize = 16f
                setTextColor(getColor(R.color.textColor))
            }
            tableRow?.addView(tv, TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f))
        }
    }

    private fun vibrate(duration: Long) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(duration)
        }
    }
}
