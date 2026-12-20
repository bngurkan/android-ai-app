package com.example.data.seed

data class JuzInfo(
    val number: Int,
    val startSurahNumber: Int,
    val startSurahNameTr: String,
    val startAyah: Int,
    val startPage: Int,
    val endPage: Int
)

object QuranJuzSeed {
    // Canonical 30 Juz boundaries aligned with the standard 604-page Madinah Mushaf
    val all30Juz: List<JuzInfo> = listOf(
        JuzInfo(1, 1, "Fâtiha", 1, 1, 21),
        JuzInfo(2, 2, "Bakara", 142, 22, 41),
        JuzInfo(3, 2, "Bakara", 253, 42, 61),
        JuzInfo(4, 3, "Âl-i İmrân", 93, 62, 81),
        JuzInfo(5, 4, "Nisâ", 24, 82, 101),
        JuzInfo(6, 4, "Nisâ", 148, 102, 120),
        JuzInfo(7, 5, "Mâide", 82, 121, 141),
        JuzInfo(8, 6, "En'âm", 111, 142, 161),
        JuzInfo(9, 7, "A'râf", 88, 162, 181),
        JuzInfo(10, 8, "Enfâl", 41, 182, 200),
        JuzInfo(11, 9, "Tevbe", 93, 201, 221),
        JuzInfo(12, 11, "Hûd", 6, 222, 241),
        JuzInfo(13, 12, "Yûsuf", 53, 242, 261),
        JuzInfo(14, 15, "Hicr", 1, 262, 281),
        JuzInfo(15, 17, "İsrâ", 1, 282, 301),
        JuzInfo(16, 18, "Kehf", 75, 302, 321),
        JuzInfo(17, 21, "Enbiyâ", 1, 322, 341),
        JuzInfo(18, 23, "Mü'minûn", 1, 342, 361),
        JuzInfo(19, 25, "Furkân", 21, 362, 381),
        JuzInfo(20, 27, "Neml", 56, 382, 401),
        JuzInfo(21, 29, "Ankebût", 46, 402, 421),
        JuzInfo(22, 33, "Ahzâb", 31, 422, 441),
        JuzInfo(23, 36, "Yâsîn", 28, 442, 461),
        JuzInfo(24, 39, "Zümer", 32, 462, 481),
        JuzInfo(25, 41, "Fussilet", 47, 482, 501),
        JuzInfo(26, 46, "Ahkâf", 1, 502, 521),
        JuzInfo(27, 51, "Zâriyât", 31, 522, 541),
        JuzInfo(28, 58, "Mücâdele", 1, 542, 561),
        JuzInfo(29, 67, "Mülk", 1, 562, 581),
        JuzInfo(30, 78, "Nebe'", 1, 582, 604)
    )

    fun getJuz(number: Int): JuzInfo? = all30Juz.firstOrNull { it.number == number }
}
