{{ block "notes" . }}
<div id="notes">
    {{ .ParsedMarkdown }}
</div>
{{ .UpdateData }}
{{ end }}
