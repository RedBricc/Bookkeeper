{{ define "toggle-input" }}
<div {{ if .Checked }} class="checked toggle-input-container" {{ else }} class="toggle-input-container" {{ end }} id="{{ .ID }}-container">
    <label  for="{{ .ID }}" 
            class="toggle-switch transition"
            ></label>
    <input  type="checkbox" 
            id="{{ .ID }}" 
            name="{{ .Name }}" 
            hidden
            onchange="htmx.toggleClass(document.getElementById('{{ .ID }}-container'), 'checked')"
            {{ if .Checked }}checked{{ end }}
    >
    <label  for="{{ .ID }}" 
            class="toggle-label">
        {{ .Label }}
    </label>
</div>
{{ end }}

{{ block "update-user-preferences" . }}
<div id="update-user-preferences">
    {{ if .User.PrefersDark }}
        <script>
            document.documentElement.classList.add('dark');
        </script>
    {{ else }}
        <script>
            document.documentElement.classList.remove('dark');
        </script>
    {{ end }}
    {{ if .User.PrefersLarge }}
        <script>
            document.documentElement.classList.add('large');
        </script>
    {{ else }}
        <script>
            document.documentElement.classList.remove('large');
        </script>
    {{ end }}
</div>
{{ end }}
