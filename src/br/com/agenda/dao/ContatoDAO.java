package br.com.agenda.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import br.com.agenda.config.Conexao;
import br.com.agenda.model.Contato;


public class ContatoDAO {

    private static final String COLUNAS = "id, nome, email, telefone1, telefone2";

    /** Grava um contato novo e preenche o id gerado pelo banco. */
    
    public void inserir(Contato contato) throws SQLException {
        String sql = "INSERT INTO contato (nome, email, telefone1, telefone2) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, contato.getNome());
            stmt.setString(2, contato.getEmail());
            stmt.setString(3, contato.getTelefone1());
            stmt.setString(4, contato.getTelefone2());
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    contato.setId(chaves.getInt("id"));
                }
            }
        }
    }

    /** Busca por parte do nome, email ou telefones, sem diferenciar maiúsculas/minúsculas. */
    
    public List<Contato> buscar(String termo) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM contato "
                + "WHERE nome ILIKE ? OR email ILIKE ? OR telefone1 ILIKE ? OR telefone2 ILIKE ? "
                + "ORDER BY nome";
        String padrao = "%" + termo + "%";

        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 4; i++) {
                stmt.setString(i, padrao);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return lerLista(rs);
            }
        }
    }

    /** Devolve o contato com esse id, ou null se não existir. */
    
    public Contato buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM contato WHERE id = ?";

        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    /** Lista todos os contatos em ordem alfabética. */
    
    public List<Contato> listarTodos() throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM contato ORDER BY nome";

        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return lerLista(rs);
        }
    }

    /** Atualiza o contato pelo id. Devolve false se o id não existir. */
    
    public boolean atualizar(Contato contato) throws SQLException {
        String sql = "UPDATE contato SET nome = ?, email = ?, telefone1 = ?, telefone2 = ? WHERE id = ?";

        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, contato.getNome());
            stmt.setString(2, contato.getEmail());
            stmt.setString(3, contato.getTelefone1());
            stmt.setString(4, contato.getTelefone2());
            stmt.setInt(5, contato.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    /** Exclui pelo id. Devolve false se o id não existir. */
    
    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM contato WHERE id = ?";

        try (Connection conn = Conexao.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private List<Contato> lerLista(ResultSet rs) throws SQLException {
        List<Contato> contatos = new ArrayList<>();
        while (rs.next()) {
            contatos.add(montar(rs));
        }
        return contatos;
    }

    private Contato montar(ResultSet rs) throws SQLException {
        return new Contato(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("telefone1"),
                rs.getString("telefone2"));
    }
}
