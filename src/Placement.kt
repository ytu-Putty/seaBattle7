fun placePlayerShips(player: Player) {
    for ((index, size) in FLEET.withIndex()) {
        while (true) {
            println("\nКорабль ${index + 1}/${FLEET.size}: $size палуб(ы)")
            printField(player, false)
            println(
                if (size == 1) "Введите строку и столбец: 4 2"
                else "Введите строку, столбец и направление: 4 2 h (вправо) или 4 2 v (вниз)"
            )

            val parts = readlnOrNull()?.trim()?.split(Regex("\\s+")) ?: return
            val expected = if (size == 1) 2 else 3
            if (parts.size != expected) {
                println("Нужно $expected элемента(ов). Попробуйте снова.")
                continue
            }

            val row = parts[0].toIntOrNull()
            val col = parts[1].toIntOrNull()
            val direction = if (size == 1) "h" else parts[2].lowercase()
            if (row == null || col == null || direction !in listOf("h", "v")) {
                println("Некорректные координаты или направление.")
                continue
            }

            when (player.placeShip(Cell(row, col), size, direction == "h")) {
                ShipPlacementResult.Success -> break
                ShipPlacementResult.OutOfBounds -> println("Корабль выходит за границы поля.")
                ShipPlacementResult.TouchingShip -> println("Корабль пересекается или касается другого корабля.")
                ShipPlacementResult.InvalidSize -> println("Недопустимый размер корабля.")
            }
        }
    }
    println("Ваш флот готов!")
    printField(player, false)
}


fun placeEnemyShips(enemy: Player) {
    repeat(1000) {
        enemy.reset()
        val successful = FLEET.shuffled().all { size ->
            val choices = (0 until FIELD_SIZE).flatMap { r ->
                (0 until FIELD_SIZE).flatMap { c ->
                    listOf(Cell(r, c) to true, Cell(r, c) to false)
                }
            }.shuffled()
            choices.any { (start, horizontal) ->
                enemy.placeShip(start, size, horizontal) == ShipPlacementResult.Success
            }

        }
        if (successful) {
            println("Компьютер расставил корабли.")
            return
        }
    }
    error("Не удалось расставить флот компьютера")
}
