package petcare.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import petcare.model.Cliente;

/**
 * Acesso à tabela cliente (e aos pets de cada cliente).
 */
public class ClienteDAO {

    /** Lista os clientes (com seus pets) cujo nome ou CPF contém o termo. Termo vazio lista todos. */
    public List<Cliente> listar(String termo) {
        String t = termo == null ? "" : termo.trim();
        String digitos = t.replaceAll("\\D", "");
        String sql = "SELECT c.id AS c_id, c.nome AS c_nome, c.cpf, c.telefone, c.email,"
                + " p.id AS p_id, p.nome AS p_nome, p.especie, p.raca, p.data_nascimento"
                + " FROM cliente c LEFT JOIN pet p ON p.id_cliente = c.id"
                + " WHERE c.nome LIKE ? OR (? <> '' AND REPLACE(REPLACE(c.cpf, '.', ''), '-', '') LIKE ?)"
                + " ORDER BY c.nome, c.id, p.nome";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + escapar(t) + "%");
            ps.setString(2, digitos);
            ps.setString(3, "%" + digitos + "%");
            Map<Integer, Cliente> clientes = new LinkedHashMap<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("c_id");
                    Cliente c = clientes.get(id);
                    if (c == null) {
                        c = new Cliente(id, rs.getString("c_nome"), rs.getString("cpf"), rs.getString("telefone"), rs.getString("email"));
                        clientes.put(id, c);
                    }
                    if (rs.getInt("p_id") != 0) {
                        c.adicionarPet(PetDAO.ler(rs, "p_id", "p_nome"));
                    }
                }
            }
            return new ArrayList<>(clientes.values());
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    /** Grava um novo cliente e define o id gerado pelo banco. */
    public void inserir(Cliente c) {
        String sql = "INSERT INTO cliente (nome, cpf, telefone, email) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, c);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    c.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    public void atualizar(Cliente c) {
        String sql = "UPDATE cliente SET nome = ?, cpf = ?, telefone = ?, email = ? WHERE id = ?";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, c);
            ps.setInt(5, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    /** Exclui o cliente; os pets dele são excluídos junto (ON DELETE CASCADE). */
    public void excluir(int id) {
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement("DELETE FROM cliente WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    /** RN02: confere se o CPF (no formato 000.000.000-00) já pertence a outro cliente. */
    public boolean existeCpf(String cpfFormatado, int ignorarId) {
        return existe("SELECT 1 FROM cliente WHERE cpf = ? AND id <> ? LIMIT 1", cpfFormatado, ignorarId);
    }

    /** RN07: algum pet do cliente tem atendimentos? */
    public boolean possuiAgendamentos(int idCliente) {
        return existe("SELECT 1 FROM agendamento a JOIN pet p ON p.id = a.id_pet WHERE p.id_cliente = ? LIMIT 1", null, idCliente);
    }

    private boolean existe(String sql, String texto, int numero) {
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            if (texto != null) {
                ps.setString(i++, texto);
            }
            ps.setInt(i, numero);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    private static void preencher(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNome());
        ps.setString(2, c.getCpf());
        ps.setString(3, c.getTelefone());
        ps.setString(4, c.getEmail());
    }

    /** Escapa os curingas do LIKE para que o texto digitado seja buscado literalmente. */
    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** Usado por outros DAOs para reconstruir o tutor a partir de uma linha de resultado. */
    static Cliente lerTutor(ResultSet rs, String id, String nome) throws SQLException {
        return new Cliente(rs.getInt(id), rs.getString(nome), rs.getString("cpf"), rs.getString("telefone"), rs.getString("email"));
    }
}
