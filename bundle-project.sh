#!/bin/bash

echo "Creating Flash-Sale Project Bundle..."

# Create bundle directory
rm -rf flashsale-bundle
mkdir flashsale-bundle

# Copy source code
cp -r src flashsale-bundle/

# Copy configuration files
cp pom.xml flashsale-bundle/
cp README.md flashsale-bundle/
cp DOCUMENTATION.md flashsale-bundle/
cp docker-compose.yml flashsale-bundle/
cp Dockerfile flashsale-bundle/

# Copy API collection
cp FlashSale-API.postman_collection.json flashsale-bundle/
cp FlashSale-Environment.postman_environment.json flashsale-bundle/

# Copy Maven wrapper
cp -r .mvn flashsale-bundle/
cp mvnw flashsale-bundle/
cp mvnw.cmd flashsale-bundle/

# Copy git files (optional)
cp .gitignore flashsale-bundle/
[ -f .gitattributes ] && cp .gitattributes flashsale-bundle/

# Create ZIP archive
zip -r FlashSale-Ticketing-Service.zip flashsale-bundle/

echo ""
echo "Bundle created successfully!"
echo "- Folder: flashsale-bundle/"
echo "- ZIP: FlashSale-Ticketing-Service.zip"
echo ""