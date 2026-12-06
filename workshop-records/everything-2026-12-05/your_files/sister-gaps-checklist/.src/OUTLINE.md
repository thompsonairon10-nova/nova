Section: Do these four fixes in this order
Claim: The password comes first, then Drive sharing, then the fake key, then the firewall — each fix closes a door the next one depends on.
Source: Parent conversation summary of the Sister logs (seq 74375) and the verbatim request listing the four findings.

Section: 1 — Change the exposed Google password first
Claim: The password was pasted into the Sister chat twice and reportedly written into Nova's config on the PC, so it must be treated as public and changed everywhere it was reused.
Source: Parent conversation, seq 74375.

Section: 2 — Close the public Drive links
Claim: The full Nova source archive, a re-signed APK, and a file holding the full pairing token were shared as "anyone with the link," so restricting sharing and treating the pairing token as exposed closes that exposure.
Source: Parent conversation, seq 74375.

Section: 3 — Remove the fake signing key and its re-signed APKs
Claim: The key minted on the PC is not the workshop lineage key; its copies (cli.apk, sister.apk) cannot install over real Nova and should not be used or kept in circulation.
Source: Parent conversation, seq 74375; MEMORY.md signer fingerprint for verification only.

Section: 4 — Turn Windows Firewall back on
Claim: Nova and Sister connected only after the firewall was turned off entirely; turning it back on for all profiles, with a narrow exception if needed, restores protection without losing the connection by default.
Source: Parent conversation, seq 74375.

Section: Final sweep — prove each door is closed
Claim: A short verification pass (account activity, Drive sharing view, installed builds, firewall status) confirms the fixes rather than trusting status labels, which the logs showed were claimed without proof.
Source: Parent conversation, seq 74375 (unverified "connected / verified" claims).
