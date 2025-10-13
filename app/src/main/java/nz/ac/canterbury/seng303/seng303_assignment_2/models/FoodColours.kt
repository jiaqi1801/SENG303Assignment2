package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.compose.ui.graphics.Color

class FoodColours() {
    companion object {
        val PINK = Color(0xFFFF73D6)
        val RED = Color(0xFFFF0000)
        val ORANGE = Color(0xFFFFA500)
        val YELLOW = Color(0xFFFFFF00)
        val GREEN = Color(0xFF00FF00)
        val CYAN = Color(0xFF00FFFF)
        val BLUE = Color(0xFF0000FF)
        val PURPLE = Color(0xFF800080)
        val MAGENTA = Color(0xFFFF00FF)
        val LIME = Color(0xFFBFFF00)
        val TURQUOISE = Color(0xFF40E0D0)
        val CORAL = Color(0xFFFF7F50)
        val GOLD = Color(0xFFFFD700)
        val SALMON = Color(0xFFFA8072)
        val VIOLET = Color(0xFF8F00FF)
        val INDIGO = Color(0xFF4B0082)
        val TEAL = Color(0xFF008080)
        val OLIVE = Color(0xFF808000)

        fun getColourOptions(): List<Color> {
            return listOf(
                PINK,
                RED,
                ORANGE,
                YELLOW,
                GREEN,
                CYAN,
                BLUE,
                PURPLE,
                MAGENTA,
                LIME,
                TURQUOISE,
                CORAL,
                GOLD,
                SALMON,
                VIOLET,
                INDIGO,
                TEAL,
                OLIVE
            )
        }
    }
}
