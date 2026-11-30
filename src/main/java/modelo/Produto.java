package modelo;

import java.io.Serializable;

public abstract class Produto implements Serializable {
    private static final long serialVersionUID = 1L;

    private int codigo;
    private String nome;
    private String descricao;
    private double precoUnitario;
    private double peso;
    private int quantidadeEstoque;
    private int estoqueMinimo;
    private int tempoSeparacao;

    protected Produto() { }

    protected Produto(int codigo, String nome, String descricao, double precoUnitario,
                      double peso, int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao) {
        setCodigo(codigo);
        setNome(nome);
        setDescricao(descricao);
        setPrecoUnitario(precoUnitario);
        setPeso(peso);
        setQuantidadeEstoque(quantidadeEstoque);
        setEstoqueMinimo(estoqueMinimo);
        setTempoSeparacao(tempoSeparacao);
    }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) {
        if (codigo < 0) throw new IllegalArgumentException("O código não pode ser negativo.");
        this.codigo = codigo;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3)
            throw new IllegalArgumentException("O nome do produto deve ter no mínimo 3 caracteres.");
        this.nome = nome.trim();
    }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) {
        if (descricao == null) throw new IllegalArgumentException("A descrição não pode ser nula.");
        this.descricao = descricao.trim();
    }

    public double getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(double precoUnitario) {
        if (!Double.isFinite(precoUnitario) || precoUnitario <= 0)
            throw new IllegalArgumentException("O preço unitário deve ser um número maior que zero.");
        this.precoUnitario = precoUnitario;
    }

    public double getPeso() { return peso; }
    public void setPeso(double peso) {
        if (!Double.isFinite(peso) || peso <= 0)
            throw new IllegalArgumentException("O peso deve ser um número maior que zero.");
        this.peso = peso;
    }

    public int getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(int quantidadeEstoque) {
        if (quantidadeEstoque < 0) throw new IllegalArgumentException("A quantidade em estoque não pode ser negativa.");
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) {
        if (estoqueMinimo < 0) throw new IllegalArgumentException("O estoque mínimo não pode ser negativo.");
        this.estoqueMinimo = estoqueMinimo;
    }

    public int getTempoSeparacao() { return tempoSeparacao; }
    public void setTempoSeparacao(int tempoSeparacao) {
        if (tempoSeparacao <= 0) throw new IllegalArgumentException("O tempo de separação deve ser maior que zero.");
        this.tempoSeparacao = tempoSeparacao;
    }

    public void reabastecer(int quantidade) {
        if (quantidade <= 0) throw new IllegalArgumentException("A quantidade para reabastecimento deve ser maior que zero.");
        setQuantidadeEstoque(Math.addExact(quantidadeEstoque, quantidade));
    }

    public abstract double calcularTaxaManuseio();
    public abstract String exibirDetalhes();
}
