package modelo;

import java.time.LocalDate;

public abstract class ProdutoPerecivel extends Produto {
    private static final long serialVersionUID = 1L;
    private LocalDate dataValidade;
    private double temperaturaConservacao;

    protected ProdutoPerecivel() { 
        super(); 
    }

    protected ProdutoPerecivel(int codigo, String nome, String descricao, double precoUnitario, double peso,
                               int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao,
                               LocalDate dataValidade, double temperaturaConservacao) {
        super(codigo, nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao);
        setDataValidade(dataValidade);
        setTemperaturaConservacao(temperaturaConservacao);
    }

    public LocalDate getDataValidade() { 
        return dataValidade; 
    }

    public void setDataValidade(LocalDate dataValidade) {
        if (dataValidade == null || dataValidade.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("A data de validade não pode estar no passado.");
        this.dataValidade = dataValidade;
    }
    public double getTemperaturaConservacao() { 
        return temperaturaConservacao; 
    }
    
    public void setTemperaturaConservacao(double temperaturaConservacao) {
        if (!Double.isFinite(temperaturaConservacao)) 
            throw new IllegalArgumentException("A temperatura deve ser um número válido.");
        this.temperaturaConservacao = temperaturaConservacao;
    }

    public void reabastecer(int quantidade, LocalDate novaValidade) {
        if (novaValidade == null || novaValidade.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("A validade do novo lote não pode estar no passado.");
        super.reabastecer(quantidade);
        setDataValidade(novaValidade);
    }
    public boolean estaVencido() { 
        return dataValidade != null && LocalDate.now().isAfter(dataValidade); 
    }

    @Override 
    public String exibirDetalhes() { 
        return "Validade: " + dataValidade + " | Temperatura: " + temperaturaConservacao + "°C"; 
    }
}
