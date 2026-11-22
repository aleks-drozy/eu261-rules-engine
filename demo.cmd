@echo off
cd /d "%~dp0"
java tools\JavaCheck.java || exit /b 3
java src\main\java\rights\Main.java demo %*
