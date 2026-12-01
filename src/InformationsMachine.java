public class InformationsMachine {

    public static void main(String[] args) {

        Runtime runtime = Runtime.getRuntime();

        System.out.println("===== INFORMATIONS MACHINE =====");

        System.out.println("Processeur (nombre de processeurs logiques) : "
                + runtime.availableProcessors());

        System.out.println("Version Java : "
                + System.getProperty("java.version"));

        System.out.println("Système : "
                + System.getProperty("os.name"));

        System.out.println("Architecture : "
                + System.getProperty("os.arch"));
    }
}