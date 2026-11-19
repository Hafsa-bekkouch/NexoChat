package ma.chat;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Orientation;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import ma.chat.reseau.Dictaphone;
import ma.chat.reseau.FichierEntrant;
import ma.chat.reseau.LiaisonServeur;

public class EspaceDiscussion {

    private final String fond = "#0B1220";
    private final String emeraude = "#10B981";
    private final String texte = "#E6EDF7";
    private final String gris = "#8A9BB8";

    private Button creerBouton(String titre, String couleur) {

        Button bouton = new Button(titre);

        bouton.setStyle(
            "-fx-background-color: " + couleur + ";" +
            "-fx-text-fill: #04281F;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 11 16;" +
            "-fx-cursor: hand;"
        );

        return bouton;
    }

    private void afficherVue(StackPane conteneur, Node vue) {

        conteneur.getChildren().setAll(vue);

        vue.setOpacity(0);

        FadeTransition animation = new FadeTransition(
            Duration.millis(300),
            vue
        );

        animation.setFromValue(0);
        animation.setToValue(1);
        animation.play();
    }

    public void afficher(
            Stage stage,
            String pseudo,
            LiaisonServeur connexion) { 
    	//LiaisonServeur connexion	L'objet qui permet de communiquer avec le serveur

        // ==========================================
        // 1. GESTION DES CONVERSATIONS
        // ==========================================

        String[] destinataireSelectionne = {null};
        //Elle permet de mémoriser le contact avec lequel l'utilisateur souhaite discuter
        //Elle permet de conserver les conversations séparément pour chaque utilisateur
        Map<String, List<Echange>> conversations =
            new HashMap<>();

        List<Echange> historiqueIA = new ArrayList<>();

        // ==========================================
        // 2. BARRE LATERALE
        // ==========================================

        Label logo = new Label("◆ HafsaChat");

        logo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + emeraude + ";"
        );

        Label sousTitre = new Label("Salon de discussion");

        sousTitre.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: " + gris + ";"
        );

        Label avatarProfil = new Label(
            pseudo.substring(0, 1).toUpperCase()
        );

        avatarProfil.setMinSize(44, 44);
        avatarProfil.setAlignment(Pos.CENTER);

        avatarProfil.setStyle(
            "-fx-background-color: #0F2F2B;" +
            "-fx-text-fill: " + emeraude + ";" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;"
        );

        Label nomProfil = new Label(pseudo);

        nomProfil.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + texte + ";"
        );

        Label statutProfil = new Label("En ligne");

        statutProfil.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #34D399;"
        );

        VBox infosProfil = new VBox(4, nomProfil, statutProfil);

        HBox profil = new HBox(
            12,
            avatarProfil,
            infosProfil
        );

        profil.setAlignment(Pos.CENTER_LEFT);
        profil.setPadding(new Insets(14));

        profil.setStyle(
            "-fx-background-color: #17233D;" +
            "-fx-background-radius: 8;"
        );

        // Bouton IA
        Button boutonAgentIA = new Button(
            "⚡  Assistant IA"
        );

        boutonAgentIA.setMaxWidth(Double.MAX_VALUE);
        boutonAgentIA.setPrefHeight(48);

        boutonAgentIA.setStyle(
            "-fx-background-color: linear-gradient(to right, #F59E0B, #F97316);" +
            "-fx-text-fill: #2A1500;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        Label titreContacts = new Label("EN LIGNE");

        titreContacts.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + gris + ";" +
            "-fx-padding: 12 0 4 3;"
        );

        TextField recherche = new TextField();

        recherche.setPromptText("⌕  Filtrer les contacts");

        recherche.setStyle(
            "-fx-background-color: #17233D;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: #E6EDF7;" +
            "-fx-prompt-text-fill: #61728F;" +
            "-fx-padding: 12;" +
            "-fx-font-size: 12px;"
        );

        ObservableList<String> tousContacts =
            FXCollections.observableArrayList();

        FilteredList<String> contactsFiltres =
            new FilteredList<>(tousContacts, nom -> true);

        ListView<String> listeContacts = new ListView<>(
            contactsFiltres
        );

        recherche.textProperty().addListener(
            (observable, ancien, nouveau) -> {

                contactsFiltres.setPredicate(nom -> {

                    if (nouveau == null || nouveau.trim().isEmpty()) {
                        return true;
                    }

                    return nom.toLowerCase().contains(
                        nouveau.toLowerCase().trim()
                    );
                });
            }
        );

        listeContacts.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background-insets: 0;" +
            "-fx-base: #0E1626;" +
            "-fx-control-inner-background: #0E1626;" +
            "-fx-focus-color: transparent;" +
            "-fx-faint-focus-color: transparent;"
        );

        listeContacts.setCellFactory(list ->
            new javafx.scene.control.ListCell<String>() {

                @Override
                protected void updateItem(String nom, boolean empty) {

                    super.updateItem(nom, empty);

                    if (empty || nom == null) {

                        setGraphic(null);
                        setText(null);
                        setStyle("-fx-background-color: transparent;");

                        return;
                    }

                    Label avatar = new Label(
                        nom.substring(0, 1).toUpperCase()
                    );

                    avatar.setMinSize(43, 43);
                    avatar.setAlignment(Pos.CENTER);

                    avatar.setStyle(
                        "-fx-background-color: #0F2F2B;" +
                        "-fx-text-fill: #34D399;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7;"
                    );

                    Label nomContact = new Label(nom);

                    nomContact.setStyle(
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #25243A;"
                    );

                    Label description = new Label(
                        "Appuyer pour discuter"
                    );

                    description.setStyle(
                        "-fx-font-size: 10px;" +
                        "-fx-text-fill: #8A9BB8;"
                    );

                    VBox infos = new VBox(
                        5,
                        nomContact,
                        description
                    );

                    HBox ligne = new HBox(
                        12,
                        avatar,
                        infos
                    );

                    ligne.setAlignment(Pos.CENTER_LEFT);
                    ligne.setPadding(new Insets(10));

                    setGraphic(ligne);
                    setText(null);

                    setStyle(
                        "-fx-background-color: transparent;" +
                        "-fx-padding: 3;"
                    );
                }
            }
        );

