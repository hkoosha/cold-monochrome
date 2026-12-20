set shell := ["bash", "-e", "-u", "-o", "pipefail", "-c"]

# Packages the Cold Monochrome UI theme, editor scheme and palette window into an installable plugin jar:
#   Settings | Plugins | gear icon | Install Plugin from Disk... -> build/coldmonochrome-theme.jar
# The editor scheme is also written on its own for direct import:
#   Settings | Editor | Color Scheme | gear icon | Import Scheme... -> build/coldmonochrome.icls
#
# Colours live only in ./palette: two palettes of sixteen slots, editor.colorNN=rrggbb and ui.colorNN=rrggbb.
# Every file under ./templates is rendered by replacing {{colorNN}} with the slot's hex value: the editor scheme
# (themes/coldmonochrome.xml) from the editor palette, everything else from the UI palette. ./plugin is packaged
# unchanged.
#
# Each step writes only its own output under ./build and starts by removing it, so any step can be run on its own.
# Recipes named z-* are parts of other recipes; the default listing hides them.

# The IntelliJ-based IDE whose bundled JDK and libraries compile ./src: IDE_HOME=/path/to/ide just build
ide := join(invocation_directory(), env("IDE_HOME", justfile_directory() / "arena/intellij_idea_compiled"))
javac := ide / "jbr/bin/javac"

# The shipped palettes as rendered (editor, ui) and their substitution scripts (editor.sed, ui.sed).
palette_dir := "build/palettes"
# ./templates with every {{colorNN}} replaced.
rendered := "build/rendered"
# Resources the palette window reads from the jar, under /coldmonochrome.
resources := "build/resources"
classes := "build/classes"
jar := "build/coldmonochrome-theme.jar"
icls := "build/coldmonochrome.icls"

# The template rendered from the editor palette; every other template is rendered from the UI palette.
editor_scheme := "themes/coldmonochrome.xml"
# A palette line after its editor or ui prefix.
slot := '\.color[0-9]{2}=[0-9a-f]{6}$'

@z-def:
    just -l | grep -v '^[[:space:]]*z-'

# Builds the plugin jar and the editor scheme from scratch.
[group('artifact')]
build: clean jar icls

# Removes the build output.
[group('artifact')]
clean:
    rm -rf {{ palette_dir }} {{ rendered }} {{ resources }} {{ classes }} {{ jar }} {{ icls }}

# Packages ./plugin, the rendered templates, the palette window's resources and the classes into the plugin jar.
[group('artifact')]
jar: check-placeholders resources compile
    rm -f {{ jar }}
    for tree in plugin {{ rendered }} {{ resources }} {{ classes }}; do (cd "$tree" && zip -qrX {{ quote(absolute_path(jar)) }} .); done
    @echo {{ quote(absolute_path(jar)) }}

# Theme JSON references the editor scheme by a resource path that must end in .xml, hence the rename.
#
# Writes the rendered editor scheme for direct import.
[group('artifact')]
icls: check-placeholders
    cp {{ rendered }}/{{ editor_scheme }} {{ icls }}

# Checks that IDE_HOME (default ./arena/intellij_idea_compiled) is an IntelliJ-based IDE with a bundled JDK.
[group('check')]
check-ide:
    [[ -x {{ quote(javac) }} && -d {{ quote(ide / "lib") }} ]] \
        || { echo {{ quote("IDE_HOME must point to an IntelliJ-based IDE with a bundled JDK (missing " + javac + ")") }} >&2; exit 1; }

# Checks that ./palette has sixteen editor and sixteen UI slots.
[group('check')]
check-palette: (z-check-slots "editor") (z-check-slots "ui")

# Checks that ./palette has sixteen distinct <kind>.colorNN=rrggbb lines.
z-check-slots kind:
    [[ $(grep -cE '^{{ kind }}{{ slot }}' palette) -eq 16 \
        && $(grep -E '^{{ kind }}{{ slot }}' palette | cut -d= -f1 | sort -u | wc -l) -eq 16 ]] \
        || { echo "palette: expected 16 lines of the form {{ kind }}.colorNN=rrggbb (lowercase hex), color00 to color15" >&2; exit 1; }

