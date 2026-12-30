{{ block "login" . }}
<div id="login">
    <form   hx-post="/login" 
            hx-target="#main" 
            hx-trigger="submit"
            hx-push-url="true">
        <label for="username">Username:</label><br>
        <input type="text" id="username" name="username"><br>
        <label for="password">Password:</label><br>
        <input type="password" id="password" name="password"><br>
        <input type="submit" value="Submit" class="default">
    </form>
</div>
{{ .UpdateData }}
{{ end }}

{{ block "character-select" . }}
<div id="character-select">
    <form class="character-select"
        hx-post="/profile/select-character"
        hx-target="#main"
        hx-swap="innerHTML"
        hx-push-url="true">
        <h2>Select Character</h2>
        <select name="characterId" id="characterId">
            {{ range .Characters }}
            <option value="{{ .Id }}">{{ .Name }}</option>
            {{ end }}
        </select>
        <input type="submit" value="Select" class="default">
    </form>
</div>
{{ end}}
