package modelo;

public class GerenteArmazem extends Usuario {
    private static final long serialVersionUID = 1L;
    
    private Armazem armazemGerenciado;

    public GerenteArmazem(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    public GerenteArmazem(String nome, String email, String senha, Armazem armazemGerenciado) {
        super(nome, email, senha);
        this.armazemGerenciado = armazemGerenciado;
    }

    public Armazem getArmazemGerenciado() { return armazemGerenciado; }
    public void setArmazemGerenciado(Armazem armazemGerenciado) {
        this.armazemGerenciado = armazemGerenciado;
    }
}