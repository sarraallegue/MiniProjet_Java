import java.nio.file.Path;
import java.util.concurrent.Callable;

public class TacheNettoyage implements Callable<ResultatNettoyage> {
    private final Path in, out;
    private final Nettoyeur nettoyeur;

    public TacheNettoyage(Path in, Path out, Nettoyeur nettoyeur) {
        this.in = in; this.out = out; this.nettoyeur = nettoyeur;
    }

    @Override
    public ResultatNettoyage call() throws Exception {
        System.out.println(Thread.currentThread().getName() + " -> " + in.getFileName());
        return nettoyeur.nettoyerFichier(in, out);   // l'exception remonte via Future.get()
    }
}
