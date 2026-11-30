package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Armazem implements GerenciavelEstoque, Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private Endereco endereco;
    private double capacidadeMaximaKg;
    private final List<Produto> produtos;
    private int proximoCodigoProduto;
    private List<Pedido> pedidos;

    public Armazem(String nome, Endereco endereco, double capacidadeMaximaKg) {
        setNome(nome);
        if (endereco == null) {
            throw new IllegalArgumentException("O endereço não pode ser nulo.");
        }
        this.endereco = new Endereco(endereco.getRua(), endereco.getNumero(), endereco.getCidade());
        setCapacidadeMaximaKg(capacidadeMaximaKg);
        this.produtos = new ArrayList<>();
        this.pedidos = new ArrayList<>();
        this.proximoCodigoProduto = 1;
    }

    public Armazem(String nome, String rua, int numero, String cidade, double capacidadeMaximaKg) {
        this(nome, new Endereco(rua, numero, cidade), capacidadeMaximaKg);
    }

    public String getNome() { 
        return nome; 
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3) 
            throw new IllegalArgumentException("O nome do armazém deve ter no mínimo 3 caracteres.");
        this.nome = nome.trim();
    }
    public Endereco getEndereco() { 
        return endereco; 
    }

    public void setEndereco(Endereco endereco) {
        if (endereco == null) throw new IllegalArgumentException("O endereço não pode ser nulo.");
        this.endereco = endereco;
    }
    public double getCapacidadeMaximaKg() { return capacidadeMaximaKg; }
    public void setCapacidadeMaximaKg(double capacidadeMaximaKg) {
        if (!Double.isFinite(capacidadeMaximaKg) || capacidadeMaximaKg <= 0) throw new IllegalArgumentException("A capacidade máxima deve ser maior que zero.");
        if (produtos != null && calcularPesoAtual() > capacidadeMaximaKg) throw new IllegalArgumentException("A capacidade informada é menor que o peso já armazenado.");
        this.capacidadeMaximaKg = capacidadeMaximaKg;
    }

    public double calcularPesoAtual() {
        double total = 0;
        for (Produto produto : produtos) total += produto.getPeso() * produto.getQuantidadeEstoque();
        return total;
    }

    public double calcularEspacoDisponivel() { 
        return Math.max(0, capacidadeMaximaKg - calcularPesoAtual()); 
    }

    private void validarCapacidade(double pesoNovo, int quantidadeNova, Produto ignorado) {
        double pesoAtual = 0;
        for (Produto produto : produtos) {
            if (produto != ignorado) pesoAtual += produto.getPeso() * produto.getQuantidadeEstoque();
        }
        double pesoFinal = pesoAtual + pesoNovo * quantidadeNova;
        if (pesoFinal > capacidadeMaximaKg) {
            double disponivel = Math.max(0, capacidadeMaximaKg - pesoAtual);
            throw new IllegalArgumentException(String.format("Operação excede a capacidade. Espaço disponível: %.2f kg.", disponivel));
        }
    }

    @Override 
    public void adicionarProduto(Produto produto) {
        if (produto == null) throw new IllegalArgumentException("O produto não pode ser nulo.");
        if (produtos.contains(produto)) throw new IllegalArgumentException("Este produto já está cadastrado.");
        validarCapacidade(produto.getPeso(), produto.getQuantidadeEstoque(), null);
        produto.setCodigo(proximoCodigoProduto++);
        produtos.add(produto);
    }

    @Override 
    public void atualizarProduto(int codigo, String nome, String descricao, double precoUnitario,
                                           double peso, int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao) {
        Produto produto = buscarProduto(codigo);
        if (produto == null) throw new IllegalArgumentException("Produto não encontrado: código " + codigo + ".");
        // Valida os dados em um objeto temporário antes de alterar o produto real.
        validarCapacidade(peso, quantidadeEstoque, produto);
        validarTextoProduto(nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao);
        produto.setNome(nome);
        produto.setDescricao(descricao);
        produto.setPrecoUnitario(precoUnitario);
        produto.setPeso(peso);
        produto.setQuantidadeEstoque(quantidadeEstoque);
        produto.setEstoqueMinimo(estoqueMinimo);
        produto.setTempoSeparacao(tempoSeparacao);
    }

    private void validarTextoProduto(String nome, String descricao, double preco, double peso, int qtd, int minimo, int tempo) {
        if (nome == null || nome.trim().length() < 3) throw new IllegalArgumentException("O nome do produto deve ter no mínimo 3 caracteres.");
        if (descricao == null) throw new IllegalArgumentException("A descrição não pode ser nula.");
        if (!Double.isFinite(preco) || preco <= 0 || !Double.isFinite(peso) || peso <= 0) throw new IllegalArgumentException("Preço e peso devem ser maiores que zero.");
        if (qtd < 0 || minimo < 0 || tempo <= 0) throw new IllegalArgumentException("Quantidade e estoque mínimo não podem ser negativos; tempo deve ser maior que zero.");
    }

    public void reabastecerProduto(int codigo, int quantidade) {
        Produto produto = buscarProduto(codigo);
        if (produto == null) throw new IllegalArgumentException("Produto não encontrado: código " + codigo + ".");
        if (quantidade <= 0) throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        int novaQuantidade = Math.addExact(produto.getQuantidadeEstoque(), quantidade);
        validarCapacidade(produto.getPeso(), novaQuantidade, produto);
        produto.reabastecer(quantidade);
    }

    public void reabastecerProduto(int codigo, int quantidade, java.time.LocalDate novaValidade) {
        Produto produto = buscarProduto(codigo);
        if (!(produto instanceof ProdutoPerecivel perecivel))
            throw new IllegalArgumentException("O produto informado não é perecível.");
        if (quantidade <= 0) throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        int novaQuantidade = Math.addExact(produto.getQuantidadeEstoque(), quantidade);
        validarCapacidade(produto.getPeso(), novaQuantidade, produto);
        perecivel.reabastecer(quantidade, novaValidade);
    }

    @Override 
    public void removerProduto(int codigo) {
        boolean removido = produtos.removeIf(p -> p.getCodigo() == codigo);
        if (!removido) throw new IllegalArgumentException("Produto não encontrado: código " + codigo + ".");
    }

    @Override 
    public Produto buscarProduto(int codigo) {
        for (Produto produto : produtos) if (produto.getCodigo() == codigo) return produto;
        return null;
    }

    @Override 
    public List<Produto> listarProdutos() { 
        return Collections.unmodifiableList(new ArrayList<>(produtos)); 
    }

    @Override 
    public String toString() { 
        return nome + " (" + endereco.getCidade() + ")"; 
    }

    private Object readResolve() {
        if (this.pedidos == null) {
            this.pedidos = new ArrayList<>();
        }
        return this;
    }

    public void registrarPedido(Pedido pedido) {
        if (pedido == null) return;
        if (this.pedidos == null) {
            this.pedidos = new ArrayList<>();
        }
        this.pedidos.add(pedido);
    }

    public List<Pedido> getPedidos() {
        if (this.pedidos == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(this.pedidos);
    }
}
