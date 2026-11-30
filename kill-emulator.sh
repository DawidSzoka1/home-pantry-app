#!/usr/bin/zsh

if [ -f .emulator.pid ]; then
  kill $(cat .emulator.pid) && rm .emulator.pid
else
  pkill -f "emulator" || true;
fi
