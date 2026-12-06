class Player(val name: String) {
    private val board = Array(FIELD_SIZE) { Array(FIELD_SIZE) { CellState.EMPTY } }
    private val ships = mutableListOf<List<Cell>>()
    private var shotCount = 0
    private var hitCount = 0

    val shots: Int get() = shotCount
    val hits: Int get() = hitCount
    fun accuracy(): Double = if (shots == 0) 0.0 else hits * 100.0 / shots
    fun status(): String = "$name: выстрелов $shots, попаданий $hits, точность ${"%.1f".format(accuracy())}%"

    fun stateAt(cell: Cell): CellState = board[cell.row][cell.col]
    fun canShootAt(cell: Cell): Boolean = cell.isInside() &&
            stateAt(cell) !in setOf(CellState.HIT, CellState.MISS, CellState.SUNK)

    fun reset() {
        ships.clear()
        shotCount = 0
        hitCount = 0
        for (row in board) row.fill(CellState.EMPTY)
    }

    fun canPlaceShip(start: Cell, size: Int, horizontal: Boolean): Boolean {
        if (size !in 1..4) return false
        val cells = shipCells(start, size, horizontal)
        return cells.all { it.isInside() && stateAt(it) == CellState.EMPTY &&
                neighborsIncludingDiagonals(it).none { neighbor ->
                    neighbor.isInside() && stateAt(neighbor) == CellState.SHIP
                }
        }
    }

    private fun shipCells(start: Cell, size: Int, horizontal: Boolean): List<Cell> =
        (0 until size).map { i ->
            if (horizontal) start.copy(col = start.col + i)
            else start.copy(row = start.row + i)
        }

    fun placeShip(start: Cell, size: Int, horizontal: Boolean): ShipPlacementResult {
        if (size !in 1..4) return ShipPlacementResult.InvalidSize

        val cells = shipCells(start, size, horizontal)
        if (cells.any { !it.isInside() }) return ShipPlacementResult.OutOfBounds

        val touchesOther = cells.any { cell ->
            stateAt(cell) != CellState.EMPTY ||
                    neighborsIncludingDiagonals(cell).any { neighbor ->
                        neighbor.isInside() && stateAt(neighbor) == CellState.SHIP
                    }
        }
        if (touchesOther) return ShipPlacementResult.TouchingShip

        cells.forEach { board[it.row][it.col] = CellState.SHIP }
        ships.add(cells)
        return ShipPlacementResult.Success
    }


    fun hasShips(): Boolean = board.any { row -> row.any { it == CellState.SHIP } }

    fun shoot(cell: Cell): ShotResult {
        if (!cell.isInside()) return ShotResult.OutOfBounds
        if (!canShootAt(cell)) return ShotResult.AlreadyShot
        shotCount++
        if (stateAt(cell) != CellState.SHIP) {
            board[cell.row][cell.col] = CellState.MISS
            return ShotResult.Miss
        }
        hitCount++
        board[cell.row][cell.col] = CellState.HIT
        val ship = ships.first { cell in it }
        if (ship.all { stateAt(it) == CellState.HIT }) {
            ship.forEach { board[it.row][it.col] = CellState.SUNK }
            return ShotResult.Sunk(ship.toList())
        }
        return ShotResult.Hit
    }
}

fun neighborsIncludingDiagonals(cell: Cell): List<Cell> = buildList {
    for (dr in -1..1) for (dc in -1..1) {
        if (dr != 0 || dc != 0) add(Cell(cell.row + dr, cell.col + dc))
    }
}
