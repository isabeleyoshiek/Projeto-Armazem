package gui;

import java.time.LocalDate;
import java.util.List;
import dados.GerenciadorDados;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Alimento;
import modelo.Armazem;
import modelo.Bebida;
import modelo.Eletronico;
import modelo.GerenteArmazem;
import modelo.Produto;
import modelo.ProdutoPerecivel;
import modelo.Usuario;

public class TelaGerente {
    private Stage stage;
    private GerenteArmazem gerente;
    private List<Armazem> armazens;
    private List<Usuario> usuarios;
    private Label lblArmazemInfo;
    private ListView<String> listaProdutosView;
    private Label lblAlertas;

    public TelaGerente(Stage stage, GerenteArmazem gerente, List<Armazem> armazens, List<Usuario> usuarios) {
        this.stage = stage;
        this.gerente = gerente;
        this.armazens = armazens;
        this.usuarios = usuarios;
        inicializarTela();
    }

    private void inicializarTela() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f6f9; -fx-font-family: 'Segoe UI', Arial, sans-serif;");
        root.setPadding(new Insets(20));

        // Topo: Informações do Armazém e Botão de Configuração
        VBox topBox = new VBox(10);
        topBox.setPadding(new Insets(0, 0, 15, 0));

        Armazem arm = gerente.getArmazemGerenciado();
        this.lblArmazemInfo = new Label();
        this.lblArmazemInfo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Button btnCadastrarArmazem = new Button("⚙️ Cadastrar / Editar Armazém");
        btnCadastrarArmazem.setStyle(
            "-fx-background-color: #e2e8f0; -fx-text-fill: #334155; -fx-font-weight: bold; " +
            "-fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        btnCadastrarArmazem.setOnAction(e -> mostrarFormularioArmazem());

        topBox.getChildren().addAll(this.lblArmazemInfo, btnCadastrarArmazem);
        root.setTop(topBox);

        this.listaProdutosView = new ListView<>();
        this.listaProdutosView.setStyle("-fx-background-radius: 8; -fx-border-color: #cbd5e1; -fx-border-radius: 8; -fx-font-size: 13px;");

        this.lblAlertas = new Label("⚠️ Nenhum alerta no momento.");
        this.lblAlertas.setWrapText(true);
        this.lblAlertas.setStyle(
            "-fx-background-color: #fff7ed;" +
            "-fx-text-fill: #9a3412;" +
            "-fx-padding: 12;" +
            "-fx-background-radius: 8;" +
            "-fx-font-weight: bold;"
        );

        VBox centerBox = new VBox(10, new Label("📋 Produtos em Estoque:"), this.lblAlertas, this.listaProdutosView);
        centerBox.setPadding(new Insets(0, 15, 0, 0));
        ((Label) centerBox.getChildren().get(0)).setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        root.setCenter(centerBox);

        VBox rightBox = new VBox(12);
        rightBox.setPadding(new Insets(15));
        rightBox.setPrefWidth(220);
        rightBox.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");

        Label lblAcoes = new Label("Ações de Estoque");
        lblAcoes.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #1e293b;");

        Button btnAddProduto = criarBotaoEstilizado("➕ Adicionar Produto", "#2563eb", "#ffffff");
        Button btnEditar = criarBotaoEstilizado("✏️ Editar Produto", "#0891b2", "#ffffff");
        Button btnReabastecer = criarBotaoEstilizado("🔄 Reabastecer Produto", "#475569", "#ffffff");
        Button btnRemover = criarBotaoEstilizado("❌ Remover Produto", "#dc2626", "#ffffff");
        Button btnSair = criarBotaoEstilizado("🚪 Sair / Logout", "#64748b", "#ffffff");
        Button btnSalvar = criarBotaoEstilizado("💾 Salvar Alterações", "#16a34a", "#ffffff");

        btnSalvar.setOnAction(e -> {
            try {
                GerenciadorDados.salvar(usuarios, armazens);
                App.mostrarAlerta("Salvamento concluído", "Todas as alterações foram salvas com sucesso!", Alert.AlertType.INFORMATION);
            } catch (Exception ex) {
                App.mostrarAlerta("Erro ao salvar", ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        btnAddProduto.setOnAction(e -> {
            if (arm == null) {
                App.mostrarAlerta("Erro", "Cadastre um armazém primeiro!", Alert.AlertType.ERROR);
                return;
            }
            mostrarFormularioProduto(arm, null, this.listaProdutosView);
        });

        btnEditar.setOnAction(e -> {
            if (arm == null) return;

            int indice = this.listaProdutosView
                .getSelectionModel()
                .getSelectedIndex();

            if (indice < 0) {
                App.mostrarAlerta("Atenção", "Selecione um produto para editar.", Alert.AlertType.WARNING);
                return;
            }
            Produto produto = arm.listarProdutos().get(indice);
            editarProduto(arm, produto, this.listaProdutosView);
        });

        btnReabastecer.setOnAction(e -> {
            if (arm == null) return;
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Reabastecer");
            dialog.setHeaderText("Digite o Código do Produto:");
            dialog.showAndWait().ifPresent(codigoStr -> {
                try {
                    int cod = Integer.parseInt(codigoStr);
                    Produto p = arm.buscarProduto(cod);
                    if (p != null) {
                        TextInputDialog qtdDialog = new TextInputDialog("10");
                        qtdDialog.setHeaderText("Quantidade a adicionar:");
                        qtdDialog.showAndWait().ifPresent(qtdStr -> {
                            int qtd = Integer.parseInt(qtdStr);
                            if (p instanceof ProdutoPerecivel) {
                                arm.reabastecerProduto(cod, qtd, LocalDate.now().plusMonths(3));
                            } else {
                                arm.reabastecerProduto(cod, qtd);
                            }
                            App.mostrarAlerta("Sucesso", "Produto reabastecido com sucesso!", Alert.AlertType.INFORMATION);
                            atualizarTelaArmazem();
                        });
                    } else {
                        App.mostrarAlerta("Erro", "Produto não encontrado.", Alert.AlertType.ERROR);
                    }
                } catch (Exception ex) {
                    App.mostrarAlerta("Erro", ex.getMessage(), Alert.AlertType.ERROR);
                }
            });
        });

        btnRemover.setOnAction(e -> {
            if (arm == null) return;
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Remover Produto");
            dialog.setHeaderText("Digite o Código do Produto a remover:");
            dialog.showAndWait().ifPresent(codigoStr -> {
                try {
                    int cod = Integer.parseInt(codigoStr);
                    arm.removerProduto(cod);
                    atualizarTelaArmazem();
                    App.mostrarAlerta("Sucesso", "Produto removido.", Alert.AlertType.INFORMATION);
                } catch (Exception ex) {
                    App.mostrarAlerta("Erro", ex.getMessage(), Alert.AlertType.ERROR);
                }
            });
        });

        btnSair.setOnAction(e -> new App().start(stage));

        rightBox.getChildren().addAll(lblAcoes, new Separator(), btnAddProduto, btnEditar, btnReabastecer, btnRemover, btnSalvar, new Spacer(), btnSair);
        root.setRight(rightBox);

        atualizarTelaArmazem();

        Scene scene = new Scene(root, 960, 620);
        stage.setScene(scene);
        stage.setTitle("Painel do Gerente - Sistema Armazém");
        stage.setMinWidth(850);
        stage.setMinHeight(550);
        stage.centerOnScreen();
        stage.show();
    }

    private void atualizarTelaArmazem() {
        Armazem arm = gerente.getArmazemGerenciado();
        if (lblArmazemInfo != null) {
            lblArmazemInfo.setText(arm == null
                ? "Nenhum armazém associado."
                : String.format(
                    "📦 Armazém: %s  |  Capacidade Total: %.2f kg  |  Disponível: %.2f kg",
                    arm.getNome(),
                    arm.getCapacidadeMaximaKg(),
                    arm.calcularEspacoDisponivel()
                ));
        }
        if (listaProdutosView != null) {
            atualizarListaProdutos(listaProdutosView);
        }
        if (lblAlertas != null) {
            atualizarAlertas(lblAlertas);
        }
    }

    private Button criarBotaoEstilizado(String texto, String corFundo, String corTexto) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
            "-fx-background-color: " + corFundo + "; " +
            "-fx-text-fill: " + corTexto + "; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 13px; " +
            "-fx-padding: 10 14; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand;"
        );
        return btn;
    }

    private void atualizarListaProdutos(ListView<String> listView) {
        listView.getItems().clear();
        Armazem arm = gerente.getArmazemGerenciado();
        if (arm == null) return;

        for (Produto p : arm.listarProdutos()) {
            String statusAlerta = "";
            if (p.getQuantidadeEstoque() <= p.getEstoqueMinimo()) {
                statusAlerta += " ⚠️ [ESTOQUE BAIXO]";
            }
            if (p instanceof ProdutoPerecivel && ((ProdutoPerecivel) p).estaVencido()) {
                statusAlerta += " ❌ [VENCIDO]";
            }
            String info = String.format("Cód: %d  |  Nome: %s  |  Qtd: %d (Mín: %d)  |  Preço: R$ %.2f%s",
                p.getCodigo(), p.getNome(), p.getQuantidadeEstoque(), p.getEstoqueMinimo(), p.getPrecoUnitario(), statusAlerta);
            listView.getItems().add(info);
        }
    }

    private void mostrarFormularioArmazem() {
        Stage formStage = new Stage();
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label lblTitulo = new Label("Cadastro / Edição de Armazém");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        TextField txtNome = new TextField(); txtNome.setPromptText("Nome do Armazém");
        TextField txtRua = new TextField(); txtRua.setPromptText("Rua");
        TextField txtNum = new TextField(); txtNum.setPromptText("Número");
        TextField txtCidade = new TextField(); txtCidade.setPromptText("Cidade");
        TextField txtCapacidade = new TextField(); txtCapacidade.setPromptText("Capacidade Máxima (kg)");

        Button btnSalvar = criarBotaoEstilizado("Salvar Armazém", "#2563eb", "#ffffff");
        btnSalvar.setOnAction(e -> {
            try {
                Armazem arm = new Armazem(
                    txtNome.getText(),
                    txtRua.getText(),
                    Integer.parseInt(txtNum.getText()),
                    txtCidade.getText(),
                    Double.parseDouble(txtCapacidade.getText())
                );
                if (armazens.isEmpty()) {
                    armazens.add(arm);
                } else {
                    armazens.set(0, arm);
                }
                gerente.setArmazemGerenciado(arm);
                formStage.close();
                inicializarTela();
                App.mostrarAlerta("Sucesso", "Armazém salvo com sucesso!", Alert.AlertType.INFORMATION);
            } catch (Exception ex) {
                App.mostrarAlerta("Erro", ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        root.getChildren().addAll(lblTitulo, txtNome, txtRua, txtNum, txtCidade, txtCapacidade, btnSalvar);

        Scene scene = new Scene(root, 380, 400);
        formStage.setScene(scene);
        formStage.setTitle("Gerenciar Armazém");
        formStage.centerOnScreen();
        formStage.show();
    }

    private void mostrarFormularioProduto(Armazem arm, Produto produtoEdicao, ListView<String> listView) {
        Stage formStage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label lblTitulo = new Label("Cadastro de Produto");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        ComboBox<String> cbTipoProduto = new ComboBox<>();
        cbTipoProduto.getItems().addAll("Alimento", "Bebida", "Eletrônico");
        cbTipoProduto.setValue("Alimento");
        cbTipoProduto.setMaxWidth(Double.MAX_VALUE);

        TextField txtNome = new TextField(); txtNome.setPromptText("Nome");
        TextField txtDesc = new TextField(); txtDesc.setPromptText("Descrição");
        TextField txtPreco = new TextField(); txtPreco.setPromptText("Preço Unitário");
        TextField txtPeso = new TextField(); txtPeso.setPromptText("Peso (kg)");
        TextField txtQtd = new TextField(); txtQtd.setPromptText("Quantidade em Estoque");
        TextField txtMin = new TextField(); txtMin.setPromptText("Estoque Mínimo");
        TextField txtTempo = new TextField(); txtTempo.setPromptText("Tempo de Separação (min/un)");

        VBox camposDinamicos = new VBox(10);
        DatePicker dpValidade = new DatePicker(); dpValidade.setPromptText("Data de Validade");
        dpValidade.setMaxWidth(Double.MAX_VALUE);
        TextField txtTempConservacao = new TextField(); txtTempConservacao.setPromptText("Temperatura de Conservação (°C)");
        TextField txtCategoria = new TextField(); txtCategoria.setPromptText("Categoria (ex: Grãos)");
        CheckBox chkOrganico = new CheckBox("É Orgânico?");
        TextField txtVolume = new TextField(); txtVolume.setPromptText("Volume (ml)");
        CheckBox chkAlcolica = new CheckBox("É Alcoólica?");
        TextField txtVoltagem = new TextField(); txtVoltagem.setPromptText("Voltagem (110 ou 220)");
        TextField txtGarantia = new TextField(); txtGarantia.setPromptText("Garantia (meses 0-60)");

        cbTipoProduto.setOnAction(e -> {
            camposDinamicos.getChildren().clear();
            String tipo = cbTipoProduto.getValue();
            if (tipo.equals("Alimento")) {
                camposDinamicos.getChildren().addAll(dpValidade, txtTempConservacao, txtCategoria, chkOrganico);
            } else if (tipo.equals("Bebida")) {
                camposDinamicos.getChildren().addAll(dpValidade, txtTempConservacao, txtVolume, chkAlcolica);
            } else if (tipo.equals("Eletrônico")) {
                camposDinamicos.getChildren().addAll(txtVoltagem, txtGarantia);
            }
        });
        cbTipoProduto.fireEvent(new javafx.event.ActionEvent());

        Button btnSalvar = criarBotaoEstilizado("Salvar Produto", "#16a34a", "#ffffff");
        btnSalvar.setOnAction(e -> {
            try {
                String nome = txtNome.getText();
                String desc = txtDesc.getText();
                double preco = Double.parseDouble(txtPreco.getText());
                double peso = Double.parseDouble(txtPeso.getText());
                int qtd = Integer.parseInt(txtQtd.getText());
                int min = Integer.parseInt(txtMin.getText());
                int tempo = Integer.parseInt(txtTempo.getText());

                String tipo = cbTipoProduto.getValue();
                Produto p = null;

                if (tipo.equals("Alimento")) {
                    p = new Alimento(0, nome, desc, preco, peso, qtd, min, tempo,
                        dpValidade.getValue(), Double.parseDouble(txtTempConservacao.getText()),
                        txtCategoria.getText(), chkOrganico.isSelected());
                } else if (tipo.equals("Bebida")) {
                    p = new Bebida(0, nome, desc, preco, peso, qtd, min, tempo,
                        dpValidade.getValue(), Double.parseDouble(txtTempConservacao.getText()),
                        Double.parseDouble(txtVolume.getText()), chkAlcolica.isSelected());
                } else if (tipo.equals("Eletrônico")) {
                    p = new Eletronico(0, nome, desc, preco, peso, qtd, min, tempo,
                        Integer.parseInt(txtVoltagem.getText()), Integer.parseInt(txtGarantia.getText()));
                }

                arm.adicionarProduto(p);
                formStage.close();
                atualizarTelaArmazem();
                App.mostrarAlerta("Sucesso", "Produto cadastrado com sucesso!", Alert.AlertType.INFORMATION);
            } catch (Exception ex) {
                App.mostrarAlerta("Erro", ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        root.getChildren().addAll(lblTitulo, cbTipoProduto, txtNome, txtDesc,
            txtPreco, txtPeso, txtQtd, txtMin, txtTempo, camposDinamicos, btnSalvar);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll, 460, 620);
        formStage.setScene(scene);
        formStage.setTitle("Cadastro de Produto");
        formStage.centerOnScreen();
        formStage.show();
    }

    private void editarProduto(
        Armazem arm,
        Produto produto,
        ListView<String> listaProdutosView) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Editar Produto");
        dialog.setHeaderText("Alterar informações do produto");

        TextField txtNome = new TextField(produto.getNome());
        TextField txtDescricao = new TextField(produto.getDescricao());
        TextField txtPreco = new TextField(
            String.valueOf(produto.getPrecoUnitario())
        );
        TextField txtPeso = new TextField(
            String.valueOf(produto.getPeso())
        );
        TextField txtQuantidade = new TextField(
            String.valueOf(produto.getQuantidadeEstoque())
        );
        TextField txtMinimo = new TextField(
            String.valueOf(produto.getEstoqueMinimo())
        );
        TextField txtTempo = new TextField(
            String.valueOf(produto.getTempoSeparacao())
        );

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.addRow(0, new Label("Nome:"), txtNome);
        grid.addRow(1, new Label("Descrição:"), txtDescricao);
        grid.addRow(2, new Label("Preço:"), txtPreco);
        grid.addRow(3, new Label("Peso (kg):"), txtPeso);
        grid.addRow(4, new Label("Quantidade:"), txtQuantidade);
        grid.addRow(5, new Label("Estoque mínimo:"), txtMinimo);
        grid.addRow(6, new Label("Tempo de separação:"), txtTempo);

        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(
            ButtonType.OK,
            ButtonType.CANCEL
        );

        dialog.showAndWait().ifPresent(resposta -> {
            if (resposta == ButtonType.OK) {
                try {
                    arm.atualizarProduto(
                        produto.getCodigo(),
                        txtNome.getText(),
                        txtDescricao.getText(),
                        Double.parseDouble(txtPreco.getText()),
                        Double.parseDouble(txtPeso.getText()),
                        Integer.parseInt(txtQuantidade.getText()),
                        Integer.parseInt(txtMinimo.getText()),
                        Integer.parseInt(txtTempo.getText())
                    );

                    atualizarTelaArmazem();

                    App.mostrarAlerta("Sucesso", "Produto atualizado!", Alert.AlertType.INFORMATION);

                } catch (Exception ex) {
                    App.mostrarAlerta("Erro", ex.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    private void atualizarAlertas(Label lblAlertas) {
        Armazem arm = gerente.getArmazemGerenciado();
        if (arm == null) {
            lblAlertas.setText("Nenhum armazém cadastrado.");
            return;
        }
        StringBuilder alertas = new StringBuilder();

        for (Produto p : arm.listarProdutos()) {

            if (p.getQuantidadeEstoque() <= p.getEstoqueMinimo()) {

                alertas.append("⚠️ Estoque baixo: ")
                    .append(p.getNome())
                    .append("\n");
            }

            if (p instanceof ProdutoPerecivel
                    && ((ProdutoPerecivel) p).estaVencido()) {

                alertas.append("❌ Produto vencido: ")
                    .append(p.getNome())
                    .append("\n");
            }
        }

        if (alertas.length() == 0) {
            lblAlertas.setText("✅ Nenhum alerta no momento.");
        } else {
            lblAlertas.setText(alertas.toString());
        }
    }
}

class Spacer extends Region {
    public Spacer() {
        VBox.setVgrow(this, Priority.ALWAYS);
    }
}
