package year2026.day07

import Point2D
import adventday.InputRepresentation
import io.ksmt.KContext
import io.ksmt.expr.KExpr
import io.ksmt.expr.KInt32NumExpr
import io.ksmt.expr.KRealNumExpr
import io.ksmt.solver.KSolverStatus
import io.ksmt.solver.z3.KZ3Solver
import io.ksmt.sort.KArithSort
import io.ksmt.sort.KRealSort
import io.ksmt.utils.mkConst
import kotlin.time.Duration.Companion.seconds

class InstructionSolver(private val instructions: List<Instruction>) {
    constructor(input: InputRepresentation) : this(input.lines.map(Instruction::parse))

    private fun variablesNeededFor(location: String): Set<String> = generateSequence(setOf(location)) {
        val next = it + instructions.filter { i -> i.location in it || it.any { l -> l in i.dependentOn } }
            .flatMap { i -> i.dependentOn + i.location }
        next.toSet()
    }.zipWithNext().first { (a, b) -> a == b }
        .first

    fun positionOf(location: String): Point2D = with (KContext()) {
        operator fun <T: KArithSort> KExpr<T>.times(other: KExpr<T>): KExpr<T> = mkArithMul(this, other)
        operator fun <T: KArithSort> KExpr<T>.plus(other: KExpr<T>): KExpr<T> = mkArithAdd(this, other)
        operator fun KExpr<KRealSort>.times(other: Long): KExpr<KRealSort> = times(mkRealNum(other, 1))
        operator fun KExpr<KRealSort>.plus(other: Long): KExpr<KRealSort> = plus(mkRealNum(other, 1))
        fun Long.toReal() = mkRealNum(this, 1)

        val neededVariables = variablesNeededFor(location)
        val neededInstructions = instructions.filter { i -> i.location in neededVariables && i.dependentOn.all { it in neededVariables } }
        val locations = neededVariables.groupByTo(mutableMapOf(), { it }) {
            val xVar = realSort.mkConst($$"$$it$x")
            val yVar = realSort.mkConst($$"$$it$y")
            xVar to yVar
        }.mapValues { it.value.first() }
        fun xVariableForLocation(location: String) = locations[location]?.first ?: error("Unknown location: $location")
        fun yVariableForLocation(location: String) = locations[location]?.second ?: error("Unknown location: $location")

        fun KZ3Solver.addConstrainFor(instruction: Instruction)  {
            val xVar = xVariableForLocation(instruction.location)
            val yVar = yVariableForLocation(instruction.location)
            return when (instruction) {
                is Instruction.Exactly -> {
                    assert(xVar eq instruction.position.x.toReal())
                    assert(yVar eq instruction.position.y.toReal())
                }
                is Instruction.OffsetFrom -> {
                    val (xFrom, yFrom) = locations[instruction.fromLocation] ?: error("Unknown instruction: $instruction")
                    assert(xVar eq xFrom + instruction.offset.x)
                    assert(yVar eq yFrom + instruction.offset.y)
                }
                is Instruction.Between -> {
                    val (leftX, leftY) = locations[instruction.left] ?: error("Unknown instruction: $instruction")
                    val (rightX, rightY) = locations[instruction.right] ?: error("Unknown instruction: $instruction")
                    assert(xVar * 2 eq leftX + rightX)
                    assert(yVar * 2 eq leftY + rightY)
                }
            }
        }
        KZ3Solver(this).use { solver ->
            neededInstructions.forEach { instruction ->
                solver.addConstrainFor(instruction)
            }
            val (xVar, yVar) = locations[location] ?: error("Unknown")
            solver.check(timeout = 15.seconds).let {
                require(it == KSolverStatus.SAT) { "$it" }
            }
            val xReal = (solver.model().eval(xVar) as KRealNumExpr)
            val yReal = (solver.model().eval(yVar) as KRealNumExpr)
            val xTop = (solver.model().eval(xReal.numerator) as KInt32NumExpr).value
            val xBottom = (solver.model().eval(xReal.denominator) as KInt32NumExpr).value
            val yTop = (solver.model().eval(yReal.numerator) as KInt32NumExpr).value
            val yBottom = (solver.model().eval(yReal.denominator) as KInt32NumExpr).value
            assert(xBottom == 1 && yBottom == 1) { "Did not get whole number" }
            Point2D(xTop, yTop)
        }
    }
}