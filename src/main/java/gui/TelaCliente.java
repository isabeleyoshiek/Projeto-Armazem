package gui;

import java.util.List;
import dados.GerenciadorDados;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Armazem;
import modelo.Cliente;
import modelo.Fragil;
import modelo.ItemPedido;
import modelo.Pedido;
import modelo.Produto;
import modelo.ProdutoPerecivel;
import modelo.Usuario;

public class TelaCliente {

    private Stage stage;
    private Cliente cliente;
    private List<Armazem> armazens;
    private List<Usuario> usuarios;
    private Pedido pedidoAtual;

    public TelaCliente(Stage stage, Cliente cliente,
                       List<Armazem> armazens, List<Usuario> usuarios) {
        this.stage = stage;
        this.cliente = cliente;
        this.armazens = armazens;
        this.usuarios = usuarios;
    }

    public void exibir() {

        BorderPane root = new BorderPane();
        root.setStyle(
            "-fx-background-color: #f4f6f9;" +
            "-fx-font-family: 'Segoe UI', Arial, sans-serif;"
        );
        root.setPadding(new Insets(12));

        // CABEÇALHO
        VBox topBox = new VBox(6);
        topBox.setPadding(new Insets(0, 0, 10, 0));

        Label titulo = new Label("📦 Painel do Cliente");
        titulo.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1e293b;"
        );