# Checks that no {{...}} placeholder is left in ./plugin or the rendered templates.
[group('check')]
check-placeholders: templates
    if unresolved=$(grep -rnoE '\{\{[^}]*\}\}' plugin {{ rendered }}); then \
        echo "unresolved template placeholders:" >&2; echo "$unresolved" >&2; exit 1; \
    fi

# The IDE builds UI defaults and icon colours from the theme itself, so the plugin can tell a UI slot only by its
# value. A UI slot that repeats an earlier slot's value is therefore moved by the smallest step in one channel (blue
# first) to a value no other UI slot has; the difference is not visible. The editor scheme is recoloured by slot index
# from its template, so editor slots may share values.
#
# Writes the shipped palettes, sorted by slot, with each UI value distinct.
[group('step')]
palettes: check-palette
    #!/usr/bin/env bash
    set -euo pipefail
    rm -rf {{ palette_dir }}
    mkdir -p {{ palette_dir }}
    grep -E '^editor{{ slot }}' palette | sort >{{ palette_dir }}/editor
    grep -E '^ui{{ slot }}' palette | sort | awk -F= '
      function hex(r, g, b) { return sprintf("%02x%02x%02x", r, g, b) }
      function byte(s) { return (index("0123456789abcdef", substr(s, 1, 1)) - 1) * 16 + index("0123456789abcdef", substr(s, 2, 1)) - 1 }
      {
        value = $2
        if (value in used) {
          c[1] = byte(substr(value, 1, 2)); c[2] = byte(substr(value, 3, 2)); c[3] = byte(substr(value, 5, 2))
          found = ""
          for (step = 1; step <= 255 && found == ""; step++) {
            for (channel = 3; channel >= 1 && found == ""; channel--) {
              for (sign = 1; sign >= -1 && found == ""; sign -= 2) {
                v = c[channel] + sign * step
                if (v < 0 || v > 255) continue
                d[1] = c[1]; d[2] = c[2]; d[3] = c[3]; d[channel] = v
                candidate = hex(d[1], d[2], d[3])
                if (!(candidate in used)) found = candidate
              }
            }
          }
          value = found
        }
        used[value] = 1
        print $1 "=" value
      }' >{{ palette_dir }}/ui

# Writes the sed scripts that replace {{colorNN}} with a palette's values.
[group('step')]
substitutions: (z-substitutions "editor") (z-substitutions "ui")

# Writes the sed script that replaces {{colorNN}} with the <kind> palette's values.
z-substitutions kind: palettes
    sed -E 's/^{{ kind }}\.(color[0-9]{2})=([0-9a-f]{6})$/s|{{{{\1}}|\2|g/' {{ palette_dir }}/{{ kind }} >{{ palette_dir }}/{{ kind }}.sed

# Renders ./templates: the editor scheme from the editor palette, every other file from the UI palette.
[group('step')]
templates: substitutions
    rm -rf {{ rendered }}
    mkdir -p {{ rendered }}
    cp -R templates/. {{ rendered }}
    find templates -type f ! -path 'templates/{{ editor_scheme }}' \
        | while read -r file; do sed -f {{ palette_dir }}/ui.sed "$file" >"{{ rendered }}/${file#templates/}"; done
    sed -f {{ palette_dir }}/editor.sed templates/{{ editor_scheme }} >{{ rendered }}/{{ editor_scheme }}

# Writes the palette window's resources: its defaults (the shipped palettes) and the unrendered editor scheme.
[group('step')]
resources: palettes
    rm -rf {{ resources }}
    mkdir -p {{ resources }}/coldmonochrome
    { echo '# Cold Monochrome shipped palettes, as the justfile rendered them.'; cat {{ palette_dir }}/editor {{ palette_dir }}/ui; } \
        >{{ resources }}/coldmonochrome/palette
    cp templates/{{ editor_scheme }} {{ resources }}/coldmonochrome/coldmonochrome.xml.template

# Release 21 matches the JDK floor of the oldest supported platform (since-build 253).
#
# Compiles ./src against the IDE's libraries with its bundled JDK.
[group('step')]
compile: check-ide
    rm -rf {{ classes }}
    mkdir -p {{ classes }}
    find src -name '*.java' -print0 \
        | xargs -0 {{ quote(javac) }} --release 21 -encoding UTF-8 -Xlint:-options -cp {{ quote(ide / "lib/*") }} -d {{ classes }}
