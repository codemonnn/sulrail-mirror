#!/bin/bash

cd "$(dirname "$0")"

docker build --build-arg DOCKER_GID=$(getent group docker | cut -d: -f3) -t jenkins-docker:latest ./jenkins
docker-compose -f docker-compose.base.yml -f docker-compose.infra.yml -f docker-compose.sulrail.yml up -d