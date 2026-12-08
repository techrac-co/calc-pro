package com.example.domain.math

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class AngleUnit {
  DEG,
  RAD,
}

sealed interface EvalResult {
  data class Success(val value: Double, val formatted: String) : EvalResult

  data class Error(val message: String) : EvalResult
}

object ScientificEvaluator {

  private sealed interface Token {
    data class Number(val value: Double) : Token

    data class Constant(val symbol: String, val value: Double) : Token

    data class Func(val name: String) : Token

    data class Op(val symbol: Char) : Token

    data object LeftParen : Token

    data object RightParen : Token

    data object Percent : Token

    data object Factorial : Token

    data object Square : Token

    data object Cube : Token
  }

  fun evaluate(
    rawExpression: String,
    angleUnit: AngleUnit = AngleUnit.DEG,
    autoCloseParens: Boolean = true,
  ): EvalResult {
    val trimmed = rawExpression.trim()
    if (trimmed.isEmpty()) return EvalResult.Error("")

    val balanced =
      if (autoCloseParens) {
        balanceParentheses(trimmed)
      } else {
        trimmed
      }

    return try {
      val tokens = tokenize(balanced)
      if (tokens.isEmpty()) return EvalResult.Error("")
      val expanded = insertImplicitMultiplication(tokens)
      val parser = Parser(expanded, angleUnit)
      val value = parser.parseExpression()
      if (!parser.isAtEnd()) {
        return EvalResult.Error("Syntax error")
      }
      if (value.isNaN()) return EvalResult.Error("Domain error")
      if (value.isInfinite()) return EvalResult.Error("Cannot divide by zero")
      EvalResult.Success(value, formatNumber(value))
    } catch (e: EvalException) {
      EvalResult.Error(e.message ?: "Error")
    } catch (_: Exception) {
      EvalResult.Error("Syntax error")
    }
  }

