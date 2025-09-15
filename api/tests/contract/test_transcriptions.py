"""Contract test for POST /transcriptions endpoint."""
import pytest
import requests
from typing import Dict, Any


class TestTranscriptionsEndpoint:
    """Contract tests for transcriptions endpoint."""

    base_url = "http://localhost:8000"  # TODO: Configure from environment

    def test_create_transcription_success(self):
        """Test successful transcription creation with valid data."""
        payload = {
            "session_id": "test-session-123",
            "text": "This is a test transcription",
            "start_time": 1234567890.123,
            "end_time": 1234567895.456,
            "confidence": 0.95,
            "metadata": {
                "source": "local_whisper",
                "language": "en"
            }
        }

        response = requests.post(f"{self.base_url}/transcriptions", json=payload)

        # This test should fail initially (TDD)
        assert response.status_code == 201
        assert "transcription_id" in response.json()
        assert "created_at" in response.json()
        assert response.json()["session_id"] == payload["session_id"]
        assert response.json()["text"] == payload["text"]

    def test_create_transcription_missing_session_id(self):
        """Test transcription creation fails without session_id."""
        payload = {
            "text": "This is a test transcription",
            "start_time": 1234567890.123,
            "end_time": 1234567895.456
        }

        response = requests.post(f"{self.base_url}/transcriptions", json=payload)

        # This test should fail initially (TDD)
        assert response.status_code == 400
        assert "error" in response.json()
        assert "session_id" in response.json()["error"].lower()

    def test_create_transcription_invalid_timestamps(self):
        """Test transcription creation fails with invalid timestamps."""
        payload = {
            "session_id": "test-session-123",
            "text": "This is a test transcription",
            "start_time": 1234567895.456,  # Start after end
            "end_time": 1234567890.123
        }

        response = requests.post(f"{self.base_url}/transcriptions", json=payload)

        # This test should fail initially (TDD)
        assert response.status_code == 400
        assert "error" in response.json()