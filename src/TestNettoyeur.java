
public class TestNettoyeur {

    public static void main(String[] args) {

        Nettoyeur nettoyeur = new Nettoyeur();

        String texte = "<b>Le Chat</b> mange 3 souris, voir https://exemple.org/x ou contact@exemple.org !!!";

        String resultat = nettoyeur.nettoyerLigne(texte);

        System.out.println("Texte original :");
        System.out.println(texte);

        System.out.println("\nTexte nettoyé :");
        System.out.println(resultat);
    }
}
