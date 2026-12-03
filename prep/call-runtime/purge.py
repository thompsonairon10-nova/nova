import os,time
from app import db
with db() as c: c.execute('DELETE FROM messages WHERE created < ?', (int(time.time())-86400*int(os.getenv('RETENTION_DAYS','7')),))
