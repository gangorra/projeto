import views.BaterPontoApp
import javax.swing.JOptionPane
import javax.swing.SwingUtilities
import javax.swing.UIManager

fun main() {
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
    } catch (e: Exception) {
        e.printStackTrace()
    }

    SwingUtilities.invokeLater {
        try {
            val frame = BaterPontoApp()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        } catch (e: Exception) {
            e.printStackTrace()
            JOptionPane.showMessageDialog(
                null,
                "Erro ao iniciar o Registro de Ponto: ${e.message}",
                "Erro",
                JOptionPane.ERROR_MESSAGE
            )
        }
    }
}
