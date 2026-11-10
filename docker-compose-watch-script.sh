#!/bin/bash
# Forzar detención y limpieza de contenedores previos antes de iniciar el modo watch
sudo docker compose -p sonidovivo_api down --remove-orphans

# Iniciar Docker Compose Watch
sudo docker compose -p sonidovivo_api watch