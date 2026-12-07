package com.nuvio.tv.ui.screens.player

import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StyledSubtitleTextTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun leadingAddsSpaceBetweenLinesWithoutChangingSingleLine() {
        lateinit var natural: TextLayoutResult
        lateinit var spaced: TextLayoutResult
        lateinit var single: TextLayoutResult
        lateinit var singleWithLeading: TextLayoutResult
        compose.setContent {
            val measurer = rememberTextMeasurer()
            val density = LocalDensity.current
            val style = TextStyle(fontSize = 30.sp)
            val constraints = Constraints(maxWidth = 1000)
            SideEffect {
                natural = measurer.measureSubtitleText(AnnotatedString("First\nSecond"), style, constraints, 0f, density)
                spaced = measurer.measureSubtitleText(AnnotatedString("First\nSecond"), style, constraints, 10f, density)
                single = measurer.measureSubtitleText(AnnotatedString("First"), style, constraints, 0f, density)
                singleWithLeading = measurer.measureSubtitleText(AnnotatedString("First"), style, constraints, 10f, density)
            }
        }
        compose.runOnIdle {
            val naturalGap = natural.getLineBaseline(1) - natural.getLineBaseline(0)
            val spacedGap = spaced.getLineBaseline(1) - spaced.getLineBaseline(0)
            assertTrue("Font leading should increase baseline spacing", spacedGap >= naturalGap + 9f)
            assertEquals(single.size, singleWithLeading.size)
        }
    }

    @Test
    fun leadingAlsoAppliesToWrappedLinesAndKeepsTallLinesVisible() {
        lateinit var natural: TextLayoutResult
        lateinit var spaced: TextLayoutResult
        compose.setContent {
            val measurer = rememberTextMeasurer()
            val density = LocalDensity.current
            val style = TextStyle(fontSize = 20.sp)
            val text = buildAnnotatedString {
                append("First line of text ")
                withStyle(SpanStyle(fontSize = 48.sp)) { append("TALL") }
                append(" followed by more text")
            }
            val constraints = Constraints(maxWidth = 160)
            SideEffect {
                natural = measurer.measureSubtitleText(text, style, constraints, 0f, density)
                spaced = measurer.measureSubtitleText(text, style, constraints, 8f, density)
            }
        }
        compose.runOnIdle {
            assertTrue(natural.lineCount > 1)
            assertEquals(natural.lineCount, spaced.lineCount)
            for (line in 0 until natural.lineCount) {
                val naturalAscent = natural.getLineBaseline(line) - natural.getLineTop(line)
                val naturalDescent = natural.getLineBottom(line) - natural.getLineBaseline(line)
                val spacedAscent = spaced.getLineBaseline(line) - spaced.getLineTop(line)
                val spacedDescent = spaced.getLineBottom(line) - spaced.getLineBaseline(line)
                assertTrue("Line $line must retain ascent", spacedAscent >= naturalAscent - 1f)
                assertTrue("Line $line must retain descent", spacedDescent >= naturalDescent - 1f)
            }
        }
    }
}
