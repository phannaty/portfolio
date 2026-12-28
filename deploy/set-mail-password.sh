#!/bin/bash
# Run on the server. Asks for the Gmail address and app password, checks them
# with Gmail, saves them to .env and restarts the API. Nothing is shown on screen.
set -euo pipefail
cd "$(dirname "$0")"

read -rp "Gmail address: " user
read -rsp "Gmail app password (hidden): " pass; echo
pass="${pass//[[:space:]]/}"
[[ "$user" =~ ^[A-Za-z0-9._+-]+@[A-Za-z0-9.-]+$ ]] || { echo "That isn't an email address. Nothing was changed."; exit 1; }
[[ "$pass" =~ ^[A-Za-z]{16}$ ]] || { echo "An app password has 16 letters. Nothing was changed."; exit 1; }

echo "Checking with Gmail..."
# The password goes in through stdin, so it never appears in the process list
if ! printf 'user = "%s:%s"\n' "$user" "$pass" |
  curl -sS --max-time 20 -K - --url smtps://smtp.gmail.com:465 -X NOOP >/dev/null; then
  echo "Gmail refused the sign-in. Nothing was changed."
  exit 1
fi

umask 077
new=$(mktemp .env.XXXXXX)
trap 'rm -f "$new"' EXIT
sed '/^MAIL_USERNAME=/d; /^MAIL_PASSWORD=/d' .env > "$new"
[ -z "$(tail -c1 "$new")" ] || echo >> "$new"
printf 'MAIL_USERNAME=%s\nMAIL_PASSWORD=%s\n' "$user" "$pass" >> "$new"
cat "$new" > .env   # keeps the file's owner and permissions

docker compose up -d --force-recreate api
for _ in $(seq 1 45); do
  [ "$(docker inspect portfolio-api --format '{{.State.Health.Status}}')" = healthy ] && { echo "Done. Email alerts are on."; exit 0; }
  sleep 2
done
echo "Saved, but the API is not healthy yet. Check: docker logs portfolio-api"
exit 1
