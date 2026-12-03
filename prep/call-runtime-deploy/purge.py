"""Build 34 deploy purge: retention deletes BOTH the transcript row
AND the Twilio-side audio recording, together (owner's both-ways
rule). Run daily: docker compose exec -T app python purge.py

Reference purge.py deleted expired rows only. This copy first reads
each expired row's recording_sid, deletes the Twilio recording
(best effort — a failed Twilio delete is logged and the row is kept
so the next run retries it, never silently orphaning audio), then
deletes the row.
"""
import os, time
from app import db, delete_twilio_recording

cutoff = int(time.time()) - 86400 * int(os.getenv('RETENTION_DAYS', '7'))
with db() as c:
    c.row_factory = __import__('sqlite3').Row
    expired = [dict(x) for x in c.execute(
        'SELECT id, recording_sid FROM messages WHERE created < ?', (cutoff,))]
kept = 0
for row in expired:
    if delete_twilio_recording(row['recording_sid'] or ''):
        with db() as c:
            c.execute('DELETE FROM messages WHERE id=?', (row['id'],))
    else:
        kept += 1
        print(f"purge: kept id={row['id']} (Twilio recording delete failed; will retry)")
print(f"purge: deleted {len(expired) - kept} expired call records, kept {kept} pending recording delete")
