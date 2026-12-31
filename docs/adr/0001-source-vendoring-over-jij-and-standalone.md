# Source vendoring over Jar-in-Jar and standalone distribution

Minex UI is distributed strictly as source files copied and relocated into each host mod's package rather than as a Jar-in-Jar archive or standalone library mod. Host mods pin a tagged release and re-sync explicitly when pulling updates.

## Considered Options

- **Standalone library mod:** forces players to install a separate dependency JAR and adds public Maven maintenance for a ~70 KB library.
- **Jar-in-Jar (`include`):** keeps downloads to one JAR but nests archives inside `META-INF/jars/`, which triggers extra automated scanner friction on mod platforms and still carries version-collision risk if un-relocated.
- **Relocated source vendoring:** produces a single flat JAR with no external runtime dependency, zero nested archives, and zero classpath collisions between mods bundling different versions.

## Consequences

- Host mods must rewrite `net.minex.ui` to a mod-private package prefix on copy.
- Fixes in Minex UI do not propagate automatically; each host mod re-syncs and rebuilds when it wants an update.
