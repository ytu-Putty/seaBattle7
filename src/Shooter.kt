interface Shooter {
    fun chooseShot(): Cell?
    fun onShotResult(cell: Cell, result: ShotResult) {}
}


