#!/bin/bash

PATTERNS=("@OneToMany" "@ManyToOne" "@OneToOne" "@ManyToMany")
RELATIONS_FOUND=false
RELATIONS_DETAILS=""

has_terminal() {
  [[ -t 1 ]] && return 0 || return 1
}

display_message() {
  local message="$1"
  local is_error="$2"

  if has_terminal; then
    echo -e "$message" > /dev/tty
  else
    if [[ "$is_error" == "true" ]]; then
      zenity --error --title="Error" --width=400 --text="$message"
    else
      zenity --info --title="Information" --width=400 --text="$message"
    fi
  fi
}

display_and_confirm() {
  if has_terminal; then
    echo -e "\n⚠️  RELATIONSHIPS DETECTED IN THE COMMIT:\n" > /dev/tty
    echo -e "$1" > /dev/tty
    echo -e "❓ Have you tested the deletion scenarios for these relationships? (yes/no)" > /dev/tty
    while true; do
      echo -n "> " > /dev/tty
      read -r USER_RESPONSE < /dev/tty
      case "$USER_RESPONSE" in
        [yY]|[yY][eE][sS])
          display_message "✅ Commit allowed." false
          exit 0
          ;;
        [nN]|[nN][oO])
          display_message "❌ Commit blocked. Please test the deletion scenarios before committing." true
          exit 1
          ;;
        *)
          display_message "❌ Invalid response. Please answer 'yes' or 'no'." true
          ;;
      esac
    done
  else
    zenity --question --title="Validation required" --width=850 \
      --text="⚠️  RELATIONSHIPS DETECTED IN THE COMMIT:\n$1\n\n❓ Have you tested the deletion scenarios?" \
      --ok-label="Yes" --cancel-label="No"
    if [[ $? -eq 0 ]]; then
      display_message "✅ Commit allowed." false
      exit 0
    else
      display_message "❌ Commit blocked. Please test the deletion scenarios before committing." true
      exit 1
    fi
  fi
}

# List modified indexed files
MODIFIED_FILES=$(git diff --cached --name-only --diff-filter=ACM)

for FILE in $MODIFIED_FILES; do
  if [[ "$FILE" == *.java ]]; then
    CLASS_NAME=""
    while IFS= read -r line; do
      # Find the class name
      if [[ -z "$CLASS_NAME" && "$line" =~ class[[:space:]]+([A-Za-z0-9_]+) ]]; then
        CLASS_NAME="${BASH_REMATCH[1]}"
      fi

      # Detect relationship annotations
      for PATTERN in "${PATTERNS[@]}"; do
        if [[ "$line" == *"$PATTERN"* ]]; then
          RELATIONS_FOUND=true
          read -r next_line

          # Extract the field name from the next line
          if [[ "$next_line" =~ ([A-Za-z0-9_]+)[[:space:]]+([a-zA-Z0-9_]+)\; ]]; then
            TARGET_TYPE="${BASH_REMATCH[1]}"
            FIELD_NAME="${BASH_REMATCH[2]}"
			RELATIONS_DETAILS+="- ${PATTERN} between $CLASS_NAME (parent) and $TARGET_TYPE with variable name $FIELD_NAME\n"
			RELATIONS_DETAILS+="  🔸 Test deletion of $CLASS_NAME (main entity)\n"
			RELATIONS_DETAILS+="  🔸 Test deletion of $TARGET_TYPE (child entity)\n\n"

          fi
        fi
      done
    done < <(git show ":$FILE")
  fi
done

if $RELATIONS_FOUND; then
  display_and_confirm "$RELATIONS_DETAILS"
fi

display_message "✅ No problematic relationship detected. Commit allowed." false
exit 0

