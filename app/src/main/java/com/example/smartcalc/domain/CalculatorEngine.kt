package com.example.smartcalc.domain

import java.util.Stack
import kotlin.math.*

class CalculatorEngine {

    fun evaluate(expression: String): Double {
        if (expression.isBlank()) return 0.0
        try {
            val postfix = infixToPostfix(expression)
            return evaluatePostfix(postfix)
        } catch (e: Exception) {
            // In case of error (e.g. division by zero, syntax), propagate or return NaN
            if (e is ArithmeticException) throw e
            throw IllegalArgumentException("Invalid expression")
        }
    }

    private fun infixToPostfix(expression: String): List<String> {
        val output = mutableListOf<String>()
        val stack = Stack<String>()
        val tokens = tokenize(expression)

        for (token in tokens) {
            when {
                token.isNumber() || token.isConstant() -> output.add(token)
                token.isFunction() -> stack.push(token)
                token == "(" -> stack.push(token)
                token == ")" -> {
                    while (stack.isNotEmpty() && stack.peek() != "(") {
                        output.add(stack.pop())
                    }
                    if (stack.isNotEmpty()) stack.pop() // Pop "("
                    if (stack.isNotEmpty() && stack.peek().isFunction()) {
                        output.add(stack.pop())
                    }
                }
                token.isOperator() -> {
                    while (stack.isNotEmpty() && stack.peek().isOperator() &&
                        (precedence(token) <= precedence(stack.peek()))
                    ) {
                        output.add(stack.pop())
                    }
                    stack.push(token)
                }
            }
        }
        while (stack.isNotEmpty()) {
            output.add(stack.pop())
        }
        return output
    }

    private fun evaluatePostfix(postfix: List<String>): Double {
        val stack = Stack<Double>()
        for (token in postfix) {
            if (token.isNumber()) {
                stack.push(token.toDouble())
            } else if (token.isConstant()) {
                stack.push(getConstantValue(token))
            } else {
                val b = if (stack.isNotEmpty()) stack.pop() else 0.0
                // For unary operators/functions, we might only need 'b'. 
                // However, binary ops need 'a'.
                // Let's handle generic cases.
                
                if (token.isUnaryFunction()) {
                    stack.push(applyFunction(token, b))
                } else {
                    val a = if (stack.isNotEmpty()) stack.pop() else 0.0
                    stack.push(applyOperator(token, a, b))
                }
            }
        }
        return if (stack.isNotEmpty()) stack.pop() else 0.0
    }

    private fun tokenize(expression: String): List<String> {
        // Simple regex based tokenizer
        // Matches numbers, operators, functions, parentheses
        // Note: This is a simplified tokenizer.
        // Added support for constants: e, π (entered as "pi" or actual symbol if we use that, let's use symbols)
        // Adjust regex to capture "pi" or "e" or "π"
        // Let's assume UI sends "π" and "e"
        val regex = Regex("([0-9]+(\\.[0-9]+)?)|(sin|cos|tan|log|ln|sqrt)|([+\\-×÷\\^%])|([()])|(π|e)")
        return regex.findAll(expression).map { it.value }.toList()
    }

    private fun String.isNumber(): Boolean = this.matches(Regex("[0-9]+(\\.[0-9]+)?"))
    private fun String.isConstant(): Boolean = this == "π" || this == "e"
    private fun String.isOperator(): Boolean = this.matches(Regex("[+\\-×÷\\^%]"))
    private fun String.isFunction(): Boolean = this.matches(Regex("sin|cos|tan|log|ln|sqrt"))
    private fun String.isUnaryFunction(): Boolean = isFunction() // All implemented functions are unary for now

    private fun precedence(op: String): Int = when (op) {
        "+", "-" -> 1
        "×", "÷", "%" -> 2
        "^" -> 3
        else -> -1
    }

    private fun applyOperator(op: String, a: Double, b: Double): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) throw ArithmeticException("Division by zero") else a / b
        "%" -> a % b // Modulo
        "^" -> a.pow(b)
        else -> 0.0
    }

    private fun applyFunction(func: String, a: Double): Double = when (func) {
        "sin" -> sin(Math.toRadians(a)) // Assuming degrees for calculator
        "cos" -> cos(Math.toRadians(a))
        "tan" -> tan(Math.toRadians(a))
        "log" -> log10(a)
        "ln" -> ln(a)
        "sqrt" -> sqrt(a)
        else -> 0.0
    }


    private fun getConstantValue(constant: String): Double = when (constant) {
        "π" -> Math.PI
        "e" -> Math.E
        else -> 0.0
    }
}
