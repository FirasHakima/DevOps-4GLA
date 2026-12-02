FROM jenkins/inbound-agent:jdk25

USER root

RUN apt-get update && \
    apt-get install -y --no-install-recommends \
        maven \
        git \
        curl \
        ca-certificates \
        docker.io && \
    rm -rf /var/lib/apt/lists/*

USER jenkins
