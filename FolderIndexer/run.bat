@echo off
chcp 65001 > nul
echo Компиляция...
javac -encoding UTF-8 -cp "lib\sqlite-jdbc-3.42.0.0.jar" -d out src\*.java
if %errorlevel% neq 0 (
    echo Ошибка компиляции!
    pause
    exit /b %errorlevel%
)
echo Компиляция успешна!
echo Запуск...
java -Dfile.encoding=UTF-8 -cp "out;lib\sqlite-jdbc-3.42.0.0.jar" Main
pause