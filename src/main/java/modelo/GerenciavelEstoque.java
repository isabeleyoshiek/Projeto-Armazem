package modelo;

import java.util.List;

public interface GerenciavelEstoque {
    void adicionarProduto(Produto produto);
    void atualizarProduto(int codigo, String nome, String descricao, double precoUnitario, double peso, int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao);
    void removerProduto(int codigo);
    Produto buscarProduto(int codigo);
    List<Produto> listarProdutos();
}