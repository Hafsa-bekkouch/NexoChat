package ma.chat;

import java.io.File;
import java.time.LocalDateTime;

public class Echange {

    public enum NatureEchange {
        TEXTE,
        IMAGE,
        AUDIO,
        VIDEO,
        FICHIER
    }

    private String expediteur;
    private String contenu;
    private NatureEchange type;
    private File fichier;
    private LocalDateTime date;

    public Echange(String expediteur, String contenu,
                   NatureEchange type, File fichier) {

        this.expediteur = expediteur;
        this.contenu = contenu;
        this.type = type;
        this.fichier = fichier;
        this.date = LocalDateTime.now();
    }

    public String getExpediteur() {
        return expediteur;
    }

    public String getContenu() {
        return contenu;
    }

    public NatureEchange getType() {
        return type;
    }

    public File getFichier() {
        return fichier;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
