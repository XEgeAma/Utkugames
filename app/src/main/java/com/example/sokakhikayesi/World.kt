package com.example.sokakhikayesi

import kotlin.math.floor

/** Bir inceleme noktası: oyuncu yakına gelince "İNCELE" butonu çıkar ve bir sahne açılır. */
data class Hotspot(val label: String, val x: Float, val y: Float, val scene: String)

/**
 * Serbest dolaşılabilen harita.
 * B = bina (geçilmez), R = yol, S = kaldırım, G = çim/park (palmiyeli, geçilebilir).
 */
object World {
    private val rows = arrayOf(
        "BBBBBBBBBBBBBB",
        "BSSSSSRRSSSSSB",
        "BSBBBSRRSBBBSB",
        "BSBBBSRRSBBBSB",
        "BSSSSSRRSSSSSB",
        "BRRRRRRRRRRRRB",
        "BRRRRRRRRRRRRB",
        "BSSSSSRRSSSSSB",
        "BSGGGSRRSGGGSB",
        "BSGGGSRRSGGGSB",
        "BSSSSSRRSSSSSB",
        "BRRRRRRRRRRRRB",
        "BRRRRRRRRRRRRB",
        "BSSSSSRRSSSSSB",
        "BSBBBSRRSBBBSB",
        "BSBBBSRRSBBBSB",
        "BSSSSSRRSSSSSB",
        "BBBBBBBBBBBBBB"
    )

    val width: Int = rows[0].length
    val height: Int = rows.size

    /** Oyuncunun ilk konumu (tile koordinatı). */
    const val START_X = 6.5f
    const val START_Y = 5.5f

    val hotspots: List<Hotspot> = listOf(
        Hotspot("Siyah araba", 2.5f, 5.5f, "yola_cik"),
        Hotspot("Kafe", 3.5f, 8.5f, "dolas"),
        Hotspot("Zarflı adam", 9.5f, 12.5f, "yuruyus")
    )

    fun tileAt(x: Int, y: Int): Char =
        if (x < 0 || y < 0 || x >= width || y >= height) 'B' else rows[y][x]

    fun isSolid(x: Float, y: Float): Boolean =
        tileAt(floor(x).toInt(), floor(y).toInt()) == 'B'
}
