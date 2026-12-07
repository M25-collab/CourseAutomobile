pipeline {
    agent any

    stages {
        stage('Build') {
            steps {
                sh 'mkdir -p bin'
                sh 'javac -d bin src/ClassementPartage.java src/Course.java src/Main.java src/Simulation.java src/TestsAutomatises.java src/Voiture.java src/VoitureRunnable.java'
            }
        }

        stage('Test') {
            steps {
                sh 'java -cp bin TestsAutomatises'
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    if command -v docker >/dev/null 2>&1; then
                        docker build -t course-automobile .
                    else
                        echo "[INFO] Commande docker absente dans le conteneur Jenkins."
                        echo "[INFO] Executer sur l'hote : docker build -t course-automobile . && docker run --rm course-automobile"
                    fi
                '''
            }
        }
    }
}
