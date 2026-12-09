package com.example.texttospeechreader

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var etInputText: EditText
    private lateinit var seekBarSpeed: SeekBar
    private lateinit var seekBarPitch: SeekBar
    private lateinit var tvSpeedLabel: TextView
    private lateinit var tvPitchLabel: TextView
    private lateinit var btnSpeak: Button
    private lateinit var btnStop: Button
    private lateinit var btnClear: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize UI elements
        etInputText = findViewById(R.id.etInputText)
        seekBarSpeed = findViewById(R.id.seekBarSpeed)
        seekBarPitch = findViewById(R.id.seekBarPitch)
        tvSpeedLabel = findViewById(R.id.tvSpeedLabel)
        tvPitchLabel = findViewById(R.id.tvPitchLabel)
        btnSpeak = findViewById(R.id.btnSpeak)
        btnStop = findViewById(R.id.btnStop)
        btnClear = findViewById(R.id.btnClear)

        // Disable Speak button until TTS engine finishes initializing
        btnSpeak.isEnabled = false
        tts = TextToSpeech(this, this)

        // Update Speed label live as slider moves
        seekBarSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val speed = (progress / 100f).coerceAtLeast(0.1f)
                tvSpeedLabel.text = String.format(Locale.US, "Speech Speed: %.1fx", speed)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Update Pitch label live as slider moves
        seekBarPitch.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val pitch = (progress / 100f).coerceAtLeast(0.1f)
                tvPitchLabel.text = String.format(Locale.US, "Voice Pitch: %.1fx", pitch)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnSpeak.setOnClickListener {
            speakOut()
        }

        btnStop.setOnClickListener {
            if (tts.isSpeaking) {
                tts.stop()
            }
        }

        btnClear.setOnClickListener {
            if (tts.isSpeaking) tts.stop()
            etInputText.text.clear()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "English TTS language not supported on this device", Toast.LENGTH_SHORT).show()
            } else {
                btnSpeak.isEnabled = true
            }
        } else {
            Toast.makeText(this, "Text-to-Speech initialization failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun speakOut() {
        val text = etInputText.text.toString().trim()
        if (text.isEmpty()) {
            Toast.makeText(this, "Please enter some text first", Toast.LENGTH_SHORT).show()
            return
        }

        val speed = (seekBarSpeed.progress / 100f).coerceAtLeast(0.1f)
        val pitch = (seekBarPitch.progress / 100f).coerceAtLeast(0.1f)

        tts.setSpeechRate(speed)
        tts.setPitch(pitch)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "TTS_UTTERANCE_ID")
    }

    override fun onDestroy() {
        // Release TTS resources cleanly to prevent memory leaks
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}