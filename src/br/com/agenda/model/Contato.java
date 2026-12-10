package br.com.agenda.model;

/**
 * Representa um contato da agenda.
 */
public class Contato {

    private int id;
    private String nome;
    private String email;
    private String telefone1;
    private String telefone2;

    /** Construtor para contatos novos (ainda sem id). */
    
    public Contato(String nome, String email, String telefone1, String telefone2) {
        this(0, nome, email, telefone1, telefone2);
    }

    /** Construtor para contatos que vieram do banco (com id). */
    
    public Contato(int id, String nome, String email, String telefone1, String telefone2) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone1 = telefone1;
        this.telefone2 = telefone2;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone1() {
        return telefone1;
    }

    public void setTelefone1(String telefone1) {
        this.telefone1 = telefone1;
    }

    public String getTelefone2() {
        return telefone2;
    }

    public void setTelefone2(String telefone2) {
        this.telefone2 = telefone2;
    }

    @Override
    public String toString() {
        return "Contato{id=" + id
                + ", nome='" + nome + '\''
                + ", email='" + email + '\''
                + ", telefone1='" + telefone1 + '\''
                + ", telefone2='" + telefone2 + "'}";
    }
}
