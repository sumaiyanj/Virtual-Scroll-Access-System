pipeline {
  agent any
  triggers { pollSCM('H/2 * * * *') }
  stages {
    stage('Build') { steps { sh './gradlew clean build -x test' } }
    stage('Test')  { steps { sh './gradlew test jacocoTestReport jacocoTestCoverageVerification' } }
  }
  post {
    always {
      junit 'app/build/test-results/test/*.xml'
      jacoco execPattern: 'app/build/jacoco/*.exec'
    }
  }
}
