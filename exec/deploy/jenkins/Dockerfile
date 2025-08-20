FROM jenkins/jenkins:2.516.1-lts

ARG DOCKER_GID=999

USER root

RUN apt-get update && apt-get install -y docker.io docker-compose
RUN groupmod -g ${DOCKER_GID} docker && usermod -aG docker jenkins

USER jenkins

# sudo docker build --build-arg DOCKER_GID=$(getent group docker | cut -d: -f3) -t jenkins-docker:latest .