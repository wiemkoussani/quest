#!/bin/bash

# Generates git_info.json containing commit history metadata since START_DATE.
# Output is placed on the Spring Boot classpath for runtime access.
# Requires: git, awk.

OUTPUT_DIR="src/main/resources"
OUTPUT_FILE="$OUTPUT_DIR/git_info.json"
START_DATE="2023-06-20"

mkdir -p "$OUTPUT_DIR"

current_branch=$(git rev-parse --abbrev-ref HEAD)

if [ -z "$(git rev-list --since="$START_DATE" "$current_branch" -1)" ]; then
    echo "[]" > "$OUTPUT_FILE"
    echo "No commits found since $START_DATE on branch $current_branch"
    exit 0
fi

# %x1f (Unit Separator) and %x1e (Record Separator) are git-native hex escapes
# Single git log call + single awk pass — scales to any repo size
git log --reverse --since="$START_DATE" "$current_branch" \
    --pretty=format:"%H%x1f%h%x1f%aN%x1f%ae%x1f%ad%x1f%cd%x1f%s%x1f%b%x1e" \
    --date=iso8601-strict \
| awk 'BEGIN { RS="\x1e\n?"; FS="\x1f"; printf "[" }
NF >= 7 {
    # Backslashes first to avoid double-escaping
    for (i=1; i<=NF; i++) {
        gsub(/\\/, "\\\\", $i);
        gsub(/"/, "\\\"", $i);
        gsub(/\t/, "\\t", $i);
        gsub(/\r/, "\\r", $i);
        gsub(/\n/, "\\n", $i);
    }
    if (n++) printf ",";
    printf "{\"hash\":\"%s\",\"short_hash\":\"%s\",\"author_name\":\"%s\",\"author_email\":\"%s\",\"author_date\":\"%s\",\"commit_date\":\"%s\",\"subject\":\"%s\",\"body\":\"%s\"}", \
        $1, $2, $3, $4, $5, $6, $7, $8
}
END { print "]" }
' > "$OUTPUT_FILE"

echo "Generated $OUTPUT_FILE with commits since $START_DATE on branch $current_branch"