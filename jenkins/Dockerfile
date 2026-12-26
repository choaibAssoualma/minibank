FROM jenkins/jenkins:lts-jdk21
USER root

RUN apt-get update \
 && apt-get install -y --no-install-recommends maven \
 && rm -rf /var/lib/apt/lists/*

# Le client Docker : il parlera au Docker de ton PC
COPY --from=docker:29-cli /usr/local/bin/docker /usr/local/bin/docker
COPY --from=docker:29-cli /usr/local/libexec/docker/cli-plugins/docker-buildx /usr/local/libexec/docker/cli-plugins/docker-buildx

# kind et kubectl (amd64 = Intel/AMD, arm64 = Mac Apple Silicon)
RUN ARCH="$(dpkg --print-architecture)" \
 && curl -fsSLo /usr/local/bin/kind "https://github.com/kubernetes-sigs/kind/releases/download/v0.33.0/kind-linux-${ARCH}" \
 && curl -fsSLo /usr/local/bin/kubectl "https://dl.k8s.io/release/v1.37.4/bin/linux/${ARCH}/kubectl" \
 && chmod +x /usr/local/bin/kind /usr/local/bin/kubectl

RUN jenkins-plugin-cli --plugins workflow-aggregator git junit pipeline-stage-view
