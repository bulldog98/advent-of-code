package utils.string

private operator fun List<String>.component6() = this[5]

private fun String.exactlyPositionsLit(vararg positions: Int) =
    indices.all {
        if (it in positions)
            this[it] == '*'
        else
            this[it] == ' '
    }

// G, I, O, P, S and Y from https://github.com/bsoyka/advent-of-code-ocr/blob/main/src/advent_of_code_ocr/characters.py
/**
 * assume 6 height and 4 wide
 */
private fun List<String>.extractCharacterFromSegment(): Char {
    assert(size == 6) { "segment must be 6 tall" }
    assert(listOf(3,4).any { length -> all { it.length == length }}) { "segment must be 3 or 4 wide" }
    val [firstLine, secondLine, thirdLine, fourthLine, fifthLine, lastLine] = this

    // only I is 3 wide
    if (firstLine.length == 3) {
        //<editor-fold desc="check if it is a I">
        if (firstLine.exactlyPositionsLit(0, 1, 2) &&
            secondLine.exactlyPositionsLit(1) &&
            thirdLine == secondLine &&
            fourthLine == secondLine &&
            fifthLine == secondLine &&
            lastLine == firstLine) {
            return 'I'
        }
        //</editor-fold>
        return '?'
    }

    when {
        // last row is lit -> E, L, Z
        lastLine.exactlyPositionsLit(0, 1, 2, 3) -> {
            //<editor-fold desc="check if it is a E">
            if (firstLine == lastLine &&
                secondLine.exactlyPositionsLit(0) &&
                thirdLine.exactlyPositionsLit(0, 1, 2) &&
                secondLine == fourthLine &&
                secondLine == fifthLine) {
                return 'E'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a L">
            if (firstLine.exactlyPositionsLit(0) &&
                secondLine == firstLine &&
                thirdLine == firstLine &&
                fourthLine == firstLine &&
                fifthLine == firstLine) {
                return 'L'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a Z">
            if (firstLine.exactlyPositionsLit(0, 1, 2, 3) &&
                secondLine.exactlyPositionsLit(3) &&
                thirdLine.exactlyPositionsLit(2) &&
                fourthLine.exactlyPositionsLit(1) &&
                fifthLine.exactlyPositionsLit(0)) {
                return 'Z'
            }
            //</editor-fold>
        }
        // last row nearly lit -> B, S
        lastLine.exactlyPositionsLit(0, 1, 2) -> {
            //<editor-fold desc="check if it is a B">
            if (firstLine == lastLine &&
                secondLine.exactlyPositionsLit(0, 3) &&
                thirdLine.exactlyPositionsLit(0, 1, 2) &&
                fourthLine == secondLine &&
                fifthLine == secondLine) {
                return 'B'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a S">
            if (firstLine.exactlyPositionsLit(1, 2, 3) &&
                secondLine.exactlyPositionsLit(0) &&
                thirdLine == secondLine &&
                fourthLine.exactlyPositionsLit(1, 2) &&
                fifthLine.exactlyPositionsLit(3)) {
                return 'S'
            }
            //</editor-fold>
        }
        // last row outer part lit -> A, H, K, R
        lastLine.exactlyPositionsLit(0, 3) -> {
            //<editor-fold desc="check if it is a A">
            if (firstLine.exactlyPositionsLit(1, 2) &&
                secondLine == lastLine &&
                thirdLine == lastLine &&
                fourthLine.exactlyPositionsLit(0, 1, 2, 3) &&
                fifthLine == lastLine) {
                return 'A'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a H">
            if (firstLine.exactlyPositionsLit(0, 3) &&
                secondLine.exactlyPositionsLit(0, 3) &&
                thirdLine.exactlyPositionsLit(0, 1, 2, 3) &&
                fourthLine.exactlyPositionsLit(0, 3) &&
                fifthLine.exactlyPositionsLit(0, 3)) {
                return 'H'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a K">
            if (firstLine == lastLine &&
                secondLine.exactlyPositionsLit(0, 2) &&
                thirdLine.exactlyPositionsLit(0, 1) &&
                fourthLine == secondLine &&
                fifthLine == secondLine) {
                return 'K'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a R">
            if (firstLine.exactlyPositionsLit(0, 1, 2) &&
                secondLine == lastLine &&
                thirdLine == lastLine &&
                fourthLine == firstLine &&
                fifthLine.exactlyPositionsLit(0, 2)) {
                return 'R'
            }
            //</editor-fold>
        }
        // last row middle lit -> C, J, U, O
        lastLine.exactlyPositionsLit(1, 2) -> {
            //<editor-fold desc="check if it is a C">
            if (firstLine == lastLine &&
                secondLine.exactlyPositionsLit(0, 3) &&
                thirdLine.exactlyPositionsLit(0) &&
                fourthLine == thirdLine &&
                fifthLine == secondLine) {
                return 'C'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a J">
            if (firstLine.exactlyPositionsLit(2, 3) &&
                secondLine.exactlyPositionsLit(3) &&
                thirdLine == secondLine &&
                fourthLine == secondLine &&
                fifthLine.exactlyPositionsLit(0, 3)) {
                return 'J'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a U">
            if (firstLine.exactlyPositionsLit(0, 3) &&
                secondLine == firstLine &&
                thirdLine == firstLine &&
                fourthLine == firstLine &&
                fifthLine == firstLine) {
                return 'U'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a O">
            if (firstLine == last() &&
                secondLine.exactlyPositionsLit(0, 3) &&
                thirdLine == secondLine &&
                fourthLine == secondLine &&
                fifthLine == secondLine) {
                return 'O'
            }
            //</editor-fold>
        }
        // last row only first pixel lit -> F, P
        lastLine.exactlyPositionsLit(0) -> {
            //<editor-fold desc="check if it is a F">
            if (firstLine.exactlyPositionsLit(0, 1, 2, 3) &&
                secondLine == lastLine &&
                thirdLine.exactlyPositionsLit(0, 1, 2) &&
                fourthLine == lastLine &&
                fifthLine == lastLine) {
                return 'F'
            }
            //</editor-fold>
            //<editor-fold desc="check if it is a P">
            if (firstLine.exactlyPositionsLit(0, 1, 2) &&
                secondLine.exactlyPositionsLit(0, 3) &&
                thirdLine == secondLine &&
                fourthLine == firstLine &&
                fifthLine == lastLine) {
                return 'P'
            }
            //</editor-fold>
        }
        // last row only first pixel unlit -> G
        lastLine.exactlyPositionsLit(1, 2, 3) -> {
            //<editor-fold desc="check if it is a G">
            if (firstLine.exactlyPositionsLit(1, 2) &&
                secondLine.exactlyPositionsLit(0, 3) &&
                thirdLine.exactlyPositionsLit(0) &&
                fourthLine.exactlyPositionsLit(0, 2, 3) &&
                fifthLine == secondLine) {
                return 'G'
            }
            //</editor-fold>
        }
        // last row only second last pixel lit -> Y
        lastLine.exactlyPositionsLit(2) -> {
            //<editor-fold desc="check if it is a Y">
            if (firstLine.exactlyPositionsLit(0) &&
                secondLine == firstLine &&
                thirdLine.exactlyPositionsLit(1, 3) &&
                fourthLine == lastLine &&
                fifthLine == lastLine) {
                return 'Y'
            }
            //</editor-fold>
        }
    }
    return '?'
}

/**
 * this segment display extraction expects lit pixels as '*' and unlit pixels as ' '
 */
fun String.extractTextFromSegmentDisplay(): String {
    require(lines().isNotEmpty()) { "At least one line is required" }
    require(lines().all { line -> line.all { it == '*' || it == ' ' } }) { "Only '*' and ' ' '\\n' accepted" }
    require(lines().size == 6) { "All segment displays are 6 pixels tall" }

    val width = lines().maxOf { it.length }
    val rows = lines().map { it.padEnd(width) }

    // Find columns containing at least one lit pixel.
    val litColumns = (0 until width).filter { col ->
        rows.any { it[col] == '*' }
    }

    if (litColumns.isEmpty()) return ""

    // Group consecutive lit columns into glyphs.
    val groups = mutableListOf<IntRange>()
    var start = litColumns.first()
    var previous = start

    for (col in litColumns.drop(1)) {
        if (col > previous + 1) {
            groups += start..previous
            start = col
        }
        previous = col
    }
    groups += start..previous

    require(groups.all {
        val size = it.sumOf { 1 }
        size == 4 || size == 3
    }) { "All segment characters are 3 or 4 pixels wide" }

    return groups.joinToString("") { range ->
        val glyph = rows.map { row ->
            range.map { col -> row[col] }.joinToString("")
        }
        "${glyph.extractCharacterFromSegment()}"
    }
}