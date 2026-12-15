package org.example

import java.awt.AlphaComposite
import java.awt.BasicStroke
import java.awt.Color
import java.awt.image.BufferedImage

fun renderMap(
    map: GridMap, result: SearchResult?, start: Point, goal: Point,
    footprint: Footprint = Footprint(), scale: Int = if (map.width > 256) 2 else 4
): BufferedImage {
    require(scale > 0)
    val image = BufferedImage(map.width * scale, map.height * scale, BufferedImage.TYPE_INT_RGB)
    val explored = result?.explored?.toHashSet() ?: emptySet()
    for (y in 0 until map.height) for (x in 0 until map.width) {
        val point = Point(x, y)
        val color = when {
            !map.isWalkable(point) -> Color(35, 43, 55)
            point in explored -> Color(135, 195, 235)
            else -> Color.WHITE
        }
        for (dy in 0 until scale) for (dx in 0 until scale) {
            image.setRGB(x * scale + dx, y * scale + dy, color.rgb)
        }
    }
    val graphics = image.createGraphics()
    graphics.color = Color(250, 190, 35)
    for (anchor in result?.path.orEmpty()) {
        graphics.fillRect(anchor.x * scale, anchor.y * scale, footprint.width * scale, footprint.height * scale)
    }
    // Join diagonal placements along the continuous sweep of the rectangle.
    result?.path?.zipWithNext { a, b ->
        if (a.x != b.x && a.y != b.y) {
            val left = if (a.x < b.x) a else b
            val right = if (a.x < b.x) b else a
            val x = left.x * scale
            val w = footprint.width * scale
            val direction = right.y - left.y
            val y = (left.y + if (direction < 0) footprint.height else 0) * scale
            val h = direction * footprint.height * scale
            val dy = direction * scale
            graphics.fillPolygon(
                intArrayOf(x, x+w, x+w+scale, x+w+scale, x+scale, x),
                intArrayOf(y, y, y+dy, y+h+dy, y+h+dy, y+h), 6
            )
        }
    }
    graphics.stroke = BasicStroke(2f)
    for ((point, color) in listOf(start to Color(30, 180, 80), goal to Color(210, 55, 55))) {
        val left = point.x * scale
        val top = point.y * scale
        val rectangleWidth = footprint.width * scale
        val rectangleHeight = footprint.height * scale
        graphics.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f)
        graphics.color = color
        graphics.fillRect(left, top, rectangleWidth, rectangleHeight)
        graphics.composite = AlphaComposite.SrcOver
        graphics.drawRect(left, top, rectangleWidth - 1, rectangleHeight - 1)
    }
    graphics.dispose()
    return image
}
