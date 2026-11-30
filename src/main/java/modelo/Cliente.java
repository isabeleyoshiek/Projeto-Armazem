package modelo;

public class Cliente extends Usuario {
    private static final long serialVersionUID = 1L;

    public Cliente(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    public Cliente(String nome, String email, String senha, String confirmacaoSenha) {
        this(nome, email, senha);

        if (confirmacaoSenha == null || !senha.equals(confirmacaoSenha)) {
            throw new IllegalArgumentException("As senhas não coincidem.");
        }
    }
}
