package com.example.game

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GestureDetectorCompat
import kotlin.math.abs

class Game2048Activity : AppCompatActivity() {

    private lateinit var tvScore: TextView
    private lateinit var tvBest: TextView
    private lateinit var boardContainer: FrameLayout
    private lateinit var cellBackgroundGrid: FrameLayout
    private lateinit var tileContainer: FrameLayout
    private lateinit var overlay: LinearLayout
    private lateinit var tvOverlayText: TextView

    private lateinit var prefs: SharedPreferences
    private lateinit var gestureDetector: GestureDetectorCompat

    private val size = 4
    private var grid = Array(size) { IntArray(size) }
    private var score = 0
    private var best = 0

    companion object {
        private const val PREFS_NAME = "game2048_prefs"
        private const val KEY_BEST = "best_score"
        private const val SWIPE_THRESHOLD = 60
    }

    private val tileColorMap = mapOf(
        2 to R.color.g2048_2, 4 to R.color.g2048_4, 8 to R.color.g2048_8,
        16 to R.color.g2048_16, 32 to R.color.g2048_32, 64 to R.color.g2048_64,
        128 to R.color.g2048_128, 256 to R.color.g2048_256, 512 to R.color.g2048_512,
        1024 to R.color.g2048_1024, 2048 to R.color.g2048_2048
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game2048)

        tvScore = findViewById(R.id.tvScore)
        tvBest = findViewById(R.id.tvBest)
        boardContainer = findViewById(R.id.boardContainer)
        cellBackgroundGrid = findViewById(R.id.cellBackgroundGrid)
        tileContainer = findViewById(R.id.tileContainer)
        overlay = findViewById(R.id.overlay)
        tvOverlayText = findViewById(R.id.tvOverlayText)

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        best = prefs.getInt(KEY_BEST, 0)
        tvBest.text = best.toString()

        setupGestureDetector()

        findViewById<TextView>(R.id.tvBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnNewGame).setOnClickListener { startGame() }
        findViewById<Button>(R.id.btnOverlayRetry).setOnClickListener { startGame() }

