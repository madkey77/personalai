#!/bin/bash

echo "🚀 Starting Personal AI Backend..."

# Check if Python is installed
if ! command -v python3 &> /dev/null; then
    echo "❌ Python 3 is not installed. Please install Python 3.8+ and try again."
    exit 1
fi

# Navigate to API directory
cd "$(dirname "$0")/api"

# Check if requirements are installed
if [ ! -d "venv" ]; then
    echo "📦 Creating virtual environment..."
    python3 -m venv venv
    source venv/bin/activate
    pip install -r requirements.txt
else
    source venv/bin/activate
fi

# Start the FastAPI server
echo "🌐 Starting FastAPI server at http://localhost:8000"
echo "📋 API documentation available at http://localhost:8000/docs"
echo "⏹️  Press Ctrl+C to stop the server"

cd src
python main.py