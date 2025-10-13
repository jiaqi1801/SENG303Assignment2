package nz.ac.canterbury.seng303.seng303_assignment_2.models

import nz.ac.canterbury.seng303.seng303_assignment_2.R

data class Pacman(
    val nameResource: Int,
    val filePath: String,
    val imageResource: Int,
    val modelScale: List<Float>
) {
    companion object {

        fun getAllOptions(): List<Pacman> {
            return listOf(
                defaultPacman(), pacmanGhost(), girlPacman(), alienPacman()
            )
        }

        fun defaultPacman(): Pacman {
            return Pacman(
                R.string.original_pacman,
                "asset://pacman/pacman_that_nobody_asked_for.glb",
                R.drawable.pacman_img,
                listOf(0.4f, 0.4f, 0.4f)
            )
        }

        fun pacmanGhost(): Pacman {
            return Pacman(
                R.string.pacman_ghost,
                "asset://pacman/blinky_from_pacman.glb",
                R.drawable.blinky_img,
                listOf(2f, 2f, 2f)
            )
        }

        fun girlPacman(): Pacman {
            return Pacman(
                R.string.girl_pacman,
                "asset://pacman/girl_pacman.glb",
                R.drawable.girlpacman_img,
                listOf(24f, 24f, 24f)
            )
        }

        fun alienPacman(): Pacman {
            return Pacman(
                R.string.alien_pacman,
                "asset://pacman/alien_pacman.glb",
                R.drawable.alien_img,
                listOf(24f, 24f, 24f)
            )
        }
    }
}
