FROM openjdk:17-slim

# Install Python + pip + Scapy
RUN apt-get update && \
    apt-get install -y python3 python3-pip && \
    pip3 install scapy

# Set workdir
WORKDIR /app

# Copy everything
COPY . .

# Make script executable
RUN chmod +x scapy_test.py

# Default command (can be overridden)
CMD ["mvn", "clean", "install"]
