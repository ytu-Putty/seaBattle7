sealed interface ShipPlacementResult {
    data object Success : ShipPlacementResult
    data object OutOfBounds : ShipPlacementResult
    data object TouchingShip : ShipPlacementResult
    data object InvalidSize : ShipPlacementResult
}
