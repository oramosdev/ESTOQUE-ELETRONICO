package poo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class TelaLogin extends JFrame {
    private JTextField campoUsuario;
    private JPasswordField campoSenha;
    private JLabel aviso;

    public TelaLogin() {
        setTitle("Sistema de Controle de Estoque de Equipamentos Eletrônicos - Grupo 3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        montarTela();
        pack();
        setSize(410, Math.max(getHeight(), 430));
        setLocationRelativeTo(null);
    }

    private void montarTela() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Estilo.FUNDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = Estilo.card();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDA, 1),
                BorderFactory.createEmptyBorder(24, 26, 20, 26)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTitulo = new JLabel("Equipamentos Eletrônicos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(Estilo.TEXTO);

        JLabel lblSub = new JLabel("Grupo 3 • Acesso ao sistema");
        lblSub.setFont(Estilo.PEQUENA);
        lblSub.setForeground(Estilo.TEXTO_SUAVE);

        campoUsuario = Estilo.campoTexto();
        campoSenha = Estilo.campoSenha();
        char echoOriginal = campoSenha.getEchoChar();

        JCheckBox verSenha = new JCheckBox("Mostrar senha");
        verSenha.setFont(Estilo.PEQUENA);
        verSenha.setForeground(Estilo.TEXTO_SUAVE);
        verSenha.setBackground(Color.WHITE);
        verSenha.setFocusPainted(false);
        verSenha.setCursor(new Cursor(Cursor.HAND_CURSOR));
        verSenha.addActionListener(e -> campoSenha.setEchoChar(verSenha.isSelected() ? (char) 0 : echoOriginal));

        aviso = new JLabel(" ");
        aviso.setFont(Estilo.PEQUENA);
        aviso.setForeground(Estilo.VERMELHO);

        JButton btnEntrar = Estilo.botao("Entrar", Estilo.AZUL, Color.WHITE);
        btnEntrar.setPreferredSize(new Dimension(220, 36));
        btnEntrar.addActionListener(e -> entrar());

        JButton btnCriarConta = Estilo.botao("Cadastrar usuário", Color.WHITE, Estilo.TEXTO);
        btnCriarConta.setPreferredSize(new Dimension(220, 34));
        btnCriarConta.addActionListener(e -> abrirCadastro());

        getRootPane().setDefaultButton(btnEntrar);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 2, 0);
        card.add(lblTitulo, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(lblSub, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        card.add(Estilo.rotulo("Usuário"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(campoUsuario, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 5, 0);
        card.add(Estilo.rotulo("Senha"), gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(campoSenha, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(verSenha, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(aviso, gbc);

        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(btnEntrar, gbc);

        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(btnCriarConta, gbc);

        raiz.add(card, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private void entrar() {
        String usuario = campoUsuario.getText().trim();
        String senha = new String(campoSenha.getPassword());

        if (usuario.isEmpty() || senha.isEmpty()) {
            aviso.setText("Informe usuário e senha.");
            return;
        }

        Usuario conta = Usuario.entrar(usuario, senha);
        if (conta != null) {
            dispose();
            new TelaPainel(conta).setVisible(true);
        } else {
            aviso.setText("Usuário ou senha incorretos.");
            campoSenha.setText("");
            campoSenha.requestFocus();
        }
    }

    private void abrirCadastro() {
        JDialog dialog = new JDialog(this, "Cadastrar Usuário", true);
        dialog.setResizable(false);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField txtNome = Estilo.campoTexto();
        JTextField txtNovoUsuario = Estilo.campoTexto();
        JPasswordField txtNovaSenha = Estilo.campoSenha();
        JComboBox<String> cbCargo = new JComboBox<>(new String[]{"Operador", "Estoquista", "Gerente"});
        cbCargo.setFont(Estilo.NORMAL);
        cbCargo.setBackground(Color.WHITE);
        cbCargo.setPreferredSize(new Dimension(220, 34));

        JButton btnSalvar = Estilo.botao("Salvar", Estilo.AZUL, Color.WHITE);
        btnSalvar.addActionListener(e -> {
            String nome = txtNome.getText().trim();
            String user = txtNovoUsuario.getText().trim();
            String pass = new String(txtNovaSenha.getPassword());
            String cargo = (String) cbCargo.getSelectedItem();

            if (nome.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Preencha todos os campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (Usuario.temUsuario(user)) {
                JOptionPane.showMessageDialog(dialog, "Usuário já cadastrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (Usuario.cadastrar(user, pass, nome, cargo)) {
                JOptionPane.showMessageDialog(dialog, "Usuário cadastrado.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                campoUsuario.setText(user);
                campoSenha.setText("");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Erro ao cadastrar usuário.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        painel.add(Estilo.rotulo("Nome completo"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        painel.add(txtNome, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        painel.add(Estilo.rotulo("Usuário"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 10, 0);
        painel.add(txtNovoUsuario, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 4, 0);
        painel.add(Estilo.rotulo("Senha"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        painel.add(txtNovaSenha, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 4, 0);
        painel.add(Estilo.rotulo("Cargo"), gbc);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 16, 0);
        painel.add(cbCargo, gbc);

        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 0, 0);
        painel.add(btnSalvar, gbc);

        dialog.setContentPane(painel);
        dialog.pack();
        dialog.setSize(390, Math.max(dialog.getHeight(), 410));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
