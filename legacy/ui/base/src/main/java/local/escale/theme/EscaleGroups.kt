// SPDX-License-Identifier: GPL-3.0-or-later
package local.escale.theme

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.os.Bundle
import android.view.View
import androidx.core.content.withStyledAttributes
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceGroupAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.R
import com.google.android.material.color.MaterialColors

/**
 * Draws a list as Escale's settings: the rows between two titles become one group of cards
 * (`medium` corners at its ends, `extraSmall` between rows, 2 dp apart, 12 dp from the screen's
 * edges). [isRow] tells rows from titles by their position.
 */
class EscaleGroups private constructor(
    list: RecyclerView,
    private val isRow: (Int) -> Boolean,
) : RecyclerView.ItemDecoration() {
    private val density = list.resources.displayMetrics.density
    private val outer = corner(list, R.attr.shapeCornerSizeMedium)
    private val inner = corner(list, R.attr.shapeCornerSizeExtraSmall)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = MaterialColors.getColor(list, R.attr.colorSurfaceContainer)
    }
    private val path = Path()
    private val rect = RectF()

    private fun card(list: RecyclerView, position: Int): Boolean =
        position in 0 until (list.adapter?.itemCount ?: 0) && isRow(position)

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val position = parent.getChildAdapterPosition(view)
        if (position == RecyclerView.NO_POSITION) return
        val side = dp(SIDE)
        if (!card(parent, position)) {
            outRect.set(side, 0, side, 0)
            return
        }
        val top = when {
            card(parent, position - 1) -> dp(GAP)
            position == 0 -> dp(SIDE)
            else -> 0
        }
        outRect.set(side, top, side, if (card(parent, position + 1)) 0 else dp(AFTER))
    }

    override fun onDraw(canvas: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            val position = parent.getChildAdapterPosition(child)
            if (position == RecyclerView.NO_POSITION || !card(parent, position)) continue
            val top = if (card(parent, position - 1)) inner else outer
            val bottom = if (card(parent, position + 1)) inner else outer
            rect.set(0f, 0f, child.width.toFloat(), child.height.toFloat())
            rect.offset(child.left + child.translationX, child.top + child.translationY)
            path.reset()
            path.addRoundRect(
                rect,
                floatArrayOf(top, top, top, top, bottom, bottom, bottom, bottom),
                Path.Direction.CW,
            )
            canvas.drawPath(path, paint)
        }
    }

    private fun dp(value: Int) = (value * density).toInt()

    companion object {
        private const val SIDE = 12
        private const val GAP = 2
        private const val AFTER = 8

        private fun corner(view: View, attribute: Int): Float {
            var size = 0f
            view.context.withStyledAttributes(attrs = intArrayOf(attribute)) { size = getDimension(0, 0f) }
            return size
        }

        /** Groups the rows of [list], whose adapter must be set. */
        fun attach(list: RecyclerView, isRow: (position: Int) -> Boolean) {
            list.addItemDecoration(EscaleGroups(list, isRow))
            // A row's corners depend on its neighbours, which a change does not measure again.
            list.adapter?.registerAdapterDataObserver(
                object : RecyclerView.AdapterDataObserver() {
                    override fun onChanged() = list.post { list.invalidateItemDecorations() }.let { }
                    override fun onItemRangeInserted(positionStart: Int, itemCount: Int) = onChanged()
                    override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) = onChanged()
                    override fun onItemRangeMoved(fromPosition: Int, toPosition: Int, itemCount: Int) = onChanged()
                },
            )
        }

        /** Groups every preference screen of [activity]. */
        fun follow(activity: FragmentActivity) {
            activity.supportFragmentManager.registerFragmentLifecycleCallbacks(
                object : FragmentManager.FragmentLifecycleCallbacks() {
                    override fun onFragmentViewCreated(
                        fm: FragmentManager,
                        f: Fragment,
                        v: View,
                        savedInstanceState: Bundle?,
                    ) {
                        if (f is PreferenceFragmentCompat) group(f)
                    }
                },
                true,
            )
        }

        private fun group(fragment: PreferenceFragmentCompat) {
            fragment.setDivider(null)
            // Without icons the rows start at the card's edge, as Escale's do.
            fragment.preferenceScreen?.let { screen ->
                val preferences = all(screen)
                val icons = preferences.any { it !is PreferenceCategory && it.icon != null }
                val tint = MaterialColors.getColor(fragment.listView, android.R.attr.colorPrimary)
                preferences.forEach {
                    it.isIconSpaceReserved = icons && it !is PreferenceCategory
                    it.icon = it.icon?.mutate()?.apply { setTint(tint) }
                }
            }
            val list = fragment.listView
            attach(list) { position ->
                (list.adapter as? PreferenceGroupAdapter)?.getItem(position).let {
                    it != null && it !is PreferenceCategory
                }
            }
        }

        private fun all(group: PreferenceGroup): List<Preference> =
            (0 until group.preferenceCount).flatMap { index ->
                val preference = group.getPreference(index)
                listOf(preference) + if (preference is PreferenceGroup) all(preference) else emptyList()
            }
    }
}
