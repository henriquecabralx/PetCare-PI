package petcare.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import petcare.model.Agendamento;
import petcare.model.Pet;
import petcare.model.Servico;
import petcare.model.StatusAgendamento;

/**
 * Controla os agendamentos e aplica as regras de negócio (RN03, RN06).
 * Nesta etapa os dados ficam em memória; nas próximas serão gravados no MySQL.
 */
public class Agenda {

    private final List<Agendamento> agendamentos = new ArrayList<>();
    private int proximoId = 1;

    /**
     * RF04: cria um agendamento.
     * @throws IllegalArgumentException se a data for passada (RN06) ou o horário estiver ocupado (RN03)
     */
    public Agendamento agendar(Pet pet, Servico servico, LocalDateTime dataHora) {
        if (dataHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Não é permitido agendar em data/hora passada (RN06).");
        }
        for (Agendamento a : agendamentos) {
            if (a.getStatus() == StatusAgendamento.AGENDADO && a.getDataHora().equals(dataHora)) {
                throw new IllegalArgumentException("Já existe um agendamento ativo neste horário (RN03).");
            }
        }
        Agendamento novo = new Agendamento(proximoId++, pet, servico, dataHora);
        agendamentos.add(novo);
        return novo;
    }

    /** RF05: lista a agenda de um dia. */
    public List<Agendamento> listarPorDia(LocalDate dia) {
        List<Agendamento> resultado = new ArrayList<>();
        for (Agendamento a : agendamentos) {
            if (a.getDataHora().toLocalDate().equals(dia)) {
                resultado.add(a);
            }
        }
        resultado.sort((x, y) -> x.getDataHora().compareTo(y.getDataHora()));
        return resultado;
    }

    /** RF08 (simplificado): soma dos valores dos atendimentos concluídos. */
    public double calcularFaturamento() {
        double total = 0;
        for (Agendamento a : agendamentos) {
            if (a.getStatus() == StatusAgendamento.CONCLUIDO) {
                total += a.getValorCobrado();
            }
        }
        return total;
    }
}
