package poo;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class Estilo {
    public static final Color FUNDO = new Color(244, 245, 247);
    public static final Color AZUL = new Color(33, 82, 145);
    public static final Color VERDE = new Color(34, 120, 74);
    public static final Color LARANJA = new Color(180, 105, 14);
    public static final Color VERMELHO = new Color(185, 45, 45);
    public static final Color TEXTO = new Color(24, 28, 34);
    public static final Color TEXTO_SUAVE = new Color(92, 100, 112);
    public static final Color BORDA = new Color(218, 222, 228);

    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 19);
    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font NEGRITO = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    public static final Font KPI = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);

    public static JButton botao(String texto, Color fundo, Color letra) {
        JButton btn = new JButton(texto);
        btn.setFont(NEGRITO);
        btn.setForeground(letra);
        btn.setBackground(fundo);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (fundo.equals(Color.WHITE)) {
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDA, 1),
                    BorderFactory.createEmptyBorder(7, 13, 7, 13)));
        } else {
            btn.setBorderPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        }
        return btn;
    }

    public static JTextField campoTexto() {
        JTextField campo = new JTextField();
        estilizarCampo(campo);
        return campo;
    }

    public static JPasswordField campoSenha() {
        JPasswordField campo = new JPasswordField();
        estilizarCampo(campo);
        return campo;
    }

    private static void estilizarCampo(JTextField campo) {
        campo.setFont(NORMAL);
        campo.setForeground(TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setPreferredSize(new Dimension(220, 34));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createLineBorder(BORDA, 1));
        return p;
    }

    public static JLabel rotulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(NEGRITO);
        lbl.setForeground(TEXTO);
        return lbl;
    }
}
