package modelo;

import java.io.Serializable;

public class Endereco implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String rua;
    private int numero;
    private String cidade;

    public Endereco(String rua, int numero, String cidade) {
        setRua(rua);
        setNumero(numero);
        setCidade(cidade);
    }

    public Endereco(Endereco outro) {
        this(outro.getRua(), outro.getNumero(), outro.getCidade());
    }

    public String getRua() { return rua; }
    public void setRua(String rua) {
        if (rua == null || rua.trim().length() < 3) {
            throw new IllegalArgumentException("A rua deve ter no mínimo 3 caracteres.");
        }
        this.rua = rua;
    }

    public int getNumero() { return numero; }
    public void setNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("O número deve ser maior que zero.");
        }
        this.numero = numero;
    }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) {
        if (cidade == null || cidade.trim().length() < 3) {
            throw new IllegalArgumentException("A cidade deve ter no mínimo 3 caracteres.");
        }
        this.cidade = cidade;
    }

    @Override
    public String toString() {
        return rua + ", " + numero + " - " + cidade;
    }
}