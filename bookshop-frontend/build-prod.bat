@echo off
REM Production Build Script for Bookshop Frontend (Windows)
echo 🚀 Starting production build...

REM Clean previous build
echo 🧹 Cleaning previous build...
if exist dist rmdir /s /q dist
if exist node_modules\.cache rmdir /s /q node_modules\.cache

REM Install dependencies
echo 📦 Installing dependencies...
call npm ci --production=false

REM Run tests (if available)
echo 🧪 Running tests...
call npm test --if-present

REM Build for production
echo 🔨 Building for production...
call npm run build

REM Check build success
if %ERRORLEVEL% EQU 0 (
    echo ✅ Build successful!
    echo 📊 Build statistics:
    dir dist /s
    
    REM Create deployment package
    echo 📦 Creating deployment package...
    set TIMESTAMP=%date:~-4,4%%date:~-10,2%%date:~-7,2%-%time:~0,2%%time:~3,2%%time:~6,2%
    set TIMESTAMP=%TIMESTAMP: =0%
    powershell Compress-Archive -Path dist -DestinationPath "bookshop-frontend-%TIMESTAMP%.zip"
    
    echo 🎉 Production build completed successfully!
    echo 📁 Build output: dist/
    echo 📦 Deployment package: bookshop-frontend-%TIMESTAMP%.zip
) else (
    echo ❌ Build failed!
    exit /b 1
)
