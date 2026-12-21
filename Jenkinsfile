pipeline {
  agent any
  tools { maven 'mymaven' }
  environment {
    IMAGE = "satyamummidi/employee-api"
    SONAR = "mysonar"
    DOCKER_CREDS = "dockerhub-creds"
  }
  stages {
    stage('Checkout') { steps { checkout scm } }
    stage('Build and Test') { steps { sh 'mvn -B clean verify' } }
    stage('SonarQube Analysis') {
      steps {
        withSonarQubeEnv("${SONAR}") {
          sh 'mvn -B sonar:sonar'
        }
      }
    }
    stage('Quality Gate') {
      steps { timeout(time: 5, unit: 'MINUTES') { waitForQualityGate abortPipeline: true } }
    }
    stage('Build Image') { steps { sh 'docker build -t $IMAGE:$BUILD_NUMBER .' } }
    stage('Trivy Image Scan') {
      steps { sh 'trivy image --exit-code 1 --severity HIGH,CRITICAL $IMAGE:$BUILD_NUMBER' }
    }
    stage('Push Image') {
      steps {
        withCredentials([usernamePassword(credentialsId: "${DOCKER_CREDS}", usernameVariable: 'DH_USER', passwordVariable: 'DH_PASS')]) {
          sh 'echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin'
          sh 'docker push $IMAGE:$BUILD_NUMBER'
          sh 'docker tag $IMAGE:$BUILD_NUMBER $IMAGE:latest && docker push $IMAGE:latest'
          sh 'docker logout'
        }
      }
    }
    stage('Deploy to Kubernetes') {
      steps {
        sh 'sed "s|IMAGE_PLACEHOLDER|$IMAGE:$BUILD_NUMBER|g" k8s/deployment.yaml | kubectl apply -f -'
        sh 'kubectl apply -f k8s/service.yaml'
        sh 'kubectl rollout status deployment/employee-api -n employee-app --timeout=180s'
      }
    }
  }
  post { always { junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'; archiveArtifacts allowEmptyArchive: true, artifacts: 'target/*.jar' } }
}
