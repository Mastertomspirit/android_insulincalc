package network.spiritscorp.ui.theme

/*
 * Copyright (C) 2026 Tom Spirit
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

import androidx.compose.ui.graphics.Color
import network.spiritscorp.insulincalc.R

/**
 * Enumeration of available color themes for the application.
 * Each theme provides a unique palette matching medical and material design aesthetics.
 *
 * @property displayNameRes Resource ID for the localized human-readable theme name.
 * @property previewColor Primary swatch color used in settings theme preview indicators.
 */
enum class AppTheme(val displayNameRes: Int, val previewColor: Color) {
    MEDICAL_TEAL(R.string.app_theme_medical_teal, Color(0xFF006874)),
    OCEAN_BLUE(R.string.app_theme_ocean_blue, Color(0xFF0061A4)),
    EMERALD_GREEN(R.string.app_theme_emerald_green, Color(0xFF1B6C43)),
    SUNSET_AMBER(R.string.app_theme_sunset_amber, Color(0xFFB34A00)),
    BERRY_VIOLET(R.string.app_theme_berry_violet, Color(0xFF834C77)),
    MIDNIGHT_DARK(R.string.app_theme_midnight_dark, Color(0xFF9965F4));

    companion object {
        /**
         * Parses a string representation into a corresponding [AppTheme], defaulting to [MEDICAL_TEAL].
         * Performs case-insensitive matching against known theme names.
         *
         * @param str The raw input string name of the theme.
         * @return The matching [AppTheme], or [MEDICAL_TEAL] if null, blank, or unrecognized.
         */
        @JvmStatic
        fun fromString(str: String?): AppTheme {
            if (str.isNullOrBlank()) return MEDICAL_TEAL
            return entries.find { it.name.equals(str.trim(), ignoreCase = true) } ?: MEDICAL_TEAL
        }
    }

    /**
     * Dark/Light mode preference options for the application.
     */
    enum class Mode(val displayNameRes: Int) {
        SYSTEM(R.string.app_theme_mode_system),
        DARK(R.string.app_theme_mode_dark),
        LIGHT(R.string.app_theme_mode_light);

        companion object {
            /**
             * Parses a string representation into a corresponding [Mode], defaulting to [SYSTEM].
             * Performs case-insensitive matching against known mode names.
             *
             * @param str The raw input string name of the mode.
             * @return The matching [Mode], or [SYSTEM] if null, blank, or unrecognized.
             */
            @JvmStatic
            fun fromString(str: String?): Mode {
                if (str.isNullOrBlank()) return SYSTEM
                return entries.find { it.name.equals(str.trim(), ignoreCase = true) } ?: SYSTEM
            }
        }
    }
}