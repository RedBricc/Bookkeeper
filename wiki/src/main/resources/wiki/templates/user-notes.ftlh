{{ block "user-notes" . }}
<div id="user-notes" class="notes">
    <form   class="notes-container"
            {{ if .CanEdit }}
            onerror="alert('Error: ' + JSON.stringify(event.detail));"
            hx-trigger="submit, input delay:200ms"
            hx-post="/user-notes/update?character={{ .Character.Slug }}"
            hx-target="#user-notes-result" 
            hx-swap="outerHTML"
            {{ end }}>
        <h2>{{ .Character.Name }}'s notes</h1>
        <input type="hidden" name="id" value="{{ .Character.Id }}">
        <textarea id="characterNotes" name="characterNotes" rows="20" {{ if not .CanEdit }}readonly{{ end }} >{{ .Character.Notes }}</textarea>
        {{ if .CanEdit }}
        <div class="submit-container">
            <input type="submit" value="Save" class="default">
            <div class="result" id="user-notes-result"></div>
        </div>
        {{ end }}
    </form>
</div>
{{ end }}

{{ block "update-user-notes-result" . }}
<div    class="result"
        id="user-notes-result">
    {{ .Result }}
</div>
{{ end }}