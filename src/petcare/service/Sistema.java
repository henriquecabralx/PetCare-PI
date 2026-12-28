package petcare.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import petcare.model.Agendamento;
import petcare.model.Cliente;
import petcare.model.Pet;
import petcare.model.RegraDeNegocioException;
import petcare.model.Servico;

/**
 * Reúne os dados do pet shop e as regras de cadastro (RN01, RN02, RN05, RN07).
 * Nesta etapa os dados são mantidos em memória; as mesmas operações serão
 * ligadas ao banco MySQL na etapa seguinte.
 */
public class Sistema {

    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Servico> servicos = new ArrayList<>();
    private final Agenda agenda = new Agenda();
    private int proximoCliente = 1;
    private int proximoPet = 1;
    private int proximoServico = 1;

    public Agenda getAgenda() {
        return agenda;
    }

    // ---------------------------------------------------------------- clientes

    /** Lista todos os clientes em ordem alfabética. */
    public List<Cliente> getClientes() {
        List<Cliente> copia = new ArrayList<>(clientes);
        copia.sort(Comparator.comparing(c -> c.getNome().toLowerCase(Locale.ROOT)));
        return copia;
    }

    /** Busca por parte do nome ou do CPF. Texto vazio devolve todos. */
    public List<Cliente> buscarClientes(String termo) {
        String t = termo == null ? "" : termo.trim().toLowerCase(Locale.ROOT);
        String digitos = Validacao.somenteDigitos(t);
        List<Cliente> resultado = new ArrayList<>();
        for (Cliente c : getClientes()) {
            boolean porNome = c.getNome().toLowerCase(Locale.ROOT).contains(t);
            boolean porCpf = !digitos.isEmpty() && Validacao.somenteDigitos(c.getCpf()).contains(digitos);
            if (t.isEmpty() || porNome || porCpf) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    /** RF01: cadastra um cliente. */
    public Cliente cadastrarCliente(String nome, String cpf, String telefone, String email) {
        validarCliente(null, nome, cpf, telefone, email);
        Cliente c = new Cliente(proximoCliente++, nome.trim(), Validacao.formatarCpf(cpf), vazioParaNulo(telefone), vazioParaNulo(email));
        clientes.add(c);
        return c;
    }

    /** RF01: altera os dados de um cliente. */
    public void atualizarCliente(Cliente cliente, String nome, String cpf, String telefone, String email) {
        validarCliente(cliente, nome, cpf, telefone, email);
        cliente.setNome(nome.trim());
        cliente.setCpf(Validacao.formatarCpf(cpf));
        cliente.setTelefone(vazioParaNulo(telefone));
        cliente.setEmail(vazioParaNulo(email));
    }

    /** RF01: exclui um cliente. RN07: não é possível se algum pet dele tiver atendimentos. */
    public void excluirCliente(Cliente cliente) {
        for (Pet p : cliente.getPets()) {
            if (agenda.possuiAgendamentos(p)) {
                throw new RegraDeNegocioException("Este cliente não pode ser excluído porque possui atendimentos registrados (RN07).");
            }
        }
        clientes.remove(cliente);
    }

    private void validarCliente(Cliente atual, String nome, String cpf, String telefone, String email) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Informe o nome do cliente.", "nome");
        }
        if (cpf == null || cpf.isBlank()) {
            throw new RegraDeNegocioException("Informe o CPF do cliente (RN02).", "cpf");
        }
        if (!Validacao.cpfValido(cpf)) {
            throw new RegraDeNegocioException("O CPF informado não é válido. Confira os números.", "cpf");
        }
        String digitos = Validacao.somenteDigitos(cpf);
        for (Cliente c : clientes) {
            if (c != atual && Validacao.somenteDigitos(c.getCpf()).equals(digitos)) {
                throw new RegraDeNegocioException("Já existe um cliente cadastrado com este CPF (RN02).", "cpf");
            }
        }
        if (telefone != null && !telefone.isBlank() && !Validacao.telefoneValido(telefone)) {
            throw new RegraDeNegocioException("O telefone deve ter DDD e 8 ou 9 dígitos. Exemplo: (81) 99999-1111.", "telefone");
        }
        if (email != null && !email.isBlank() && !Validacao.emailValido(email.trim())) {
            throw new RegraDeNegocioException("O e-mail informado não parece correto. Exemplo: nome@email.com.", "email");
        }
    }

    // -------------------------------------------------------------------- pets

    /** RF02: cadastra um pet para o cliente (RN01). */
    public Pet adicionarPet(Cliente dono, String nome, String especie, String raca, LocalDate nascimento) {
        validarPet(nome, especie, nascimento);
        Pet p = new Pet(proximoPet++, nome.trim(), especie.trim(), vazioParaNulo(raca), nascimento);
        dono.adicionarPet(p);
        return p;
    }

    public void atualizarPet(Pet pet, String nome, String especie, String raca, LocalDate nascimento) {
        validarPet(nome, especie, nascimento);
        pet.setNome(nome.trim());
        pet.setEspecie(especie.trim());
        pet.setRaca(vazioParaNulo(raca));
        pet.setDataNascimento(nascimento);
    }

    public void removerPet(Pet pet) {
        if (agenda.possuiAgendamentos(pet)) {
            throw new RegraDeNegocioException("Este pet não pode ser removido porque possui atendimentos registrados.");
        }
        pet.getDono().removerPet(pet);
    }

