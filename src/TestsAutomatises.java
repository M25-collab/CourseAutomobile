import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TestsAutomatises {

    public static void main(String[] args) {
        int echecs = 0;

        echecs += executerTest("Test 1 - Creation et recherche d'une voiture", TestsAutomatises::testCreationVoiture);
        echecs += executerTest("Test 2 - Progression des voitures au cours d'une simulation", TestsAutomatises::testProgression);
        echecs += executerTest("Test 3 - Detection de l'arrivee et plafonnement de la distance", TestsAutomatises::testDetectionArrivee);
        echecs += executerTest("Test 4 - Validation des donnees (doublon, moins de 2 voitures, distance invalide)", TestsAutomatises::testValidationDonnees);
        echecs += executerTest("Test 5 - Coherence du classement final", TestsAutomatises::testCoherenceClassement);

        if (echecs > 0) {
            System.err.println("ECHEC DES TESTS : " + echecs + " test(s) en erreur.");
            System.exit(1);
        }

        System.out.println("TOUS LES TESTS AUTOMATISES ONT REUSSI (5/5).");
    }

    @FunctionalInterface
    interface Verification {
        void run() throws Exception;
    }

    private static int executerTest(String nom, Verification v) {
        try {
            v.run();
            System.out.println("[OK] " + nom);
            return 0;
        } catch (Throwable t) {
            System.err.println("[KO] " + nom + " -> " + t.getMessage());
            return 1;
        }
    }

    private static void affirmer(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void testCreationVoiture() {
        Simulation sim = new Simulation();
        Voiture v = new Voiture("V1", "SF-24", "Ferrari", 25.0);
        sim.ajouterVoiture(v);

        Voiture trouvee = sim.rechercherVoiture("V1");
        affirmer(trouvee != null, "La voiture V1 doit etre retrouvee.");
        affirmer("SF-24".equals(trouvee.getNom()), "Le nom doit etre SF-24.");
        affirmer(Math.abs(trouvee.getVitesse() - 25.0) < 1e-6, "La vitesse doit etre 25.0.");
    }

    private static void testProgression() {
        Simulation sim = new Simulation();
        sim.ajouterVoiture(new Voiture("V1", "Rapide", "Ferrari", 20.0));
        sim.ajouterVoiture(new Voiture("V2", "Lente", "Renault", 10.0));
        sim.configurerCourse("C1", "Course Test", 100.0, Arrays.asList("V1", "V2"));
        sim.lancerSimulation();

        List<Simulation.ResultatVoiture> resultats = sim.getDerniersResultats();
        affirmer(!resultats.isEmpty(), "Les resultats ne doivent pas etre vides.");
        for (Simulation.ResultatVoiture r : resultats) {
            affirmer(r.distanceParcourue > 0, "Chaque voiture doit avoir progresse.");
        }
    }

    private static void testDetectionArrivee() {
        Simulation sim = new Simulation();
        sim.ajouterVoiture(new Voiture("V1", "Rapide", "Ferrari", 30.0));
        sim.ajouterVoiture(new Voiture("V2", "Lente", "Renault", 15.0));
        sim.configurerCourse("C2", "Course Arrivee", 100.0, Arrays.asList("V1", "V2"));
        sim.lancerSimulation();

        List<Simulation.ResultatVoiture> resultats = sim.getDerniersResultats();
        for (Simulation.ResultatVoiture r : resultats) {
            affirmer(r.arrivee, "La voiture " + r.voiture.getId() + " doit etre marquee arrivee.");
            affirmer(Math.abs(r.distanceParcourue - 100.0) < 1e-6,
                    "La distance finale doit etre plafonnee a 100.0 km.");
            affirmer(r.toursNecessaires > 0, "Le nombre de tours doit etre strictement positif.");
        }
    }

    private static void testValidationDonnees() {
        Simulation sim = new Simulation();
        sim.ajouterVoiture(new Voiture("V1", "SF-24", "Ferrari", 25.0));

        boolean doublonRefuse = false;
        try {
            sim.ajouterVoiture(new Voiture("V1", "Doublon", "BMW", 20.0));
        } catch (IllegalArgumentException e) {
            doublonRefuse = true;
        }
        affirmer(doublonRefuse, "Un identifiant de voiture en double doit lever IllegalArgumentException.");

        boolean uneSeuleVoitureRefusee = false;
        try {
            sim.configurerCourse("C3", "Solo", 100.0, Collections.singletonList("V1"));
        } catch (IllegalArgumentException e) {
            uneSeuleVoitureRefusee = true;
        }
        affirmer(uneSeuleVoitureRefusee, "Une course avec moins de 2 voitures doit etre refusee.");

        sim.ajouterVoiture(new Voiture("V2", "M4 GT3", "BMW", 20.0));
        boolean distanceInvalideRefusee = false;
        try {
            sim.configurerCourse("C4", "Distance Nulle", 0.0, Arrays.asList("V1", "V2"));
        } catch (IllegalArgumentException e) {
            distanceInvalideRefusee = true;
        }
        affirmer(distanceInvalideRefusee, "Une distance <= 0 doit etre refusee.");
    }

    private static void testCoherenceClassement() {
        Simulation sim = new Simulation();
        sim.ajouterVoiture(new Voiture("V1", "Rapide", "Ferrari", 30.0));
        sim.ajouterVoiture(new Voiture("V2", "Moyenne", "BMW", 20.0));
        sim.ajouterVoiture(new Voiture("V3", "Lente", "Renault", 10.0));
        sim.configurerCourse("C5", "Classement", 100.0, Arrays.asList("V1", "V2", "V3"));
        sim.lancerSimulation();

        List<Simulation.ResultatVoiture> resultats = sim.getDerniersResultats();
        affirmer(resultats.size() == 3, "Il doit y avoir 3 resultats.");
        affirmer("V1".equals(resultats.get(0).voiture.getId()), "V1 doit arriver 1er.");
        affirmer("V2".equals(resultats.get(1).voiture.getId()), "V2 doit arriver 2e.");
        affirmer("V3".equals(resultats.get(2).voiture.getId()), "V3 doit arriver 3e.");
        affirmer(resultats.get(0).toursNecessaires <= resultats.get(1).toursNecessaires
                && resultats.get(1).toursNecessaires <= resultats.get(2).toursNecessaires,
                "Le nombre de tours doit etre croissant dans le classement.");
    }
}
