package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Status { ABERTO, FINALIZADO }

    private final Cliente cliente;
    private final Armazem armazem;
    private final List<ItemPedido> itens;
    private Status status;

    public Pedido(Cliente cliente, Armazem armazem) {
        if (cliente == null) throw new IllegalArgumentException("O cliente não pode ser nulo.");
        if (armazem == null) throw new IllegalArgumentException("O armazém não pode ser nulo.");
        this.cliente = cliente;
        this.armazem = armazem;
        this.itens = new ArrayList<>();
        this.status = Status.ABERTO;
    }

    public Pedido(Cliente cliente, Armazem armazem, Produto produto, int quantidade) {
        this(cliente, armazem);
        adicionarItem(produto, quantidade);
    }
    
    public Cliente getCliente() { return cliente; }
    public Armazem getArmazem() { return armazem; }
    public List<ItemPedido> getItens() { return Collections.unmodifiableList(itens); }
    public Status getStatus() { return status; }

    public void adicionarItem(Produto produto, int quantidade) {
        exigirPedidoAberto();
        if (produto == null) throw new IllegalArgumentException("Selecione um produto.");
        if (armazem.buscarProduto(produto.getCodigo()) != produto)
            throw new IllegalArgumentException("O produto selecionado não pertence ao armazém deste pedido.");
        if (quantidade <= 0) throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        for (ItemPedido item : itens) {
            if (item.getProduto() == produto) {
                int total = Math.addExact(item.getQuantidade(), quantidade);
                if (total > produto.getQuantidadeEstoque()) throw new IllegalArgumentException("Quantidade total excede o estoque disponível.");
                item.setQuantidade(total);
                return;
            }
        }
        if (quantidade > produto.getQuantidadeEstoque()) throw new IllegalArgumentException("Quantidade superior ao estoque disponível.");
        itens.add(new ItemPedido(produto, quantidade));
    }

    public double calcularTotal() {
        double total = 0;
        for (ItemPedido item : itens) total += item.calcularValorItem();
        return total;
    }

    public int calcularTempoEspera() {
        int tempoTotal = 0;

        for (ItemPedido item : itens) {
            int tempo = item.getProduto().getTempoSeparacao();
            int quantidade = item.getQuantidade();

            tempoTotal = Math.addExact(
                tempoTotal,
                Math.multiplyExact(tempo, quantidade)
            );
        }
        return tempoTotal;
    }



    public void removerItem(int codigoProduto) {
        exigirPedidoAberto();

        boolean removido = itens.removeIf(
            item -> item.getProduto().getCodigo() == codigoProduto
        );

        if (!removido) {
            throw new IllegalArgumentException(
                "Produto não encontrado no pedido."
            );
        }
    }

    public void alterarQuantidade(int codigoProduto, int novaQuantidade) {
        exigirPedidoAberto();

        if (novaQuantidade <= 0) {
            throw new IllegalArgumentException(
                "A quantidade deve ser maior que zero."
            );
        }

        for (ItemPedido item : itens) {
            if (item.getProduto().getCodigo() == codigoProduto) {

                if (novaQuantidade > item.getProduto().getQuantidadeEstoque()) {
                    throw new IllegalArgumentException(
                        "Quantidade superior ao estoque disponível."
                    );
                }

                item.setQuantidade(novaQuantidade);
                return;
            }
        }

        throw new IllegalArgumentException(
            "Produto não encontrado no pedido."
        );
    }


public void finalizar() {
        exigirPedidoAberto();
        if (itens.isEmpty()) throw new IllegalStateException("O pedido deve conter pelo menos um item para ser finalizado.");
        // Confere todos os itens antes de baixar qualquer quantidade.
        for (ItemPedido item : itens) {
            Produto produto = item.getProduto();
            if (armazem.buscarProduto(produto.getCodigo()) != produto || item.getQuantidade() > produto.getQuantidadeEstoque())
                throw new IllegalStateException("Estoque insuficiente ou produto indisponível: " + produto.getNome() + ".");
        }
        for (ItemPedido item : itens) {
            Produto produto = item.getProduto();
            produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - item.getQuantidade());
        }
        status = Status.FINALIZADO;
        armazem.registrarPedido(this);
    }

    private void exigirPedidoAberto() {
        if (status != Status.ABERTO) throw new IllegalStateException("Pedido finalizado não pode ser alterado.");
    }
}
