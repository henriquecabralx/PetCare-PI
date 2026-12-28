package petcare.service;

import java.time.LocalDate;
import java.util.List;
import petcare.dao.AgendamentoDAO;
import petcare.dao.ClienteDAO;
import petcare.dao.PetDAO;
import petcare.dao.ServicoDAO;
import petcare.model.Cliente;
import petcare.model.Pet;
import petcare.model.RegraDeNegocioException;
import petcare.model.Servico;

/**
 * Cadastros do pet shop e suas regras (RN01, RN02, RN05, RN07). Valida os dados e
 * grava no MySQL por meio dos DAOs. As telas conversam apenas com esta classe e com a Agenda.
 */
public class Sistema {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final PetDAO petDAO = new PetDAO();
    private final ServicoDAO servicoDAO = new ServicoDAO();
    private final Agenda agenda = new Agenda(new AgendamentoDAO());

    public Agenda getAgenda() {
        return agenda;
    }

    // ---------------------------------------------------------------- clientes

    /** Lista todos os clientes (com seus pets) em ordem alfabética. */
    public List<Cliente> getClientes() {
        return clienteDAO.listar("");
    }

    /** Busca por parte do nome ou do CPF. Texto vazio devolve todos. */
    public List<Cliente> buscarClientes(String termo) {
        return clienteDAO.listar(termo);
    }

    /** RF01: cadastra um cliente. */
    public Cliente cadastrarCliente(String nome, String cpf, String telefone, String email) {
        validarCliente(0, nome, cpf, telefone, email);
        Cliente c = new Cliente(0, nome.trim(), Validacao.formatarCpf(cpf), vazioParaNulo(telefone), vazioParaNulo(email));
        clienteDAO.inserir(c);
        return c;
    }

    /** RF01: altera os dados de um cliente. */
    public void atualizarCliente(Cliente cliente, String nome, String cpf, String telefone, String email) {
        validarCliente(cliente.getId(), nome, cpf, telefone, email);
        Cliente novo = new Cliente(cliente.getId(), nome.trim(), Validacao.formatarCpf(cpf), vazioParaNulo(telefone), vazioParaNulo(email));
        clienteDAO.atualizar(novo);
        cliente.setNome(novo.getNome());
        cliente.setCpf(novo.getCpf());
        cliente.setTelefone(novo.getTelefone());
        cliente.setEmail(novo.getEmail());
    }

    /** RF01: exclui um cliente e seus pets. RN07: não é possível se algum pet dele tiver atendimentos. */
    public void excluirCliente(Cliente cliente) {
        if (clienteDAO.possuiAgendamentos(cliente.getId())) {
            throw new RegraDeNegocioException("Este cliente não pode ser excluído porque possui atendimentos registrados (RN07).");
        }
        clienteDAO.excluir(cliente.getId());
    }

    private void validarCliente(int idAtual, String nome, String cpf, String telefone, String email) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Informe o nome do cliente.", "nome");
        }
        if (cpf == null || cpf.isBlank()) {
            throw new RegraDeNegocioException("Informe o CPF do cliente (RN02).", "cpf");
        }
        if (!Validacao.cpfValido(cpf)) {
            throw new RegraDeNegocioException("O CPF informado não é válido. Confira os números.", "cpf");
        }
        if (clienteDAO.existeCpf(Validacao.formatarCpf(cpf), idAtual)) {
            throw new RegraDeNegocioException("Já existe um cliente cadastrado com este CPF (RN02).", "cpf");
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
        Pet p = new Pet(0, nome.trim(), especie.trim(), vazioParaNulo(raca), nascimento);
        p.setDono(dono);
        petDAO.inserir(p);
        dono.adicionarPet(p);
        return p;
    }

    public void atualizarPet(Pet pet, String nome, String especie, String raca, LocalDate nascimento) {
        validarPet(nome, especie, nascimento);
        Pet novo = new Pet(pet.getId(), nome.trim(), especie.trim(), vazioParaNulo(raca), nascimento);
        petDAO.atualizar(novo);
        pet.setNome(novo.getNome());
        pet.setEspecie(novo.getEspecie());
        pet.setRaca(novo.getRaca());
        pet.setDataNascimento(novo.getDataNascimento());
    }

    public void removerPet(Pet pet) {
        if (petDAO.possuiAgendamentos(pet.getId())) {
            throw new RegraDeNegocioException("Este pet não pode ser removido porque possui atendimentos registrados.");
        }
        petDAO.excluir(pet.getId());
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
        return servicoDAO.listar();
    }

    /** RF03: cadastra um serviço do catálogo. */
    public Servico cadastrarServico(String nome, String descricao, double preco, int duracaoMinutos) {
        validarServico(0, nome, preco, duracaoMinutos);
        Servico s = new Servico(0, nome.trim(), vazioParaNulo(descricao), preco, duracaoMinutos);
        servicoDAO.inserir(s);
        return s;
    }

    /** RF03: altera um serviço. Agendamentos já feitos mantêm o preço antigo (RN05). */
    public void atualizarServico(Servico servico, String nome, String descricao, double preco, int duracaoMinutos) {
        validarServico(servico.getId(), nome, preco, duracaoMinutos);
        Servico novo = new Servico(servico.getId(), nome.trim(), vazioParaNulo(descricao), preco, duracaoMinutos);
        servicoDAO.atualizar(novo);
        servico.setNome(novo.getNome());
        servico.setDescricao(novo.getDescricao());
        servico.setPreco(novo.getPreco());
        servico.setDuracaoMinutos(novo.getDuracaoMinutos());
    }

    public void excluirServico(Servico servico) {
        if (servicoDAO.possuiAgendamentos(servico.getId())) {
            throw new RegraDeNegocioException("Este serviço não pode ser excluído porque já foi usado em atendimentos.");
        }
        servicoDAO.excluir(servico.getId());
    }

    private void validarServico(int idAtual, String nome, double preco, int duracao) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Informe o nome do serviço.", "nome");
        }
        if (preco <= 0) {
            throw new RegraDeNegocioException("O preço deve ser maior que zero.", "preco");
        }
        if (duracao <= 0) {
            throw new RegraDeNegocioException("A duração deve ser de pelo menos 1 minuto.", "duracao");
        }
        if (servicoDAO.existeNome(nome.trim(), idAtual)) {
            throw new RegraDeNegocioException("Já existe um serviço com este nome.", "nome");
        }
    }

    private static String vazioParaNulo(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
