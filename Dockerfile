FROM eclipse-temurin:17-jre-jammy

# Install Python + pip + Scapy
RUN apt-get update && \
    apt-get install -y python3 python3-pip && \
    pip3 install scapy && \
    apt-get clean && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy only the built jar and scapy script
COPY ../target/selenium-project-1.0-SNAPSHOT.jar ./app.jar
COPY scapy_test.py .

RUN chmod +x scapy_test.py

ENTRYPOINT ["java", "-jar", "app.jar"]
