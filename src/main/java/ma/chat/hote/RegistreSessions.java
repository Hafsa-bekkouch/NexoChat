package ma.chat.hote;

import java.util.ArrayList;
import java.util.List;

public class RegistreSessions {

    private static List<SessionUtilisateur> clients = new ArrayList<>();

    public static synchronized void ajouterClient(SessionUtilisateur client) {
        clients.add(client);
        System.out.println("Nombre de clients connectes : " + clients.size());
    }

    public static synchronized void supprimerClient(SessionUtilisateur client) {
        clients.remove(client);
        System.out.println("Nombre de clients connectes : " + clients.size());
    }

    public static synchronized List<SessionUtilisateur> getClients() {
        return new ArrayList<>(clients);
    }

    public static synchronized SessionUtilisateur chercherClientParPseudo(String pseudo) {
        for (SessionUtilisateur client : clients) {
            if (client.getPseudo().equalsIgnoreCase(pseudo)) {
                return client;
            }
        }
        return null;
    }

    // Envoyer la liste des utilisateurs connectes a tous les clients
    public static synchronized void diffuserListeUtilisateurs() {

        StringBuilder liste = new StringBuilder("USERS|");

        for (SessionUtilisateur client : clients) {
            liste.append(client.getPseudo()).append(",");
        }

        for (SessionUtilisateur client : clients) {
            client.envoyerMessage(liste.toString());
        }
    }

    // Informer tous les clients qu'un utilisateur est connecte
    public static synchronized void diffuserConnexion(String pseudo) {

        for (SessionUtilisateur client : clients) {
            client.envoyerMessage("CONNEXION|" + pseudo);
        }
    }
}

/*Pourquoi utiliser new ArrayList<>(clients) dans getClients() ?

Pour retourner une copie de la liste. Ainsi, les autres classes ne peuvent 
pas modifier directement la liste originale.*/