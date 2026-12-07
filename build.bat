@echo off
rem Builds SchedulingSimulator.jar from the src folder.
rem Needs a JDK (javac and jar must be on the PATH).

if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 goto failed
jar cfe SchedulingSimulator.jar scheduler.Main -C out .
if errorlevel 1 goto failed
del sources.txt
echo.
echo Built SchedulingSimulator.jar - run it with: java -jar SchedulingSimulator.jar
goto end

:failed
del sources.txt
echo.
echo Build failed. See the messages above.

:end
pause
