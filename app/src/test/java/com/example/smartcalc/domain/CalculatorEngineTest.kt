package com.example.smartcalc.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorEngineTest {

    private val engine = CalculatorEngine()

    @Test
    fun testBasicArithmetic() {
        assertEquals(5.0, engine.evaluate("2+3"), 0.001)
        assertEquals(-1.0, engine.evaluate("2-3"), 0.001)
        assertEquals(6.0, engine.evaluate("2×3"), 0.001)
        assertEquals(2.0, engine.evaluate("6÷3"), 0.001)
    }

    @Test
    fun testPrecedence() {
        // Multiplication before addition
        assertEquals(14.0, engine.evaluate("2+3×4"), 0.001)
        // Parentheses
        assertEquals(20.0, engine.evaluate("(2+3)×4"), 0.001)
    }

    @Test
    fun testScientificFunctions() {
        // sin(30) = 0.5
        assertEquals(0.5, engine.evaluate("sin(30)"), 0.001)
        // log(100) = 2
        assertEquals(2.0, engine.evaluate("log(100)"), 0.001)
        // sqrt(9) = 3
        assertEquals(3.0, engine.evaluate("sqrt(9)"), 0.001)
    }

    @Test
    fun testConstants() {
        assertEquals(Math.PI, engine.evaluate("π"), 0.001)
        assertEquals(Math.E, engine.evaluate("e"), 0.001)
        
        // Operations with constants
        assertEquals(Math.PI * 2, engine.evaluate("2×π"), 0.001)
    }

    @Test
    fun testComplexExpression() {
        // sin(30) + 5 = 5.5
        assertEquals(5.5, engine.evaluate("sin(30)+5"), 0.001)
    }
    
    @Test
    fun testLn() {
        assertEquals(1.0, engine.evaluate("ln(e)"), 0.001)
    }
}
