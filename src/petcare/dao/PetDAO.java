package petcare.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import petcare.model.Pet;

/**
 * Acesso à tabela pet.
 */
public class PetDAO {

    /** Grava um novo pet (o dono já deve estar definido e salvo) e define o id gerado. */
    public void inserir(Pet p) {
        String sql = "INSERT INTO pet (nome, especie, raca, data_nascimento, id_cliente) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, p);
            ps.setInt(5, p.getDono().getId());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    p.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    public void atualizar(Pet p) {
        String sql = "UPDATE pet SET nome = ?, especie = ?, raca = ?, data_nascimento = ? WHERE id = ?";
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, p);
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    public void excluir(int id) {
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement("DELETE FROM pet WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    /** O pet tem atendimentos registrados? */
    public boolean possuiAgendamentos(int idPet) {
        try (Connection con = Conexao.obter(); PreparedStatement ps = con.prepareStatement("SELECT 1 FROM agendamento WHERE id_pet = ? LIMIT 1")) {
            ps.setInt(1, idPet);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw ErroDeBancoDeDados.de(e);
        }
    }

    private static void preencher(PreparedStatement ps, Pet p) throws SQLException {
        ps.setString(1, p.getNome());
        ps.setString(2, p.getEspecie());
        ps.setString(3, p.getRaca());
        if (p.getDataNascimento() == null) {
            ps.setNull(4, Types.DATE);
        } else {
            ps.setDate(4, Date.valueOf(p.getDataNascimento()));
        }
    }

    /** Reconstrói um pet a partir de uma linha de resultado (colunas especie, raca, data_nascimento). */
    static Pet ler(ResultSet rs, String colunaId, String colunaNome) throws SQLException {
        Date nascimento = rs.getDate("data_nascimento");
        return new Pet(rs.getInt(colunaId), rs.getString(colunaNome), rs.getString("especie"), rs.getString("raca"),
                nascimento == null ? null : nascimento.toLocalDate());
    }
}
