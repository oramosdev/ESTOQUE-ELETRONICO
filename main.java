package poo;

import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        try (Connection conn = conexao.abrirConexao()) {
        } catch (SQLException ignored) {
        }

        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}
