#!/bin/bash

docker-compose -f docker-compose.base.yml -f docker-compose.infra.yml -f docker-compose.sulrail.yml down