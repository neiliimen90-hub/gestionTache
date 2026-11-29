
pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    environment {
        IMAGE     = 'neiliimen/gestiontache'
        TAG       = "${env.BUILD_NUMBER}"
        JAVA_HOME = '/opt/java/jdk-17'
        MVN       = '/usr/local/src/maven/bin/mvn'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Tests') {
            steps {
                sh '$MVN -B clean verify'
            }
            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker build -t $IMAGE:$TAG -t $IMAGE:latest .
                '''
            }
        }

        stage('Trivy Scan') {
            steps {
                sh '''
                    docker save $IMAGE:$TAG -o image.tar

                    docker run --rm \
                    -v "$WORKSPACE":/work \
                    -v trivy-cache:/root/.cache \
                    aquasec/trivy:latest image \
                    --input /work/image.tar \
                    --scanners vuln \
                    --skip-db-update \
                    --pkg-types os \
                    --severity CRITICAL \
                    --exit-code 1 \
                    --format table \
                    --output /work/trivy-report.txt
                '''
            }
            post {
                always {
                    sh 'rm -f image.tar'
                    archiveArtifacts artifacts: 'trivy-report.txt',
                                     allowEmptyArchive: true
                }
            }
        }

        stage('Push Docker Hub') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub',
                        usernameVariable: 'DH_USER',
                        passwordVariable: 'DH_PASS'
                    )
                ]) {
                    sh '''
                        echo "$DH_PASS" | docker login \
                        -u "$DH_USER" --password-stdin

                        docker push $IMAGE:$TAG
                        docker push $IMAGE:latest
                    '''
                }
            }
        }

        stage('Deploy K8s') {
            steps {
                sh '''
                    kubectl set image deployment/gestiontache \
                    gestiontache=$IMAGE:$TAG

                    kubectl rollout status deployment/gestiontache \
                    --timeout=600s
                '''
            }
        }

        
stage('Health Check') {
    steps {
        sh '''
            echo "Checking Kubernetes pods..."
            kubectl get pods

            echo "Checking Kubernetes service..."
            kubectl get svc

            echo "Starting port forwarding..."

            kubectl port-forward \
                service/gestiontache-svc \
                18080:8080 > /tmp/health-check.log 2>&1 &

            PF_PID=$!

            trap 'kill $PF_PID 2>/dev/null || true' EXIT

            echo "Waiting for application..."

            for i in $(seq 1 15); do
                if curl -fsS http://localhost:18080/actuator/health; then
                    echo ""
                    echo "Application is UP!"
                    exit 0
                fi

                sleep 5
            done

            echo "Health Check FAILED!"
            cat /tmp/health-check.log
            exit 1
        '''
     }
   }
 }
    post {
        always {
            echo 'Pipeline execution finished.'
        }
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed. Check the logs.'
        }
    }
}

