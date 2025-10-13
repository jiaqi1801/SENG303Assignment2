package nz.ac.canterbury.seng303.seng303_assignment_2.models

import nz.ac.canterbury.seng303.seng303_assignment_2.R

data class Pacman(
    val name: String,
    val fileName: String,
    val imageResource: Int
) {
    companion object {

        fun getAllOptions(): List<Pacman> {
            return listOf(
                defaultPacman(), pacmanGhost()
            )
        }

        fun defaultPacman(): Pacman {
            return Pacman("Original Pacman", "pacman_that_nobody_asked_for.glb", R.drawable.pacman_img)
        }

        fun pacmanGhost(): Pacman {
            return Pacman("Pacman Ghost", "pacman_ghost.glb", R.drawable.pacmanghost_img)
        }
    }
}
