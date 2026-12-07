pipeline {
    agent any

    stages {
        stage('Build') {
            steps {
                sh 'mkdir -p bin && javac -d bin src/*.java'
            }
        }

        stage('Test') {
            steps {
                sh 'java -cp bin TestsAutomatises'
            }
        }

        stage('Deploy') {
            steps {
                sh 'docker build -t course-automobile .'
                sh 'docker rm -f course-auto-run 2>/dev/null || true'
                sh 'docker run --name course-auto-run course-automobile'
            }
        }
    }
}
