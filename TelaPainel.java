package poo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class TelaPainel extends JFrame {
    private final Estoque estoque = new Estoque();
    private final NumberFormat reais = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    private boolean filtroBaixo = false;
    private JTextField busca;
    private JTable tabela;
    private DefaultTableModel modelo;

    private JLabel totalItens = new JLabel("0");
    private JLabel totalQtd = new JLabel("0");
    private JLabel valorEstoque = new JLabel("R$ 0,00");
    private JLabel qtdBaixo = new JLabel("0");
    private JButton btnBaixo;

    public TelaPainel(Usuario usuarioLogado) {
        setTitle("Sistema de Controle de Estoque de Equipamentos Eletrônicos - Grupo 3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(920, 560));
        setLocationRelativeTo(null);
        montarTela();
        atualizarTudo();
    }

    private void montarTela() {
        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Estilo.FUNDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        JPanel topo = new JPanel();
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        cabecalho.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titulo = new JLabel("Controle de Estoque de Equipamentos Eletrônicos - Grupo 3");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Estilo.TEXTO);

        JButton btnSair = Estilo.botao("Sair", Color.WHITE, Estilo.VERMELHO);
        btnSair.addActionListener(e -> {
            dispose();
            new TelaLogin().setVisible(true);
        });

        cabecalho.add(titulo, BorderLayout.WEST);
        cabecalho.add(btnSair, BorderLayout.EAST);

        JPanel painelResumo = new JPanel(new GridLayout(1, 4, 12, 0));
        painelResumo.setOpaque(false);
        painelResumo.setAlignmentX(Component.LEFT_ALIGNMENT);
        painelResumo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

        painelResumo.add(blocoResumo("Produtos", totalItens, Estilo.TEXTO));
        painelResumo.add(blocoResumo("Unidades", totalQtd, Estilo.TEXTO));
        painelResumo.add(blocoResumo("Valor em Estoque", valorEstoque, Estilo.AZUL));
        painelResumo.add(blocoResumo("Baixo Estoque", qtdBaixo, Estilo.LARANJA));

        topo.add(cabecalho);
        topo.add(Box.createVerticalStrut(12));
        topo.add(painelResumo);

        JPanel cardTabela = Estilo.card();
        cardTabela.setLayout(new BorderLayout(0, 12));
        cardTabela.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDA, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        cardTabela.add(criarBarraAcoes(), BorderLayout.NORTH);
        cardTabela.add(criarTabela(), BorderLayout.CENTER);

        raiz.add(topo, BorderLayout.NORTH);
        raiz.add(cardTabela, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JPanel criarBarraAcoes() {
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        esquerda.setOpaque(false);

        busca = Estilo.campoTexto();
        busca.setPreferredSize(new Dimension(240, 34));
        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                carregarTabela();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                carregarTabela();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                carregarTabela();
            }
        });

        btnBaixo = Estilo.botao("Baixo Estoque (0)", Color.WHITE, Estilo.LARANJA);
        btnBaixo.addActionListener(e -> {
            filtroBaixo = !filtroBaixo;
            btnBaixo.setBackground(filtroBaixo ? Estilo.LARANJA : Color.WHITE);
            btnBaixo.setForeground(filtroBaixo ? Color.WHITE : Estilo.LARANJA);
            carregarTabela();
        });

        esquerda.add(new JLabel("Filtrar:"));
        esquerda.add(busca);
        esquerda.add(btnBaixo);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        direita.setOpaque(false);

        JButton btnNovo = Estilo.botao("+ Cadastrar", Estilo.AZUL, Color.WHITE);
        btnNovo.addActionListener(e -> abrirFormulario(null));

        JButton btnEditar = Estilo.botao("Editar", Color.WHITE, Estilo.TEXTO);
        btnEditar.addActionListener(e -> editarSelecionado());

        JButton btnEntrada = Estilo.botao("+ Entrada", Estilo.VERDE, Color.WHITE);
        btnEntrada.addActionListener(e -> movimentar(true));

        JButton btnSaida = Estilo.botao("- Saída", Estilo.LARANJA, Color.WHITE);
        btnSaida.addActionListener(e -> movimentar(false));

        JButton btnExcluir = Estilo.botao("Excluir", Estilo.VERMELHO, Color.WHITE);
        btnExcluir.addActionListener(e -> excluirSelecionado());

        direita.add(btnNovo);
        direita.add(btnEditar);
        direita.add(btnEntrada);
        direita.add(btnSaida);
        direita.add(btnExcluir);

        barra.add(esquerda, BorderLayout.WEST);
        barra.add(direita, BorderLayout.EAST);
        return barra;
    }

    private JScrollPane criarTabela() {
        String[] colunas = {
                "Código", "Nome", "Categoria", "Marca", "Fornecedor",
                "Preço", "Qtd", "Est. Mín.", "Status", "Cadastro"
        };
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        tabela.setFont(Estilo.NORMAL);
        tabela.setRowHeight(32);
        tabela.setShowVerticalLines(false);
        tabela.setGridColor(Estilo.BORDA);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setSelectionBackground(new Color(224, 234, 246));
        tabela.setSelectionForeground(Estilo.TEXTO);
        tabela.getTableHeader().setFont(Estilo.NEGRITO);
        tabela.getTableHeader().setBackground(Estilo.FUNDO);
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tabela.getTableHeader().setReorderingAllowed(false);

        int[] larguras = {60, 220, 115, 105, 115, 95, 60, 70, 75, 140};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }

        DefaultTableCellRenderer render = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) {
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                    comp.setForeground(Estilo.TEXTO);
                }
                setHorizontalAlignment(c == 5 ? SwingConstants.RIGHT : (c == 0 || c >= 6 ? SwingConstants.CENTER : SwingConstants.LEFT));
                if (c == 8) {
                    setFont(Estilo.NEGRITO);
                    boolean baixo = "BAIXO".equals(val);
                    comp.setForeground(baixo ? Estilo.LARANJA : Estilo.VERDE);
                    if (!sel) {
                        comp.setBackground(baixo ? new Color(254, 245, 224) : new Color(230, 246, 236));
                    }
                } else {
                    setFont(Estilo.NORMAL);
                }
                return comp;
            }
        };
        for (int i = 0; i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(render);
        }

        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() != -1) {
                    editarSelecionado();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDA));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private JPanel blocoResumo(String titulo, JLabel valor, Color cor) {
        JPanel card = Estilo.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDA, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Estilo.PEQUENA);
        lblTitulo.setForeground(Estilo.TEXTO_SUAVE);

        valor.setFont(Estilo.KPI);
        valor.setForeground(cor);

        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(4));
        card.add(valor);
        return card;
    }

    private void atualizarTudo() {
        List<Produto> todos = estoque.listarProdutos(null, false);
        int unidades = 0;
        double valor = 0.0;
        int baixo = 0;

        for (Produto p : todos) {
            unidades += p.getQuantidade();
            valor += p.valorTotal();
            if (p.isBaixoEstoque()) {
                baixo++;
            }
        }

        totalItens.setText(String.valueOf(todos.size()));
        totalQtd.setText(String.valueOf(unidades));
        valorEstoque.setText(reais.format(valor));
        qtdBaixo.setText(String.valueOf(baixo));
        btnBaixo.setText("Baixo Estoque (" + baixo + ")");
        carregarTabela();
    }

    private void carregarTabela() {
        modelo.setRowCount(0);
        for (Produto p : estoque.listarProdutos(busca.getText(), filtroBaixo)) {
            modelo.addRow(new Object[]{
                    p.getCodigo(), p.getNome(), p.getCategoria(), p.getMarca(), p.getFornecedor(),
                    reais.format(p.getPreco()), p.getQuantidade(), p.getEstoqueMinimo(),
                    p.isBaixoEstoque() ? "BAIXO" : "OK", p.getDataCadastro()
            });
        }
    }

    private Integer codigoSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (Integer) modelo.getValueAt(linha, 0);
    }

    private void abrirFormulario(Produto item) {
        TelaProduto form = new TelaProduto(this, estoque, item);
        form.setVisible(true);
        if (form.salvou()) {
            atualizarTudo();
        }
    }

    private void editarSelecionado() {
        Integer codigo = codigoSelecionado();
        if (codigo != null) {
            Produto item = estoque.buscarProduto(codigo);
            if (item != null) {
                abrirFormulario(item);
            }
        }
    }

    private void movimentar(boolean entrada) {
        Integer codigo = codigoSelecionado();
        if (codigo == null) {
            return;
        }
        Produto item = estoque.buscarProduto(codigo);
        if (item == null) {
            return;
        }
        String valor = JOptionPane.showInputDialog(this,
                item.getNome() + " (Atual: " + item.getQuantidade() + ")\nQuantidade para " + (entrada ? "entrada:" : "saída:"),
                entrada ? "Entrada de Estoque" : "Saída de Estoque", JOptionPane.QUESTION_MESSAGE);
        if (valor == null || valor.trim().isEmpty()) {
            return;
        }
        try {
            int qtd = Integer.parseInt(valor.trim());
            if (qtd <= 0) {
                JOptionPane.showMessageDialog(this, "Informe uma quantidade maior que zero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            } else if (estoque.mudarQtd(codigo, entrada ? qtd : -qtd)) {
                atualizarTudo();
            } else {
                JOptionPane.showMessageDialog(this, "Estoque insuficiente.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Digite um número inteiro válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirSelecionado() {
        Integer codigo = codigoSelecionado();
        if (codigo != null && JOptionPane.showConfirmDialog(this,
                "Excluir o produto código " + codigo + "?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (estoque.removerProduto(codigo)) {
                atualizarTudo();
            }
        }
    }
}
