# Nova and Powers source sync

`~/nova` is the standalone Android source. `~/combine/apps/phone-android` is
the integration copy. Only agreed Kotlin source files and terminal contract
fixtures are in the shared sync map; generated catalogs, assets, and build
outputs remain repository-specific.

Run the shared sync tool from the Combine checkout:

```sh
node ~/combine/tools/repo-sync.mjs --sync
```

The first setup is `node ~/combine/tools/repo-sync.mjs --init`. It records a
private baseline without copying files. One-sided edits to matching files sync
across; simultaneous conflicting edits and files that already differ are left
for review. Resolve a reviewed file explicitly with `--resolve PATH --from
nova` or `--from combine`. The sync tool does not commit or push. GitHub uses
the configured SSH remote, so a browser login is not needed while the key is
authorized.
