package petcare.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import petcare.model.Agendamento;
import petcare.model.Cliente;
import petcare.model.Pet;
import petcare.model.RegraDeNegocioException;
import petcare.model.Servico;
import petcare.model.StatusAgendamento;

/**
 * Acesso à tabela agendamento.
 */
public class AgendamentoDAO {

    private static final String SELECAO =
            "SELECT a.id AS a_id, a.data_hora, a.valor_cobrado, a.status,"
            + " p.id AS p_id, p.nome AS p_nome, p.especie, p.raca, p.data_nascimento,"
            + " c.id AS c_id, c.nome AS c_nome, c.cpf, c.telefone, c.email,"
            + " s.id AS s_id, s.nome AS s_nome, s.descricao, s.preco, s.duracao_minutos"
            + " FROM agendamento a"
            + " JOIN pet p ON p.id = a.id_pet"
            + " JOIN cliente c ON c.id = p.id_cliente"
            + " JOIN servico s ON s.id = a.id_servico";

    /**
     * Grava um novo agendamento e define o id gerado.
     * @throws RegraDeNegocioException se o banco recusar por já existir atendimento ativo no horário (RN03)
     */
    public void inserir(Agendamento a) {
        String sql = "INSERT INTO agendamento (id_pet, id_servico, data_hora, valor_cobrado, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getPet().getId());
            ps.setInt(2, a.getServico().getId());
            ps.setTimestamp(3, Timestamp.valueOf(a.getDataHora()));
            ps.setBigDecimal(4, BigDecimal.valueOf(a.getValorCobrado()).setScale(2, RoundingMode.HALF_UP));
            ps.setString(5, a.getStatus().name());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    a.setId(chaves.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) {
                throw new RegraDeNegocioException("Já existe um agendamento ativo neste horário. Escolha outra hora.", "hora");
            }
            throw ErroDeBancoDeDados.de(e);
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    /**
     * Muda a situação de um atendimento que ainda esteja AGENDADO.
     * @return false se o atendimento não estava mais agendado (por exemplo, outro usuário já o alterou)
     */
    public boolean atualizarStatus(int id, StatusAgendamento novo) {
        String sql = "UPDATE agendamento SET status = ? WHERE id = ? AND status = 'AGENDADO'";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, novo.name());
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    /** Atendimentos de um dia, em ordem de horário. */
    public List<Agendamento> listarPorDia(LocalDate dia) {
        return consultar(" WHERE a.data_hora >= ? AND a.data_hora < ? ORDER BY a.data_hora",
                dia.atStartOfDay(), dia.plusDays(1).atStartOfDay());
    }

    /** Atendimentos concluídos entre duas datas (inclusive), em ordem cronológica. */
    public List<Agendamento> concluidosNoPeriodo(LocalDate inicio, LocalDate fim) {
        return consultar(" WHERE a.status = 'CONCLUIDO' AND a.data_hora >= ? AND a.data_hora < ? ORDER BY a.data_hora",
                inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
    }

    /** RN03: já existe atendimento AGENDADO exatamente neste horário? */
    public boolean existeAtivoNoHorario(LocalDateTime dataHora) {
        String sql = "SELECT 1 FROM agendamento WHERE status = 'AGENDADO' AND data_hora = ? LIMIT 1";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(dataHora));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    private List<Agendamento> consultar(String complemento, LocalDateTime de, LocalDateTime ate) {
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(SELECAO + complemento)) {
            ps.setTimestamp(1, Timestamp.valueOf(de));
            ps.setTimestamp(2, Timestamp.valueOf(ate));
            List<Agendamento> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente tutor = ClienteDAO.lerTutor(rs, "c_id", "c_nome");
                    Pet pet = PetDAO.ler(rs, "p_id", "p_nome");
                    pet.setDono(tutor);
                    Servico servico = ServicoDAO.ler(rs, "s_id", "s_nome");
                    lista.add(new Agendamento(rs.getInt("a_id"), pet, servico, rs.getTimestamp("data_hora").toLocalDateTime(),
                            rs.getBigDecimal("valor_cobrado").doubleValue(), StatusAgendamento.valueOf(rs.getString("status"))));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }
}
