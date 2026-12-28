package petcare.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Tutor do animal. Um cliente pode ter vários pets (RN01).
 */
public class Cliente {

    private int id;
    private String nome;
    private String cpf;
    private String telefone;
    private String email;
    private final List<Pet> pets = new ArrayList<>();

    public Cliente(int id, String nome, String cpf, String telefone, String email) {
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF é obrigatório (RN02).");
        }
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
        this.email = email;
    }

    /** Adiciona um pet a este cliente e define o dono do pet. */
    public void adicionarPet(Pet pet) {
        pet.setDono(this);
        pets.add(pet);
    }

    public void removerPet(Pet pet) {
        pets.remove(pet);
        pet.setDono(null);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<Pet> getPets() { return pets; }

    @Override
    public String toString() {
        return nome;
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
        return id == ((Cliente) o).id;
    }

    @Override
    public int hashCode() {
        return id == 0 ? System.identityHashCode(this) : Integer.hashCode(id);
    }
}
