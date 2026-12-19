/*
 * Copyright (C) 2026 android_zero
 *
 * This file is part of zero-Symbol-input-view.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.zerostudio.idea.widget.editor.symbolinput.v2.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import com.google.gson.JsonParser
import org.junit.Test

class SymbolDrawerSettingsTest {
    @Test fun settingsCodecRoundTripsAllValues() {
        val value = SymbolDrawerSettings(
            columns = 6,
            themeMode = ThemeMode.DARK,
            showActionHints = true,
            rememberExpandedState = false,
            showFullSymbolLabels = true,
            symbolLabelTextSizeSp = 24,
            reduceMotion = true,
            pageCacheLimit = 5
        )
        assertEquals(value, SymbolDrawerSettingsCodec.decode(SymbolDrawerSettingsCodec.encode(value)))
    }

    @Test fun missingFieldsUseCurrentDefaultsForStoredSettingsMigration() {
        val value = SymbolDrawerSettingsCodec.decode("""{"schemaVersion":1,"columns":7}""")
        assertEquals(7, value.columns)
        assertEquals(SymbolDrawerSettings().cellHeightDp, value.cellHeightDp)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMissingFieldsInExternalSettingsBackup() {
        SymbolDrawerSettingsCodec.decodeStrict("""{"schemaVersion":1,"columns":7}""")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownSettingsFields() {
        val json = SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings()).dropLast(1) + ""","unknown":true}"""
        SymbolDrawerSettingsCodec.decodeStrict(json)
    }

    @Test fun expandedLayoutDimensionsRoundTripAcrossNewBounds() {
        val value = SymbolDrawerSettings(columns = 30, collapsedRows = 16, cellHeightDp = 6, maxExpandedHeightDp = 80)
        assertEquals(value, SymbolDrawerSettingsCodec.decode(SymbolDrawerSettingsCodec.encode(value)))
    }

    @Test fun negativeCellSpacingIsSupportedAndPersisted() {
        val value = SymbolDrawerSettings(cellHorizontalSpacingDp = -24, cellVerticalSpacingDp = 48)
        val restored = SymbolDrawerSettingsCodec.decode(SymbolDrawerSettingsCodec.encode(value))
        assertEquals(-24, restored.cellHorizontalSpacingDp)
        assertEquals(48, restored.cellVerticalSpacingDp)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsCellSpacingOutsideExpandedFineAdjustmentLimit() {
        SymbolDrawerSettings(cellHorizontalSpacingDp = -25)
    }

    @Test fun everySettingsLayoutBoundaryConvertsToDrawerConfig() {
        val compact = SymbolDrawerSettings(
            cellHeightDp = 6,
            cellHorizontalSpacingDp = -24,
            cellVerticalSpacingDp = 48,
            maxExpandedHeightDp = 80
        )
        val config = compact.toDrawerConfig()
        assertEquals(6, config.cellHeightDp)
        assertEquals(-24, config.cellHorizontalSpacingDp)
        assertEquals(48, config.cellVerticalSpacingDp)
        assertEquals(80, config.maxExpandedHeightDp)
    }

    @Test fun drawerConfigHonorsReducedMotion() {
        val config = SymbolDrawerSettings(animationDurationMs = 350, reduceMotion = true).toDrawerConfig()
        assertEquals(0L, config.animationDurationMs)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOutOfRangeColumns() {
        SymbolDrawerSettings(columns = 0)
    }

    @Test fun strictV1BackupMigratesNewFieldsToCurrentDefaults() {
        val root = JsonParser.parseString(SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings())).asJsonObject
        root.addProperty("schemaVersion", 1)
        root.remove("largeScreenLayoutMode")
        root.remove("sideDockEdge")
        root.remove("rememberExpandedState")
        root.remove("showFullSymbolLabels")
        root.remove("symbolLabelTextSizeSp")

        val restored = SymbolDrawerSettingsCodec.decodeStrict(root.toString())

        assertEquals(SymbolDrawerSettings.CURRENT_SCHEMA_VERSION, restored.schemaVersion)
        assertEquals(LargeScreenLayoutMode.AUTO, restored.largeScreenLayoutMode)
        assertEquals(SideDockEdge.RIGHT, restored.sideDockEdge)
    }

    @Test fun strictV2BackupRequiresTheExactCurrentFieldSet() {
        val root = JsonParser.parseString(SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings())).asJsonObject
        root.remove("columns")
        assertFails { SymbolDrawerSettingsCodec.decodeStrict(root.toString()) }

        root.addProperty("columns", SymbolDrawerSettings().columns)
        root.addProperty("futureSetting", true)
        assertFails { SymbolDrawerSettingsCodec.decodeStrict(root.toString()) }
    }

    @Test fun settingsDecoderRejectsWrongRootAndMalformedJson() {
        assertFails { SymbolDrawerSettingsCodec.decode("[]") }
        assertFails { SymbolDrawerSettingsCodec.decode("not-json") }
        assertFails { SymbolDrawerSettingsCodec.decode("null") }
    }

    @Test fun settingsDecoderRejectsFractionalAndWronglyTypedValues() {
        assertFails { SymbolDrawerSettingsCodec.decode("""{"schemaVersion":2.5}""") }
        assertFails { SymbolDrawerSettingsCodec.decode("""{"schemaVersion":2,"columns":3.5}""") }
        assertFails { SymbolDrawerSettingsCodec.decode("""{"schemaVersion":2,"reduceMotion":"true"}""") }
        assertFails { SymbolDrawerSettingsCodec.decode("""{"schemaVersion":2,"themeMode":1}""") }
    }

    @Test fun settingsDecoderRejectsUnsupportedVersionsAndUnknownEnums() {
        assertFails { SymbolDrawerSettingsCodec.decode("""{"schemaVersion":0}""") }
        assertFails { SymbolDrawerSettingsCodec.decode("""{"schemaVersion":${SymbolDrawerSettings.CURRENT_SCHEMA_VERSION + 1}}""") }
        assertFails { SymbolDrawerSettingsCodec.decode("""{"schemaVersion":2,"themeMode":"AUTO"}""") }
        assertFails { SymbolDrawerSettingsCodec.decode("""{"schemaVersion":2,"sideDockEdge":"TOP"}""") }
    }

    @Test fun schemaVersionIsAlwaysUpgradedAfterPermissiveV1Decode() {
        val restored = SymbolDrawerSettingsCodec.decode("""{"schemaVersion":1,"columns":8}""")
        assertEquals(SymbolDrawerSettings.CURRENT_SCHEMA_VERSION, restored.schemaVersion)
        assertEquals(8, restored.columns)
    }

    @Test fun strictV2BackupMigratesNewLabelAndExpansionOptionsToDefaults() {
        val root = JsonParser.parseString(SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings())).asJsonObject
        root.addProperty("schemaVersion", 2)
        root.remove("rememberExpandedState")
        root.remove("showFullSymbolLabels")
        root.remove("symbolLabelTextSizeSp")
        val restored = SymbolDrawerSettingsCodec.decodeStrict(root.toString())
        assertTrue(restored.rememberExpandedState)
        assertEquals(false, restored.showFullSymbolLabels)
        assertEquals(18, restored.symbolLabelTextSizeSp)
    }

    @Test fun reducedMotionOnlyOverridesRuntimeAnimationDuration() {
        val normal = SymbolDrawerSettings(animationDurationMs = 425, reduceMotion = false).toDrawerConfig()
        val reduced = SymbolDrawerSettings(animationDurationMs = 425, reduceMotion = true).toDrawerConfig()
        assertEquals(425L, normal.animationDurationMs)
        assertEquals(0L, reduced.animationDurationMs)
        assertEquals(425, SymbolDrawerSettings(animationDurationMs = 425, reduceMotion = true).animationDurationMs)
    }

    @Test fun everyEnumSettingRoundTripsIndependently() {
        ThemeMode.values().forEach { mode ->
            assertEquals(mode, SymbolDrawerSettingsCodec.decode(
                SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings(themeMode = mode))
            ).themeMode)
        }
        GroupIndicatorStyle.values().forEach { style ->
            assertEquals(style, SymbolDrawerSettingsCodec.decode(
                SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings(indicatorStyle = style))
            ).indicatorStyle)
        }
        HapticMode.values().forEach { mode ->
            assertEquals(mode, SymbolDrawerSettingsCodec.decode(
                SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings(hapticMode = mode))
            ).hapticMode)
        }
        LargeScreenLayoutMode.values().forEach { mode ->
            assertEquals(mode, SymbolDrawerSettingsCodec.decode(
                SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings(largeScreenLayoutMode = mode))
            ).largeScreenLayoutMode)
        }
        SideDockEdge.values().forEach { edge ->
            assertEquals(edge, SymbolDrawerSettingsCodec.decode(
                SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings(sideDockEdge = edge))
            ).sideDockEdge)
        }
    }

    @Test fun groupIndicatorCatalogContainsManyIndependentModesAndKeepsLegacyTextValue() {
        assertTrue(GroupIndicatorStyle.values().size >= 40)
        assertEquals(GroupIndicatorStyle.TEXT, SymbolDrawerSettingsCodec.decode(
            SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings(indicatorStyle = GroupIndicatorStyle.TEXT))
        ).indicatorStyle)
        assertEquals(GroupIndicatorStyle.TEXT_TABS, SymbolDrawerSettingsCodec.decode(
            SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings(indicatorStyle = GroupIndicatorStyle.TEXT_TABS))
        ).indicatorStyle)
        assertEquals(GroupIndicatorStyle.GOOEY_METABALL, SymbolDrawerSettingsCodec.decode(
            SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings(indicatorStyle = GroupIndicatorStyle.GOOEY_METABALL))
        ).indicatorStyle)
        assertEquals(GroupIndicatorStyle.RADIAL_RING, SymbolDrawerSettingsCodec.decode(
            SymbolDrawerSettingsCodec.encode(SymbolDrawerSettings(indicatorStyle = GroupIndicatorStyle.RADIAL_RING))
        ).indicatorStyle)
    }

    private fun assertFails(block: () -> Unit) {
        try {
            block()
            throw AssertionError("Expected invalid settings to be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected validation boundary.
        }
    }
}