        Label lblSelecione = new Label("Selecione o Armazém:");
        lblSelecione.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1e293b;"
        );

        ComboBox<Armazem> cbArmazens = new ComboBox<>();
        cbArmazens.getItems().addAll(armazens);
        cbArmazens.setPrefWidth(320);
        cbArmazens.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #cbd5e1;" +
            "-fx-border-radius: 6;"
        );

        if (!armazens.isEmpty()) {
            cbArmazens.setValue(armazens.get(0));
        }

        topBox.getChildren().addAll(
            titulo,
            lblSelecione,
            cbArmazens
        );

        root.setTop(topBox);

        ListView<String> listaProdutosView = new ListView<>();
        listaProdutosView.setStyle(
            "-fx-background-radius: 8;" +
            "-fx-border-color: #cbd5e1;" +
            "-fx-border-radius: 8;" +
            "-fx-font-size: 12px;"
        );

        VBox centerBox = new VBox(8);

        Label lblProdutos = new Label(
            "📋 Produtos Disponíveis para Pedido:"
        );
        lblProdutos.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #475569;"
        );

        VBox.setVgrow(listaProdutosView, Priority.ALWAYS);

        centerBox.getChildren().addAll(
            lblProdutos,
            listaProdutosView
        );

        centerBox.setPadding(new Insets(0, 12, 0, 0));

        VBox rightBox = new VBox(6);
        rightBox.setPadding(new Insets(11));
        rightBox.setPrefWidth(290);
        rightBox.setMinWidth(265);
        rightBox.setStyle(
            "-fx-background-color: #ffffff;" +
            "-fx-background-radius: 8;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);"
        );

        Label lblPainelPedido = new Label("🛒 Gerenciar Pedido");
        lblPainelPedido.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #1e293b;"
        );

        Label lblQtd = new Label("Quantidade:");
        lblQtd.setStyle("-fx-font-size: 12px;");

        TextField txtQtdDesejada = new TextField();
        txtQtdDesejada.setPromptText("Quantidade desejada");
        txtQtdDesejada.setStyle(
            "-fx-background-radius: 6;" +
            "-fx-border-color: #cbd5e1;" +
            "-fx-border-radius: 6;" +
            "-fx-padding: 6 8;" +
            "-fx-font-size: 12px;"
        );

        Button btnAdicionar = criarBotaoEstilizado(
            "➕ Adicionar ao Pedido",
            "#2563eb",
            "#ffffff"
        );

        Label lblDetalhamento = new Label("Detalhamento do pedido:");
        lblDetalhamento.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #475569;" +
            "-fx-font-size: 12px;"
        );

        Label lblResumo = new Label(
            "Total: R$ 0,00\nEspera: 0 min"
        );

        ListView<String> listaResumo = new ListView<>();
        listaResumo.setMinHeight(75);
        listaResumo.setPrefHeight(130);
        VBox.setVgrow(listaResumo, Priority.ALWAYS);
        listaResumo.setPlaceholder(
            new Label("Nenhum produto adicionado.")
        );

        listaResumo.setStyle(
            "-fx-background-radius: 8;" +
            "-fx-border-color: #cbd5e1;" +
            "-fx-border-radius: 8;" +
            "-fx-font-size: 11.5px;"
        );

        lblResumo.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #0f172a;" +
            "-fx-background-color: #f1f5f9;" +
            "-fx-padding: 8;" +
            "-fx-background-radius: 6;" +
            "-fx-max-width: Infinity;"
        );

        Button btnRemover = criarBotaoEstilizado(
            "🗑 Remover",
            "#dc2626",
            "#ffffff"
        );

        Button btnAlterarQuantidade = criarBotaoEstilizado(
            "✏ Alterar qtd",
            "#d97706",
            "#ffffff"
        );

        HBox botoesCarrinho = new HBox(6);
        botoesCarrinho.getChildren().addAll(
            btnRemover,
            btnAlterarQuantidade
        );

        btnRemover.setMaxWidth(Double.MAX_VALUE);
        btnAlterarQuantidade.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(btnRemover, Priority.ALWAYS);
        HBox.setHgrow(btnAlterarQuantidade, Priority.ALWAYS);

        Button btnFinalizar = criarBotaoEstilizado(
            "✅ Finalizar Pedido",
            "#16a34a",
            "#ffffff"
        );

        Button btnSair = criarBotaoEstilizado(
            "🚪 Sair / Logout",
            "#64748b",
            "#ffffff"
        );

        cbArmazens.setOnAction(e -> {

            listaProdutosView.getItems().clear();
            listaResumo.getItems().clear();

            lblResumo.setText(
                "Total: R$ 0,00\nEspera: 0 min"
            );

            Armazem arm = cbArmazens.getValue();

            if (arm != null) {

                pedidoAtual = new Pedido(cliente, arm);

                for (Produto p : arm.listarProdutos()) {

                    if (p instanceof ProdutoPerecivel &&
                        ((ProdutoPerecivel) p).estaVencido()) {
                        continue;
                    }

                    String info = String.format(
                        "Cód: %d  |  Produto: %s  |  Preço: R$ %.2f  |  Estoque Disponível: %d",
                        p.getCodigo(),
                        p.getNome(),
                        p.getPrecoUnitario(),
                        p.getQuantidadeEstoque()
                    );

                    listaProdutosView.getItems().add(info);
                }
            }
        });

        if (!armazens.isEmpty()) {
            cbArmazens.fireEvent(
                new javafx.event.ActionEvent()
            );
        }

        btnAdicionar.setOnAction(e -> {
            try {

                String selected = listaProdutosView
                    .getSelectionModel()
                    .getSelectedItem();

                if (selected == null) {
                    throw new IllegalArgumentException(
                        "Selecione um produto da lista."
                    );
                }

                int cod = Integer.parseInt(
                    selected.split(" ")[1]
                );

                int qtd = Integer.parseInt(
                    txtQtdDesejada.getText()
                );

                Armazem arm = cbArmazens.getValue();

                Produto p = arm.buscarProduto(cod);

                pedidoAtual.adicionarItem(p, qtd);

                atualizarResumoPedido(
                    listaResumo,
                    lblResumo
                );

                App.mostrarAlerta(
                    "Sucesso",
                    "Produto adicionado ao pedido!",
                    Alert.AlertType.INFORMATION
                );

            } catch (Exception ex) {
                App.mostrarAlerta(
                    "Erro",
                    ex.getMessage(),
                    Alert.AlertType.ERROR
                );
            }
        });

        btnRemover.setOnAction(e -> {
            try {

                int indice = listaResumo
                    .getSelectionModel()
                    .getSelectedIndex();

                if (indice < 0) {
                    throw new IllegalArgumentException(
                        "Selecione um produto do carrinho para remover."
                    );
                }

                ItemPedido item = pedidoAtual.getItens().get(indice);

                pedidoAtual.removerItem(
                    item.getProduto().getCodigo()
                );

                atualizarResumoPedido(
                    listaResumo,
                    lblResumo
                );

            } catch (Exception ex) {
                App.mostrarAlerta(
                    "Erro",
                    ex.getMessage(),
                    Alert.AlertType.ERROR
                );
            }
        });

        btnAlterarQuantidade.setOnAction(e -> {
            try {
                int indice = listaResumo.getSelectionModel().getSelectedIndex();

                if (indice < 0) {
                    throw new IllegalArgumentException(
                        "Selecione um produto do carrinho."
                    );
                }

                ItemPedido item = pedidoAtual.getItens().get(indice);

                Stage janelaQuantidade = new Stage();
                janelaQuantidade.initOwner(stage);
                janelaQuantidade.initModality(
                    javafx.stage.Modality.APPLICATION_MODAL
                );

                VBox painel = new VBox(10);
                painel.setPadding(new Insets(16));
                painel.setStyle(
                    "-fx-background-color: #ffffff;" +
                    "-fx-font-family: 'Segoe UI', Arial, sans-serif;"
                );

                Label tituloAlteracao = new Label("✏ Alterar Quantidade");
                tituloAlteracao.setStyle(
                    "-fx-font-size: 16px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #1e293b;"
                );

                Label nomeProduto = new Label(
                    "Produto: " + item.getProduto().getNome()
                );

                Label quantidadeAtual = new Label(
                    "Quantidade atual: " + item.getQuantidade()
                );

                TextField campoQuantidade = new TextField();
                campoQuantidade.setPromptText("Digite a nova quantidade");

                Button salvar = criarBotaoEstilizado(
                    "Salvar Alteração", "#16a34a", "#ffffff"
                );

                Button cancelar = criarBotaoEstilizado(
                    "Cancelar", "#64748b", "#ffffff"
                );

                salvar.setOnAction(ev -> {
                    try {
                        int novaQuantidade = Integer.parseInt(
                            campoQuantidade.getText()
                        );

                        pedidoAtual.alterarQuantidade(
                            item.getProduto().getCodigo(),
                            novaQuantidade
                        );

                        atualizarResumoPedido(listaResumo, lblResumo);

                        janelaQuantidade.close();

                    } catch (Exception ex) {
                        App.mostrarAlerta(
                            "Erro",
                            ex.getMessage(),
                            Alert.AlertType.ERROR
                        );
                    }
                });

                cancelar.setOnAction(ev -> janelaQuantidade.close());

                painel.getChildren().addAll(
                    tituloAlteracao,
                    new Separator(),
                    nomeProduto,
                    quantidadeAtual,
                    new Label("Nova quantidade:"),
                    campoQuantidade,
                    salvar,
                    cancelar
                );

                Scene cena = new Scene(painel, 320, 290);

                janelaQuantidade.setTitle("Alterar Quantidade");
                janelaQuantidade.setScene(cena);
                janelaQuantidade.setResizable(false);
                janelaQuantidade.showAndWait();

            } catch (Exception ex) {
                App.mostrarAlerta(
                    "Erro",
                    ex.getMessage(),
                    Alert.AlertType.ERROR
                );
            }
        });

        btnFinalizar.setOnAction(e -> {
            try {

                if (pedidoAtual == null) {
                    throw new IllegalStateException(
                        "Selecione um armazém primeiro."
                    );
                }

                pedidoAtual.finalizar();
                GerenciadorDados.salvar(usuarios, armazens);

                App.mostrarAlerta(
                    "Pedido Finalizado",
                    String.format(
                        "Pedido finalizado com sucesso!\n" +
                        "Valor Total: R$ %.2f\n" +
                        "Tempo de Espera: %d minutos",
                        pedidoAtual.calcularTotal(),
                        pedidoAtual.calcularTempoEspera()
                    ),
                    Alert.AlertType.INFORMATION
                );

                cbArmazens.fireEvent(
                    new javafx.event.ActionEvent()
                );

            } catch (Exception ex) {
                App.mostrarAlerta(
                    "Erro",
                    ex.getMessage(),
                    Alert.AlertType.ERROR
                );
            }
        });

        btnSair.setOnAction(e -> new App().start(stage));

        rightBox.getChildren().addAll(
            lblPainelPedido,
            new Separator(),
            lblQtd,
            txtQtdDesejada,
            btnAdicionar,
            new Separator(),
            lblDetalhamento,
            listaResumo,
            botoesCarrinho,
            lblResumo,
            btnFinalizar,
            new SpacerCliente(),
            btnSair
        );

        root.setCenter(centerBox);
        root.setRight(rightBox);

        // CONFIGURAÇÃO DA JANELA
        Scene scene = new Scene(root, 960, 620);

        stage.setScene(scene);
        stage.setTitle("Painel do Cliente - Sistema Armazém");
        stage.setMinWidth(860);
        stage.setMinHeight(560);
        stage.centerOnScreen();
        stage.show();
    }

    private Button criarBotaoEstilizado(
        String texto,
        String corFundo,
        String corTexto
    ) {

        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setMinHeight(Button.USE_PREF_SIZE);

        btn.setStyle(
            "-fx-background-color: " + corFundo + "; " +
            "-fx-text-fill: " + corTexto + "; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 11.5px; " +
            "-fx-padding: 7 8; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand;"
        );

        return btn;
    }

    private void atualizarResumoPedido(
        ListView<String> listaResumo,
        Label lblResumo
    ) {

        listaResumo.getItems().clear();

        if (pedidoAtual == null) {
            lblResumo.setText(
                "Total: R$ 0,00\nEspera: 0 min"
            );
            return;
        }

        for (ItemPedido item : pedidoAtual.getItens()) {

            Produto produto = item.getProduto();
            int quantidade = item.getQuantidade();
            double preco = produto.getPrecoUnitario();
            double manuseio = produto.calcularTaxaManuseio();
            double embalagem = 0;

            if (produto instanceof Fragil) {
                embalagem = ((Fragil) produto)
                    .getTaxaEmbalagemEspecial();
            }

            double subtotal = item.calcularValorItem();

            String detalhe = String.format(
                "%s\n" +
                "Quantidade: %d\n" +
                "Preço unitário: R$ %.2f\n" +
                "Manuseio: R$ %.2f\n" +
                "Embalagem: R$ %.2f\n" +
                "Subtotal: R$ %.2f",
                produto.getNome(),
                quantidade,
                preco,
                manuseio,
                embalagem,
                subtotal
            );

            listaResumo.getItems().add(detalhe);
        }

        lblResumo.setText(
            String.format(
                "TOTAL: R$ %.2f\nTempo de espera: %d minutos",
                pedidoAtual.calcularTotal(),
                pedidoAtual.calcularTempoEspera()
            )
        );
    }
}

class SpacerCliente extends Region {

    public SpacerCliente() {
        setMinHeight(0);
        setPrefHeight(0);
        VBox.setVgrow(this, Priority.ALWAYS);
    }
}
