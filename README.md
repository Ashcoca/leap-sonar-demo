# Sonar Leap Demo

Steps:

`docker pull sonarqube` -- just to start pulling the image early.

`docker run -d --name sonarqube -p 9000:9000 sonarqube:community`

### Generate an analysis token

My Account, Security, Generate Tokens. Shown once, then export SONAR_TOKEN=...

Create Global Access token in Sonar then:
`export SONAR_TOKEN=paste-the-token-here`


Run:

```bash
mvn clean test
```

```bash
mvn clean verify sonar:sonar
```

>The previous command run ran by generating a report, now let's make it a gate instead by adding a flag:

```bash
mvn clean verify sonar:sonar -Dsonar.qualitygate.wait=true
```



Jenkins

```groovy
stage('Quality Gate') {
    steps {
        withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
            sh 'mvn -B sonar:sonar -Dsonar.token=$SONAR_TOKEN -Dsonar.qualitygate.wait=true'
        }
    }
}
```