package com.example.bubblepop

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class BubbleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val bubbles = mutableListOf<Bubble>()
    private val poppingBubbles = mutableListOf<PoppingBubble>()
    
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var nextId = 0
    private var onBubblePopListener: ((Int) -> Unit)? = null

    // Visual styles
    private val bubbleColors = intArrayOf(
        0xFF80D8FF.toInt(), // Sky Blue
        0xFF40C4FF.toInt(), 
        0xFF00B0FF.toInt(),
        0xFFB2FF59.toInt(), // Lime
        0xFF76FF03.toInt(),
        0xFFFF4081.toInt(), // Pink
        0xFFF50057.toInt(),
        0xFFE040FB.toInt(), // Purple
        0xFFFFD740.toInt(), // Amber
        0xFFFFAB40.toInt()  // Orange
    )

    data class PoppingBubble(
        val bubble: Bubble,
        var scale: Float,
        var alpha: Int,
        var particleProgress: Float = 0f
    )

    fun setOnBubblePopListener(listener: (Int) -> Unit) {
        onBubblePopListener = listener
    }

    init {
        // Start animation loop
        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 1000
        animator.repeatCount = ValueAnimator.INFINITE
        animator.addUpdateListener {
            updateBubbles()
            invalidate()
        }
        animator.start()
    }

    private fun updateBubbles() {
        val iterator = bubbles.iterator()
        while (iterator.hasNext()) {
            val b = iterator.next()
            
            // Movement with screen bounce
            b.x += b.speedX
            b.y += b.speedY
            
            if (b.x - b.radius < 0 || b.x + b.radius > width) b.speedX *= -1f
            if (b.y - b.radius < 0 || b.y + b.radius > height) b.speedY *= -1f
            
            // Gentle wobble
            b.phase += 0.05f
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (changed && bubbles.isEmpty() && width > 0 && height > 0) {
            repeat(12) { addRandomBubble(initial = true) }
        }
    }

    fun addRandomBubble(initial: Boolean = false) {
        if (width <= 0 || height <= 0) return

        val radius = Random.nextInt(40, 90) * resources.displayMetrics.density
        val x = Random.nextFloat() * (width - 2 * radius) + radius
        val y = Random.nextFloat() * (height - 2 * radius) + radius
        
        val speedX = (Random.nextFloat() * 4 - 2) * if (initial) 1f else 1.5f
        val speedY = (Random.nextFloat() * 4 - 2) * if (initial) 1f else 1.5f
        
        val color = bubbleColors[Random.nextInt(bubbleColors.size)]
        
        val newBubble = Bubble(nextId++, x, y, radius, color, speedX, speedY)
        bubbles.add(newBubble)
        
        if (!initial) {
            // Animate entry
            animateEntry(newBubble)
        }
    }

    private fun animateEntry(bubble: Bubble) {
        val startRadius = 0f
        val endRadius = bubble.radius
        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 500
        animator.interpolator = OvershootInterpolator()
        animator.addUpdateListener {
            // We'd need to modify the radius in real-time, 
            // but for simplicity, we'll just let it be fully grown or use a temp scale
        }
        // Simplified: Just add for now, maybe add a 'scale' field to Bubble later
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // Background Glow (Optional subtle effect)
        // canvas.drawColor(0xFF0F172A.toInt()) // Deep midnight blue

        // Draw active bubbles
        for (bubble in bubbles) {
            drawCrystalBubble(canvas, bubble, 1.0f, 180)
        }
        
        // Draw popping bubbles (with particles)
        val iterator = poppingBubbles.iterator()
        while (iterator.hasNext()) {
            val pb = iterator.next()
            drawPoppingEffect(canvas, pb)
        }
    }
    
    private fun drawCrystalBubble(canvas: Canvas, bubble: Bubble, scale: Float, baseAlpha: Int) {
        val currentRadius = bubble.radius * scale
        if (currentRadius <= 1f) return

        // Dynamic wobble effect
        val wobbleX = sin(bubble.phase) * 3f
        val wobbleY = cos(bubble.phase) * 3f
        
        // Glassy body
        val shader = RadialGradient(
            bubble.x + wobbleX,
            bubble.y + wobbleY,
            currentRadius,
            intArrayOf(
                adjustAlpha(bubble.color, (baseAlpha * 0.3f).toInt()),
                adjustAlpha(bubble.color, (baseAlpha * 0.7f).toInt()),
                adjustAlpha(bubble.color, baseAlpha)
            ),
            floatArrayOf(0f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )
        paint.shader = shader
        paint.style = Paint.Style.FILL
        canvas.drawCircle(bubble.x + wobbleX, bubble.y + wobbleY, currentRadius, paint)
        paint.shader = null

        // Inner Glow / Rim light
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f * resources.displayMetrics.density
        paint.color = adjustAlpha(0xFFFFFFFF.toInt(), (baseAlpha * 0.4f).toInt())
        canvas.drawCircle(bubble.x + wobbleX, bubble.y + wobbleY, currentRadius - 2f, paint)

        // Main Highlight (Reflection)
        paint.style = Paint.Style.FILL
        paint.color = adjustAlpha(0xFFFFFFFF.toInt(), (baseAlpha * 0.6f).toInt())
        val highlightRadius = currentRadius * 0.25f
        canvas.drawCircle(
            bubble.x + wobbleX - currentRadius * 0.35f, 
            bubble.y + wobbleY - currentRadius * 0.35f, 
            highlightRadius, 
            paint
        )
        
        // Secondary Highlight
        paint.color = adjustAlpha(0xFFFFFFFF.toInt(), (baseAlpha * 0.2f).toInt())
        canvas.drawCircle(
            bubble.x + wobbleX + currentRadius * 0.2f, 
            bubble.y + wobbleY + currentRadius * 0.2f, 
            currentRadius * 0.1f, 
            paint
        )
    }

    private fun drawPoppingEffect(canvas: Canvas, pb: PoppingBubble) {
        // Draw the shrinking bubble core
        drawCrystalBubble(canvas, pb.bubble, pb.scale, pb.alpha)
        
        // Draw radial particles
        if (pb.particleProgress > 0) {
            paint.style = Paint.Style.FILL
            val particleCount = 8
            val distance = pb.bubble.radius * (1f + pb.particleProgress * 0.5f)
            val pAlpha = (255 * (1f - pb.particleProgress)).toInt()
            paint.color = adjustAlpha(pb.bubble.color, pAlpha)
            
            for (i in 0 until particleCount) {
                val angle = (i * 360f / particleCount)
                val px = pb.bubble.x + cos(Math.toRadians(angle.toDouble())).toFloat() * distance
                val py = pb.bubble.y + sin(Math.toRadians(angle.toDouble())).toFloat() * distance
                canvas.drawCircle(px, py, 10f * (1f - pb.particleProgress), paint)
            }
        }
    }

    private fun adjustAlpha(color: Int, alpha: Int): Int {
        return (color and 0x00FFFFFF) or (alpha shl 24)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
            val pointerIndex = event.actionIndex
            val x = event.getX(pointerIndex)
            val y = event.getY(pointerIndex)
            
            val poppedCount = popBubbleAt(x, y)
            if (poppedCount > 0) {
                onBubblePopListener?.invoke(poppedCount)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun popBubbleAt(x: Float, y: Float): Int {
        val iterator = bubbles.iterator()
        var popped = 0
        val toAnimate = mutableListOf<Bubble>()
        
        while (iterator.hasNext()) {
            val bubble = iterator.next()
            val dx = x - bubble.x
            val dy = y - bubble.y
            val distance = Math.sqrt((dx * dx + dy * dy).toDouble())
            
            if (distance <= bubble.radius) {
                toAnimate.add(bubble)
                iterator.remove()
                popped++
            }
        }
        
        for (bubble in toAnimate) {
            animatePop(bubble)
            postDelayed({ addRandomBubble() }, Random.nextLong(200, 700))
        }
        
        return popped
    }
    
    private fun animatePop(bubble: Bubble) {
        val pb = PoppingBubble(bubble, 1.0f, 200)
        poppingBubbles.add(pb)
        
        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 350
        animator.interpolator = AccelerateDecelerateInterpolator()
        
        animator.addUpdateListener { animation ->
            val progress = animation.animatedValue as Float
            pb.scale = 1.0f + (progress * 0.2f) // Slight expand before pop
            pb.alpha = (200 * (1f - progress)).toInt()
            pb.particleProgress = progress
            if (progress > 0.5f) pb.scale = (1f - progress) * 2f
            invalidate()
        }
        
        animator.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                poppingBubbles.remove(pb)
            }
        })
        
        animator.start()
    }
}
