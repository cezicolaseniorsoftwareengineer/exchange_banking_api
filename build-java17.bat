@echo off
set JAVA_HOME=C:\Users\LENOVO\AppData\Local\Programs\Eclipse Adoptium\jdk-17.0.16.8-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%
echo Using Java 17:
java -version
echo.
echo Building with Maven using Java 17...
mvn clean package -DskipTests -Dmaven.compiler.source=17 -Dmaven.compiler.target=17 -q
echo.
echo Build complete. JAR created with Java 17.