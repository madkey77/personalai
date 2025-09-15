"""Contract test for POST /sessions/{id}/highlights endpoint."""
import pytest
import requests
from typing import Dict, Any


class TestHighlightsEndpoint:
    """Contract tests for highlights endpoint."""

    base_url = "http://localhost:8000"  # TODO: Configure from environment

    def test_create_highlight_success(self):
        """Test successful highlight creation with valid data."""
        session_id = "test-session-123"
        payload = {
            "text": "This is an important highlight",
            "start_time": 1234567890.123,
            "end_time": 1234567895.456,
            "category": "action_item",
            "metadata": {
                "user_marked": True,
                "importance": "high"
            }
        }

        response = requests.post(
            f"{self.base_url}/sessions/{session_id}/highlights",
            json=payload
        )

        # This test should fail initially (TDD)
        assert response.status_code == 201
        assert "highlight_id" in response.json()
        assert "created_at" in response.json()
        assert response.json()["session_id"] == session_id
        assert response.json()["text"] == payload["text"]
        assert response.json()["category"] == payload["category"]

    def test_create_highlight_missing_text(self):
        """Test highlight creation fails without text."""
        session_id = "test-session-123"
        payload = {
            "start_time": 1234567890.123,
            "end_time": 1234567895.456,
            "category": "action_item"
        }

        response = requests.post(
            f"{self.base_url}/sessions/{session_id}/highlights",
            json=payload
        )

        # This test should fail initially (TDD)
        assert response.status_code == 400
        assert "error" in response.json()
        assert "text" in response.json()["error"].lower()

    def test_create_highlight_invalid_session(self):
        """Test highlight creation fails with non-existent session."""
        session_id = "non-existent-session"
        payload = {
            "text": "This is an important highlight",
            "start_time": 1234567890.123,
            "end_time": 1234567895.456,
            "category": "action_item"
        }

        response = requests.post(
            f"{self.base_url}/sessions/{session_id}/highlights",
            json=payload
        )

        # This test should fail initially (TDD)
        assert response.status_code == 404
        assert "error" in response.json()