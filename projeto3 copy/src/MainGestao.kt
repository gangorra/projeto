import SistemaGestaoApp // Ajuste para o pacote correto, se necessário
import java.awt.EventQueue
import javax.swing.UIManager

fun main() {
    EventQueue.invokeLater {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val frame = SistemaGestaoApp()
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}