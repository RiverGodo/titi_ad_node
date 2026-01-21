cd g:

@echo off

set /p name=commit: 

echo %name%
git pull
git add .
git commit -m "%name%" -a
git push

cmd.exe