"""Contract test for POST /actions endpoint."""
import pytest
import requests
from typing import Dict, Any


class TestActionsEndpoint:
    """Contract tests for actions endpoint."""

    base_url = "http://localhost:8000"  # TODO: Configure from environment

    def test_create_action_success(self):
        """Test successful action creation with valid data."""
        payload = {
            "session_id": "test-session-123",
            "action_type": "reminder",
            "content": "Call John about the project update",
            "due_date": "2024-12-20T15:30:00Z",
            "priority": "high",
            "metadata": {
                "auto_generated": True,
                "confidence": 0.85,
                "source_transcript": "I need to remember to call John"
            }
        }

        response = requests.post(f"{self.base_url}/actions", json=payload)

        # This test should fail initially (TDD)
        assert response.status_code == 201
        assert "action_id" in response.json()
        assert "created_at" in response.json()
        assert response.json()["session_id"] == payload["session_id"]
        assert response.json()["action_type"] == payload["action_type"]
        assert response.json()["content"] == payload["content"]

    def test_create_action_missing_content(self):
        """Test action creation fails without content."""
        payload = {
            "session_id": "test-session-123",
            "action_type": "reminder",
            "due_date": "2024-12-20T15:30:00Z"
        }

        response = requests.post(f"{self.base_url}/actions", json=payload)

        # This test should fail initially (TDD)
        assert response.status_code == 400
        assert "error" in response.json()
        assert "content" in response.json()["error"].lower()

    def test_create_action_invalid_type(self):
        """Test action creation fails with invalid action_type."""
        payload = {
            "session_id": "test-session-123",
            "action_type": "invalid_type",
            "content": "Call John about the project update"
        }

        response = requests.post(f"{self.base_url}/actions", json=payload)

        # This test should fail initially (TDD)
        assert response.status_code == 400
        assert "error" in response.json()
        assert "action_type" in response.json()["error"].lower()

    def test_create_action_invalid_due_date(self):
        """Test action creation fails with invalid due_date format."""
        payload = {
            "session_id": "test-session-123",
            "action_type": "reminder",
            "content": "Call John about the project update",
            "due_date": "invalid-date-format"
        }

        response = requests.post(f"{self.base_url}/actions", json=payload)

        # This test should fail initially (TDD)
        assert response.status_code == 400
        assert "error" in response.json()

    def test_trigger_action_success(self):
        """Test successful action triggering."""
        action_id = "test-action-123"
        payload = {
            "trigger_type": "manual",
            "metadata": {
                "triggered_by": "user",
                "device": "android"
            }
        }

        response = requests.post(
            f"{self.base_url}/actions/{action_id}/trigger",
            json=payload
        )

        # This test should fail initially (TDD)
        assert response.status_code == 200
        assert "triggered_at" in response.json()
        assert response.json()["status"] == "triggered"