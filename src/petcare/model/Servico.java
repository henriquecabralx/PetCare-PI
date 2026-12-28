package petcare.model;

/**
 * Serviço do catálogo do pet shop (banho, tosa, etc.).
 */
public class Servico {

    private int id;
    private String nome;
    private String descricao;
    private double preco;
    private int duracaoMinutos;

    public Servico(int id, String nome, String descricao, double preco, int duracaoMinutos) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.duracaoMinutos = duracaoMinutos;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }
    public int getDuracaoMinutos() { return duracaoMinutos; }
    public void setDuracaoMinutos(int duracaoMinutos) { this.duracaoMinutos = duracaoMinutos; }

    @Override
    public String toString() {
        return String.format("%s - R$ %.2f", nome, preco);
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
        return id == ((Servico) o).id;
    }

    @Override
    public int hashCode() {
        return id == 0 ? System.identityHashCode(this) : Integer.hashCode(id);
    }
}
