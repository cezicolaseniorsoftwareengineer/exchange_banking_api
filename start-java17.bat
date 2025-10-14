@echo off
set JAVA_HOME=C:\Users\LENOVO\AppData\Local\Programs\Eclipse Adoptium\jdk-17.0.16.8-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%
echo Starting Currency Converter API with Java 17:
java -version
echo.
echo Starting application on port 8080...
java -jar target\currency-converter-api-1.0.0.jar --spring.profiles.active=prod --server.port=8080