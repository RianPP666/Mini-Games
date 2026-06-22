package com.example.game

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val cardTicTacToe = findViewById<LinearLayout>(R.id.cardTicTacToe)
        val card2048 = findViewById<LinearLayout>(R.id.card2048)
        val cardMemoryMatch = findViewById<LinearLayout>(R.id.cardMemoryMatch)

        // Animasi staggered fade-in-up untuk setiap card
        val cards = listOf(cardTicTacToe, card2048, cardMemoryMatch)
        cards.forEachIndexed { index, card ->
            val anim = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
            anim.startOffset = (index * 150).toLong()
            card.startAnimation(anim)
        }

        // Tic-Tac-Toe: Tampilkan dialog pilih mode
        cardTicTacToe.setOnClickListener {
            showTicTacToeModeDialog()
        }

        // 2048
        card2048.setOnClickListener {
            startActivity(Intent(this, Game2048Activity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // Memory Match
        cardMemoryMatch.setOnClickListener {
            startActivity(Intent(this, MemoryMatchActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    private fun showTicTacToeModeDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_tictactoe_mode, null)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<android.widget.Button>(R.id.btnVsBot).setOnClickListener {
            dialog.dismiss()
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("IS_BOT_MODE", true)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        dialogView.findViewById<android.widget.Button>(R.id.btnVsPlayer).setOnClickListener {
            dialog.dismiss()
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("IS_BOT_MODE", false)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        dialog.show()
    }
}
