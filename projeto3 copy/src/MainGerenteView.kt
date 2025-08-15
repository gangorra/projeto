import ui.GerenteViewApp
import java.awt.EventQueue
import javax.swing.UIManager

fun main() {
    EventQueue.invokeLater {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val frame = GerenteViewApp()
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}