"""
Recipe utility functions.

This module re-exports recommendation functions for backward compatibility.
The actual implementation is in recommendation_service.py
"""

from recipe.recommendation_service import recommend, similar_to

__all__ = ['recommend', 'similar_to']