//        VBox panneauGauche = new VBox(16);
//
//        panneauGauche.setPadding(
//            new Insets(25, 18, 20, 18)
//        );
//
//        panneauGauche.setPrefWidth(290);
//        panneauGauche.setMinWidth(250);
//
//        panneauGauche.setStyle(
//            "-fx-background-color: #0E1626;" +
//            "-fx-border-color: #1F2E4A;" +
//            "-fx-border-width: 0 1 0 0;"
//        );
//
//        panneauGauche.getChildren().addAll(
//            logo,
//            sousTitre,
//            profil,
//            boutonAgentIA,
//            titreContacts,
//            recherche,
//            listeContacts
//        );
//
//        VBox.setVgrow(listeContacts, Priority.ALWAYS);

        
        
        
        
        
        
        // Contacts affichés horizontalement dans la barre du haut
        listeContacts.setOrientation(Orientation.HORIZONTAL);
        listeContacts.setPrefHeight(84);
        listeContacts.setMinHeight(84);
        listeContacts.setMaxHeight(84);

        recherche.setPrefWidth(190);
        recherche.setMinWidth(150);

        boutonAgentIA.setMaxWidth(Region.USE_PREF_SIZE);
        boutonAgentIA.setPrefHeight(44);

        profil.setPadding(new Insets(8, 14, 8, 10));

        VBox marque = new VBox(2, logo, sousTitre);
        marque.setAlignment(Pos.CENTER_LEFT);

        HBox navbar = new HBox(18);

        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(10, 20, 10, 20));

        navbar.setStyle(
            "-fx-background-color: #0E1626;" +
            "-fx-border-color: #1F2E4A;" +
            "-fx-border-width: 0 0 1 0;"
        );

        navbar.getChildren().addAll(
            marque,
            profil,
            boutonAgentIA,
            recherche,
            listeContacts
        );

        //HBox.setHgrow(listeContacts, Priority.ALWAYS);
        // ==========================================
        // 3. ACCUEIL
        // ==========================================

        VBox accueil = new VBox(25);

        accueil.setAlignment(Pos.CENTER);
        accueil.setPadding(new Insets(35));

        accueil.setStyle(
            "-fx-background-color: " + fond + ";"
        );

