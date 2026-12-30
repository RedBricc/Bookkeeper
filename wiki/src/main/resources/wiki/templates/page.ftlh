{{ block "page" . }}
<!DOCTYPE html>
<html lang="en">
    <head>
        <title>Vallterra Wiki</title>
        <meta charset="utf-8">
        <meta name="keywords" content="Vallterra, Wiki, Grendoor, Eldoor, Guide">
        <meta name="robots" content="index, follow">
        <meta lang="en">
        <meta name="description" content="Wiki for Vallterra">
        <meta name="author" content="Juris Ozoliņš https://github.com/RedBricc">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <meta name="htmx-config" content='{"withCredentials": true}'>
        
        <link rel="icon" href="/assets/static/logo_64.webp">
        <link rel="dns-prefetch" href="https://fonts.googleapis.com">
        <link rel="dns-prefetch" href="https://fonts.gstatic.com" crossorigin>
        <link rel="preconnect" href="https://fonts.googleapis.com/css2?family=Raleway:ital,wght@0,100..900;1,100..900&display=swap" as="font" type="font/woff2">
        <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@24,400,0,0" >
        {{ .HeaderCss }}
        {{ .HeaderJs }}
    </head>
    <body id="body">
        <div class="background-container" id="background"></div>
        <div class="filler"></div>
        <div class="content-widget-container" id="content-widget-container">
            {{ template "content-widget" . }}
        </div>
        <div class="main-container" id="main">
            {{ .Content }}
        </div>
        <div class="filler"></div>
        <div class="profile-widget-container" id="profile-widget">
            {{ template "profile-widget" . }}
        </div>
        <div class="background-container loading" id="background-end"></div>
        {{ template "update-user-preferences" . }}
    </body>
</html>
{{ end }}

{{ block "header-css" . }}
<link rel="stylesheet" href="/{{ .File }}">
{{ end }}

{{ block "header-js" . }}
<script defer src="/{{ .File }}"></script>
{{ end }}

{{ block "unavailable" . }}
{{ .Title }}
<p>
    <a 	href="/notes/vallterra/grendoor/eldoor/notables/ThaldrinBlackbanner.md" 
        hx-post="/notes/vallterra/grendoor/eldoor/notables/ThaldrinBlackbanner.md" 
        hx-push-url="true" 
        hx-target="#notes">
        Guildmaster Thaldrin Blackbanner</a> might know more about this topic...
</p>
{{ end }}

{{ block "update-content-widget" . }}
<div class="content-widget-container" id="content-widget-container" hx-swap-oob="innerHTML">
    {{ template "content-widget" . }}
</div>
{{ end }}

{{ block "content-widget" . }}
<div class="content-widget transition" id="content-widget">
    <div class="content-widget-header transition">
        <button class="widget-icon" 
                title="Menu"
                onclick="htmx.toggleClass(document.getElementById('content-widget'), 'toggled')">
            <span class="material-symbols-outlined">menu</span>
        </button>
        <a      class="widget-icon" 
                title="Home"
                href="{{ .HomeUrl }}"
                hx-post="{{ .HomeUrl }}"
                hx-target="#main"
                hx-swap="innerHTML show:window:top"
                hx-push-url="true">
            <span class="material-symbols-outlined">home</span>
        </a>
        <a      class="widget-icon transition" 
                disabled
                title="Back"
                href="javascript:history.back()"
                hx-on:click="javascript:history.back()">
            <span class="material-symbols-outlined">search</span>
        </a>
    </div>
    {{ if .Region }}
        {{ template "content-body" . }}
    {{ else if .RelatedLinks }}
        {{ template "content-body" . }}
    {{ end }}
</div>
{{ end }}

{{ block "content-body" . }}
<div class="content-widget-body">
    {{ if .LocationMap }}
    <a  class="map-container" 
        href="{{ .LocationLink }}"
        hx-post="{{ .LocationLink }}"
        hx-swap="innerHTML show:window:top"
        hx-target="#main"
        hx-push-url="true"
        id="map">
        <img class="map" alt="Map" src="{{.LocationMap}}" width="{{ .MapWidth }}" height="{{ .MapHeight }}">
    </a>
    {{ else if .Region }}
    <a  {{ if .RegionFull }}
        class="map-container" 
        href="/assets/static/{{ .RegionFull }}_full.webp"
        {{ else }}
        class="map-container unavailable" 
        {{ end }}
        id="map">
        <img class="map" alt="Map" src="/assets/static/{{.Region}}.webp" width="{{ .MapWidth }}" height="{{ .MapHeight }}">
    </a>
    {{ end }}
    {{ if .RelatedLinks }}
    <h3>Available links</h3>
    <div class="related-links-container" id="related-links">
        {{ range .RelatedLinks }}
        <a class="related-link transition" 
                href="{{ .Url }}"
                hx-post="{{ .Url }}"
                hx-swap="innerHTML show:window:top"
                hx-target="#main"
                hx-push-url="true">
            {{ .Title }}
        </a>
        {{ end }}
    </div>
    {{ end }}
</div>
{{ end }}
