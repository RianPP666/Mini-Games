package com.example.game

import android.animation.ObjectAnimator
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.LinkedList

class MainActivity : AppCompatActivity() {

    private lateinit var buttons: Array<Button>
    private lateinit var tvStatus: TextView
    private lateinit var btnReset: Button

    private var board = Array(9) { "" }
    private val queueX = LinkedList<Int>()
    private val queueO = LinkedList<Int>()

    private var isPlayerXTurn = true
    private var gameOver = false
    private var isBotMode = false

    // Menyiapkan Sound Effects sederhana tanpa perlu file mp3
    private val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvStatus = findViewById(R.id.tvStatus)
        btnReset = findViewById(R.id.btnReset)

        isBotMode = intent.getBooleanExtra("IS_BOT_MODE", true)

        buttons = Array(9) { i ->
            val buttonId = resources.getIdentifier("btn$i", "id", packageName)
            val btn = findViewById<Button>(buttonId)
            btn.setOnClickListener { onBoxClicked(i) }
            btn
        }

        btnReset.setOnClickListener { resetGame() }
        findViewById<TextView>(R.id.tvBack).setOnClickListener { finish() }

        // Animasi masuk untuk papan permainan
        val fadeInUp = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
        findViewById<android.view.View>(R.id.gridLayout)?.startAnimation(fadeInUp)
    }

    private fun onBoxClicked(index: Int) {
        if (gameOver || board[index].isNotEmpty()) return

        // Jika giliran bot (dan mode bot aktif), pemain tidak bisa klik layar
        if (!isPlayerXTurn && isBotMode) return 

        makeMove(index, if (isPlayerXTurn) "X" else "O")

        if (!gameOver && isBotMode && !isPlayerXTurn) {
            tvStatus.text = "Bot Sedang Berpikir..."
            // Jeda 1 detik agar bot terlihat "berpikir"
            Handler(Looper.getMainLooper()).postDelayed({
                botMove()
            }, 1000)
        }
    }

    private fun makeMove(index: Int, player: String) {
        board[index] = player
        val currentQueue = if (player == "X") queueX else queueO
        currentQueue.add(index)

        // Animasi pop-in saat menaruh bidak
        val scaleX = ObjectAnimator.ofFloat(buttons[index], "scaleX", 0.5f, 1.1f, 1.0f)
        val scaleY = ObjectAnimator.ofFloat(buttons[index], "scaleY", 0.5f, 1.1f, 1.0f)
        scaleX.duration = 300
        scaleY.duration = 300
        scaleX.interpolator = OvershootInterpolator()
        scaleY.interpolator = OvershootInterpolator()
        scaleX.start()
        scaleY.start()

        // Suara saat menaruh bidak
        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 50)

        // Logika "Menghilang": Jika lebih dari 3 tanda, hapus yang tertua
        if (currentQueue.size > 3) {
            val removedIndex = currentQueue.removeFirst()
            board[removedIndex] = ""
            // Suara saat bidak menghilang
            Handler(Looper.getMainLooper()).postDelayed({
                toneGen.startTone(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 100)
            }, 100)
        }

        updateUI()

        if (checkWin(player)) {
            gameOver = true
            tvStatus.text = "🎉 Pemain $player MENANG! 🎉"
            tvStatus.setTextColor(Color.parseColor("#FFD700")) // Gold
            // Suara saat menang
            toneGen.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 300)
            // Animasi judul menang
            val pulseX = ObjectAnimator.ofFloat(tvStatus, "scaleX", 1.0f, 1.3f, 1.0f)
            val pulseY = ObjectAnimator.ofFloat(tvStatus, "scaleY", 1.0f, 1.3f, 1.0f)
            pulseX.duration = 500
            pulseY.duration = 500
            pulseX.repeatCount = 2
            pulseY.repeatCount = 2
            pulseX.start()
            pulseY.start()

            // Tampilkan Pop-Up Kemenangan setelah animasi selesai
            Handler(Looper.getMainLooper()).postDelayed({
                showWinDialog(player)
            }, 800)
        } else {
            isPlayerXTurn = !isPlayerXTurn
            val nextPlayer = if (isPlayerXTurn) "X" else "O"
            tvStatus.text = "Giliran: $nextPlayer"
            tvStatus.setTextColor(if (isPlayerXTurn) Color.parseColor("#FF6B6B") else Color.parseColor("#4ECDC4"))
        }
    }

    private fun botMove() {
        if (gameOver) return

        val emptySpots = board.indices.filter { board[it].isEmpty() }
        if (emptySpots.isEmpty()) return

        // 1. Cek apakah Bot (O) bisa menang di langkah ini
        val winningMove = findWinningMove("O")
        if (winningMove != -1) {
            makeMove(winningMove, "O")
            return
        }

        // 2. Cek apakah Player (X) mau menang, jika iya Blokir!
        val blockingMove = findWinningMove("X")
        if (blockingMove != -1) {
            makeMove(blockingMove, "O")
            return
        }

        // 3. Jika tidak ada yang mendesak, pilih kotak kosong secara acak
        val randomSpot = emptySpots.random()
        makeMove(randomSpot, "O")
    }

    private fun findWinningMove(player: String): Int {
        val emptySpots = board.indices.filter { board[it].isEmpty() }
        for (spot in emptySpots) {
            // Simulasi jalan
            board[spot] = player
            val isWin = checkWin(player)
            board[spot] = "" // Kembalikan seperti semula
            if (isWin) return spot
        }
        return -1
    }

    private fun checkWin(player: String): Boolean {
        val winPositions = arrayOf(
            intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8), // Horizontal
            intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8), // Vertikal
            intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)                       // Diagonal
        )
        for (pos in winPositions) {
            if (board[pos[0]] == player && board[pos[1]] == player && board[pos[2]] == player) {
                return true
            }
        }
        return false
    }

    private fun updateUI() {
        for (i in 0..8) {
            buttons[i].text = board[i]
            // Warna Neon: X Coral, O Cyan
            buttons[i].setTextColor(if (board[i] == "X") Color.parseColor("#FF6B6B") else Color.parseColor("#4ECDC4"))
            buttons[i].alpha = 1.0f // Reset transparansi
        }

        // Bikin transparan (memudar) untuk tanda terlama jika sudah mencapai 3 tanda
        if (queueX.size == 3) {
            buttons[queueX.first()].alpha = 0.3f
        }
        if (queueO.size == 3) {
            buttons[queueO.first()].alpha = 0.3f
        }
    }

    private fun resetGame() {
        board = Array(9) { "" }
        queueX.clear()
        queueO.clear()
        isPlayerXTurn = true
        gameOver = false
        tvStatus.text = "Giliran: X"
        tvStatus.setTextColor(Color.parseColor("#FF6B6B"))
        updateUI()
    }

    private fun showWinDialog(player: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_win, null)

        val tvWinTitle = dialogView.findViewById<TextView>(R.id.tvWinTitle)
        val tvWinMessage = dialogView.findViewById<TextView>(R.id.tvWinMessage)
        val btnPlayAgain = dialogView.findViewById<Button>(R.id.btnPlayAgain)
        val btnBackToMenu = dialogView.findViewById<Button>(R.id.btnBackToMenu)

        tvWinTitle.text = "SELAMAT!"
        tvWinMessage.text = "Pemain $player Menang!"

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        // Buat background dialog menjadi transparan agar gradient terlihat
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnPlayAgain.setOnClickListener {
            dialog.dismiss()
            resetGame()
        }

        btnBackToMenu.setOnClickListener {
            dialog.dismiss()
            val intent = Intent(this, MenuActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        dialog.show()
    }
}