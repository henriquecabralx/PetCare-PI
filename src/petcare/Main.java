package petcare;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import petcare.model.Agendamento;
import petcare.model.Cliente;
import petcare.model.Pet;
import petcare.model.Servico;
import petcare.service.Agenda;

/**
 * Protótipo da Etapa 1: demonstra o fluxo de agendamento (RF04, RF05, RF06 e RF08)
 * e as regras de negócio RN03, RN04 e RN06, com dados em memória.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== PetCare - Protótipo de Agendamento ===\n");

        // Cadastros de exemplo (RF01, RF02, RF03)
        Cliente maria = new Cliente(1, "Maria Souza", "123.456.789-00", "(81) 99999-1111", "maria@email.com");
        Pet thor = new Pet(1, "Thor", "Cachorro", "Golden Retriever", LocalDate.of(2021, 3, 10));
        Pet mimi = new Pet(2, "Mimi", "Gato", "Siamês", LocalDate.of(2022, 7, 5));
        maria.adicionarPet(thor);
        maria.adicionarPet(mimi);

        Servico banho = new Servico(1, "Banho", "Banho completo com secagem", 50.00, 60);
        Servico tosa = new Servico(2, "Tosa", "Tosa higiênica", 40.00, 45);

        System.out.println("Cliente: " + maria);
        for (Pet p : maria.getPets()) {
            System.out.println("  Pet: " + p);
        }
        System.out.println("Serviços: " + banho + " | " + tosa + "\n");

        // Agendamentos (RF04)
        Agenda agenda = new Agenda();
        LocalDate amanha = LocalDate.now().plusDays(1);
        LocalDateTime nove = LocalDateTime.of(amanha, LocalTime.of(9, 0));
        LocalDateTime dez = LocalDateTime.of(amanha, LocalTime.of(10, 0));

        Agendamento a1 = agenda.agendar(thor, banho, nove);
        Agendamento a2 = agenda.agendar(mimi, tosa, dez);
        System.out.println("Agendamentos criados com sucesso.");

        // Teste das regras de negócio
        tentarAgendar(agenda, mimi, banho, nove, "mesmo horário (RN03)");
        tentarAgendar(agenda, mimi, banho, LocalDateTime.now().minusDays(1), "data passada (RN06)");

        // Agenda do dia (RF05)
        System.out.println("\nAgenda de " + amanha + ":");
        for (Agendamento a : agenda.listarPorDia(amanha)) {
            System.out.println("  " + a);
        }

        // Concluir e cancelar (RF06)
        a1.concluir();
        a2.cancelar();
        System.out.println("\nApós concluir #1 e cancelar #2:");
        for (Agendamento a : agenda.listarPorDia(amanha)) {
            System.out.println("  " + a);
        }

        try {
            a1.cancelar();
        } catch (IllegalStateException e) {
            System.out.println("\nTentativa de cancelar atendimento já concluído: " + e.getMessage());
        }

        // Faturamento (RF08)
        System.out.printf("%nFaturamento (atendimentos concluídos): R$ %.2f%n", agenda.calcularFaturamento());
    }

    private static void tentarAgendar(Agenda agenda, Pet pet, Servico servico, LocalDateTime quando, String motivo) {
        try {
            agenda.agendar(pet, servico, quando);
        } catch (IllegalArgumentException e) {
            System.out.println("Recusado [" + motivo + "]: " + e.getMessage());
        }
    }
}
