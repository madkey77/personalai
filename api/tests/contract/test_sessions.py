"""Contract test for POST /sessions endpoint."""
import pytest
import requests
from typing import Dict, Any


class TestSessionsEndpoint:
    """Contract tests for sessions endpoint."""

    base_url = "http://localhost:8000"  # TODO: Configure from environment

    def test_create_session_success(self):
        """Test successful session creation with valid data."""
        payload = {
            "user_id": "test-user-123",
            "metadata": {
                "device": "android",
                "app_version": "1.0.0"
            }
        }

        response = requests.post(f"{self.base_url}/sessions", json=payload)

        # This test should fail initially (TDD)
        assert response.status_code == 201
        assert "session_id" in response.json()
        assert "created_at" in response.json()
        assert response.json()["user_id"] == payload["user_id"]

    def test_create_session_missing_user_id(self):
        """Test session creation fails without user_id."""
        payload = {
            "metadata": {
                "device": "android"
            }
        }

        response = requests.post(f"{self.base_url}/sessions", json=payload)

        # This test should fail initially (TDD)
        assert response.status_code == 400
        assert "error" in response.json()
        assert "user_id" in response.json()["error"].lower()

    def test_create_session_invalid_json(self):
        """Test session creation fails with invalid JSON."""
        response = requests.post(
            f"{self.base_url}/sessions",
            data="invalid json",
            headers={"Content-Type": "application/json"}
        )

        # This test should fail initially (TDD)
        assert response.status_code == 400