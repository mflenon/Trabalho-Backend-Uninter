# 1. A BASE: Escolhemos uma imagem leve que já tem Java 17 instalado (Eclipse Temurin Alpine)
FROM eclipse-temurin:17-jdk-alpine

# 2. O DIRETÓRIO TEMPORÁRIO: O Spring Boot usa isso para criar arquivos temporários se precisar
VOLUME /tmp

# 3. A CÓPIA: Pegamos o .jar gerado pelo Maven e jogamos dentro do container com o nome 'app.jar'
# Nota: O nome do arquivo vem do pom.xml (artifactId + version)
COPY target/sghss-backend-0.0.1-SNAPSHOT.jar app.jar

# 4. O COMANDO: O que o container deve fazer assim que "ligar"? Rodar o Java!
ENTRYPOINT ["java","-jar","/app.jar"]