        boardContainer.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }

        boardContainer.post {
            // Sizing board container to make it a perfect square
            val width = boardContainer.width
            val params = boardContainer.layoutParams as LinearLayout.LayoutParams
            params.height = width
            params.weight = 0f
            boardContainer.layoutParams = params

            buildBackgroundGrid()
            startGame()
        }
    }

    private fun buildBackgroundGrid() {
        cellBackgroundGrid.removeAllViews()
        val cw = cellBackgroundGrid.width
        if (cw == 0) return
        val gap = 10
        val cellSize = (cw - gap * (size + 1)) / size
        for (r in 0 until size) {
            for (c in 0 until size) {
                val cell = View(this)
                cell.setBackgroundResource(R.drawable.shape_cell_empty)
                val params = FrameLayout.LayoutParams(cellSize, cellSize)
                params.leftMargin = gap + c * (cellSize + gap)
                params.topMargin = gap + r * (cellSize + gap)
                cell.layoutParams = params
                cellBackgroundGrid.addView(cell)
            }
        }
    }

    private fun setupGestureDetector() {
        gestureDetector = GestureDetectorCompat(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null) return false
                val dx = e2.x - e1.x
                val dy = e2.y - e1.y
                if (abs(dx) < SWIPE_THRESHOLD && abs(dy) < SWIPE_THRESHOLD) return false
                if (abs(dx) > abs(dy)) {
                    move(if (dx > 0) Direction.RIGHT else Direction.LEFT)
                } else {
                    move(if (dy > 0) Direction.DOWN else Direction.UP)
                }
                return true
            }
        })
    }

    private fun startGame() {
        grid = Array(size) { IntArray(size) }
        score = 0
        tvScore.text = "0"
        overlay.visibility = View.GONE
        addRandomTile()
        addRandomTile()
        renderTiles()
    }

    private fun addRandomTile(): Boolean {
        val empties = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until size) for (c in 0 until size) if (grid[r][c] == 0) empties.add(r to c)
        if (empties.isEmpty()) return false
        val (r, c) = empties.random()
        grid[r][c] = if (Math.random() < 0.9) 2 else 4
        return true
    }

    private enum class Direction { LEFT, RIGHT, UP, DOWN }

    private fun move(direction: Direction) {
        val rotations = when (direction) {
            Direction.UP -> 3; Direction.RIGHT -> 2; Direction.DOWN -> 1; Direction.LEFT -> 0
        }
        var working = grid
        repeat(rotations) { working = rotateCW(working) }
        var moved = false
        var gainedTotal = 0
        val newWorking = Array(size) { r ->
            val before = working[r].joinToString(",")
            val (newRow, gained) = slideRowLeft(working[r])
            if (newRow.joinToString(",") != before) moved = true
            gainedTotal += gained
            newRow
        }
        var finalGrid = newWorking
        repeat((4 - rotations) % 4) { finalGrid = rotateCW(finalGrid) }
        if (moved) {
            grid = finalGrid
            score += gainedTotal
            tvScore.text = score.toString()
            if (score > best) {
                best = score
                prefs.edit().putInt(KEY_BEST, best).apply()
                tvBest.text = best.toString()
            }
            addRandomTile()
            renderTiles()
            checkGameState()
        }
    }

    private fun rotateCW(g: Array<IntArray>): Array<IntArray> {
        val n = Array(size) { IntArray(size) }
        for (r in 0 until size) for (c in 0 until size) n[c][size - 1 - r] = g[r][c]
        return n
    }

    private fun slideRowLeft(row: IntArray): Pair<IntArray, Int> {
        val filtered = row.filter { it != 0 }
        val result = mutableListOf<Int>()
        var gained = 0
        var i = 0
        while (i < filtered.size) {
            if (i + 1 < filtered.size && filtered[i] == filtered[i + 1]) {
                val merged = filtered[i] * 2
                result.add(merged); gained += merged; i += 2
            } else { result.add(filtered[i]); i += 1 }
        }
        while (result.size < size) result.add(0)
        return result.toIntArray() to gained
    }

    private fun canMove(): Boolean {
        for (r in 0 until size) for (c in 0 until size) {
            if (grid[r][c] == 0) return true
            if (c < size - 1 && grid[r][c] == grid[r][c + 1]) return true
            if (r < size - 1 && grid[r][c] == grid[r + 1][c]) return true
        }
        return false
    }

    private fun checkGameState() {
        for (r in 0 until size) for (c in 0 until size) if (grid[r][c] == 2048) { showOverlay("🎉 Kamu Menang!"); return }
        if (!canMove()) showOverlay("Game Over")
    }

    private fun showOverlay(text: String) { tvOverlayText.text = text; overlay.visibility = View.VISIBLE }

    private fun renderTiles() {
        tileContainer.removeAllViews()
        tileContainer.post {
            val cw = tileContainer.width; val ch = tileContainer.height
            if (cw == 0 || ch == 0) return@post
            val gap = 10; val cellSize = (cw - gap * (size + 1)) / size
            for (r in 0 until size) for (c in 0 until size) {
                val value = grid[r][c]; if (value == 0) continue
                val tv = TextView(this); tv.text = value.toString()
                tv.gravity = Gravity.CENTER; tv.setTypeface(null, Typeface.BOLD)
                val colorRes = tileColorMap[value] ?: R.color.g2048_super
                val bg = GradientDrawable(); bg.cornerRadius = 12f; bg.setColor(ContextCompat.getColor(this, colorRes)); tv.background = bg
                tv.setTextColor(ContextCompat.getColor(this, if (value <= 4) R.color.g2048_text_dark else R.color.g2048_text_light))
                tv.textSize = when { value < 100 -> 22f; value < 1000 -> 18f; else -> 14f }
                val params = FrameLayout.LayoutParams(cellSize, cellSize)
                params.leftMargin = gap + c * (cellSize + gap); params.topMargin = gap + r * (cellSize + gap)
                tv.layoutParams = params; tileContainer.addView(tv)
            }
        }
    }
}
