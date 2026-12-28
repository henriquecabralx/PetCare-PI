package petcare.model;

import java.time.LocalDate;

/**
 * Animal de estimação atendido pelo pet shop.
 */
public class Pet {

    private int id;
    private String nome;
    private String especie;
    private String raca;
    private LocalDate dataNascimento;
    private Cliente dono;

    public Pet(int id, String nome, String especie, String raca, LocalDate dataNascimento) {
        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.dataNascimento = dataNascimento;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }
    public String getRaca() { return raca; }
    public void setRaca(String raca) { this.raca = raca; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public Cliente getDono() { return dono; }
    public void setDono(Cliente dono) { this.dono = dono; }

    @Override
    public String toString() {
        return nome + " (" + especie + (raca == null || raca.isBlank() ? "" : ", " + raca) + ")";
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
        return id == ((Pet) o).id;
    }

    @Override
    public int hashCode() {
        return id == 0 ? System.identityHashCode(this) : Integer.hashCode(id);
    }
}
