package modelo;

public class Eletronico extends Produto implements Fragil {
    private static final long serialVersionUID = 1L;

    private int voltagem;
    private int garantiaMeses;

    public Eletronico() {
        super();
    }

    public Eletronico(int codigo, String nome, String descricao, double precoUnitario, double peso, int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao, int voltagem, int garantiaMeses) {
        super(codigo, nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao);
        setVoltagem(voltagem);
        setGarantiaMeses(garantiaMeses);
    }

    public int getVoltagem() { return voltagem; }
    public void setVoltagem(int voltagem) {
        if (voltagem != 110 && voltagem != 220) {
            throw new IllegalArgumentException("A voltagem deve ser igual a 110 ou 220.");
        }
        this.voltagem = voltagem;
    }

    public int getGarantiaMeses() { return garantiaMeses; }
    public void setGarantiaMeses(int garantiaMeses) {
        if (garantiaMeses < 0 || garantiaMeses > 60) {
            throw new IllegalArgumentException("A garantia do eletrônico deve estar entre 0 e 60 meses.");
        }
        this.garantiaMeses = garantiaMeses;
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * 0.05; // 5% do preço
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return 4.00;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Produto frágil (Eletrônico). Evitar impactos e umidade.";
    }

    @Override
    public String exibirDetalhes() {
        return "Voltagem: " + voltagem + "V | Garantia: " + garantiaMeses + " meses";
    }
}