//        Circle decoration1 = new Circle(
//            100,
//            Color.rgb(16, 185, 129, 0.10)
//        );
//
//        Circle decoration2 = new Circle(
//            65,
//            Color.rgb(245, 158, 11, 0.12)
//        );

        Label etoile = new Label("◆");

        etoile.setStyle(
            "-fx-font-size: 52px;" +
            "-fx-text-fill: " + emeraude + ";"
        );

        StackPane iconeAccueil = new StackPane(
           // decoration1,
           // decoration2,
            etoile
        );

        Label bienvenue = new Label(
            "Salut, " + pseudo + " !"
        );

        bienvenue.setStyle(
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + texte + ";"
        );

        Label descriptionAccueil = new Label(
            "Votre salon NexoChat est prêt.\n" +
            "Choisissez un contact ou lancez l'assistant IA."
        );

        descriptionAccueil.setAlignment(Pos.CENTER);
        descriptionAccueil.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + gris + ";" +
            "-fx-text-alignment: center;"
        );

        Button boutonAccueilIA = creerBouton(
            "⚡  Lancer l'assistant IA",
            "#F59E0B"
        );
        Button boutonFarah= creerBouton(
        		"⚡ Farah",
        		"#F59E0B"
        		
        		
        		);

//        boutonAccueilIA.setPrefHeight(50);
//
//        VBox carteAccueil = new VBox(
//            22,
//            iconeAccueil,
//            bienvenue,
//            descriptionAccueil,
//            boutonAccueilIA
//        );

