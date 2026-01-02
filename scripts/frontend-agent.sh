#!/bin/bash

aider frontend/ \
  --model claude-3.5-sonnet \
  --read-only backend/ \
  --read-only docs/ \
  --system-prompt-file agents/frontend.system.md
