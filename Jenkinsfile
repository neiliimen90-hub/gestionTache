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
      steps { checkout scm }
    }

    stage('Build & Tests') {
      steps { sh '$MVN -B clean verify' }
      post {
        always {
          junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
        }
      }
    }

    stage('Docker Build') {
      steps { sh 'docker build -t $IMAGE:$TAG -t $IMAGE:latest .' }
    }
        stage('Trivy Scan') {
      steps {
        sh '''
          docker save $IMAGE:$TAG -o image.tar
          docker run --rm -v "$WORKSPACE":/work -v trivy-cache:/root/.cache/ \
            aquasec/trivy:latest image --input /work/image.tar \
            --scanners vuln --skip-db-update --pkg-types os --severity HIGH,CRITICAL --ignore-unfixed \
            --exit-code 0 > trivy-report.txt
          docker run --rm -v "$WORKSPACE":/work -v trivy-cache:/root/.cache/ \
            aquasec/trivy:latest image --input /work/image.tar \
            --scanners vuln --skip-db-update --pkg-types os --severity CRITICAL --ignore-unfixed --exit-code 1
        '''
      }
      post {
        always {
          sh 'rm -f image.tar'
          archiveArtifacts artifacts: 'trivy-report.txt', allowEmptyArchive: true
        }
      }
    }

    stage('Push Docker Hub') {
      steps {
        withCredentials([usernamePassword(credentialsId: 'dockerhub',
                         usernameVariable: 'DH_USER', passwordVariable: 'DH_PASS')]) {
          sh '''
            echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
            docker push $IMAGE:$TAG
            docker push $IMAGE:latest
          '''
        }
      }
    }

    stage('Deploy K8s') {
      steps {
        sh '''
          kubectl set image deployment/gestiontache gestiontache=$IMAGE:$TAG
          kubectl rollout status deployment/gestiontache --timeout=600s
        '''
      }
    }
  }

stage('Health Check') {
    steps {
        sh '''
            echo "Checking Kubernetes pods..."
            kubectl get pods

            echo "Checking Kubernetes service..."
            kubectl get svc

            echo "Checking application health..."
            URL=$(minikube service gestiontache-svc --url)

            curl --fail --retry 5 \
            --retry-delay 5 \
            --retry-connrefused \
            "$URL/actuator/health"
        '''
    }
}


  post {
    always { sh 'docker logout || true' }
  }
}
