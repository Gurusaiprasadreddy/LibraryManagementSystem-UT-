@echo off
echo ===================================================
echo   Compiling Library Management System LLD Project
echo ===================================================

:: Check if javac is already in path
where javac >nul 2>nul
if %errorlevel% neq 0 (
    echo [INFO] 'javac' not found in PATH. Checking default JDK install directories...
    if exist "C:\Program Files\Java\jdk-21\bin\javac.exe" (
        echo [INFO] Found JDK 21 at C:\Program Files\Java\jdk-21. Setting PATH temporarily...
        set "PATH=C:\Program Files\Java\jdk-21\bin;%PATH%"
    ) else if exist "C:\Program Files\Java\jdk-17\bin\javac.exe" (
        echo [INFO] Found JDK 17 at C:\Program Files\Java\jdk-17. Setting PATH temporarily...
        set "PATH=C:\Program Files\Java\jdk-17\bin;%PATH%"
    ) else (
        echo [ERROR] JDK compiler 'javac' was not found. 
        echo Please ensure JDK 17 or higher is installed.
        pause
        exit /b 1
    )
)

if not exist bin mkdir bin
javac -d bin src/main/java/com/library/model/enums/*.java src/main/java/com/library/exception/*.java src/main/java/com/library/model/*.java src/main/java/com/library/repository/*.java src/main/java/com/library/search/*.java src/main/java/com/library/service/*.java src/main/java/com/library/Main.java
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b %errorlevel%
)
echo Compilation successful.
echo ===================================================
echo   Running Library Management System LLD
echo ===================================================
java -cp bin com.library.Main
pause
