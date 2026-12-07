package com.aistudy.aistudy.util

object MathUtils {

    /**
     * Formats mathematical expressions into clean, standard mathematical representation.
     * Fixes Gemini spacing artifacts, replaces caret exponents with superscripts,
     * formats subscripts, LaTeX symbols, fractions, square roots, etc.
     */
    fun formatMath(text: String?): String {
        if (text.isNullOrEmpty()) return ""

        var result = text

        // 1. Remove LaTeX math delimiters ($...$ and \[...\])
        result = result.replace(Regex("""\\\((.*?)\\\)"""), "$1")
        result = result.replace(Regex("""\\\[(.*?)]"""), "$1")
        result = result.replace(Regex("""\$+([^$]+)\$+"""), "$1")

        // 2. Fix spaced-out derivative / function notation:
        // e.g. "f ' ( x )" -> "f'(x)", "f ' ' ( x )" -> "f''(x)"
        result = result.replace(Regex("""(\b[a-zA-Z])\s*'\s*'\s*\(\s*([a-zA-Z0-9]+)\s*\)"""), "$1''($2)")
        result = result.replace(Regex("""(\b[a-zA-Z])\s*'\s*\(\s*([a-zA-Z0-9]+)\s*\)"""), "$1'($2)")

        // Fix spaces around function calls: e.g. "f ( x )" -> "f(x)"
        result = result.replace(Regex("""(\b[a-zA-Z]{1,5})\s+\(\s*"""), "$1(")

        // 3. Fix spaces around caret exponents before converting to superscripts: e.g. " ^ 2" -> "^2"
        result = result.replace(Regex("""\s*\^\s*"""), "^")

        // 4. Convert caret exponents to unicode superscripts
        result = result.replace("^0", "⁰")
            .replace("^1", "¹")
            .replace("^2", "²")
            .replace("^3", "³")
            .replace("^4", "⁴")
            .replace("^5", "⁵")
            .replace("^6", "⁶")
            .replace("^7", "⁷")
            .replace("^8", "⁸")
            .replace("^9", "⁹")
            .replace("^-1", "⁻¹")
            .replace("^-2", "⁻²")
            .replace("^-3", "⁻³")
            .replace("^n", "ⁿ")
            .replace("^x", "ˣ")
            .replace("^a", "ᵃ")
            .replace("^b", "ᵇ")
            .replace("^+", "⁺")
            .replace("^-", "⁻")

        // Convert ^{digits} or ^{n}
        result = result.replace(Regex("""\^\{([0-9nxa-b+\-]+)\}""")) { match ->
            toSuperscript(match.groupValues[1])
        }

        // Remove any remaining leading spaces right before superscripts: e.g. ") ²" -> ")²"
        result = result.replace(Regex("""\s+([²³⁴⁵⁶⁷⁸⁹⁰ⁿˣᵃᵇ⁺⁻])"""), "$1")

        // 5. Fix spaces inside parentheses and adjacent factor parentheses:
        // e.g. "( x - 1 )" -> "(x - 1)", "(x - 1) (x - 2)^2 (x - 3)" -> "(x - 1)(x - 2)²(x - 3)"
        result = result.replace(Regex("""\(\s+"""), "(")
        result = result.replace(Regex("""\s+\)"""), ")")
        result = result.replace(Regex("""([)²³⁴⁵⁶⁷⁸⁹⁰ⁿˣᵃᵇ⁺⁻])\s+\("""), "$1(")

        // 6. Convert subscripts (_0, _1, etc. or _{0})
        result = result.replace("_0", "₀")
            .replace("_1", "₁")
            .replace("_2", "₂")
            .replace("_3", "₃")
            .replace("_4", "₄")
            .replace("_5", "₅")
            .replace("_6", "₆")
            .replace("_7", "₇")
            .replace("_8", "₈")
            .replace("_9", "₉")
            .replace("_n", "ₙ")
            .replace("_x", "ₓ")
            .replace("_i", "ᵢ")
            .replace("_j", "ⱼ")
            .replace("_k", "ₖ")

        result = result.replace(Regex("""_\{([0-9nxijk])\}""")) { match ->
            toSubscript(match.groupValues[1])
        }

        // Remove spaces before subscripts: e.g. "a ₁" -> "a₁"
        result = result.replace(Regex("""\s+([₀₁₂₃₄₅₆₇₈₉ₙₓᵢⱼₖ])"""), "$1")

        // 7. LaTeX symbol & operator replacements
        result = result.replace(Regex("""\\sqrt\{([^}]+)\}"""), "√($1)")
        result = result.replace(Regex("""sqrt\(([^)]+)\)"""), "√($1)")

        result = result.replace(Regex("""\\frac\{([^}]+)\}\{([^}]+)\}"""), "($1)/($2)")

        result = result.replace("\\cdot", "·")
            .replace("\\times", "×")
            .replace("\\div", "÷")
            .replace("\\pm", "±")
            .replace("\\le", "≤")
            .replace("\\leq", "≤")
            .replace("\\ge", "≥")
            .replace("\\geq", "≥")
            .replace("\\neq", "≠")
            .replace("\\to", "→")
            .replace("\\implies", "⇒")
            .replace("\\pi", "π")
            .replace("\\theta", "θ")
            .replace("\\alpha", "α")
            .replace("\\beta", "β")
            .replace("\\gamma", "γ")
            .replace("\\delta", "δ")
            .replace("\\lambda", "λ")
            .replace("\\sigma", "σ")
            .replace("\\infty", "∞")
            .replace("\\int", "∫")
            .replace("\\sum", "∑")

        // Non-backslashed symbol cleanup if standalone
        result = result.replace("<=", "≤")
            .replace(">=", "≥")
            .replace("!=", "≠")
            .replace("+-", "±")
            .replace("->", "→")
            .replace("=>", "⇒")

        // 8. Clean up multiple spaces
        result = result.replace(Regex("""[ \t]{2,}"""), " ")

        return result
    }

    private fun toSuperscript(str: String): String {
        val sb = StringBuilder()
        for (ch in str) {
            val sup = when (ch) {
                '0' -> '⁰'
                '1' -> '¹'
                '2' -> '²'
                '3' -> '³'
                '4' -> '⁴'
                '5' -> '⁵'
                '6' -> '⁶'
                '7' -> '⁷'
                '8' -> '⁸'
                '9' -> '⁹'
                'n' -> 'ⁿ'
                'x' -> 'ˣ'
                'a' -> 'ᵃ'
                'b' -> 'ᵇ'
                '+' -> '⁺'
                '-' -> '⁻'
                else -> ch
            }
            sb.append(sup)
        }
        return sb.toString()
    }

    private fun toSubscript(str: String): String {
        val sb = StringBuilder()
        for (ch in str) {
            val sub = when (ch) {
                '0' -> '₀'
                '1' -> '₁'
                '2' -> '₂'
                '3' -> '₃'
                '4' -> '₄'
                '5' -> '₅'
                '6' -> '₆'
                '7' -> '₇'
                '8' -> '₈'
                '9' -> '₉'
                'n' -> 'ₙ'
                'x' -> 'ₓ'
                'i' -> 'ᵢ'
                'j' -> 'ⱼ'
                'k' -> 'ₖ'
                else -> ch
            }
            sb.append(sub)
        }
        return sb.toString()
    }
}
