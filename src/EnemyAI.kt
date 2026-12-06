import kotlin.random.Random

class RandomAI : Shooter {
    private val fired = mutableSetOf<Cell>()

    override fun chooseShot(): Cell? {
        val available = (0 until FIELD_SIZE).flatMap { r ->
            (0 until FIELD_SIZE).map { c -> Cell(r, c) }
        }.filter { it !in fired }
        return available.randomOrNull(Random)
    }

    override fun onShotResult(cell: Cell, result: ShotResult) {
        if (result == ShotResult.Miss || result == ShotResult.Hit || result is ShotResult.Sunk) {
            fired.add(cell)
        }
    }

    fun reset() {
        fired.clear()
    }
}
class SmartAI : Shooter {
    private val fired = mutableSetOf<Cell>()
    private val forbidden = mutableSetOf<Cell>()
    private val wounded = mutableListOf<Cell>()

    override fun chooseShot(): Cell? {
        val candidates = allCells().filter { it !in fired && it !in forbidden }
        if (candidates.isEmpty()) return null
        if (wounded.isNotEmpty()) {
            val hunt = huntCandidates().filter { it in candidates }
            if (hunt.isNotEmpty()) return hunt.first()
        }
        // Шахматный поиск: корабли длиной >= 2 пересекают обе чётности.
        val checkerboard = candidates.filter { (it.row + it.col) % 2 == 0 }
        return (checkerboard.ifEmpty { candidates }).random(Random)
    }

    private fun huntCandidates(): List<Cell> {
        if (wounded.size == 1) {
            val first = wounded.first()
            return Direction.entries.map { Cell(first.row + it.dr, first.col + it.dc) }
        }
        val sameRow = wounded.all { it.row == wounded.first().row }
        val sameCol = wounded.all { it.col == wounded.first().col }
        return when {
            sameRow -> {
                val row = wounded.first().row
                listOf(Cell(row, wounded.maxOf { it.col } + 1),
                    Cell(row, wounded.minOf { it.col } - 1))
            }

            sameCol -> {
                val col = wounded.first().col
                listOf(Cell(wounded.maxOf { it.row } + 1, col),
                    Cell(wounded.minOf { it.row } - 1, col))
            }

            else -> emptyList()
        }
    }

    override fun onShotResult(cell: Cell, result: ShotResult) {
        when (result) {
            ShotResult.Miss -> fired.add(cell)
            ShotResult.Hit -> {
                fired.add(cell)
                wounded.add(cell)
                // Диагонали раненой палубы не могут содержать другой корабль.
                neighborsIncludingDiagonals(cell)
                    .filter { it.row != cell.row && it.col != cell.col }
                    .forEach { forbidden.add(it) }
            }
            is ShotResult.Sunk -> {
                fired.add(cell)
                // Все клетки вокруг потопленного корабля заведомо пусты.
                result.cells.flatMap(::neighborsIncludingDiagonals)
                    .filter { it.isInside() }
                    .forEach { forbidden.add(it) }
                wounded.removeAll(result.cells.toSet())
            }
            ShotResult.AlreadyShot, ShotResult.OutOfBounds -> Unit
        }
    }


    fun isForbidden(cell: Cell): Boolean = cell in forbidden
    fun reset() {
        fired.clear(); forbidden.clear(); wounded.clear()
    }

    private fun allCells(): List<Cell> = (0 until FIELD_SIZE).flatMap { r ->
        (0 until FIELD_SIZE).map { c -> Cell(r, c) }
    }
}
