fun runTests() {
    val player = Player("Тест")
    val placed = player.placeShip(Cell(2, 3), size = 2, horizontal = true)
    check(placed == ShipPlacementResult.Success) { "Корабль должен успешно поставиться" }

    val firstHit = player.shoot(Cell(2, 3))
    check(firstHit == ShotResult.Hit) { "Первый выстрел должен вернуть Hit" }

    val secondHit = player.shoot(Cell(2, 4))
    check(secondHit is ShotResult.Sunk && secondHit.cells.size == 2) {
        "Второй выстрел должен потопить корабль (Sunk)"
    }
    check(player.stateAt(Cell(2, 3)) == CellState.SUNK && player.stateAt(Cell(2, 4)) == CellState.SUNK) {
        "Обе палубы должны перейти в состояние SUNK"
    }
    val ai = SmartAI()
    ai.onShotResult(Cell(2, 4), secondHit)

    val expectedForbidden = listOf(
        Cell(1, 2), Cell(1, 3), Cell(1, 4), Cell(1, 5),
        Cell(2, 2), Cell(2, 5),
        Cell(3, 2), Cell(3, 3), Cell(3, 4), Cell(3, 5)
    )
    for (cell in expectedForbidden) {
        check(ai.isForbidden(cell)) { "Клетка $cell должна стать запрещённой после потопления" }
    }
    check(!ai.isForbidden(Cell(0, 0))) { "Дальняя клетка (0, 0) не должна быть запрещённой" }
    val placementPlayer = Player("Тест расстановки")
    placementPlayer.placeShip(Cell(2, 3), 2, true)

    check(placementPlayer.placeShip(Cell(0, 8), 3, true) == ShipPlacementResult.OutOfBounds)
    check(placementPlayer.placeShip(Cell(1, 2), 1, true) == ShipPlacementResult.TouchingShip)
    check(placementPlayer.placeShip(Cell(5, 5), 5, true) == ShipPlacementResult.InvalidSize)

    println("Все тесты успешно пройдены!")
}
