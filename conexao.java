package poo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class conexao {
    private static boolean pronto = false;

    public static Connection abrirConexao() {
        try {
            String url = "jdbc:sqlite:eletronica.db";
            Connection conn = DriverManager.getConnection(url);
            if (!pronto) {
                criarTabelas(conn);
                pronto = true;
            }
            return conn;
        } catch (SQLException e) {
            System.out.println("Erro na conexao: " + e.getMessage());
            return null;
        }
    }

    private static void criarTabelas(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            boolean migrar = false;
            boolean existe = false;

            try (ResultSet rs = stmt.executeQuery(
                    "SELECT sql FROM sqlite_master WHERE type='table' AND name='produtos'")) {
                if (rs.next()) {
                    existe = true;
                    String createSql = rs.getString("sql");
                    if (createSql == null || !createSql.toUpperCase().contains("AUTOINCREMENT")
                            || !createSql.toLowerCase().contains("categoria")) {
                        migrar = true;
                    }
                }
            }

            if (existe && migrar) {
                stmt.execute("ALTER TABLE produtos RENAME TO produtos_old");
                criarTabelaProdutos(stmt);
                stmt.execute(
                        "INSERT INTO produtos (codigo, nome, preco, quantidade) " +
                        "SELECT codigo, nome, COALESCE(preco, 0), COALESCE(quantidade, 0) FROM produtos_old");
                stmt.execute("DROP TABLE produtos_old");
            } else if (!existe) {
                criarTabelaProdutos(stmt);
            }

            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS usuarios (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "usuario TEXT NOT NULL UNIQUE," +
                    "senha TEXT NOT NULL," +
                    "nome_completo TEXT NOT NULL," +
                    "cargo TEXT NOT NULL DEFAULT 'Operador')");

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM usuarios")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute(
                            "INSERT INTO usuarios (usuario, senha, nome_completo, cargo) " +
                            "VALUES ('grupo3', '40028922', 'Grupo 3', 'Gerente')");
                }
            }
        }
    }

    private static void criarTabelaProdutos(Statement stmt) throws SQLException {
        stmt.execute(
                "CREATE TABLE IF NOT EXISTS produtos (" +
                "codigo INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nome TEXT NOT NULL," +
                "categoria TEXT NOT NULL DEFAULT 'Geral'," +
                "marca TEXT NOT NULL DEFAULT '-'," +
                "fornecedor TEXT NOT NULL DEFAULT '-'," +
                "preco REAL NOT NULL," +
                "quantidade INTEGER NOT NULL," +
                "estoque_minimo INTEGER NOT NULL DEFAULT 5," +
                "data_cadastro TEXT NOT NULL DEFAULT (datetime('now','localtime')))");
    }
}