//        carteAccueil.setAlignment(Pos.CENTER);
//        carteAccueil.setMaxWidth(570);
//        carteAccueil.setPadding(new Insets(45));
//
//        carteAccueil.setStyle(
//            "-fx-background-color: #111A2E;" +
//            "-fx-background-radius: 7;" +
//            "-fx-border-color: #1F2E4A;" +
//            "-fx-border-radius: 10;" +
//            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 25, 0.12, 0, 8);"
//        );
//
//        accueil.getChildren().add(carteAccueil);

        // ==========================================
        // 4. ZONE PRINCIPALE
        // ==========================================

        StackPane contenuCentral = new StackPane();

        contenuCentral.setStyle(
            "-fx-background-color: " + fond + ";"
        );

        // ==========================================
        // 5. CONVERSATION PRIVEE
        // ==========================================

        Button boutonRetour = new Button("◂ Accueil");

        boutonRetour.setStyle(
            "-fx-background-color: #17233D;" +
            "-fx-text-fill: #34D399;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 9 13;" +
            "-fx-cursor: hand;"
        );

        Label avatarContact = new Label("?");

        avatarContact.setMinSize(43, 43);
        avatarContact.setAlignment(Pos.CENTER);

        avatarContact.setStyle(
            "-fx-background-color: #0F2F2B;" +
            "-fx-text-fill: #34D399;" +
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;"
        );

        Label titreConversation = new Label();

        titreConversation.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + texte + ";"
        );

        Label statutConversation = new Label(
            "Discussion privée"
        );

        statutConversation.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: " + gris + ";"
        );

        VBox infosConversation = new VBox(
            5,
            titreConversation,
            statutConversation
        );

        HBox enteteConversation = new HBox(
            14,
            boutonRetour,
            avatarContact,
            infosConversation
        );

        enteteConversation.setAlignment(Pos.CENTER_LEFT);
        enteteConversation.setPadding(new Insets(15, 22, 15, 22));

        enteteConversation.setStyle(
            "-fx-background-color: #0E1626;" +
            "-fx-border-color: #1F2E4A;" +
            "-fx-border-width: 0 0 1 0;"
        );

        ListView<Echange> messages = new ListView<>();

        messages.setCellFactory(param -> new BulleChat());

        messages.setStyle(
            "-fx-background-color: " + fond + ";" +
            "-fx-control-inner-background: " + fond + ";" +
            "-fx-base: #0E1626;" +
            "-fx-background-insets: 0;"
        );

        // ==========================================
        // 6. BARRE DE SAISIE PRIVEE
        // ==========================================

        TextField champMessage = new TextField();

        champMessage.setPromptText("Votre message…");

        champMessage.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #E6EDF7;" +
            "-fx-prompt-text-fill: #61728F;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 10;"
        );

        //HBox.setHgrow(champMessage, Priority.ALWAYS);

        Button boutonEnvoyer = creerBouton("Envoyer ▸", emeraude);

        Button boutonImage = new Button("🖼 Photo");
        Button boutonAudio = new Button("🎤 Vocal");
        Button boutonVideo = new Button("🎞 Vidéo");
        Button boutonFichier = new Button("📎 Fichier");
        Button boutonEmoji = new Button("☺ Emoji");

        String stylePieceJointe =
            "-fx-background-color: #17233D;" +
            "-fx-text-fill: #6EE7B7;" +
            "-fx-font-size: 11px;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 10;" +
            "-fx-cursor: hand;";

        boutonImage.setStyle(stylePieceJointe);
        boutonAudio.setStyle(stylePieceJointe);
        boutonVideo.setStyle(stylePieceJointe);
        boutonFichier.setStyle(stylePieceJointe);
        boutonEmoji.setStyle(stylePieceJointe);

        HBox zoneSaisie = new HBox(
            7,
            boutonEmoji,
            boutonImage,
            boutonVideo,
            boutonFichier,
            boutonAudio,
            champMessage,
            boutonEnvoyer
        );

        zoneSaisie.setAlignment(Pos.CENTER);
        zoneSaisie.setPadding(new Insets(12));

        zoneSaisie.setStyle(
            "-fx-background-color: #111A2E;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #22324F;" +
            "-fx-border-radius: 8;"
        );

        VBox zoneDiscussion = new VBox(
            12,
            zoneSaisie
        );

        zoneDiscussion.setPadding(
            new Insets(10, 20, 18, 20)
        );

        BorderPane panneauConversation = new BorderPane();

        panneauConversation.setTop(enteteConversation);
        panneauConversation.setCenter(messages);
        panneauConversation.setBottom(zoneDiscussion);

        panneauConversation.setStyle(
            "-fx-background-color: " + fond + ";"
        );

        // ==========================================
        // 7. CONVERSATION AVEC L'AGENT IA
        // ==========================================

        Button boutonRetourIA = new Button("◂ Accueil");

        boutonRetourIA.setStyle(
            "-fx-background-color: #17233D;" +
            "-fx-text-fill: #34D399;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 9 13;" +
            "-fx-cursor: hand;"
        );

        Label avatarIA = new Label("⚡");

        avatarIA.setMinSize(45, 45);
        avatarIA.setAlignment(Pos.CENTER);

        avatarIA.setStyle(
            "-fx-background-color: #0F2F2B;" +
            "-fx-text-fill: #FBBF24;" +
            "-fx-font-size: 22px;" +
            "-fx-background-radius: 7;"
        );

        Label titreIA = new Label("Assistant IA");

        titreIA.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + texte + ";"
        );

        Label statutIA = new Label("Assistant intelligent • toujours disponible");

        statutIA.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #34D399;"
        );

        VBox infosIA = new VBox(5, titreIA, statutIA);

        HBox enteteIA = new HBox(
            14,
            boutonRetourIA,
            avatarIA,
            infosIA
        );

        enteteIA.setAlignment(Pos.CENTER_LEFT);
        enteteIA.setPadding(new Insets(15, 22, 15, 22));

        enteteIA.setStyle(
            "-fx-background-color: #0E1626;" +
            "-fx-border-color: #1F2E4A;" +
            "-fx-border-width: 0 0 1 0;"
        );

        ListView<Echange> messagesIA = new ListView<>();

        messagesIA.setCellFactory(param -> new BulleChat());

        messagesIA.setStyle(
            "-fx-background-color: " + fond + ";" +
            "-fx-control-inner-background: " + fond + ";" +
            "-fx-base: #0E1626;"
        );

        Label statutGeneration = new Label();

        statutGeneration.setStyle(
            "-fx-text-fill: " + emeraude + ";" +
            "-fx-font-size: 11px;"
        );

        TextField champIA = new TextField();

        champIA.setPromptText(
            "Écrivez votre question…"
        );

        champIA.setStyle(
            "-fx-background-color: #17233D;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: #E6EDF7;" +
            "-fx-prompt-text-fill: #61728F;" +
            "-fx-padding: 13;" +
            "-fx-font-size: 13px;"
        );

       // HBox.setHgrow(champIA, Priority.ALWAYS);

        Button boutonEnvoyerIA = creerBouton(
            "Envoyer ▸",
            "#F59E0B"
        );

        HBox zoneSaisieIA = new HBox(
            10,
            champIA,
            boutonEnvoyerIA
        );

        zoneSaisieIA.setAlignment(Pos.CENTER);
        zoneSaisieIA.setPadding(new Insets(13));

        VBox basIA = new VBox(
            7,
            statutGeneration,
            zoneSaisieIA
        );

        basIA.setPadding(new Insets(10, 20, 18, 20));

        basIA.setStyle("-fx-background-color: #0E1626;");

        BorderPane panneauIA = new BorderPane();

        panneauIA.setTop(enteteIA);
        panneauIA.setCenter(messagesIA);
        panneauIA.setBottom(basIA);

        panneauIA.setStyle(
            "-fx-background-color: " + fond + ";"
        );

        // ==========================================
        // 8. NAVIGATION ENTRE LES PAGES
        // ==========================================

        Runnable retourAccueil = () -> {

            destinataireSelectionne[0] = null;

            listeContacts.getSelectionModel().clearSelection();

            afficherVue(contenuCentral, accueil);
        };

        boutonRetour.setOnAction(e -> retourAccueil.run());

        boutonRetourIA.setOnAction(e -> retourAccueil.run());

        boutonAgentIA.setOnAction(e -> {

            listeContacts.getSelectionModel().clearSelection();

            destinataireSelectionne[0] = null;

            afficherVue(contenuCentral, panneauIA);
        });

        boutonAccueilIA.setOnAction(e -> {

            listeContacts.getSelectionModel().clearSelection();

            destinataireSelectionne[0] = null;

            afficherVue(contenuCentral, panneauIA);
        });

        listeContacts.getSelectionModel()
            .selectedItemProperty().addListener(
                (observable, ancien, nouveau) -> {

                    if (nouveau == null) {
                        return;
                    }

                    destinataireSelectionne[0] = nouveau;

                    titreConversation.setText(nouveau);

                    avatarContact.setText(
                        nouveau.substring(0, 1).toUpperCase()
                    );

                    conversations.computeIfAbsent(
                        nouveau,
                        nom -> new ArrayList<>()
                    );

                    messages.getItems().setAll(
                        conversations.get(nouveau)
                    );

                    afficherVue(
                        contenuCentral,
                        panneauConversation
                    );
                }
            );

        // ==========================================
        // 9. ENVOI DES FICHIERS
        // ==========================================

        Consumer<String> envoyerFichier = type -> {

            if (destinataireSelectionne[0] == null) {
                return;
            }

            FileChooser choixFichier = new FileChooser();

            choixFichier.setTitle("Choisir un fichier");

            switch (type) {

                case "image":

                    choixFichier.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter(
                            "Images",
                            "*.png", "*.jpg", "*.jpeg", "*.gif"
                        )
                    );
                    break;

                case "audio":

                    choixFichier.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter(
                            "Fichiers audio",
                            "*.mp3", "*.wav", "*.ogg", "*.m4a"
                        )
                    );
                    break;

                case "video":

                    choixFichier.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter(
                            "Vidéos",
                            "*.mp4", "*.avi", "*.mov", "*.mkv"
                        )
                    );
                    break;

                case "file":

                    choixFichier.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter(
                            "Tous les fichiers",
                            "*.*"
                        )
                    );
                    break;
            }

            File fichier = choixFichier.showOpenDialog(stage);

            if (fichier == null) {
                return;
            }

            String destinataire = destinataireSelectionne[0];

            connexion.envoyerFichier(
                destinataire,
                fichier,
                type
            );

            Echange.NatureEchange typeMessage;

            switch (type) {

                case "image":
                    typeMessage = Echange.NatureEchange.IMAGE;
                    break;

                case "audio":
                    typeMessage = Echange.NatureEchange.AUDIO;
                    break;

                case "video":
                    typeMessage = Echange.NatureEchange.VIDEO;
                    break;

                default:
                    typeMessage = Echange.NatureEchange.FICHIER;
                    break;
            }

            Echange message = new Echange(
                "Moi",
                fichier.getName(),
                typeMessage,
                fichier
            );

            conversations.computeIfAbsent(
                destinataire,
                nom -> new ArrayList<>()
            ).add(message);

            messages.getItems().add(message);
        };

        boutonImage.setOnAction(e ->
            envoyerFichier.accept("image")
        );

        boutonVideo.setOnAction(e ->
            envoyerFichier.accept("video")
        );

        boutonFichier.setOnAction(e ->
            envoyerFichier.accept("file")
        );

        // ==========================================
        // 10. ENREGISTREMENT VOCAL
        // ==========================================

        Dictaphone enregistreur =
            new Dictaphone();

        boolean[] enregistrementEnCours = {false};

        String[] destinataireEnregistrement = {null};

        boutonAudio.setOnAction(e -> {

            if (destinataireSelectionne[0] == null) {
                return;
            }

            if (!enregistrementEnCours[0]) {

                try {

                    destinataireEnregistrement[0] =
                        destinataireSelectionne[0];

                    enregistreur.demarrer();

                    enregistrementEnCours[0] = true;

                    boutonAudio.setText("⏹ Arrêter");

                    boutonAudio.setStyle(
                        "-fx-background-color: #3B1D2A;" +
                        "-fx-text-fill: #FB7185;" +
                        "-fx-font-size: 11px;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 10;"
                    );

                } catch (Exception ex) {

                    System.out.println(
                        "Erreur microphone : " + ex.getMessage()
                    );
                }

            } else {

                File fichierAudio = enregistreur.arreter();

                enregistrementEnCours[0] = false;

                boutonAudio.setText("🎤 Vocal");
                boutonAudio.setStyle(stylePieceJointe);

                if (fichierAudio != null
                        && fichierAudio.exists()
                        && fichierAudio.length() > 0) {

                    String destinataire =
                        destinataireEnregistrement[0];

                    connexion.envoyerFichier(
                        destinataire,
                        fichierAudio,
                        "audio"
                    );

                    Echange message = new Echange(
                        "Moi",
                        "Note vocale",
                        Echange.NatureEchange.AUDIO,
                        fichierAudio
                    );

                    conversations.computeIfAbsent(
                        destinataire,
                        nom -> new ArrayList<>()
                    ).add(message);

                    if (destinataire.equals(
                            destinataireSelectionne[0])) {

                        messages.getItems().add(message);
                    }
                }

                destinataireEnregistrement[0] = null;
            }
        });

        // ==========================================
        // 11. MENU EMOJIS
        // ==========================================

        ContextMenu menuEmoji = new ContextMenu();

        String[] emojis = {
            "😀", "😂", "😍", "🥰",
            "😊", "❤️", "👍", "🎉",
            "😎", "😭", "🔥", "👏",
            "😘", "🙌", "🤔", "💚"
        };

        for (String emoji : emojis) {

            MenuItem item = new MenuItem(emoji);

            item.setOnAction(e ->
                champMessage.appendText(emoji)
            );

            menuEmoji.getItems().add(item);
        }

        boutonEmoji.setOnAction(e ->
            menuEmoji.show(
                boutonEmoji,
                Side.BOTTOM,
                0,
                0
            )
        );

        // ==========================================
        // 12. ENVOI DES MESSAGES PRIVES
        // ==========================================

        boutonEnvoyer.setOnAction(e -> {

            String contenu = champMessage.getText().trim();

            if (destinataireSelectionne[0] == null
                    || contenu.isEmpty()) {
                return;
            }

            String destinataire = destinataireSelectionne[0];

            connexion.envoyerMessage(
                destinataire + "|" + contenu
            );

            Echange message = new Echange(
                "Moi",
                contenu,
                Echange.NatureEchange.TEXTE,
                null
            );

            conversations.computeIfAbsent(
                destinataire,
                nom -> new ArrayList<>()
            ).add(message);

            messages.getItems().add(message);

            champMessage.clear();
        });

        champMessage.setOnAction(
            e -> boutonEnvoyer.fire()
        );

        // ==========================================
        // 13. ENVOI DES QUESTIONS A L'IA
        // ==========================================

        Runnable envoyerQuestionIA = () -> {

            String question = champIA.getText().trim();

            if (question.isEmpty()) {
                return;
            }

            Echange questionUtilisateur = new Echange(
                "Moi",
                question,
                Echange.NatureEchange.TEXTE,
                null
            );

            historiqueIA.add(questionUtilisateur);

            messagesIA.getItems().add(questionUtilisateur);

            champIA.clear();

            statutGeneration.setText(
                "⚡ L'assistant IA réfléchit…"
            );

            boutonEnvoyerIA.setDisable(true);
            champIA.setDisable(true);

            try {

                connexion.envoyerQuestionIA(question);

            } catch (Exception ex) {

                statutGeneration.setText(
                    "Erreur lors de l'envoi de la question."
                );

                boutonEnvoyerIA.setDisable(false);
                champIA.setDisable(false);
            }
        };

        boutonEnvoyerIA.setOnAction(
            e -> envoyerQuestionIA.run()
        );

        champIA.setOnAction(
            e -> envoyerQuestionIA.run()
        );

        // ==========================================
        // 14. FENETRE PRINCIPALE
        // ==========================================

        afficherVue(contenuCentral, accueil);

        BorderPane root = new BorderPane();

