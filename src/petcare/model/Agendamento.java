package petcare.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Atendimento marcado para um pet em determinado horário.
 */
public class Agendamento {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private final Pet pet;
    private final Servico servico;
    private final LocalDateTime dataHora;
    private final double valorCobrado; // RN05: preço "congelado" na criação
    private StatusAgendamento status;

    public Agendamento(int id, Pet pet, Servico servico, LocalDateTime dataHora) {
        this.id = id;
        this.pet = pet;
        this.servico = servico;
        this.dataHora = dataHora;
        this.valorCobrado = servico.getPreco();
        this.status = StatusAgendamento.AGENDADO;
    }

    /** Reconstrói um agendamento já gravado no banco (preço e situação vêm do registro). */
    public Agendamento(int id, Pet pet, Servico servico, LocalDateTime dataHora, double valorCobrado, StatusAgendamento status) {
        this.id = id;
        this.pet = pet;
        this.servico = servico;
        this.dataHora = dataHora;
        this.valorCobrado = valorCobrado;
        this.status = status;
    }

    /** Conclui o atendimento (RN04). */
    public void concluir() {
        exigirAgendado();
        status = StatusAgendamento.CONCLUIDO;
    }

    /** Cancela o atendimento (RN04). */
    public void cancelar() {
        exigirAgendado();
        status = StatusAgendamento.CANCELADO;
    }

    private void exigirAgendado() {
        if (status != StatusAgendamento.AGENDADO) {
            throw new RegraDeNegocioException("Só é possível alterar atendimentos com situação \"Agendado\" (RN04).");
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Pet getPet() { return pet; }
    public Cliente getTutor() { return pet.getDono(); }
    public Servico getServico() { return servico; }
    public LocalDateTime getDataHora() { return dataHora; }
    public double getValorCobrado() { return valorCobrado; }
    public StatusAgendamento getStatus() { return status; }

    @Override
    public String toString() {
        return String.format("#%d | %s | %s | %s | R$ %.2f | %s",
                id, dataHora.format(FORMATO), pet.getNome(), servico.getNome(), valorCobrado, status);
    }

    /** Dois objetos já gravados no banco são iguais quando têm o mesmo id. */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass() || id == 0) {
            return false;
        }
        return id == ((Agendamento) o).id;
    }

    @Override
    public int hashCode() {
        return id == 0 ? System.identityHashCode(this) : Integer.hashCode(id);
    }
}
