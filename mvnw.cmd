<# : batch portion
@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.2.0
@REM ----------------------------------------------------------------------------

@echo off
setlocal

rem Detectar JAVA_HOME automaticamente caso nao esteja definido no terminal
if not exist "%JAVA_HOME%\bin\java.exe" set "JAVA_HOME="

if "%JAVA_HOME%"=="" (
    for /d %%i in ("C:\Program Files\Eclipse Adoptium\jdk-*") do (
        if exist "%%i\bin\java.exe" set "JAVA_HOME=%%i"
    )
    if not defined JAVA_HOME for /d %%i in ("C:\Program Files\Java\jdk-*") do (
        if exist "%%i\bin\java.exe" set "JAVA_HOME=%%i"
    )
    if not defined JAVA_HOME for /d %%i in ("C:\Program Files\Microsoft\jdk-*") do (
        if exist "%%i\bin\java.exe" set "JAVA_HOME=%%i"
    )
    if not defined JAVA_HOME for /d %%e in ("%USERPROFILE%\.vscode\extensions\redhat.java-*") do (
        for /d %%j in ("%%e\jre\*") do (
            if exist "%%j\bin\java.exe" set "JAVA_HOME=%%j"
        )
    )
    if not defined JAVA_HOME for /d %%e in ("%USERPROFILE%\.antigravity-ide\extensions\redhat.java-*") do (
        for /d %%j in ("%%e\jre\*") do (
            if exist "%%j\bin\java.exe" set "JAVA_HOME=%%j"
        )
    )
)

if defined JAVA_HOME (
    set "PATH=%JAVA_HOME%\bin;%PATH%"
)

set WRAPPER_DIR=%~dp0
set DOWNLOAD_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip"
set MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6

if not exist "%MAVEN_HOME%\apache-maven-3.9.6\bin\mvn.cmd" (
    echo Baixando Apache Maven 3.9.6...
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
      "$ErrorActionPreference = 'Stop'; New-Item -ItemType Directory -Force -Path '%MAVEN_HOME%' | Out-Null; Invoke-WebRequest -Uri %DOWNLOAD_URL% -OutFile '%MAVEN_HOME%\maven.zip'; Expand-Archive -Path '%MAVEN_HOME%\maven.zip' -DestinationPath '%MAVEN_HOME%' -Force; Remove-Item '%MAVEN_HOME%\maven.zip'"
)

call "%MAVEN_HOME%\apache-maven-3.9.6\bin\mvn.cmd" %*
endlocal
