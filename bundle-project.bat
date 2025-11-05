@echo off
echo Creating Flash-Sale Project Bundle...

REM Create bundle directory
if exist "flashsale-bundle" rmdir /s /q "flashsale-bundle"
mkdir "flashsale-bundle"

REM Copy source code
xcopy /s /e /i "src" "flashsale-bundle\src"

REM Copy configuration files
copy "pom.xml" "flashsale-bundle\"
copy "README.md" "flashsale-bundle\"
copy "DOCUMENTATION.md" "flashsale-bundle\"
copy "docker-compose.yml" "flashsale-bundle\"
copy "Dockerfile" "flashsale-bundle\"

REM Copy API collection
copy "FlashSale-API.postman_collection.json" "flashsale-bundle\"
copy "FlashSale-Environment.postman_environment.json" "flashsale-bundle\"

REM Copy Maven wrapper
xcopy /s /e /i ".mvn" "flashsale-bundle\.mvn"
copy "mvnw" "flashsale-bundle\"
copy "mvnw.cmd" "flashsale-bundle\"

REM Copy git files (optional)
copy ".gitignore" "flashsale-bundle\"
if exist ".gitattributes" copy ".gitattributes" "flashsale-bundle\"

REM Create ZIP archive
powershell Compress-Archive -Path "flashsale-bundle\*" -DestinationPath "FlashSale-Ticketing-Service.zip" -Force

echo.
echo Bundle created successfully!
echo - Folder: flashsale-bundle\
echo - ZIP: FlashSale-Ticketing-Service.zip
echo.
pause