  fun formatNumber(value: Double): String {
    if (value.isNaN()) return "Domain error"
    if (value.isInfinite()) return "Overflow"
    val cleaned = if (abs(value) < 1e-13) 0.0 else value
    val absVal = abs(cleaned)
    if (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-7)) {
      val bd = BigDecimal.valueOf(cleaned).round(java.math.MathContext(10, RoundingMode.HALF_UP))
      return bd.toEngineeringString().let {
        BigDecimal.valueOf(cleaned)
          .round(java.math.MathContext(10, RoundingMode.HALF_UP))
          .stripTrailingZeros()
          .toString()
      }
    }
    val bd = BigDecimal.valueOf(cleaned).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
    val plain = bd.toPlainString()
    return if (plain == "-0") "0" else plain
  }

  private fun balanceParentheses(expr: String): String {
    var open = 0
    var close = 0
    for (ch in expr) {
      if (ch == '(') open++ else if (ch == ')') close++
    }
    if (open > close) {
      return expr + ")".repeat(open - close)
    }
    return expr
  }

  private class EvalException(message: String) : RuntimeException(message)

  private fun tokenize(input: String): List<Token> {
    val tokens = mutableListOf<Token>()
    var i = 0
    val n = input.length

    while (i < n) {
      val ch = input[i]
      when {
        ch.isWhitespace() -> i++
        ch.isDigit() || ch == '.' -> {
          val start = i
          var hasDot = ch == '.'
          i++
          while (i < n && (input[i].isDigit() || (input[i] == '.' && !hasDot))) {
            if (input[i] == '.') hasDot = true
            i++
          }
          // Scientific notation e.g. 1.5E-4 or 2E+3
          if (i < n && (input[i] == 'E' || input[i] == 'e')) {
            val expStart = i
            var j = i + 1
            if (j < n && (input[j] == '+' || input[j] == '-' || input[j] == '−')) {
              j++
            }
            if (j < n && input[j].isDigit()) {
              while (j < n && input[j].isDigit()) j++
              i = j
            } else {
              // Not scientific notation; could be constant 'e'
              i = expStart
            }
          }
          val numStr = input.substring(start, i).replace('−', '-')
          val num = numStr.toDoubleOrNull() ?: throw EvalException("Invalid number")
          tokens.add(Token.Number(num))
        }
        ch == 'π' -> {
          tokens.add(Token.Constant("π", PI))
          i++
        }
        ch == '√' -> {
          tokens.add(Token.Func("sqrt"))
          i++
        }
        ch == '∛' -> {
          tokens.add(Token.Func("cbrt"))
          i++
        }
        ch == '²' -> {
          tokens.add(Token.Square)
          i++
        }
        ch == '³' -> {
          tokens.add(Token.Cube)
          i++
        }
        ch == '(' -> {
          tokens.add(Token.LeftParen)
          i++
        }
        ch == ')' -> {
          tokens.add(Token.RightParen)
          i++
        }
        ch == '%' -> {
          tokens.add(Token.Percent)
          i++
        }
        ch == '!' -> {
          tokens.add(Token.Factorial)
          i++
        }
        ch == '+' -> {
          tokens.add(Token.Op('+'))
          i++
        }
        ch == '-' || ch == '−' -> {
          tokens.add(Token.Op('-'))
          i++
        }
        ch == '*' || ch == '×' -> {
          tokens.add(Token.Op('*'))
          i++
        }
        ch == '/' || ch == '÷' -> {
          tokens.add(Token.Op('/'))
          i++
        }
        ch == '^' -> {
          tokens.add(Token.Op('^'))
          i++
        }
        ch.isLetter() -> {
          val start = i
          while (i < n && (input[i].isLetter() || input[i].isDigit())) {
            i++
          }
          val word = input.substring(start, i)
          when (word.lowercase()) {
            "e" -> tokens.add(Token.Constant("e", Math.E))
            "pi" -> tokens.add(Token.Constant("π", PI))
            "mod" -> tokens.add(Token.Op('%'))
            "sin",
            "cos",
            "tan",
            "asin",
            "acos",
            "atan",
            "sinh",
            "cosh",
            "tanh",
            "ln",
            "log",
            "log2",
            "sqrt",
            "cbrt",
            "abs",
            "exp" -> tokens.add(Token.Func(word.lowercase()))
            else -> throw EvalException("Unknown token: $word")
          }
        }
        else -> throw EvalException("Unexpected character: $ch")
      }
    }
    return tokens
  }

  private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
    if (tokens.size <= 1) return tokens
    val result = mutableListOf<Token>()
    for (idx in tokens.indices) {
      val curr = tokens[idx]
      if (idx > 0) {
        val prev = tokens[idx - 1]
        val prevIsValue =
          prev is Token.Number ||
            prev is Token.Constant ||
            prev is Token.RightParen ||
            prev is Token.Percent ||
            prev is Token.Factorial ||
            prev is Token.Square ||
            prev is Token.Cube
        val currStartsValue =
          curr is Token.Number ||
            curr is Token.Constant ||
            curr is Token.Func ||
            curr is Token.LeftParen

        if (prevIsValue && currStartsValue) {
          result.add(Token.Op('*'))
        }
      }
      result.add(curr)
    }
    return result
  }

  private class Parser(private val tokens: List<Token>, private val angleUnit: AngleUnit) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= tokens.size

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun advance(): Token = tokens[pos++]

    fun parseExpression(): Double {
      var left = parseTerm()
      while (true) {
        val next = peek()
        if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
          advance()
          val right = parseTerm()
          left = if (next.symbol == '+') left + right else left - right
        } else {
          break
        }
      }
      return left
    }

    private fun parseTerm(): Double {
      var left = parsePower()
      while (true) {
        val next = peek()
        if (next is Token.Op && (next.symbol == '*' || next.symbol == '/' || next.symbol == '%')) {
          advance()
          val right = parsePower()
          left =
            when (next.symbol) {
              '*' -> left * right
              '/' -> {
                if (right == 0.0) throw EvalException("Cannot divide by zero")
                left / right
              }
              '%' -> {
                if (right == 0.0) throw EvalException("Cannot divide by zero")
                left % right
              }
              else -> left
            }
        } else {
          break
        }
      }
      return left
    }

    // Power is right-associative, and binds looser than unary prefix? Wait: in math -2^2 = -(2^2) = -4
    // Let's make unary bind looser than power for negative base unless parenthesized,
    // wait: standard calculators evaluate (-2)^2 = 4 and -2^2 = -4.
    private fun parsePower(): Double {
      val base = parseUnary()
      val next = peek()
      return if (next is Token.Op && next.symbol == '^') {
        advance()
        val exponent = parsePower()
        val res = base.pow(exponent)
        if (res.isNaN()) throw EvalException("Domain error")
        res
      } else {
        base
      }
    }

    private fun parseUnary(): Double {
      val next = peek()
      if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
        advance()
        val value = parseUnary()
        return if (next.symbol == '-') -value else value
      }
      return parsePostfix()
    }

    private fun parsePostfix(): Double {
      var value = parsePrimary()
      while (true) {
        when (peek()) {
          is Token.Percent -> {
            advance()
            value /= 100.0
          }
          is Token.Factorial -> {
            advance()
            value = factorial(value)
          }
          is Token.Square -> {
            advance()
            value *= value
          }
          is Token.Cube -> {
            advance()
            value = value * value * value
          }
          else -> break
        }
      }
      return value
    }

    private fun parsePrimary(): Double {
      val token = peek() ?: throw EvalException("Incomplete expression")
      return when (token) {
        is Token.Number -> {
          advance()
          token.value
        }
        is Token.Constant -> {
          advance()
          token.value
        }
        is Token.LeftParen -> {
          advance()
          val expr = parseExpression()
          if (peek() !is Token.RightParen) {
            throw EvalException("Mismatched parentheses")
          }
          advance()
          expr
        }
        is Token.Func -> {
          advance()
          val arg =
            if (peek() is Token.LeftParen) {
              advance()
              val inner = parseExpression()
              if (peek() !is Token.RightParen) {
                throw EvalException("Mismatched parentheses")
              }
              advance()
              inner
            } else {
              parseUnary()
            }
          applyFunction(token.name, arg)
        }
        else -> throw EvalException("Syntax error")
      }
    }

    private fun applyFunction(name: String, arg: Double): Double {
      return when (name) {
        "sin" -> {
          val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(arg) else arg
          val res = sin(rad)
          if (abs(res) < 1e-15) 0.0 else res
        }
        "cos" -> {
          val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(arg) else arg
          val res = cos(rad)
          if (abs(res) < 1e-15) 0.0 else res
        }
        "tan" -> {
          if (angleUnit == AngleUnit.DEG) {
            val mod = ((arg % 180.0) + 180.0) % 180.0
            if (abs(mod - 90.0) < 1e-12) throw EvalException("Undefined")
          }
          val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(arg) else arg
          val c = cos(rad)
          if (abs(c) < 1e-14) throw EvalException("Undefined")
          val res = tan(rad)
          if (abs(res) < 1e-15) 0.0 else res
        }
        "asin" -> {
          if (arg < -1.0 || arg > 1.0) throw EvalException("Domain error")
          val rad = asin(arg)
          if (angleUnit == AngleUnit.DEG) Math.toDegrees(rad) else rad
        }
        "acos" -> {
          if (arg < -1.0 || arg > 1.0) throw EvalException("Domain error")
          val rad = acos(arg)
          if (angleUnit == AngleUnit.DEG) Math.toDegrees(rad) else rad
        }
        "atan" -> {
          val rad = atan(arg)
          if (angleUnit == AngleUnit.DEG) Math.toDegrees(rad) else rad
        }
        "sinh" -> sinh(arg)
        "cosh" -> cosh(arg)
        "tanh" -> tanh(arg)
        "ln" -> {
          if (arg <= 0.0) throw EvalException("Domain error")
          ln(arg)
        }
        "log" -> {
          if (arg <= 0.0) throw EvalException("Domain error")
          log10(arg)
        }
        "log2" -> {
          if (arg <= 0.0) throw EvalException("Domain error")
          log2(arg)
        }
        "sqrt" -> {
          if (arg < 0.0) throw EvalException("Domain error")
          sqrt(arg)
        }
        "cbrt" -> cbrt(arg)
        "abs" -> abs(arg)
        "exp" -> exp(arg)
        else -> throw EvalException("Unknown function: $name")
      }
    }

    private fun factorial(x: Double): Double {
      if (x < 0.0 || x != kotlin.math.floor(x)) throw EvalException("Domain error")
      if (x > 170.0) throw EvalException("Overflow")
      var result = 1.0
      val n = x.toInt()
      for (i in 2..n) {
        result *= i
      }
      return result
    }
  }
}
