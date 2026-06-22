package com.example.game

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MemoryMatchActivity : AppCompatActivity() {

    private lateinit var gridCards: GridLayout
    private lateinit var tvMoves: TextView
    private lateinit var tvMatches: TextView
    private lateinit var tvTotalPairs: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvMessage: TextView
    private lateinit var btnEasy: Button
    private lateinit var btnMedium: Button
    private lateinit var btnHard: Button

    private val handler = Handler(Looper.getMainLooper())

    private val allIcons = listOf(
        "🐶", "🐱", "🦊", "🐼", "🦁", "🐸", "🐵", "🦄",
        "🐯", "🐨", "🐷", "🐰", "🐔", "🐙", "🦋", "🐢"
    )

    private var pairCount = 6
    private var moves = 0
    private var matchedCount = 0
    private var seconds = 0
    private var lockBoard = false
    private var timerRunnable: Runnable? = null

    private data class CardData(
        val root: FrameLayout, val front: TextView, val back: TextView,
        val icon: String, var flipped: Boolean = false, var matched: Boolean = false
    )

    private val cardList = mutableListOf<CardData>()
    private val flippedCards = mutableListOf<CardData>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_memory_match)

        gridCards = findViewById(R.id.gridCards)
        tvMoves = findViewById(R.id.tvMoves)
        tvMatches = findViewById(R.id.tvMatches)
        tvTotalPairs = findViewById(R.id.tvTotalPairs)
        tvTime = findViewById(R.id.tvTime)
        tvMessage = findViewById(R.id.tvMessage)
        btnEasy = findViewById(R.id.btnEasy)
        btnMedium = findViewById(R.id.btnMedium)
        btnHard = findViewById(R.id.btnHard)

        findViewById<TextView>(R.id.tvBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnRestart).setOnClickListener { buildBoard() }

        btnEasy.setOnClickListener { selectDifficulty(6, btnEasy) }
        btnMedium.setOnClickListener { selectDifficulty(8, btnMedium) }
        btnHard.setOnClickListener { selectDifficulty(10, btnHard) }

        buildBoard()
    }

    private fun selectDifficulty(pairs: Int, selectedButton: Button) {
        pairCount = pairs
        listOf(btnEasy, btnMedium, btnHard).forEach {
            it.setBackgroundResource(R.drawable.shape_button_mm)
            it.alpha = 0.4f
        }
        selectedButton.alpha = 1f
        buildBoard()
    }

    private fun buildBoard() {
        timerRunnable?.let { handler.removeCallbacks(it) }
        moves = 0; matchedCount = 0; seconds = 0; lockBoard = false
        flippedCards.clear(); cardList.clear()
        tvMoves.text = "0"; tvMatches.text = "0"
        tvTotalPairs.text = "/$pairCount"; tvTime.text = "0"; tvMessage.text = ""

        val chosenIcons = allIcons.shuffled().take(pairCount)
        val deck = (chosenIcons + chosenIcons).shuffled()
        gridCards.columnCount = 4
        gridCards.removeAllViews()

        val inflater = LayoutInflater.from(this)
        deck.forEach { icon ->
            val cardView = inflater.inflate(R.layout.item_card_memory, gridCards, false) as FrameLayout
            val front = cardView.findViewById<TextView>(R.id.tvCardFront)
            val back = cardView.findViewById<TextView>(R.id.tvCardBack)
            front.text = icon
            val params = GridLayout.LayoutParams()
            params.width = dpToPx(70); params.height = dpToPx(70)
            params.setMargins(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6))
            cardView.layoutParams = params
            val data = CardData(root = cardView, front = front, back = back, icon = icon)
            cardView.setOnClickListener { onCardClicked(data) }
            cardList.add(data); gridCards.addView(cardView)
        }
        startTimer()
    }

    private fun onCardClicked(card: CardData) {
        if (lockBoard || card.flipped || card.matched) return
        flipCard(card, showFront = true); card.flipped = true; flippedCards.add(card)
        if (flippedCards.size == 2) {
            moves++; tvMoves.text = moves.toString(); lockBoard = true
            val (a, b) = flippedCards
            if (a.icon == b.icon) {
                handler.postDelayed({
                    markMatched(a); markMatched(b); matchedCount++
                    tvMatches.text = matchedCount.toString()
                    flippedCards.clear(); lockBoard = false
                    if (matchedCount == pairCount) finishGame()
                }, 350)
            } else {
                handler.postDelayed({
                    flipCard(a, false); flipCard(b, false)
                    a.flipped = false; b.flipped = false
                    flippedCards.clear(); lockBoard = false
                }, 800)
            }
        }
    }

    private fun flipCard(card: CardData, showFront: Boolean) {
        card.front.visibility = if (showFront) View.VISIBLE else View.GONE
        card.back.visibility = if (showFront) View.GONE else View.VISIBLE
    }

    private fun markMatched(card: CardData) {
        card.matched = true
        card.front.background = ContextCompat.getDrawable(this, R.drawable.shape_card_matched)
    }

    private fun finishGame() {
        timerRunnable?.let { handler.removeCallbacks(it) }
        tvMessage.text = "🎉 Selesai! $moves langkah dalam $seconds detik."
    }

    private fun startTimer() {
        timerRunnable = object : Runnable {
            override fun run() { seconds++; tvTime.text = seconds.toString(); handler.postDelayed(this, 1000) }
        }
        handler.postDelayed(timerRunnable!!, 1000)
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    override fun onDestroy() { super.onDestroy(); timerRunnable?.let { handler.removeCallbacks(it) } }
}
