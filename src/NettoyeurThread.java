
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class NettoyeurThread extends Thread {

    private final List<Path> fichiers;
    private final Path dossierSortie;
    private final Nettoyeur nettoyeur;

    // Chaque thread possède ses propres listes
    private final List<ResultatNettoyage> resultats = new ArrayList<>();
    private final List<String> erreurs = new ArrayList<>();

    // Constructeur
    public NettoyeurThread(
            String nom,
            List<Path> fichiers,
            Path dossierSortie,
            Nettoyeur nettoyeur) {

        super(nom);

        this.fichiers = fichiers;
        this.dossierSortie = dossierSortie;
        this.nettoyeur = nettoyeur;
    }

    // Traitement exécuté par le thread
    @Override
    public void run() {

        for (Path fichier : fichiers) {

            // Trace : quel thread traite quel fichier
            System.out.println(
                    getName() + " traite " + fichier.getFileName()
            );

            try {
                String nom = fichier.getFileName().toString();

                // Retirer l'extension .txt
                String nomBase = nom.substring(0, nom.length() - 4);

                // Construire le nom du fichier nettoyé
                Path fichierSortie = dossierSortie.resolve(
                        nomBase + ".clean.txt"
                );

                // Nettoyer le fichier
                ResultatNettoyage resultat =
                        nettoyeur.nettoyerFichier(fichier, fichierSortie);

                // Stocker le résultat dans la liste propre au thread
                resultats.add(resultat);

            } catch (IOException e) {

                // Enregistrer l'erreur et continuer avec le fichier suivant
                erreurs.add(
                        fichier.getFileName() + " : " + e.getMessage()
                );
            }
        }
    }

    // Accéder aux résultats après join()
    public List<ResultatNettoyage> getResultats() {
        return resultats;
    }

    // Accéder aux erreurs après join()
    public List<String> getErreurs() {
        return erreurs;
    }
}
