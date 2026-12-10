package poo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Estoque {

    public int inserirProduto(Produto produto) {
        String sql = "INSERT INTO produtos (nome, categoria, marca, fornecedor, preco, quantidade, estoque_minimo) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = conexao.abrirConexao();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, produto.getNome());
            pstmt.setString(2, produto.getCategoria());
            pstmt.setString(3, produto.getMarca());
            pstmt.setString(4, produto.getFornecedor());
            pstmt.setDouble(5, produto.getPreco());
            pstmt.setInt(6, produto.getQuantidade());
            pstmt.setInt(7, produto.getEstoqueMinimo());
            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int codigoGerado = keys.getInt(1);
                    produto.setCodigo(codigoGerado);
                    return codigoGerado;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao inserir produto: " + e.getMessage());
        }
        return -1;
    }

    public boolean atualizarProduto(Produto produto) {
        String sql = "UPDATE produtos SET nome = ?, categoria = ?, marca = ?, fornecedor = ?, " +
                     "preco = ?, quantidade = ?, estoque_minimo = ? WHERE codigo = ?";
        try (Connection conn = conexao.abrirConexao();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, produto.getNome());
            pstmt.setString(2, produto.getCategoria());
            pstmt.setString(3, produto.getMarca());
            pstmt.setString(4, produto.getFornecedor());
            pstmt.setDouble(5, produto.getPreco());
            pstmt.setInt(6, produto.getQuantidade());
            pstmt.setInt(7, produto.getEstoqueMinimo());
            pstmt.setInt(8, produto.getCodigo());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean removerProduto(int codigo) {
        String sql = "DELETE FROM produtos WHERE codigo = ?";
        try (Connection conn = conexao.abrirConexao();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao remover: " + e.getMessage());
            return false;
        }
    }

    public boolean mudarQtd(int codigo, int qtd) {
        String sql = "UPDATE produtos SET quantidade = quantidade + ? WHERE codigo = ? AND (quantidade + ?) >= 0";
        try (Connection conn = conexao.abrirConexao();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, qtd);
            pstmt.setInt(2, codigo);
            pstmt.setInt(3, qtd);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao alterar quantidade: " + e.getMessage());
            return false;
        }
    }

    public Produto buscarProduto(int codigo) {
        String sql = "SELECT codigo, nome, categoria, marca, fornecedor, preco, quantidade, estoque_minimo, data_cadastro " +
                     "FROM produtos WHERE codigo = ?";
        try (Connection conn = conexao.abrirConexao();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return montarProduto(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
        return null;
    }

    public List<Produto> listarProdutos(String filtro, boolean baixoEstoque) {
        List<Produto> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT codigo, nome, categoria, marca, fornecedor, preco, quantidade, estoque_minimo, data_cadastro " +
                "FROM produtos WHERE 1=1");
        boolean temFiltro = filtro != null && !filtro.trim().isEmpty();
        if (temFiltro) {
            sql.append(" AND (CAST(codigo AS TEXT) LIKE ? OR LOWER(nome) LIKE ? OR LOWER(categoria) LIKE ? " +
                       "OR LOWER(marca) LIKE ? OR LOWER(fornecedor) LIKE ?)");
        }
        if (baixoEstoque) {
            sql.append(" AND quantidade <= estoque_minimo");
        }
        sql.append(" ORDER BY codigo ASC");

        try (Connection conn = conexao.abrirConexao();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            if (temFiltro) {
                String termo = "%" + filtro.trim().toLowerCase() + "%";
                for (int i = 1; i <= 5; i++) {
                    pstmt.setString(i, termo);
                }
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarProduto(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    private Produto montarProduto(ResultSet rs) throws SQLException {
        return new Produto(
                rs.getInt("codigo"),
                rs.getString("nome"),
                rs.getString("categoria"),
                rs.getString("marca"),
                rs.getString("fornecedor"),
                rs.getDouble("preco"),
                rs.getInt("quantidade"),
                rs.getInt("estoque_minimo"),
                rs.getString("data_cadastro"));
    }
}
