package org.example

import java.io.File

val bostonMapNames = listOf("Boston_0_256", "Boston_1_256", "Boston_2_256")

fun loadBostonMap(name: String): GridMap {
    require(name in bostonMapNames) { "Unknown Boston map: $name" }
    val file = File("data/$name.map")
    require(file.isFile) { "Missing map file: ${file.path}" }
    return GridMap.fromMovingAi(file.readText())
}
