package ma.chat;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import ma.chat.reseau.LiaisonServeur;

public class LanceurNexo extends Application {

    @Override
    public void start(Stage stage) {

//        // Partie gauche : présentation de la plateforme
//        VBox panneauGauche = new VBox(25);
//        panneauGauche.setAlignment(Pos.CENTER_LEFT);
//        panneauGauche.setPadding(new Insets(60));
//        panneauGauche.setPrefWidth(500);
//        panneauGauche.setStyle(
//            "-fx-background-color: linear-gradient(to bottom, #022C22, #065F46 55%, #0F766E);"
//        );
//
//        Label logo = new Label("◆  NEXOCHAT");
//        logo.setStyle(
//            "-fx-text-fill: white;" +
//            "-fx-font-size: 22px;" +
//            "-fx-font-weight: bold;"
//        );
//
//        Label grandTitre = new Label(
//            "Discutez.\nCollaborez. Avancez."
//        );
//        grandTitre.setStyle(
//            "-fx-text-fill: white;" +
//            "-fx-font-size: 37px;" +
//            "-fx-font-weight: bold;"
//        );
//
//        Label description = new Label(
//            "Votre messagerie d'équipe,\n" +
//            "claire, rapide et assistée par l'IA."
//        );
//        description.setStyle(
//            "-fx-text-fill: #A7F3D0;" +
//            "-fx-font-size: 16px;" +
//            "-fx-line-spacing: 8px;"
//        );
//
//        Label fonctionnalites = new Label(
//            "▸  Discussions en temps réel\n\n" +
//            "▸  Images, audio, vidéo et fichiers\n\n" +
//            "▸  Assistant IA toujours disponible"
//        );
//        fonctionnalites.setStyle(
//            "-fx-text-fill: white;" +
//            "-fx-font-size: 15px;"
//        );
//
//        panneauGauche.getChildren().addAll(
//            logo, grandTitre, description, fonctionnalites
//        );
//
//        // Cercles décoratifs
//        Circle cercle1 = new Circle(140, Color.rgb(245, 158, 11, 0.10));
//        Circle cercle2 = new Circle(90, Color.rgb(16, 185, 129, 0.12));
//
//        StackPane decoration = new StackPane(cercle1, cercle2);
//        StackPane.setAlignment(cercle1, Pos.TOP_RIGHT);
//        StackPane.setAlignment(cercle2, Pos.BOTTOM_LEFT);
//        decoration.setMouseTransparent(true);
//
//        StackPane gaucheAvecDecoration = new StackPane(
//            panneauGauche, decoration
//        );

        // Partie droite : formulaire de connexion
        VBox formulaire = new VBox(20);
        formulaire.setAlignment(Pos.CENTER_LEFT);
        formulaire.setMaxWidth(370);

        Label petitTitre = new Label("CONNEXION");
        petitTitre.setStyle(
            "-fx-text-fill: #10B981;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

//        Label titreConnexion = new Label("Ravi de vous retrouver");
//        titreConnexion.setStyle(
//            "-fx-text-fill: #E6EDF7;" +
//            "-fx-font-size: 28px;" +
//            "-fx-font-weight: bold;"
//        );

//        Label sousTitre = new Label(
//            "Choisissez un pseudo pour rejoindre le salon."
//        );
//        sousTitre.setStyle(
//            "-fx-text-fill: #8A9BB8;" +
//            "-fx-font-size: 13px;"
//        );

        Label labelPseudo = new Label("PSEUDO");
        labelPseudo.setStyle(
            "-fx-text-fill: #CBD5E1;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        TextField champPseudo = new TextField();
        //champPseudo.setPromptText("Ex. : Yassine");
        champPseudo.setPrefHeight(48);
        champPseudo.setStyle(
            "-fx-background-color: #162036;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #2A3A5C;" +
            "-fx-border-radius: 6;" +
            "-fx-text-fill: #E6EDF7;" +
            "-fx-prompt-text-fill: #61728F;" +
            "-fx-padding: 12;" +
            "-fx-font-size: 14px;"
        );

        Button boutonConnexion = new Button("Entrer  ▸");
        boutonConnexion.setMaxWidth(Double.MAX_VALUE);
        boutonConnexion.setPrefHeight(50);
        boutonConnexion.setStyle(
            "-fx-background-color: linear-gradient(to right, #10B981, #14B8A6);" +
            "-fx-text-fill: #04281F;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        boutonConnexion.setEffect(new DropShadow(
            15, Color.rgb(16, 185, 129, 0.35)
        ));

        Label message = new Label();
        message.setWrapText(true);
        message.setStyle(
            "-fx-text-fill: #FB7185;" +
            "-fx-font-size: 12px;"
        );

//        Label piedPage = new Label(
//            "Votre salon de discussion vous attend."
//        );
//        piedPage.setStyle(
//            "-fx-text-fill: #61728F;" +
//            "-fx-font-size: 11px;"
//        );

        formulaire.getChildren().addAll(
            petitTitre,
           // titreConnexion,
           // sousTitre,
            new VBox(8, labelPseudo, champPseudo),
            boutonConnexion,
            message
//          piedPage
        );

        StackPane panneauDroit = new StackPane(formulaire);
        panneauDroit.setPadding(new Insets(45));
        panneauDroit.setStyle("-fx-background-color: #0B1220;");

        HBox root = new HBox(
            //gaucheAvecDecoration,
            panneauDroit
        );

        HBox.setHgrow(panneauDroit, javafx.scene.layout.Priority.ALWAYS);

        root.setStyle("-fx-font-family: 'Trebuchet MS';");

        // Connexion au serveur
        LiaisonServeur connexion = new LiaisonServeur();

        boutonConnexion.setOnAction(e -> {

            String pseudo = champPseudo.getText().trim();

            if (pseudo.isEmpty()) {
                message.setText("Veuillez saisir votre pseudo !");
                champPseudo.requestFocus();
                return;
            }

            try {
                boutonConnexion.setDisable(true);
                boutonConnexion.setText("Connexion en cours...");
                message.setText("");

                connexion.connecter(pseudo);

                EspaceDiscussion fenetre = new EspaceDiscussion();
                fenetre.afficher(stage, pseudo, connexion);

                stage.setOnCloseRequest(event -> {
                    try {
                        connexion.fermerConnexion();
                    } catch (Exception ex) {
                        System.out.println(
                            "Erreur lors de la fermeture."
                        );
                    }
                });

            } catch (Exception ex) {
                message.setText(
                    "Impossible de contacter le serveur. Vérifiez qu'il est démarré."
                );

                boutonConnexion.setDisable(false);
                boutonConnexion.setText("Entrer  ▸");
            }
        });

        // Permet de se connecter avec la touche Entrée
        champPseudo.setOnAction(e -> boutonConnexion.fire());

        // Animation d'apparition
        formulaire.setOpacity(0);
        formulaire.setTranslateY(25);

        FadeTransition apparition = new FadeTransition(
            Duration.millis(900), formulaire
        );
        apparition.setFromValue(0);
        apparition.setToValue(1);
        apparition.play();

        TranslateTransition mouvement = new TranslateTransition(
            Duration.millis(900), formulaire
        );
        mouvement.setFromY(25);
        mouvement.setToY(0);
        mouvement.play();

        // Fenêtre
        Scene scene = new Scene(root, 1120, 680);

        stage.setTitle("NexoChat | Connexion");
        stage.setScene(scene);
        stage.setMinWidth(950);
        stage.setMinHeight(620);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
