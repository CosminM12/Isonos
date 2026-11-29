package org.isonos.mobile

import kotlin.test.Test
import kotlin.test.assertEquals


class ScaleDefinitionTest {
    @Test
    fun cMajorScaleHasNineNotesForTheGrid() {
        assertEquals(9, cMajorTestScale.notes.size)
    }

}