package modelo;

import java.io.Serializable;

public class ItemPedido implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Produto produto;
    private int quantidade;

    public ItemPedido(Produto produto, int quantidade) {
        if (produto == null) throw new IllegalArgumentException("Produto não pode ser nulo.");
        this.produto = produto;
        setQuantidade(quantidade);
    }

    public ItemPedido(Produto produto) {
        this(produto, 1);
    }
       
    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) throw new IllegalArgumentException("A quantidade do item deve ser maior que zero.");
        this.quantidade = quantidade;
    }
    public double calcularValorItem() {
        double embalagem = produto instanceof Fragil fragil ? fragil.getTaxaEmbalagemEspecial() : 0.0;
        return (produto.getPrecoUnitario() + produto.calcularTaxaManuseio() + embalagem) * quantidade;
    }
}
