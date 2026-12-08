# Sonar Leap Demo

Steps:

`docker pull sonarqube` -- just to start pulling the image early.

`docker run -d --name sonarqube -p 9000:9000 sonarqube:community`

### Generate an analysis token

My Account, Security, Generate Tokens. The token is only shown once so be sure to copy it down!

Create Global Access token in Sonar then in terminal:

`export SONAR_TOKEN=paste-the-token-here`

Run:

```bash
mvn clean test
```

```bash
mvn clean verify sonar:sonar
```

> The previous command run ran by generating a report, now let's make it a gate instead by adding a flag:

```bash
mvn clean verify sonar:sonar -Dsonar.qualitygate.wait=true
```



## Jenkins

### In Jenkins:

#### Install the SonarQube Scanner for Jenkins plugin:

In Manage Jenkins => System, add a SonarQube server named `sonar` with the host URL and a Secret **text** credential holding the analysis token, credential ID, give it a name: `sonar-token`

### In SonarQube:

#### Add a Webhook (if you want a blocking Quality Gate)

Under Administration => Configuration => Webhooks pointing at `http://your-jenkins/sonarqube-webhook/` so the server can push gate results back to Jenkins. You need this if you want to add the 

### Adding to pipeline script

Open your Jenkinsfile and add this stage to your pipeline script:

```groovy
stage('SonarQube Scan') {
    steps {
        withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
            sh 'mvn -B sonar:sonar -Dsonar.token=$SONAR_TOKEN'
        }
    }
}
```


If you have issues with the above snippet, it may be due to a missing Sonar URL, you can update it in your `pom.xml` see the file in this repo for an example.

`pom.xml`: Inside a `<properties>` block as `<sonar.host.url>http://your-server:9000</sonar.host.url>`

You can also rewrite the Jenkinsfile block to include this information:

```groovy
stage('SonarQube Scan') {
    steps {
        withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
            sh 'mvn -B sonar:sonar -Dsonar.host.url=http://your-sonarqube-url:9000 -Dsonar.token=$SONAR_TOKEN'
        }
    }
}
```

Alternative: this solution uses `withSonarQubeEnv` which is built into the Jenkins SonarQube plugin, it automatically injects the sonar URL and the secret that we configured in Jenkins

```groovy
stage('SonarQube Scan') {
    steps {
        withSonarQubeEnv('sonar') {
            sh 'mvn -B sonar:sonar'
        }
    }
}
```


```
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                        sh 'bash mvnw -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.2.0.4988:sonar -Dsonar.token="$SONAR_TOKEN"'
                    }
                }
            }
        }
```


Ignore this:

```
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                        sh 'bash mvnw -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.2.0.4988:sonar -Dsonar.token="$SONAR_TOKEN"'
                    }
                }
            }
        }

```
