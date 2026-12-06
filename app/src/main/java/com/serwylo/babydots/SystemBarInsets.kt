package com.serwylo.babydots

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding

/**
 * From Android 15, apps targeting SDK 35+ are always drawn edge-to-edge: behind the status bar
 * and the navigation bar. Without this, the toolbar ends up underneath the status bar and the
 * buttons at the bottom of the screen underneath the gesture/navigation bar.
 *
 * The toolbar is padded at the top, so its background still extends behind the status bar.
 *
 * When the system bars are hidden (e.g. in immersive lock mode) the insets are zero, so nothing
 * moves.
 */
object SystemBarInsets {

    private val types = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()

    /**
     * For screens with regular content (settings, about): the whole content is kept clear of the
     * system bars.
     */
    fun applyToContent(activity: Activity, toolbar: View) {
        val root = (activity.findViewById<ViewGroup>(android.R.id.content)).getChildAt(0)
        val toolbarTop = toolbar.paddingTop

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(types)
            view.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
            toolbar.updatePadding(top = toolbarTop + bars.top)
            insets
        }
    }

    /**
     * For the dots screen: the dots keep filling the whole screen, while the toolbar and the
     * [floatingViews] (anchored to the bottom of the screen) are kept clear of the system bars.
     */
    fun applyToFullScreen(activity: Activity, toolbar: View, floatingViews: List<View>) {
        val root = (activity.findViewById<ViewGroup>(android.R.id.content)).getChildAt(0)
        val toolbarPadding = intArrayOf(toolbar.paddingLeft, toolbar.paddingTop, toolbar.paddingRight)
        val margins = floatingViews.associateWith { view ->
            val params = view.layoutParams as ViewGroup.MarginLayoutParams
            intArrayOf(params.leftMargin, params.rightMargin, params.bottomMargin)
        }

        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(types)

            toolbar.updatePadding(
                left = toolbarPadding[0] + bars.left,
                top = toolbarPadding[1] + bars.top,
                right = toolbarPadding[2] + bars.right,
            )

            margins.forEach { (view, original) ->
                view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    leftMargin = original[0] + bars.left
                    rightMargin = original[1] + bars.right
                    bottomMargin = original[2] + bars.bottom
                }
            }

            insets
        }
    }

}
