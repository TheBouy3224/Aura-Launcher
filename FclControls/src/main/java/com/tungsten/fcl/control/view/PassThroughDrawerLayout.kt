package com.tungsten.fcl.control.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout

/**
 * Aura: FCL's buttons sit above the game. A plain DrawerLayout eats every touch; this one
 * lets touches that hit no button fall through to the game while both drawers are closed.
 */
class PassThroughDrawerLayout @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : DrawerLayout(context, attrs) {

    private fun drawerShown() = isDrawerVisible(GravityCompat.START) || isDrawerVisible(GravityCompat.END)

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: MotionEvent): Boolean {
        val handled = super.onTouchEvent(ev)
        return if (drawerShown()) handled else false
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean =
        drawerShown() && super.onInterceptTouchEvent(ev)

    /**
     * Aura: this layer covers the whole screen, so once a finger holds a button Android sends
     * every later finger here too (turning the camera while holding walk never reached the game).
     * A later finger that lands on no button is passed on, as its own touch stream, to the
     * game view right below this one.
     */
    private val forwarded = LinkedHashSet<Int>()
    private var forwardDownTime = 0L
    private var ownDownTime = 0L

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_POINTER_DOWN -> {
                val i = ev.actionIndex
                if (!drawerShown() && !hasTouchableAt(this, ev.getX(i), ev.getY(i))) {
                    val id = ev.getPointerId(i)
                    if (forwarded.isEmpty()) forwardDownTime = ev.eventTime
                    forwarded.add(id)
                    forward(ev, if (forwarded.size == 1) MotionEvent.ACTION_DOWN else MotionEvent.ACTION_POINTER_DOWN, id)
                    return true
                }
            }
            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP -> {
                val id = ev.getPointerId(ev.actionIndex)
                if (id in forwarded) {
                    forward(ev, if (forwarded.size == 1) MotionEvent.ACTION_UP else MotionEvent.ACTION_POINTER_UP, id)
                    forwarded.remove(id)
                    return true
                }
            }
            MotionEvent.ACTION_MOVE -> if (forwarded.isNotEmpty()) {
                forward(ev, MotionEvent.ACTION_MOVE, null)
            }
            MotionEvent.ACTION_CANCEL -> if (forwarded.isNotEmpty()) {
                forward(ev, MotionEvent.ACTION_CANCEL, null); forwarded.clear()
            }
        }
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) ownDownTime = ev.downTime
        return if (forwarded.isEmpty()) super.dispatchTouchEvent(ev) else dispatchOwn(ev)
    }

    /**
     * Aura: the buttons must only see their own fingers. Once every button is released while a
     * forwarded finger is still down, Android has no touch target left here and drops the next
     * press. So the other fingers are replayed as their own gesture, starting with a real DOWN.
     */
    private fun dispatchOwn(ev: MotionEvent): Boolean {
        val ids = (0 until ev.pointerCount).map { ev.getPointerId(it) }.filter { it !in forwarded }
        if (ids.isEmpty()) return true
        val action = when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN ->
                if (ids.size == 1) MotionEvent.ACTION_DOWN else MotionEvent.ACTION_POINTER_DOWN
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP ->
                if (ids.size == 1) MotionEvent.ACTION_UP else MotionEvent.ACTION_POINTER_UP
            else -> ev.actionMasked
        }
        if (action == MotionEvent.ACTION_DOWN) ownDownTime = ev.eventTime
        val out = subset(ev, ids, action, ev.getPointerId(ev.actionIndex), ownDownTime, 0, 0)
        super.dispatchTouchEvent(out)
        out.recycle()
        return true
    }

    /** Send only the forwarded fingers to the view below. [changed] is the finger going down/up. */
    private fun forward(ev: MotionEvent, action: Int, changed: Int?) {
        val parent = parent as? ViewGroup ?: return
        val below = (parent.indexOfChild(this) - 1 downTo 0).map { parent.getChildAt(it) }
            .firstOrNull { it.visibility == View.VISIBLE } ?: return
        val ids = forwarded.filter { ev.findPointerIndex(it) >= 0 }
        if (ids.isEmpty()) return
        val out = subset(ev, ids, action, changed, forwardDownTime, left - below.left, top - below.top)
        below.dispatchTouchEvent(out)
        out.recycle()
    }

    /** Copy of [ev] holding only [ids]. */
    private fun subset(ev: MotionEvent, ids: List<Int>, action: Int, changed: Int?, downTime: Long, dx: Int, dy: Int): MotionEvent {
        val props = Array(ids.size) { MotionEvent.PointerProperties() }
        val coords = Array(ids.size) { MotionEvent.PointerCoords() }
        ids.forEachIndexed { n, id ->
            val i = ev.findPointerIndex(id)
            ev.getPointerProperties(i, props[n])
            ev.getPointerCoords(i, coords[n])
            coords[n].x += dx
            coords[n].y += dy
        }
        val idx = changed?.let { ids.indexOf(it) }?.coerceAtLeast(0) ?: 0
        val fullAction = if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP)
            action or (idx shl MotionEvent.ACTION_POINTER_INDEX_SHIFT) else action
        return MotionEvent.obtain(
            downTime, ev.eventTime, fullAction, ids.size, props, coords,
            ev.metaState, ev.buttonState, 1f, 1f, ev.deviceId, 0, ev.source, ev.flags
        )
    }

    private fun hasTouchableAt(group: ViewGroup, x: Float, y: Float): Boolean {
        for (n in group.childCount - 1 downTo 0) {
            val c = group.getChildAt(n)
            if (c.visibility != View.VISIBLE) continue
            val cx = x + group.scrollX - c.left - c.translationX
            val cy = y + group.scrollY - c.top - c.translationY
            if (cx < 0 || cy < 0 || cx >= c.width || cy >= c.height) continue
            if (c is ControlButton || c is ControlDirection || c is MenuView || c is KeycodeView || c.isClickable) return true
            if (c is ViewGroup && hasTouchableAt(c, cx, cy)) return true
        }
        return false
    }
}
