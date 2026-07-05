@echo off
echo ===================================================
echo   Pushing Library Management System to GitHub
echo ===================================================

:: Check if git is installed
where git >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] 'git' was not found in your PATH.
    echo Please install Git from https://git-scm.com/ and try again.
    pause
    exit /b 1
)

:: Initialize git repository if not already initialized
if not exist .git (
    echo [INFO] Initializing new Git repository...
    git init
    if %errorlevel% neq 0 (
        echo [ERROR] Failed to initialize Git repository.
        pause
        exit /b %errorlevel%
    )
) else (
    echo [INFO] Git repository already initialized.
)

:: Set remote origin URL
echo [INFO] Setting remote origin to https://github.com/Gurusaiprasadreddy/LibraryManagementSystem-UT-.git ...
git remote remove origin >nul 2>nul
git remote add origin https://github.com/Gurusaiprasadreddy/LibraryManagementSystem-UT-.git
if %errorlevel% neq 0 (
    echo [ERROR] Failed to add remote origin.
    pause
    exit /b %errorlevel%
)

:: Add all files
echo [INFO] Staging all files...
git add -A
if %errorlevel% neq 0 (
    echo [ERROR] Failed to stage files.
    pause
    exit /b %errorlevel%
)

:: Commit files
echo [INFO] Committing files...
git commit -m "Initial commit: Library Management System LLD"
if %errorlevel% neq 0 (
    echo [INFO] No new changes to commit or commit failed.
)

:: Rename branch to main
echo [INFO] Renaming branch to main...
git branch -M main

:: Push to GitHub
echo [INFO] Pushing to main branch...
git push -u origin main
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Push failed. 
    echo Please ensure you are logged in to Git/GitHub on this machine and have write access to the repository.
    echo You may need to run 'git push -u origin main' manually to authenticate.
    pause
    exit /b %errorlevel%
)

echo.
echo ===================================================
echo   Push completed successfully!
echo ===================================================
pause
