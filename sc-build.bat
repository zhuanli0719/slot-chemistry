@echo off
setlocal
cd /d "%~dp0"
set "TEMP=G:\Temp"
set "TMP=G:\Temp"
set "USERPROFILE=G:\Temp\sc-home"
set "LOCALAPPDATA=G:\Temp\sc-home\Local"
set "APPDATA=G:\Temp\sc-home\Roaming"
set "GRADLE_USER_HOME=G:\gradle_cache"
set "JAVA_HOME=G:\JetBrains\WebStorm\jbr"
set "JAVA_TOOL_OPTIONS=-XX:-UsePerfData -Duser.home=G:/Temp/sc-home -Djava.io.tmpdir=G:/Temp -Dfile.encoding=UTF-8 -Dorg.lwjgl.system.SharedLibraryExtractPath=G:/Temp/sc-native -Djava.util.prefs.userRoot=G:/Temp/sc-home -Dsun.java2d.d3d=false"
set "CUDA_CACHE_DISABLE=1"
set "__GL_SHADER_DISK_CACHE=0"
call gradlew.bat %*
exit /b %errorlevel%
