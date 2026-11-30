package modelo;

import java.time.LocalDate;

public class Bebida extends ProdutoPerecivel implements Fragil {
    private static final long serialVersionUID = 1L;

    private double volumeMl;
    private boolean alcolica;

    public Bebida() {
        super();
    }

    public Bebida(int codigo, String nome, String descricao, double precoUnitario, double peso, int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao, LocalDate dataValidade, double temperaturaConservacao, double volumeMl, boolean alcolica) {
        super(codigo, nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao, dataValidade, temperaturaConservacao);
        setVolumeMl(volumeMl);
        setAlcolica(alcolica);
    }

    public double getVolumeMl() { return volumeMl; }
    public void setVolumeMl(double volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("O volume da bebida deve ser maior que zero.");
        }
        this.volumeMl = volumeMl;
    }

    public boolean isAlcolica() { return alcolica; }
    public void setAlcolica(boolean alcolica) { this.alcolica = alcolica; }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * 0.03; // 3% do preço
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return 4.00;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Produto frágil (Líquido/Vidro). Manusear com cuidado.";
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | Volume: " + volumeMl + "ml | Alcoólica: " + (alcolica ? "Sim" : "Não");
    }
}