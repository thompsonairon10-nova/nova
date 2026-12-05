# Episode 6 — The download service that cut the files (2026-11-20 evening)

**Symptom:** The Book's download "doesn't work," then a 502 Bad Gateway, then the real cause in the owner's words: "It show 418mb but its only 400" — downloads arrived **truncated** (~400 of 417,880,405 bytes), and the installer refused the cut files.

**Cause:** The download service / gateway kept failing on the large file. The safeguard copy on disk was verified intact (MD5 matched the record) and re-uploaded three times; the gateway kept failing. The built-in file host refused the file outright (HTTP 413, too large). A Drive upload completed and byte-verified (its MD5 equals the baked binary) but the owner declined that route.

**Fix / rule:** His order, 2026-11-20 22:11 EST: **that service is out, permanently** — deliveries now go through this chat as attachments from the verified file. Confirmed working the same night ("It works"). The same size wall had bitten before: v12.4's 851 MB (nine parts) and the first v15.5.25 link rotting and being re-sent from the verified safeguard copy.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
