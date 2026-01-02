#!/bin/bash

aider thesis/ \
  --model claude-3.5-sonnet \
  --read-only frontend/ \
  --read-only backend/ \
  --read-only docs/ \
  --system-prompt-file agents/thesis.system.md
