package com.example.chatgptcompanion

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.view.View
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * 静止画をプロシージャルに変形させて、呼吸・重心移動・首の傾き風の
 * 揺れを付けるカスタムビュー。約60fpsで描画し、待機中はランダムに
 * 表情や仕草（伸び・あくび風・見回し風）を切り替える。
 */
class AvatarView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val bitmaps = mutableMapOf<Int, Bitmap>()
    private val handler = Handler(Looper.getMainLooper())

    var expressionIndex = 0
        private set

    private val expressionIds = intArrayOf(
        R.drawable.avatar_default,
        R.drawable.avatar_smile,
        R.drawable.avatar_think,
        R.drawable.avatar_surprise,
        R.drawable.avatar_shy,
        R.drawable.avatar_tired
    )

    // 仕草: 0=通常 1=伸び 2=見回し 3=うとうと
    private var action = 0
    private var actionStartMs = 0L
    private var startMs = System.currentTimeMillis()

    private val frameRunnable = object : Runnable {
        override fun run() {
            invalidate()
            handler.postDelayed(this, 16L) // 約60fps
        }
    }

    private val autoRunnable = object : Runnable {
        override fun run() {
            // 待機中の自動行動をランダムに選ぶ（同じ動作の連続を避ける）
            var next = Random.nextInt(4)
            if (next == action) next = (next + 1) % 4
            action = next
            actionStartMs = System.currentTimeMillis()
            if (action == 3) setExpression(5) // うとうと→疲れ顔
            if (action == 0 && expressionIndex == 5) setExpression(0)
            handler.postDelayed(this, Random.nextLong(6000L, 14000L))
        }
    }

    init {
        expressionIds.forEach { id ->
            BitmapFactory.decodeResource(resources, id)?.let { bitmaps[id] = it }
        }
    }

    fun nextExpression() {
        setExpression((expressionIndex + 1) % expressionIds.size)
    }

    fun setExpression(index: Int) {
        expressionIndex = index.coerceIn(0, expressionIds.size - 1)
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startMs = System.currentTimeMillis()
        handler.post(frameRunnable)
        handler.postDelayed(autoRunnable, 8000L)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(frameRunnable)
        handler.removeCallbacks(autoRunnable)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bitmap = bitmaps[expressionIds[expressionIndex]] ?: return
        val t = (System.currentTimeMillis() - startMs) / 1000.0
        val actionT = (System.currentTimeMillis() - actionStartMs) / 1000.0

        // 呼吸（約4秒周期）と重心移動（約7秒周期）
        val breath = sin(t * 2 * PI / 4.0)
        val sway = sin(t * 2 * PI / 7.0)

        var scaleX = 1f + (breath * 0.008).toFloat()
        var scaleY = 1f + (breath * 0.012).toFloat()
        var offsetX = (sway * width * 0.02).toFloat()
        var offsetY = (-breath * height * 0.006).toFloat()
        var rotation = (sway * 1.6).toFloat()

        when (action) {
            1 -> { // 伸び: 2.5秒かけて縦に伸びて戻る
                val p = sin((actionT / 2.5).coerceIn(0.0, 1.0) * PI)
                scaleY += (p * 0.06).toFloat()
                offsetY -= (p * height * 0.02).toFloat()
            }
            2 -> { // 見回し: 左右にゆっくり傾く
                rotation += (sin(actionT * 2 * PI / 3.0) * 3.0).toFloat()
                offsetX += (sin(actionT * 2 * PI / 3.0) * width * 0.03).toFloat()
            }
            3 -> { // うとうと: 前後にこっくり
                val nod = sin(actionT * 2 * PI / 2.8)
                rotation += (nod * 2.2).toFloat()
                offsetY += ((nod + 1) * height * 0.008).toFloat()
            }
        }

        val dstW = width.toFloat()
        val dstH = height.toFloat()
        canvas.save()
        canvas.translate(dstW / 2f + offsetX, dstH + offsetY)
        canvas.rotate(rotation)
        canvas.scale(scaleX, scaleY)
        canvas.translate(-dstW / 2f, -dstH)
        canvas.drawBitmap(
            bitmap,
            android.graphics.Rect(0, 0, bitmap.width, bitmap.height),
            android.graphics.RectF(0f, 0f, dstW, dstH),
            paint
        )
        canvas.restore()
    }
}
