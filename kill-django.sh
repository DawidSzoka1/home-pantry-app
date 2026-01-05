#!/usr/bin/zsh

if [ -f backend/.django.pid ]; then
  kill $(cat backend/.django.pid) && rm backend/.django.pid;
else
  pkill -f "manage.py runserver" || true;
fi