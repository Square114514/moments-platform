# .ide/Dockerfile

# 用 node 官方镜像，已经带 node + npm
FROM node:20

# 基础工具 + Java + Maven
RUN apt-get update && apt-get install -y \
    curl wget git unzip \
    build-essential \
    openjdk-17-jdk \
    bash-completion \
  && rm -rf /var/lib/apt/lists/*

# 安装 Maven 3.9.11（官方推荐方式）
ARG MAVEN_VERSION=3.9.11
ARG MAVEN_BASE_URL=https://dlcdn.apache.org/maven/maven-3

RUN wget ${MAVEN_BASE_URL}/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz -O /tmp/maven.tgz \
  && tar -xzf /tmp/maven.tgz -C /opt \
  && mv /opt/apache-maven-${MAVEN_VERSION} /opt/maven \
  && rm /tmp/maven.tgz

# Maven 环境变量
ENV MAVEN_HOME=/opt/maven
ENV PATH="${MAVEN_HOME}/bin:${PATH}"

# 安装 code-server（云端 VSCode）
RUN curl -fsSL https://code-server.dev/install.sh | sh \
  && code-server --install-extension cnbcool.cnb-welcome \
  && code-server --install-extension redhat.vscode-yaml \
  && code-server --install-extension dbaeumer.vscode-eslint \
  && code-server --install-extension vscjava.vscode-java-pack \
  && echo done

# 中文环境 
ENV LANG C.UTF-8
ENV LANGUAGE C.UTF-8

# JAVA_HOME路径
ENV JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
ENV PATH="$JAVA_HOME/bin:${PATH}"

# GitHub Codespaces 风格 Bash 提示符
RUN cat << 'EOF' >> /root/.bashrc

# GitHub Codespaces 风格 Bash 提示符
RUN printf '%s\n' \
  '' \
  '# --- GitHub Codespaces Style Git Prompt ---' \
  '' \
  'if [ -f /usr/share/bash-completion/bash_completion ]; then' \
  '    . /usr/share/bash-completion/bash_completion' \
  'fi' \
  '' \
  'parse_git_branch() {' \
  '  git rev-parse --abbrev-ref HEAD 2>/dev/null' \
  '}' \
  '' \
  'PS1="\[\e[32m\]\u@\h \[\e[34m\]\w\[\e[33m\]\$(if git rev-parse --git-dir > /dev/null 2>&1; then echo \" (\$(parse_git_branch))\"; fi)\[\e[0m\]\$ "' \
  'export PS1' >> /root/.bashrc

