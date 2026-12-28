// SPDX-License-Identifier: GPL-3.0-or-later
package local.escale.theme

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.content.withStyledAttributes
import androidx.core.view.children
import androidx.core.view.isGone
import com.fsck.k9.ui.base.R
import com.google.android.material.R as MaterialR
import com.google.android.material.color.MaterialColors

/**
 * One row of a group of cards: `surfaceBright`, with `medium` corners at the ends of the group and
 * `extraSmall` ones between its rows. [EscaleGroups] shapes the rows of a list, [EscaleGroup] those of a layout.
 */
object EscaleCard {
    internal const val GAP = 2

    private class Card(@field:ColorInt var color: Int) {
        var first = false
        var last = false
        var shape: GradientDrawable? = null
        var background: RippleDrawable? = null
    }

    private fun card(view: View): Card = view.getTag(R.id.escale_card) as? Card
        ?: Card(MaterialColors.getColor(view, MaterialR.attr.colorSurfaceBright))
            .also { view.setTag(R.id.escale_card, it) }

    /** Gives [row] another colour, for one that is selected or read. */
    fun color(row: View, @ColorInt color: Int) {
        val card = card(row)
        card.color = color
        card.shape?.setColor(color)
    }

    /** Makes [view] row [position] of the [count] in a ListView, whose divider is the gap between them. */
    @JvmStatic
    fun row(view: View, position: Int, count: Int) = shape(view, first = position == 0, last = position == count - 1)

    internal fun shape(row: View, first: Boolean, last: Boolean) {
        val card = card(row)
        val drawn = card.background
        if (drawn != null && card.first == first && card.last == last) {
            // Adapters may put a background of their own back when they bind a row.
            if (row.background !== drawn) row.background = drawn
            return
        }
        val radii = radii(row, first, last)
        val shape = GradientDrawable().apply { setColor(card.color); cornerRadii = radii }
        val mask = GradientDrawable().apply { setColor(Color.WHITE); cornerRadii = radii }
        val ripple = MaterialColors.getColor(row, androidx.appcompat.R.attr.colorControlHighlight)
        card.first = first
        card.last = last
        card.shape = shape
        card.background = RippleDrawable(ColorStateList.valueOf(ripple), shape, mask)
        // A background brings its own padding, none here, which would replace the row's.
        val padding = Rect(row.paddingLeft, row.paddingTop, row.paddingRight, row.paddingBottom)
        row.background = card.background
        row.setPadding(padding.left, padding.top, padding.right, padding.bottom)
    }

    /** Clips [canvas] to the shape of [row], for what is drawn under a row that is swiped away. */
    fun clip(canvas: Canvas, row: View) {
        val card = card(row)
        val bounds = RectF(0f, 0f, row.width.toFloat(), row.height.toFloat())
        canvas.clipPath(Path().apply { addRoundRect(bounds, radii(row, card.first, card.last), Path.Direction.CW) })
    }

    private fun radii(view: View, first: Boolean, last: Boolean): FloatArray {
        val outer = corner(view.context, MaterialR.attr.shapeCornerSizeMedium)
        val inner = corner(view.context, MaterialR.attr.shapeCornerSizeExtraSmall)
        val top = if (first) outer else inner
        val bottom = if (last) outer else inner
        return floatArrayOf(top, top, top, top, bottom, bottom, bottom, bottom)
    }

    private fun corner(context: Context, @AttrRes attribute: Int): Float {
        var size = 0f
        context.withStyledAttributes(attrs = intArrayOf(attribute)) { size = getDimension(0, 0f) }
        return size
    }

    internal fun dp(view: View, value: Int) = (value * view.resources.displayMetrics.density).toInt()
}

/** A vertical layout whose visible children are the rows of one group of cards. */
class EscaleGroup @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {
    init {
        orientation = VERTICAL
    }

    /** Rows come and go by their visibility, which always measures the layout again. */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val rows = children.filterNot { it.isGone }.toList()
        rows.forEachIndexed { index, row ->
            EscaleCard.shape(row, first = index == 0, last = index == rows.lastIndex)
            (row.layoutParams as ViewGroup.MarginLayoutParams).topMargin =
                if (index == 0) 0 else EscaleCard.dp(row, EscaleCard.GAP)
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
}