//        root.setLeft(panneauGauche);
        root.setTop(navbar);
        root.setCenter(contenuCentral);
        root.setStyle("-fx-font-family: 'Trebuchet MS';");

        Scene scene = new Scene(root, 1220, 760);

        stage.setTitle("NexoChat | " + pseudo);
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

        // ==========================================
        // 15. RECEPTION DES MESSAGES
        // ==========================================

        connexion.demarrerReception(message -> {

            Platform.runLater(() -> {

                // Réponse de l'agent IA
                if (message.startsWith("IA|")) {

                    String reponse = message.substring(3);

                    Echange messageIA = new Echange(
                        "Assistant IA",
                        reponse,
                        Echange.NatureEchange.TEXTE,
                        null
                    );

                    historiqueIA.add(messageIA);

                    messagesIA.getItems().add(messageIA);

                    statutGeneration.setText("");

                    boutonEnvoyerIA.setDisable(false);
                    champIA.setDisable(false);

                    return;
                }

                // Liste des utilisateurs
                if (message.startsWith("USERS|")) {

                    tousContacts.clear();

                    String utilisateurs = message.substring(6);

                    if (!utilisateurs.isEmpty()) {

                        String[] pseudos = utilisateurs.split(",");

                        for (String nom : pseudos) {

                            if (!nom.isEmpty()
                                    && !nom.equalsIgnoreCase(pseudo)
                                    && !tousContacts.contains(nom)) {

                                tousContacts.add(nom);
                            }
                        }
                    }
                }

                // Connexion d'un utilisateur
                else if (message.startsWith("CONNEXION|")) {

                    String nouveauPseudo = message.substring(10);

                    if (destinataireSelectionne[0] != null) {

                        Echange notification = new Echange(
                            "Système",
                            nouveauPseudo + " vient de se connecter.",
                            Echange.NatureEchange.TEXTE,
                            null
                        );

                        messages.getItems().add(notification);
                    }
                }

                // Message privé reçu
                else if (message.startsWith("De ")) {

                    int position = message.indexOf(" : ");

                    if (position != -1) {

                        String expediteur =
                            message.substring(3, position);

                        String contenu =
                            message.substring(position + 3);

                        Echange messageRecu = new Echange(
                            expediteur,
                            contenu,
                            Echange.NatureEchange.TEXTE,
                            null
                        );

                        conversations.computeIfAbsent(
                            expediteur,
                            nom -> new ArrayList<>()
                        ).add(messageRecu);

                        if (expediteur.equals(
                                destinataireSelectionne[0])) {

                            messages.getItems().add(messageRecu);
                        }
                    }
                }

                // Notification système
                else {

                    Echange notification = new Echange(
                        "Système",
                        message,
                        Echange.NatureEchange.TEXTE,
                        null
                    );

                    if (destinataireSelectionne[0] != null) {
                        messages.getItems().add(notification);
                    }
                }
            });

        }, fichierRecu -> {

            Platform.runLater(() -> {

                String expediteur =
                    fichierRecu.getExpediteur();

                String typeFichier =
                    fichierRecu.getTypeFichier();

                Echange.NatureEchange typeMessage;

                switch (typeFichier) {

                    case "image":
                        typeMessage = Echange.NatureEchange.IMAGE;
                        break;

                    case "audio":
                        typeMessage = Echange.NatureEchange.AUDIO;
                        break;

                    case "video":
                        typeMessage = Echange.NatureEchange.VIDEO;
                        break;

                    default:
                        typeMessage = Echange.NatureEchange.FICHIER;
                        break;
                }

                Echange messageFichier = new Echange(
                    expediteur,
                    fichierRecu.getNomFichier(),
                    typeMessage,
                    fichierRecu.getFichier()
                );

                conversations.computeIfAbsent(
                    expediteur,
                    nom -> new ArrayList<>()
                ).add(messageFichier);

                if (expediteur.equals(
                        destinataireSelectionne[0])) {

                    messages.getItems().add(messageFichier);
                }

                System.out.println(
                    "Fichier reçu : "
                    + fichierRecu.getFichier().getAbsolutePath()
                );
            });
        });
    }
}
