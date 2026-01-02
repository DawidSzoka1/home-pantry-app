#!/bin/bash

aider backend/ \
  --model claude-3.5-sonnet \
  --read-only android/ \
  --read-only docs/ \
  --system-prompt-file agents/backend.system.md