    private void validarPet(String nome, String especie, LocalDate nascimento) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Informe o nome do pet.", "nome");
        }
        if (especie == null || especie.isBlank()) {
            throw new RegraDeNegocioException("Informe a espécie do pet. Exemplo: Cachorro ou Gato.", "especie");
        }
        if (nascimento != null && nascimento.isAfter(LocalDate.now())) {
            throw new RegraDeNegocioException("A data de nascimento não pode estar no futuro.", "nascimento");
        }
    }

    // ---------------------------------------------------------------- serviços

    public List<Servico> getServicos() {
        List<Servico> copia = new ArrayList<>(servicos);
        copia.sort(Comparator.comparing(s -> s.getNome().toLowerCase(Locale.ROOT)));
        return copia;
    }

    /** RF03: cadastra um serviço do catálogo. */
    public Servico cadastrarServico(String nome, String descricao, double preco, int duracaoMinutos) {
        validarServico(nome, preco, duracaoMinutos);
        Servico s = new Servico(proximoServico++, nome.trim(), vazioParaNulo(descricao), preco, duracaoMinutos);
        servicos.add(s);
        return s;
    }

    /** RF03: altera um serviço. Agendamentos já feitos mantêm o preço antigo (RN05). */
    public void atualizarServico(Servico servico, String nome, String descricao, double preco, int duracaoMinutos) {
        validarServico(nome, preco, duracaoMinutos);
        servico.setNome(nome.trim());
        servico.setDescricao(vazioParaNulo(descricao));
        servico.setPreco(preco);
        servico.setDuracaoMinutos(duracaoMinutos);
    }

    public void excluirServico(Servico servico) {
        if (agenda.possuiAgendamentos(servico)) {
            throw new RegraDeNegocioException("Este serviço não pode ser excluído porque já foi usado em atendimentos.");
        }
        servicos.remove(servico);
    }

    private void validarServico(String nome, double preco, int duracao) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Informe o nome do serviço.", "nome");
        }
        if (preco <= 0) {
            throw new RegraDeNegocioException("O preço deve ser maior que zero.", "preco");
        }
        if (duracao <= 0) {
            throw new RegraDeNegocioException("A duração deve ser de pelo menos 1 minuto.", "duracao");
        }
    }

    private static String vazioParaNulo(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    // ------------------------------------------------------------------ exemplo

    /** Cria o sistema já preenchido com dados de exemplo, para demonstração. */
    public static Sistema comDadosDeExemplo() {
        Sistema s = new Sistema();
        Cliente maria = s.cadastrarCliente("Maria Souza", "529.982.247-25", "(81) 99999-1111", "maria@email.com");
        Cliente joao = s.cadastrarCliente("João Pereira", "111.444.777-35", "(81) 98888-2222", "joao@email.com");
        Cliente ana = s.cadastrarCliente("Ana Lima", "390.533.447-05", "(81) 97777-3333", "ana@email.com");
        Cliente carlos = s.cadastrarCliente("Carlos Dias", "168.995.350-09", "(81) 96666-4444", null);
        s.cadastrarCliente("Paula Nunes", "746.251.830-90", "(81) 95555-5555", "paula@email.com");

        Pet thor = s.adicionarPet(maria, "Thor", "Cachorro", "Golden Retriever", LocalDate.of(2021, 3, 10));
        Pet mimi = s.adicionarPet(maria, "Mimi", "Gato", "Siamês", LocalDate.of(2022, 7, 5));
        Pet bidu = s.adicionarPet(joao, "Bidu", "Cachorro", "Poodle", LocalDate.of(2020, 1, 15));
        Pet luna = s.adicionarPet(ana, "Luna", "Cachorro", "Shih Tzu", LocalDate.of(2019, 11, 2));
        Pet rex = s.adicionarPet(carlos, "Rex", "Cachorro", "Labrador", LocalDate.of(2018, 5, 20));

        Servico banho = s.cadastrarServico("Banho", "Banho completo com secagem", 50.00, 60);
        Servico tosa = s.cadastrarServico("Tosa", "Tosa higiênica", 40.00, 45);
        Servico combo = s.cadastrarServico("Banho + Tosa", "Pacote completo", 80.00, 100);
        s.cadastrarServico("Corte de unhas", "Aparar e lixar", 15.00, 15);

        Agenda ag = s.getAgenda();
        LocalDate hoje = LocalDate.now();
        // histórico dos últimos dias (todos concluídos), para o relatório de faturamento
        Object[][] historico = {
            {9, thor, banho, 9}, {8, luna, tosa, 14}, {7, rex, banho, 10}, {6, bidu, combo, 11},
            {5, mimi, tosa, 15}, {4, thor, combo, 9}, {3, luna, banho, 16}, {2, rex, tosa, 10}, {1, bidu, banho, 14}
        };
        for (Object[] h : historico) {
            LocalDateTime quando = LocalDateTime.of(hoje.minusDays((Integer) h[0]), LocalTime.of((Integer) h[3], 0));
            ag.registrarHistorico((Pet) h[1], (Servico) h[2], quando).concluir();
        }
        // agenda de hoje
        ag.registrarHistorico(thor, banho, LocalDateTime.of(hoje, LocalTime.of(9, 0))).concluir();
        ag.registrarHistorico(mimi, tosa, LocalDateTime.of(hoje, LocalTime.of(10, 0))).cancelar();
        ag.registrarHistorico(bidu, banho, LocalDateTime.of(hoje, LocalTime.of(11, 30)));
        ag.registrarHistorico(luna, tosa, LocalDateTime.of(hoje, LocalTime.of(14, 0)));
        ag.registrarHistorico(rex, banho, LocalDateTime.of(hoje, LocalTime.of(15, 30)));
        return s;
    }
}
