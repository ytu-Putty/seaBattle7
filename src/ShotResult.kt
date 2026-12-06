sealed interface ShotResult {
    data object Miss : ShotResult
    data object Hit : ShotResult
    data class Sunk(val cells: List<Cell>) : ShotResult
    data object AlreadyShot : ShotResult
    data object OutOfBounds : ShotResult
}