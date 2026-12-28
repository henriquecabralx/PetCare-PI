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
    public String getRaca() { return raca; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public Cliente getDono() { return dono; }
    public void setDono(Cliente dono) { this.dono = dono; }

    @Override
    public String toString() {
        return nome + " (" + especie + ", " + raca + ")";
    }
}
