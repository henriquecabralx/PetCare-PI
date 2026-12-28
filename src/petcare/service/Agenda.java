package petcare.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import petcare.model.Agendamento;
import petcare.model.Pet;
import petcare.model.RegraDeNegocioException;
import petcare.model.Servico;
import petcare.model.StatusAgendamento;

/**
 * Controla os agendamentos e aplica as regras de negócio (RN03, RN06).
 * Nesta etapa os dados ficam em memória; na próxima serão gravados no MySQL.
 */
public class Agenda {

    private final List<Agendamento> agendamentos = new ArrayList<>();
    private int proximoId = 1;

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
        for (Agendamento a : agendamentos) {
            if (a.getStatus() == StatusAgendamento.AGENDADO && a.getDataHora().equals(dataHora)) {
                throw new RegraDeNegocioException("Já existe um agendamento ativo neste horário. Escolha outra hora.", "hora");
            }
        }
        return registrar(pet, servico, dataHora);
    }

    /** Registra um atendimento sem validar a data; usado apenas para carregar o histórico de exemplo. */
    public Agendamento registrarHistorico(Pet pet, Servico servico, LocalDateTime dataHora) {
        return registrar(pet, servico, dataHora);
    }

    private Agendamento registrar(Pet pet, Servico servico, LocalDateTime dataHora) {
        Agendamento novo = new Agendamento(proximoId++, pet, servico, dataHora);
        agendamentos.add(novo);
        return novo;
    }

    /** RF05: lista a agenda de um dia, em ordem de horário. */
    public List<Agendamento> listarPorDia(LocalDate dia) {
        List<Agendamento> resultado = new ArrayList<>();
        for (Agendamento a : agendamentos) {
            if (a.getDataHora().toLocalDate().equals(dia)) {
                resultado.add(a);
            }
        }
        resultado.sort(Comparator.comparing(Agendamento::getDataHora));
        return resultado;
    }

    /** RF08: atendimentos concluídos entre duas datas (inclusive), em ordem cronológica. */
    public List<Agendamento> concluidosNoPeriodo(LocalDate inicio, LocalDate fim) {
        List<Agendamento> resultado = new ArrayList<>();
        for (Agendamento a : agendamentos) {
            LocalDate d = a.getDataHora().toLocalDate();
            if (a.getStatus() == StatusAgendamento.CONCLUIDO && !d.isBefore(inicio) && !d.isAfter(fim)) {
                resultado.add(a);
            }
        }
        resultado.sort(Comparator.comparing(Agendamento::getDataHora));
        return resultado;
    }

    /** Soma dos valores dos atendimentos concluídos entre duas datas (inclusive). */
    public double faturamento(LocalDate inicio, LocalDate fim) {
        double total = 0;
        for (Agendamento a : concluidosNoPeriodo(inicio, fim)) {
            total += a.getValorCobrado();
        }
        return total;
    }

    /** Soma dos valores dos atendimentos concluídos (todas as datas). */
    public double calcularFaturamento() {
        return faturamento(LocalDate.MIN, LocalDate.MAX);
    }

    public boolean possuiAgendamentos(Pet pet) {
        for (Agendamento a : agendamentos) {
            if (a.getPet() == pet) {
                return true;
            }
        }
        return false;
    }

    public boolean possuiAgendamentos(Servico servico) {
        for (Agendamento a : agendamentos) {
            if (a.getServico() == servico) {
                return true;
            }
        }
        return false;
    }

    public List<Agendamento> getAgendamentos() {
        return Collections.unmodifiableList(agendamentos);
    }
}
