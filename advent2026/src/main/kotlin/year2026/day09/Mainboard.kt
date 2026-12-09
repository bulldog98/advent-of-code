package year2026.day09

import Point2D
import Point2D.Companion.DOWN
import Point2D.Companion.LEFT
import Point2D.Companion.RIGHT
import Point2D.Companion.UP
import year2026.day09.ConnectionPossible.*

private class DeductionContext(
    var up: ConnectionPossible,
    var down: ConnectionPossible,
    var left: ConnectionPossible,
    var right: ConnectionPossible,
    private val mainboard: Mainboard,
    val currentPoint: Point2D,
) {
    operator fun get(p: Point2D) = mainboard[p]
    operator fun set(p: Point2D, value: Char) {
        mainboard[p] = value
    }
    val numberTraces = mainboard.circuitBord.sumOf {
        it.count { c -> c != '#' }
    }

    fun wouldFormIncompleteLoop(point: Point2D, deltaX: Long, deltaY: Long, deltaX2: Long, deltaY2: Long): Boolean {
        val r = point.y
        val c = point.x
        var dr = deltaX
        var dc = deltaY
        var currentR = r + dr
        var currentC = c + dc
        var numberCells = 2 // (r, c) and (r + dr, c + dc)
        while (true) {
            if (currentR == r + deltaX2 && currentC == c + deltaY2) break
            val cell = mainboard.circuitBord[currentR.toInt()][currentC.toInt()]
            if (cell == '.') break
            numberCells++
            if (cell in "|LJ" && dr != 1L) {
                dr = -1L
                dc = 0
                currentR += dr
                currentC += dc
                continue
            }
            if (cell in "|F7" && dr != -1L) {
                dr = 1
                dc = 0
                currentR += dr
                currentC += dc
                continue
            }
            if (cell in "-7J" && dc != 1L) {
                dr = 0
                dc = -1
                currentR += dr
                currentC += dc
                continue
            }
            if (cell in "-FL" && dc != -1L) {
                dr = 0
                dc = 1
                currentR += dr
                currentC += dc
                continue
            }
        }
        return currentR == r + deltaX2 && currentC == c + deltaY2 && numberCells < numberTraces
    }
}

private fun DeductionContext.simpleDeduction() {
    // simple deductions
    if (up + down == "YY" || left + right == "NN") {
        this[currentPoint] = '|'
    }
    if (left + right == "YY" || up + down == "NN") {
        this[currentPoint] = '-'
    }
    if (right + down == "YY" || up + left == "NN") {
        this[currentPoint] = 'F'
    }
    if (left + down == "YY" || up + right == "NN") {
        this[currentPoint] = '7'
    }
    if (right + up == "YY" || down + left == "NN") {
        this[currentPoint] = 'L'
    }
    if (left + up == "YY" || down + right == "NN") {
        this[currentPoint] = 'J'
    }
}

private fun DeductionContext.fullDeduction() {
    // avoid creating incomplete loops
    if (up == YES) {
        if (wouldFormIncompleteLoop(currentPoint, -1, 0, 0, -1)) {
            left = NO
        }
        if (wouldFormIncompleteLoop(currentPoint, -1, 0, 0, 1)) {
            right = NO
        }
        if (wouldFormIncompleteLoop(currentPoint, -1, 0, 1, 0)) {
            down = NO
        }
    }
    if (down == YES) {
        if (wouldFormIncompleteLoop(currentPoint, 1, 0, 0, -1)) {
            left = NO
        }
        if (wouldFormIncompleteLoop(currentPoint, 1, 0, 0, 1)) {
            right = NO
        }
        if (wouldFormIncompleteLoop(currentPoint, 1, 0, -1, 0)) {
            up = NO
        }
    }
    if (left == YES) {
        if (wouldFormIncompleteLoop(currentPoint, 0, -1, -1, 0))
            up = NO
        if (wouldFormIncompleteLoop(currentPoint, 0, -1, 1, 0))
            down = NO
        if (wouldFormIncompleteLoop(currentPoint, 0, -1, 0, 1))
            right = NO
    }
    if (right == YES) {
        if (wouldFormIncompleteLoop(currentPoint, 0, 1, -1, 0)) {
            up = NO
        }
        if (wouldFormIncompleteLoop(currentPoint, 0, 1, 1, 0)) {
            down = NO
        }
        if (wouldFormIncompleteLoop(currentPoint, 0, 1, 0, -1)) {
            left = NO
        }
    }
    simpleDeduction()
}

data class Mainboard(
    val circuitBord: MutableList<String>
) {
    private val Char.basePrintTime: Long
        get() = when (this) {
            '|' -> 2
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> 0
        }
    operator fun get(point: Point2D) = circuitBord[point.y.toInt()][point.x.toInt()]
    operator fun set(point: Point2D, value: Char) {
        val originalRow = circuitBord[point.y.toInt()]
        val newColumnPrefix  = originalRow.substring(0..<point.x.toInt()) + value
        circuitBord[point.y.toInt()] = newColumnPrefix + originalRow.substring((point.x.toInt() + 1)..maxX.toInt())
    }
    private val maxY = circuitBord.size - 1L
    private val maxX = circuitBord[0].length - 1L

    private fun upwardsConnectionPossibleFor(point: Point2D): ConnectionPossible = when {
        point.y == 0L -> NO
        this[point + UP] in "#-LJ" -> NO
        this[point + UP] in "|F7" -> YES
        else -> MAYBE
    }

    private fun downwardsConnectionPossibleFor(point: Point2D): ConnectionPossible = when {
        point.y == maxY -> NO
        this[point + DOWN] in "#-F7" -> NO
        this[point + DOWN] in "|LJ" -> YES
        else -> MAYBE
    }

    private fun leftConnectionPossibleFor(point: Point2D): ConnectionPossible = when {
        point.x == 0L -> NO
        this[point + LEFT] in "#|7J" -> NO
        this[point + LEFT] in "-FL" -> YES
        else -> MAYBE
    }

    private fun rightConnectionPossibleFor(point: Point2D): ConnectionPossible = when {
        point.x == maxX -> NO
        this[point + RIGHT] in "#|FL" -> NO
        this[point + RIGHT] in "-7J" -> YES
        else -> MAYBE
    }

    fun deduce() {
        var stillStepsToDeduce = true
        while (stillStepsToDeduce) {
            stillStepsToDeduce = false
            for (x in 0..maxX) {
                for (y in 0..maxY) {
                    val currentPoint = Point2D(x, y)
                    if (this[currentPoint] == '.') {
                        with (DeductionContext(
                            upwardsConnectionPossibleFor(currentPoint),
                            downwardsConnectionPossibleFor(currentPoint),
                            leftConnectionPossibleFor(currentPoint),
                            rightConnectionPossibleFor(currentPoint),
                            this,
                            currentPoint,
                        )) {
                            fullDeduction()
                        }
                        if (this[currentPoint] != '.') {
                            stillStepsToDeduce = true
                        }
                    }
                }
            }
        }
    }

    fun cost() = (0..maxY).sumOf { y ->
        (0..maxX).sumOf {
            circuitBord[y.toInt()][it.toInt()].basePrintTime * (1 + y + 1000 * it)
        }
    }
}