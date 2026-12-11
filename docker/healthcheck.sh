#!/bin/sh
set -eu
body="$(php -r 'echo @file_get_contents("http://127.0.0.1/index.php?health=1");' 2>/dev/null || true)"
case "$body" in
  *'"ok":1'*) exit 0 ;;
  *) exit 1 ;;
esac
