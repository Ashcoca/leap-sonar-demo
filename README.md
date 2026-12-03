# Sonar Leap Demo

Steps:

`docker pull sonarqube` -- just to start pulling the image early.

`docker run -d --name sonarqube -p 9000:9000 sonarqube:community`


Create Global Access token in Sonar then:
`export SONAR_TOKEN=paste-the-token-here`