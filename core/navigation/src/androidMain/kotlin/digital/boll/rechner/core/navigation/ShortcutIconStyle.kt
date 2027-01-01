/*
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, version 3 of the License.
 * This program is distributed WITHOUT ANY WARRANTY. See <https://www.gnu.org/licenses/>.
 */
package digital.boll.rechner.core.navigation

object ShortcutIconStyle {
    fun resource(icon: Int, graphite: Boolean): Int = if (graphite) icon else when (icon) {
        R.mipmap.ic_shortcut_settings -> R.drawable.ic_shortcut_settings_transparent
        R.drawable.ic_shortcut_calculator -> R.drawable.ic_shortcut_calculator_transparent
        R.drawable.ic_shortcut_unit_converter -> R.drawable.ic_shortcut_unit_converter_transparent
        R.drawable.ic_shortcut_percent -> R.drawable.ic_shortcut_percent_transparent
        R.drawable.ic_shortcut_date_calculator -> R.drawable.ic_shortcut_date_calculator_transparent
        R.drawable.ic_shortcut_time_zone -> R.drawable.ic_shortcut_time_zone_transparent
        R.drawable.ic_shortcut_network -> R.drawable.ic_shortcut_network_transparent
        R.drawable.ic_shortcut_geometry -> R.drawable.ic_shortcut_geometry_transparent
        R.drawable.ic_shortcut_body_mass -> R.drawable.ic_shortcut_body_mass_transparent
        else -> icon
    }
}
