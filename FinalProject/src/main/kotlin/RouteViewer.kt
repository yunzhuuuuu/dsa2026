package org.example

import java.awt.BorderLayout
import java.awt.FlowLayout
import java.awt.GridLayout
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import javax.swing.ButtonGroup
import javax.swing.ImageIcon
import javax.swing.JButton
import javax.swing.JComboBox
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JRadioButton
import javax.swing.JScrollPane
import javax.swing.JTextField
import javax.swing.SwingUtilities
import javax.swing.SwingWorker

fun launchViewer() = SwingUtilities.invokeLater { RouteViewer().isVisible = true }

private class RouteViewer : JFrame("Boston route finder") {
    private val mapBox = JComboBox(bostonMapNames.toTypedArray())
    private val modeBox = JComboBox(SearchMode.entries.toTypedArray())
    private val sizeBox = JComboBox(arrayOf(Footprint(1, 1), Footprint(3, 2), Footprint(6, 4)))
    private val config = loadRouteConfig(File("config/boston.csv"))
    private val startX = JTextField(config.start.x.toString(), 4)
    private val startY = JTextField(config.start.y.toString(), 4)
    private val goalX = JTextField(config.goal.x.toString(), 4)
    private val goalY = JTextField(config.goal.y.toString(), 4)
    private val pickStart = JRadioButton("Click to set start", true)
    private val pickGoal = JRadioButton("Click to set goal")
    private val runButton = JButton("Find route")
    private val saveButton = JButton("Save PNG")
    private val status = JLabel("Green=start, red=goal, yellow=route, blue=explored, dark=blocked")
    private val imageLabel = JLabel()
    private var map = loadBostonMap(bostonMapNames.first())
    private var currentImage: BufferedImage? = null
    private var currentResult: SearchResult? = null

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        layout = BorderLayout()
        ButtonGroup().apply { add(pickStart); add(pickGoal) }

        val selectors = JPanel(FlowLayout(FlowLayout.LEFT)).apply {
            add(JLabel("Map:")); add(mapBox)
            add(JLabel("Method:")); add(modeBox)
            add(JLabel("Object:")); add(sizeBox)
        }
        val coordinates = JPanel(FlowLayout(FlowLayout.LEFT)).apply {
            add(JLabel("Start x,y:")); add(startX); add(startY)
            add(JLabel("Goal x,y:")); add(goalX); add(goalY)
            add(pickStart); add(pickGoal); add(runButton); add(saveButton)
        }
        add(JPanel(GridLayout(3, 1)).apply {
            add(selectors); add(coordinates); add(status)
        }, BorderLayout.NORTH)
        add(JScrollPane(imageLabel), BorderLayout.CENTER)

        mapBox.addActionListener {
            map = loadBostonMap(mapBox.selectedItem as String)
            currentResult = null
            status.text = "Map loaded. Set start and goal, then find route."
            redraw()
        }
        modeBox.addActionListener { currentResult = null; redraw() }
        sizeBox.addActionListener { currentResult = null; redraw() }
        runButton.addActionListener { search() }
        saveButton.addActionListener {
            val image = currentImage ?: return@addActionListener
            val method = (modeBox.selectedItem as SearchMode).name.lowercase()
            val name = "${mapBox.selectedItem}-$method-${sizeBox.selectedItem}.png"
            val file = File("output/$name")
            file.parentFile.mkdirs()
            ImageIO.write(image, "png", file)
            status.text = "Saved ${file.absolutePath}"
        }
        imageLabel.addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(event: MouseEvent) {
                if (!runButton.isEnabled) return
                val scale = scale()
                val point = Point(event.x / scale, event.y / scale)
                if (point.x !in 0 until map.width || point.y !in 0 until map.height) return
                if (pickStart.isSelected) {
                    startX.text = point.x.toString(); startY.text = point.y.toString()
                } else {
                    goalX.text = point.x.toString(); goalY.text = point.y.toString()
                }
                currentResult = null
                status.text = "Selected $point. Click Find route to search."
                redraw()
            }
        })
        redraw()
        setSize(1120, 860)
        setLocationRelativeTo(null)
    }

    private fun scale(): Int = if (map.width > 256) 2 else 4

    private fun setInputsEnabled(enabled: Boolean) {
        listOf(mapBox, modeBox, sizeBox, startX, startY, goalX, goalY,
            pickStart, pickGoal, saveButton).forEach { it.isEnabled = enabled }
        runButton.isEnabled = enabled
    }

    private fun endpoints(): Pair<Point, Point>? {
        val numbers = listOf(startX, startY, goalX, goalY).map { it.text.toIntOrNull() }
        if (numbers.any { it == null }) return null
        return Point(numbers[0]!!, numbers[1]!!) to Point(numbers[2]!!, numbers[3]!!)
    }

    private fun redraw() {
        val (start, goal) = endpoints() ?: return
        currentImage = renderMap(map, currentResult, start, goal, sizeBox.selectedItem as Footprint, scale())
        imageLabel.icon = ImageIcon(currentImage)
        imageLabel.revalidate()
    }

    private fun search() {
        val endpoints = endpoints()
        if (endpoints == null) { status.text = "Enter integer x,y coordinates."; return }
        val (start, goal) = endpoints
        val footprint = sizeBox.selectedItem as Footprint
        if (!map.fits(start, footprint) || !map.fits(goal, footprint)) {
            status.text = "Object $footprint does not fit at the start or goal; choose another anchor."
            currentResult = null
            redraw()
            return
        }
        val selectedMap = map
        val mode = modeBox.selectedItem as SearchMode
        setInputsEnabled(false)
        status.text = "Searching..."
        object : SwingWorker<Pair<SearchResult?, Double>, Unit>() {
            override fun doInBackground(): Pair<SearchResult?, Double> {
                val started = System.nanoTime()
                val result = findRoute(selectedMap, start, goal, footprint, mode)
                return result to (System.nanoTime() - started) / 1_000_000.0
            }

            override fun done() {
                setInputsEnabled(true)
                try {
                    val (result, milliseconds) = get()
                    currentResult = result
                    redraw()
                    status.text = if (result == null) "No route fits $footprint. Explored in %.1f ms.".format(milliseconds)
                    else "$mode, $footprint: ${result.steps} steps, cost %.2f, ${result.explored.size} explored, %.1f ms".format(result.cost, milliseconds)
                } catch (error: Exception) {
                    currentResult = null
                    redraw()
                    status.text = "Search failed: ${error.cause?.message ?: error.message}"
                }
            }
        }.execute()
    }
}
