package com.slate.launcher.feature.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MathEvaluatorTest {

    @Test
    fun `evaluates arithmetic expressions with precedence`() {
        val result = MathEvaluator.evaluate("245 * 1.15 + (10 - 2)")
        assertNotNull(result)
        assertEquals("289.75", result?.result)
    }

    @Test
    fun `evaluates unit conversions`() {
        val kmToMi = MathEvaluator.evaluate("10 km to mi")
        assertNotNull(kmToMi)
        assertEquals("6.21371 mi", kmToMi?.result)

        val cToF = MathEvaluator.evaluate("100 c in f")
        assertNotNull(cToF)
        assertEquals("212 f", cToF?.result)
    }

    @Test
    fun `ignores plain text or bare numbers`() {
        assertNull(MathEvaluator.evaluate("telegram"))
        assertNull(MathEvaluator.evaluate("42"))
    }
}
