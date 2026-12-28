package petcare.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import petcare.dao.AgendamentoDAO;
import petcare.model.Agendamento;
import petcare.model.Pet;
import petcare.model.RegraDeNegocioException;
import petcare.model.Servico;
import petcare.model.StatusAgendamento;

/**
 * Regras dos agendamentos (RN03, RN04, RN05, RN06). Os dados ficam no MySQL, via AgendamentoDAO.
 */
public class Agenda {

    private final AgendamentoDAO dao;

    public Agenda(AgendamentoDAO dao) {
        this.dao = dao;
    }

    /**
     * RF04: cria um agendamento validando as regras de negócio.
     * @throws RegraDeNegocioException se faltar dado, se a data for passada (RN06) ou se o horário estiver ocupado (RN03)
     */
    public Agendamento agendar(Pet pet, Servico servico, LocalDateTime dataHora) {
        if (pet == null) {
            throw new RegraDeNegocioException("Escolha o pet que será atendido.", "pet");
        }
        if (servico == null) {
            throw new RegraDeNegocioException("Escolha o serviço.", "servico");
        }
        if (dataHora == null) {
            throw new RegraDeNegocioException("Informe a data e a hora do atendimento.", "data");
        }
        if (dataHora.isBefore(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES))) {
            throw new RegraDeNegocioException("Não é possível agendar em data ou hora que já passaram. Escolha um horário futuro.", "hora");
        }
        if (dao.existeAtivoNoHorario(dataHora)) {
            throw new RegraDeNegocioException("Já existe um agendamento ativo neste horário. Escolha outra hora.", "hora");
        }
        Agendamento novo = new Agendamento(0, pet, servico, dataHora); // RN05: o preço atual fica registrado
        dao.inserir(novo);
        return novo;
    }

    /** RF06: conclui um atendimento agendado (RN04). */
    public void concluir(Agendamento a) {
        alterarSituacao(a, StatusAgendamento.CONCLUIDO);
    }

    /** RF06: cancela um atendimento agendado (RN04). */
    public void cancelar(Agendamento a) {
        alterarSituacao(a, StatusAgendamento.CANCELADO);
    }

    private void alterarSituacao(Agendamento a, StatusAgendamento nova) {
        if (a.getStatus() != StatusAgendamento.AGENDADO) {
            throw new RegraDeNegocioException("Só é possível alterar atendimentos com situação \"Agendado\" (RN04).");
        }
        // grava primeiro; se outro usuário já alterou este atendimento, o banco não atualiza nenhuma linha
        if (!dao.atualizarStatus(a.getId(), nova)) {
            throw new RegraDeNegocioException("Este atendimento já foi alterado por outro usuário. Atualize a tela para ver a situação atual.");
        }
        if (nova == StatusAgendamento.CONCLUIDO) {
            a.concluir();
        } else {
            a.cancelar();
        }
    }

    /** RF05: lista a agenda de um dia, em ordem de horário. */
    public List<Agendamento> listarPorDia(LocalDate dia) {
        return dao.listarPorDia(dia);
    }

    /** RF08: atendimentos concluídos entre duas datas (inclusive), em ordem cronológica. */
    public List<Agendamento> concluidosNoPeriodo(LocalDate inicio, LocalDate fim) {
        return dao.concluidosNoPeriodo(inicio, fim);
    }

    /** RF08: soma dos valores dos atendimentos concluídos entre duas datas (inclusive). */
    public double faturamento(LocalDate inicio, LocalDate fim) {
        double total = 0;
        for (Agendamento a : concluidosNoPeriodo(inicio, fim)) {
            total += a.getValorCobrado();
        }
        return total;
    }
}
