package gui;

import java.util.ArrayList;
import java.util.List;
import dados.GerenciadorDados;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Armazem;
import modelo.Cliente;
import modelo.Endereco;
import modelo.GerenteArmazem;
import modelo.Usuario;

public class App extends Application {
    private static List<Usuario> usuarios = new ArrayList<>();
    private static List<Armazem> armazens = new ArrayList<>();
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setOnCloseRequest(event -> {

            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);

            alerta.setTitle("Encerrar Sistema");
            alerta.setHeaderText("Deseja salvar as alterações antes de sair?");
            alerta.setContentText("Escolha uma opção:");

            ButtonType salvar = new ButtonType(
                "Salvar e sair", ButtonBar.ButtonData.YES
            );

            ButtonType descartar = new ButtonType(
                "Sair sem salvar", ButtonBar.ButtonData.NO
            );

            ButtonType cancelar = new ButtonType(
                "Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE
            );

            alerta.getButtonTypes().setAll(salvar, descartar, cancelar);

            ButtonType resposta = alerta.showAndWait().orElse(cancelar);

            if (resposta == salvar) {

                if (!GerenciadorDados.salvar(usuarios, armazens)) {
                    event.consume();

                    mostrarAlerta(
                        "Erro",
                        "Não foi possível salvar. O sistema continuará aberto.",
                        Alert.AlertType.ERROR
                    );
                }

            } else if (resposta == cancelar) {
                event.consume();
            }

        });
        Object[] dados = GerenciadorDados.carregar();
        if (dados != null) {
            usuarios = (List<Usuario>) dados[0];
            armazens = (List<Armazem>) dados[1];
        } else {
            // Dados iniciais de teste (Mock)
            Endereco end = new Endereco("Rodovia BR-316", 1000, "Belém");
            Armazem arm = new Armazem("Armazém Central Belém", end, 50000.0);
            armazens.add(arm);
            GerenteArmazem gerente = new GerenteArmazem("Gerente Carlos", "gerente@armazem.com", "123456", arm);
            Cliente cliente = new Cliente("Cliente Ana", "ana@cliente.com", "123456");
            usuarios.add(gerente);
            usuarios.add(cliente);
        }
        mostrarTelaLogin();
    }

    private void mostrarTelaLogin() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f4f6f9; -fx-font-family: 'Segoe UI', Arial, sans-serif;");

        Label lblTitulo = new Label("🔐 Login - Sistema Armazém");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        VBox formBox = new VBox(10);
        formBox.setMaxWidth(320);

        TextField txtEmail = new TextField();
        txtEmail.setPromptText("E-mail");
        txtEmail.setStyle("-fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-padding: 10;");

        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Senha");
        txtSenha.setStyle("-fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-padding: 10;");

        Button btnEntrar = criarBotaoEstilizado("Entrar", "#2563eb", "#ffffff");
        Button btnCadastrar = criarBotaoEstilizado("Cadastrar Novo Usuário", "#e2e8f0", "#334155");

        btnEntrar.setOnAction(e -> {
            try {
                String email = txtEmail.getText();
                String senha = txtSenha.getText();
                Usuario logado = null;
                for (Usuario u : usuarios) {
                    if (u.getEmail().equals(email) && u.getSenha().equals(senha)) {
                        logado = u;
                        break;
                    }
                }
                if (logado == null) {
                    throw new IllegalArgumentException("E-mail ou senha incorretos.");
                }

                if (logado instanceof GerenteArmazem) {
                    new TelaGerente(primaryStage, (GerenteArmazem) logado, armazens, usuarios);
                } else if (logado instanceof Cliente) {
                    TelaCliente tela = new TelaCliente(
                        primaryStage,
                        (Cliente) logado,
                        armazens,
                        usuarios
                    );
                    tela.exibir();
                }
            } catch (Exception ex) {
                mostrarAlerta("Erro", ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        btnCadastrar.setOnAction(e -> mostrarTelaCadastroUsuario());

        formBox.getChildren().addAll(txtEmail, txtSenha, btnEntrar, btnCadastrar);
        root.getChildren().addAll(lblTitulo, formBox);

        Scene scene = new Scene(root, 440, 420);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Login - Sistema Armazém");
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private void mostrarTelaCadastroUsuario() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f4f6f9; -fx-font-family: 'Segoe UI', Arial, sans-serif;");

        Label lblTitulo = new Label("📝 Cadastro de Usuário");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        VBox formBox = new VBox(10);
        formBox.setMaxWidth(320);

        TextField txtNome = new TextField();
        txtNome.setPromptText("Nome completo");
        txtNome.setStyle("-fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-padding: 10;");

        TextField txtEmail = new TextField();
        txtEmail.setPromptText("E-mail");
        txtEmail.setStyle("-fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-padding: 10;");

        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Senha (mínimo 6 caracteres)");
        txtSenha.setStyle("-fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-padding: 10;");

        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("Cliente", "Gerente do Armazém");
        cbTipo.setValue("Cliente");
        cbTipo.setMaxWidth(Double.MAX_VALUE);
        cbTipo.setStyle("-fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-padding: 5;");

        Button btnSalvar = criarBotaoEstilizado("Cadastrar", "#16a34a", "#ffffff");
        Button btnVoltar = criarBotaoEstilizado("Voltar ao Login", "#64748b", "#ffffff");

        btnSalvar.setOnAction(e -> {
            try {
                String nome = txtNome.getText();
                String email = txtEmail.getText();
                String senha = txtSenha.getText();

                if (cbTipo.getValue().equals("Cliente")) {
                    Cliente c = new Cliente(nome, email, senha);
                    usuarios.add(c);
                } else {
                    if (armazens.isEmpty()) {
                        throw new IllegalStateException("Cadastre um armazém primeiro antes de criar um gerente!");
                    }
                    GerenteArmazem g = new GerenteArmazem(nome, email, senha, armazens.get(0));
                    usuarios.add(g);
                }
                mostrarAlerta("Sucesso", "Usuário cadastrado com sucesso!", Alert.AlertType.INFORMATION);
                mostrarTelaLogin();
            } catch (Exception ex) {
                mostrarAlerta("Erro", ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        btnVoltar.setOnAction(e -> mostrarTelaLogin());

        formBox.getChildren().addAll(txtNome, txtEmail, txtSenha, cbTipo, btnSalvar, btnVoltar);
        root.getChildren().addAll(lblTitulo, formBox);

        Scene scene = new Scene(root, 440, 480);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Cadastro - Sistema Armazém");
        primaryStage.centerOnScreen();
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

    public static void mostrarAlerta(String titulo, String mensagem, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}