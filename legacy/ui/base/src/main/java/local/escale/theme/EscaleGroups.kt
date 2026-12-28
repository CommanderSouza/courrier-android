// SPDX-License-Identifier: GPL-3.0-or-later
package local.escale.theme

import android.annotation.SuppressLint
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceGroupAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors

/**
 * Draws a list as Escale's settings: the rows between two titles become one group of cards
 * (`medium` corners at its ends, `extraSmall` between rows, 2 dp apart, 12 dp from the screen's
 * edges). [isRow] tells rows from titles by their position. Row layouts need no background.
 */
class EscaleGroups private constructor(
    private val hasTitles: Boolean,
    private val isRow: (Int) -> Boolean,
) : RecyclerView.ItemDecoration() {

    private fun card(list: RecyclerView, position: Int): Boolean =
        position in 0 until (list.adapter?.itemCount ?: 0) && isRow(position)

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val position = parent.getChildAdapterPosition(view)
        val side = EscaleCard.dp(view, SIDE)
        if (position == RecyclerView.NO_POSITION) {
            // It is on its way out and keeps its shape.
            outRect.set(side, 0, side, 0)
            return
        }
        if (!card(parent, position)) {
            outRect.set(side, if (position == 0 && !hasTitles) side else 0, side, 0)
            return
        }
        val first = !card(parent, position - 1)
        val last = !card(parent, position + 1)
        val top = when {
            !first -> EscaleCard.dp(view, EscaleCard.GAP)
            position == 0 -> EscaleCard.dp(view, SIDE)
            else -> 0
        }
        outRect.set(side, top, side, if (last) EscaleCard.dp(view, AFTER) else 0)
        EscaleCard.shape(view, first, last)
    }

    companion object {
        private const val SIDE = 12
        private const val AFTER = 8

        /**
         * Groups the rows of [list], whose adapter must be set. What is no row is a title with its own space above,
         * unless there are none ([hasTitles]).
         */
        fun attach(list: RecyclerView, hasTitles: Boolean = true, isRow: (position: Int) -> Boolean) {
            list.addItemDecoration(EscaleGroups(hasTitles, isRow))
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

        // Only the adapter tells a row from a title
        @SuppressLint("RestrictedApi")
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
