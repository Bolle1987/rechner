/*
 * Rechner
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.compositionContext
import androidx.compose.ui.platform.createLifecycleAwareWindowRecomposer
import digital.boll.rechner.core.datastore.ReduceMotion

object AppMotion : MotionDurationScale {
    @Volatile var mode = ReduceMotion.SYSTEM
    @Volatile private var system = 1f
    private var observer: ContentObserver? = null

    override val scaleFactor: Float get() = when (mode) {
        ReduceMotion.SYSTEM -> system
        ReduceMotion.ON -> 0f
        ReduceMotion.OFF -> if (system == 0f) 1f else system
    }

    /** Call before the content is set: Compose otherwise reads only Android's animator duration scale. */
    @OptIn(InternalComposeUiApi::class)
    fun install(activity: ComponentActivity, initial: ReduceMotion) {
        mode = initial
        if (observer == null) {
            val resolver = activity.applicationContext.contentResolver
            fun read() { system = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) }
            read()
            observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) = read()
            }.also { resolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, it) }
        }
        val root = activity.window.decorView
        root.compositionContext = root.createLifecycleAwareWindowRecomposer(this, activity.lifecycle)
    }
}
