package poo;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class TelaProduto extends JDialog {
    private boolean salvou = false;

    public TelaProduto(JFrame pai, Estoque estoque, Produto item) {
        super(pai, item != null ? "Editar Produto #" + item.getCodigo() : "Cadastrar Produto", true);
        setResizable(false);
        montarTela(estoque, item);
        pack();
        setSize(470, Math.max(getHeight(), 500));
        setLocationRelativeTo(pai);
    }

    public boolean salvou() {
        return salvou;
    }

    private void montarTela(Estoque estoque, Produto item) {
        boolean edicao = item != null;
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int linha = 0;
        if (edicao) {
            JTextField campoCodigo = Estilo.campoTexto();
            campoCodigo.setEditable(false);
            campoCodigo.setBackground(Estilo.FUNDO);
            campoCodigo.setText(String.valueOf(item.getCodigo()));
            adicionarCampo(painel, gbc, linha++, "Código", campoCodigo);
        }

        JTextField campoNome = Estilo.campoTexto();
        JComboBox<String> campoCategoria = new JComboBox<>(new String[]{
                "Eletrônicos", "Periféricos", "Componentes", "Brinquedos", "Acessórios", "Geral"
        });
        campoCategoria.setEditable(true);
        campoCategoria.setFont(Estilo.NORMAL);
        campoCategoria.setBackground(Color.WHITE);
        campoCategoria.setPreferredSize(new Dimension(220, 34));

        JTextField campoMarca = Estilo.campoTexto();
        JTextField campoFornecedor = Estilo.campoTexto();
        JTextField campoPreco = Estilo.campoTexto();
        JTextField campoQtd = Estilo.campoTexto();
        JTextField campoMin = Estilo.campoTexto();

        if (edicao) {
            campoNome.setText(item.getNome());
            campoCategoria.setSelectedItem(item.getCategoria());
            campoMarca.setText(item.getMarca());
            campoFornecedor.setText(item.getFornecedor());
            campoPreco.setText(String.valueOf(item.getPreco()));
            campoQtd.setText(String.valueOf(item.getQuantidade()));
            campoMin.setText(String.valueOf(item.getEstoqueMinimo()));
        } else {
            campoMin.setText("5");
        }

        adicionarCampo(painel, gbc, linha++, "Nome *", campoNome);
        adicionarCampo(painel, gbc, linha++, "Categoria", campoCategoria);
        adicionarCampo(painel, gbc, linha++, "Marca", campoMarca);
        adicionarCampo(painel, gbc, linha++, "Fornecedor", campoFornecedor);

        JPanel numeros = new JPanel(new GridLayout(2, 3, 10, 4));
        numeros.setOpaque(false);
        numeros.add(Estilo.rotulo("Preço (R$) *"));
        numeros.add(Estilo.rotulo("Quantidade *"));
        numeros.add(Estilo.rotulo("Estoque Mín."));
        numeros.add(campoPreco);
        numeros.add(campoQtd);
        numeros.add(campoMin);

        gbc.gridx = 0;
        gbc.gridy = linha * 2;
        gbc.insets = new Insets(6, 0, 16, 0);
        painel.add(numeros, gbc);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);

        JButton btnCancelar = Estilo.botao("Cancelar", Color.WHITE, Estilo.TEXTO_SUAVE);
        btnCancelar.addActionListener(e -> dispose());

        JButton btnSalvar = Estilo.botao(edicao ? "Salvar" : "Cadastrar", Estilo.AZUL, Color.WHITE);
        btnSalvar.addActionListener(e -> {
            String nome = campoNome.getText().trim();
            Object cat = campoCategoria.getSelectedItem();
            String categoria = cat != null && !cat.toString().trim().isEmpty() ? cat.toString().trim() : "Geral";
            String marca = campoMarca.getText().trim().isEmpty() ? "-" : campoMarca.getText().trim();
            String fornecedor = campoFornecedor.getText().trim().isEmpty() ? "-" : campoFornecedor.getText().trim();

            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o nome do produto.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                double preco = Double.parseDouble(campoPreco.getText().trim().replace(",", "."));
                int quantidade = Integer.parseInt(campoQtd.getText().trim());
                int estoqueMin = Integer.parseInt(campoMin.getText().trim());

                if (preco < 0 || quantidade < 0 || estoqueMin < 0) {
                    JOptionPane.showMessageDialog(this, "Os valores não podem ser negativos.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (edicao) {
                    item.setNome(nome);
                    item.setCategoria(categoria);
                    item.setMarca(marca);
                    item.setFornecedor(fornecedor);
                    item.setPreco(preco);
                    item.setQuantidade(quantidade);
                    item.setEstoqueMinimo(estoqueMin);
                    estoque.atualizarProduto(item);
                } else {
                    estoque.inserirProduto(new Produto(nome, categoria, marca, fornecedor, preco, quantidade, estoqueMin));
                }
                salvou = true;
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Verifique os campos numéricos.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        botoes.add(btnCancelar);
        botoes.add(btnSalvar);

        gbc.gridy = linha * 2 + 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        painel.add(botoes, gbc);

        setContentPane(painel);
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints gbc, int ordem, String nome, Component campo) {
        gbc.gridx = 0;
        gbc.gridy = ordem * 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        painel.add(Estilo.rotulo(nome), gbc);

        gbc.gridy = ordem * 2 + 1;
        gbc.insets = new Insets(0, 0, 9, 0);
        painel.add(campo, gbc);
    }
}
