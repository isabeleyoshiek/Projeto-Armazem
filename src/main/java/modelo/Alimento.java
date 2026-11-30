package modelo;

import java.time.LocalDate;

public class Alimento extends ProdutoPerecivel {
    private static final long serialVersionUID = 1L;

    private String categoria;
    private boolean organico;

    public Alimento() {
        super();
    }

    public Alimento(int codigo, String nome, String descricao, double precoUnitario, double peso, int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao, LocalDate dataValidade, double temperaturaConservacao, String categoria, boolean organico) {
        super(codigo, nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao, dataValidade, temperaturaConservacao);
        setCategoria(categoria);
        setOrganico(organico);
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("A categoria do alimento não pode ser vazia.");
        }
        this.categoria = categoria;
    }

    public boolean isOrganico() { return organico; }
    public void setOrganico(boolean organico) { this.organico = organico; }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * 0.02; // 2% do preço
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | Categoria: " + categoria + " | Orgânico: " + (organico ? "Sim" : "Não");
    }
}
