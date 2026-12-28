// SPDX-License-Identifier: GPL-3.0-or-later
package local.escale.theme

import android.annotation.SuppressLint
import android.view.Menu
import androidx.appcompat.view.menu.MenuBuilder
import androidx.core.view.children

/** Shows the icons of [menu] in its ⋮ list and in the lists below it, as the menus of Escale have them. */
@SuppressLint("RestrictedApi") // AppCompat hides them there and has no public way to ask for them.
fun showIcons(menu: Menu) {
    (menu as? MenuBuilder)?.setOptionalIconsVisible(true)
    menu.children.forEach { item -> item.subMenu?.let(::showIcons) }
}
