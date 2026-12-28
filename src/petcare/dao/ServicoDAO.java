package petcare.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import petcare.model.Servico;

/**
 * Acesso à tabela servico (catálogo de serviços).
 */
public class ServicoDAO {

    public List<Servico> listar() {
        String sql = "SELECT id, nome, descricao, preco, duracao_minutos FROM servico ORDER BY nome";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<Servico> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(ler(rs, "id", "nome"));
            }
            return lista;
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    public void inserir(Servico s) {
        String sql = "INSERT INTO servico (nome, descricao, preco, duracao_minutos) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, s);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    s.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    public void atualizar(Servico s) {
        String sql = "UPDATE servico SET nome = ?, descricao = ?, preco = ?, duracao_minutos = ? WHERE id = ?";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, s);
            ps.setInt(5, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    public void excluir(int id) {
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement("DELETE FROM servico WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    public boolean existeNome(String nome, int ignorarId) {
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement("SELECT 1 FROM servico WHERE nome = ? AND id <> ? LIMIT 1")) {
            ps.setString(1, nome);
            ps.setInt(2, ignorarId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    public boolean possuiAgendamentos(int idServico) {
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement("SELECT 1 FROM agendamento WHERE id_servico = ? LIMIT 1")) {
            ps.setInt(1, idServico);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    private static void preencher(PreparedStatement ps, Servico s) throws SQLException {
        ps.setString(1, s.getNome());
        ps.setString(2, s.getDescricao());
        ps.setBigDecimal(3, BigDecimal.valueOf(s.getPreco()).setScale(2, RoundingMode.HALF_UP));
        ps.setInt(4, s.getDuracaoMinutos());
    }

    /** Reconstrói um serviço a partir de uma linha de resultado (colunas descricao, preco, duracao_minutos). */
    static Servico ler(ResultSet rs, String colunaId, String colunaNome) throws SQLException {
        return new Servico(rs.getInt(colunaId), rs.getString(colunaNome), rs.getString("descricao"),
                rs.getBigDecimal("preco").doubleValue(), rs.getInt("duracao_minutos"));
    }
}
