{{ block "settings" . }}
<h1>Settings</h1>
<form   id="settings-edit" 
        class="settings" 
        hx-target="#update-user-preferences"
        hx-trigger="submit, input"
        hx-post="/settings/update">
    <div class="settings-container" id="settings">
        {{ template "toggle-input" (dict "ID" "prefersDark" "Label" "Dark Mode" "Name" "prefersDark"
        "Checked" .User.PrefersDark ) }}
        {{ if .User.AllowLarge }}
        {{ template "toggle-input" (dict "ID" "prefersLarge" "Label" "Old Man Mode" "Name" "prefersLarge"
        "Checked" .User.PrefersLarge ) }}
        {{ else if .IsAdmin }}
        {{ template "toggle-input" (dict "ID" "prefersLarge" "Label" "Old Man Mode" "Name" "prefersLarge"
        "Checked" .User.PrefersLarge ) }}
        {{ end }}
    </div>
    <input hidden type="submit" value="Save" class="default transition">
</form>
{{ end }}