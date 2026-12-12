
CourseAutomobile — Simulation de Courses Automobiles en Java (GL, Concurrence & DevOps)Projet transversal de L3 MIAGE réalisé par Mohamed Cissokho (43009534).Cette application console en Java permet de gérer un parc de véhicules, de configurer et simuler des courses automobiles (en mode séquentiel, automatique ou concurrent via multithreading), et s'intègre dans une chaîne CI/CD complète avec Git/GitHub, Jenkins et Docker.Fonctionnalités principalesGestion des voitures (CRUD) : ajout, affichage, recherche par identifiant, modification et suppression avec contrôles d'intégrité (identifiant unique, vitesse strictement positive, protection d'une voiture engagée dans une course active).Configuration d'une course : définition de l'identifiant, du nom, de la distance totale ($> 0$) et inscription d'au moins 2 véhicules distincts.Simulation séquentielle (Partie 1) : progression tour par tour avec plafonnement à la distance totale et départage déterministe (nombre de tours, temps théorique exact $\text{distance} / \text{vitesse}$, puis identifiant).Mode automatique (auto) : exécution sans interaction utilisateur via argument en ligne de commande pour les tests et le déploiement conteneurisé.Simulation concurrente (Partie 2) :Option 9 : un thread par voiture (VoitureRunnable implémentant Runnable), synchronisation du classement partagé via synchronized (ClassementPartage) et coordination par join().Option 10 : exécution via un pool fixe de 3 threads (ExecutorService / Executors.newFixedThreadPool(3)).Tests automatisés : suite de validation (TestsAutomatises.java) vérifiant les scénarios nominaux et les cas d'erreur avec code de sortie non nul en cas d'échec.Structure du dépôtCourseAutomobile/
├── src/
│   ├── Main.java                 # Point d'entrée (menu console interactif & mode auto)
│   ├── Voiture.java              # Modèle métier d'un véhicule
│   ├── Course.java               # Modèle et validation d'une course
│   ├── Simulation.java           # Moteur de simulation séquentielle et concurrente
│   ├── VoitureRunnable.java      # Tâche concurrente associée à une voiture (Runnable)
│   ├── ClassementPartage.java    # Ressource partagée synchronisée pour les arrivées
│   └── TestsAutomatises.java     # Suite de tests automatisés pour le pipeline CI/CD
├── Dockerfile                    # Image Docker Java 17 exécutant la simulation en mode auto
├── Jenkinsfile                   # Pipeline CI/CD (Build, Test, Deploy)
└── README.md                     # Documentation du projet
Compilation et exécution en localPrérequisJDK 17 (ou version compatible)Docker (optionnel, pour l'exécution conteneurisée)1. Compiler le projetmkdir -p bin
javac -d bin src/*.java
2. Lancer l'application en mode interactif (menu console)java -cp bin Main
3. Lancer l'application en mode automatique (sans saisie utilisateur)java -cp bin Main auto
4. Exécuter les tests automatisésjava -cp bin TestsAutomatises
Conteneurisation avec DockerConstruire l'image Dockerdocker build -t course-automobile .
Lancer la simulation dans un conteneur# Exécution avec suppression automatique du conteneur à la fin
docker run --rm course-automobile


docker run --name simu-course-1 course-automobile
docker ps -a
docker logs simu-course-1
docker inspect -f '{{.State.ExitCode}}' simu-course-1
Pipeline CI/CD (Git, GitHub & Jenkins)Gestion de versions : branches main (versions stables) et develop (intégration), version stable identifiée par le tag v1.0.0.Pipeline Jenkins (Jenkinsfile) :Build : compilation de toutes les classes Java avec javac -d bin src/*.java.Test : exécution de java -cp bin TestsAutomatises (arrêt immédiat du pipeline si un test échoue).Deploy : construction de l'image course-automobile et lancement du conteneur en mode auto (avec bascule documentée sur la machine hôte lorsque le binaire docker n'est pas présent dans le conteneur Jenkins).
