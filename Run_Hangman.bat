@echo off
title COSC 112 Hangman
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK was not found.
    echo Install a Java JDK, then close and reopen this window.
    echo The JDK must include the javac compiler.
    pause
    exit /b 1
)

echo Compiling Hangman...
javac Hangman.java
if errorlevel 1 (
    echo.
    echo There was a compile error. Check the message above.
    pause
    exit /b 1
)

echo Starting Hangman...
java Hangman
if errorlevel 1 pause
