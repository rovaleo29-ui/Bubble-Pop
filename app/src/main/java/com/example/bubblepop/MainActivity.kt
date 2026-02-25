package com.example.bubblepop

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Timer
import kotlin.concurrent.timerTask

class MainActivity : AppCompatActivity() {

    private var score = 0
    private var bestScore = 0
    private lateinit var tvScore: TextView
    private lateinit var tvBestScore: TextView
    private lateinit var bubbleView: BubbleView
    private var mediaPlayer: MediaPlayer? = null
    
    private val PREFS_NAME = "BubblePopPrefs"
    private val KEY_BEST_SCORE = "best_score"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvScore = findViewById(R.id.tvScore)
        tvBestScore = findViewById(R.id.tvBestScore)
        bubbleView = findViewById(R.id.bubbleView)

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        bestScore = prefs.getInt(KEY_BEST_SCORE, 0)
        updateScoreUI()

        bubbleView.setOnBubblePopListener { count ->
            score += count
            if (score > bestScore) {
                bestScore = score
                prefs.edit().putInt(KEY_BEST_SCORE, bestScore).apply()
            }
            updateScoreUI()
            playPopSound()
            vibrate()
        }

        // Auto-generate bubbles every 3 seconds as per requirements
        Timer().scheduleAtFixedRate(timerTask {
            runOnUiThread {
                bubbleView.addRandomBubble()
            }
        }, 3000, 3000)
    }

    private fun updateScoreUI() {
        tvScore.text = "Score: $score"
        tvBestScore.text = "Best: $bestScore"
    }

    private fun playPopSound() {
        try {
            // Need a raw resource for this. If it doesn't exist, we skip.
            // In a real scenario, you'd add pop.mp3 to res/raw/
            val resId = resources.getIdentifier("pop", "raw", packageName)
            if (resId != 0) {
                mediaPlayer?.release()
                mediaPlayer = MediaPlayer.create(this, resId)
                mediaPlayer?.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun vibrate() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}