{{ block "adventure" . }}
<div id="notes">
    <div class="adventure" id="adventure">
        <div class="adventure-section">
            <h1>
                {{ .Quest.Name }}
                {{ if .IsAdmin }}
                <a class="page-edit transition"
                    hx-post="/adventure/edit?slug={{ .Adventure.Slug }}"
                    hx-target="#adventure">
                    <span class="material-symbols-outlined">edit</span>
                </a>
                {{ end }}
            </h1>
            <div class="adventure-header">
                <div class="adventure-details">
                    <div class="adventure-details-container">
                        <h2>Party</h2>
                        <div class="party-members">
                            {{ range .Party }}
                            <a  title="{{ .Name }}" 
                                hx-post="/profile?character={{ .Slug }}"
                                hx-target="#main"
                                hx-swap="show:window:top"
                                hx-push-url="true">{{ .Name }}</a>
                            {{ end }}
                        </div>
                    </div>
                    {{ if .Quest.Contact }}
                    <div class="adventure-details-container">
                    <h2>Contact</h2>
                        <div class="party-members">
                            <a  title="{{ .Quest.Contact }}" 
                                href="../{{ .Quest.ContactLink }}"
                                hx-post="../{{ .Quest.ContactLink }}"
                                hx-target="#main"
                                hx-swap="show:window:top"
                                hx-push-url="true">{{ .Quest.Contact }}</a>
                        </div>
                    </div>
                    {{ end }}
                    <div class="adventure-details-container">
                        <h2>Rank: <a class="unavailable">{{ .Quest.Difficulty }}</a></h2>
                    </div>
                </div>
                <div class="adventure-description">{{ .MdQuestDescription }}</div>
            </div>
        </div>
        {{ if .Adventure.Notes }}
        <div class="adventure-section">
            <h2>Adventure notes</h2>
            <div class="notes-section-container">{{ .MdAdventureNotes }}</div>
        </div>
        {{ end }}
        {{ if .CharacterAdventure }}
        <div class="adventure-section">
            <h2>{{ .Character.Name }}'s adventure notes</h2>
            <form   class="notes-container"
                    {{ if .CanEdit }}
                    onerror="alert('Error: ' + JSON.stringify(event.detail));"
                    hx-post="/adventure/user-notes/update?characterAdventureId={{ .CharacterAdventure.Id }}" 
                    hx-target="#submit-result-{{ .CharacterAdventure.Id }}" 
                    hx-swap="outerHTML"
                    hx-trigger="submit, input delay:200ms"
                    {{ end }}>
                    <textarea   id="characterAdventureNotes" 
                                name="characterAdventureNotes" 
                                rows="20" 
                                {{ if not .CanEdit }}readonly{{ end }}>{{ .CharacterAdventure.Notes }}</textarea>
                {{ if .CanEdit }}
                <div class="submit-container">
                    <input type="submit" value="Save" class="default">
                    {{ template "submit-result" . }}
                </div>
                {{ end }}
            </form>
        </div>
        {{ end }}
        
        {{ if .IsAdmin }}
            {{ if .Quest.DmNotes }}
            <div class="adventure-section">
                <h1>DM notes</h2>
                <div class="notes-section-container">{{ .MdQuestDmNotes }}</div>
            </div>
            {{ end }}
        {{ end }}
    </div>
</div>
{{ end }}

{{ block "submit-result" . }}
<div class="result" id="submit-result-{{ .CharacterAdventure.Id }}">{{ .Result }}</div>
{{ end }}

{{ block "update-result" . }}
<div    class="result"
        id="submit-result-{{ .CharacterAdventure.Id }}">
    {{ .Result }}
</div>
{{ end }}

{{ block "adventure-edit" . }}
<form   enctype="multipart/form-data"
        class="adventure edit" 
        id="adventure"
        onerror="alert('Error: ' + JSON.stringify(event.detail));"
        hx-post="/adventure/update?slug={{ .Adventure.Slug }}"
        hx-target="#adventure" 
        hx-trigger="submit">
    <h1>
        <input  type="text" 
                name="name" 
                value="{{ .Quest.Name }}"
                required>
        {{ if .IsAdmin }}
        <input class="page-edit transition material-symbols-outlined" type="submit" value="save">
        {{ end }}
    </h1>
    <div class="adventure-section">
        <div class="adventure-header">
            <div class="adventure-details">
                <div class="adventure-details-container">
                    <h2>Party</h2>
                    <div class="party-members">
                        {{ range $index, $member := .Members }}
                        <input  type="checkbox"
                                id="party[{{ $index }}]"
                                name="party[{{ $index }}]"
                                value="{{ $member.Character.Id }}"
                                {{ if isInParty $.Party $member.Character.Id }}checked{{ end }}>
                        <label for="party[{{ $index }}]">{{ $member.Character.Name }}</label>
                        {{ end }}
                    </div>
                </div>
                <div class="adventure-details-container">
                    <h2>Contact</h2>
                    <input  type="text" 
                            name="contact"
                            placeholder="Contact"
                            value="{{ .Quest.Contact }}">   
                </div>
                <div class="adventure-details-container">
                    <h2>Contact Link</h2>
                    <input  type="text" 
                            name="contactLink" 
                            placeholder="Contact link"
                            value="{{ .Quest.ContactLink }}">
                </div>
                <div class="adventure-details-container">
                    <h2>Map</h2>
                    <input  type="file" 
                            name="map">
                </div>
                <div class="adventure-details-container">
                    <h2>Location</h2>
                    <input  type="text" 
                            name="location"
                            value="{{ .Quest.Location }}">
                </div>
                <div class="adventure-details-container">
                    <h2>Location Link</h2>
                    <input  type="text" 
                            name="locationLink"
                            value="{{ .Quest.LocationLink }}">
                </div>
                <div class="adventure-details-container">
                    <h2>Points</h2>
                    <input  type="number"
                            name="points"
                            value="{{ .Quest.Points }}">
                </div>
                <div class="adventure-details-container">
                    <h2>Completed At</h2>
                    <input  type="datetime-local"
                            name="completedAt"
                            value="{{ .FormattedQuestCompletedAt }}">
                </div>
                <div class="adventure-details-container">
                    <h2>Rank</h2>
                    <select name="difficulty" required>
                        <option value="D" {{ if eq .Quest.Difficulty "D" }}selected{{ end }}>D</option>
                        <option value="C" {{ if eq .Quest.Difficulty "C" }}selected{{ end }}>C</option>
                        <option value="B" {{ if eq .Quest.Difficulty "B" }}selected{{ end }}>B</option>
                        <option value="A" {{ if eq .Quest.Difficulty "A" }}selected{{ end }}>A</option>
                        <option value="S" {{ if eq .Quest.Difficulty "S" }}selected{{ end }}>S</option>
                    </select>
                </div>
            </div>
            <h2>Description</h2>
            <textarea   name="description" 
                        rows="5" 
                        required>{{ .Quest.Description }}</textarea>
        </div>
    </div>
    <div class="adventure-section">
        <h2>Adventure notes</h2>
        <textarea   name="adventureNotes" 
                    rows="5">{{ .Adventure.Notes }}</textarea>
    </div>
    <div class="adventure-section">
        <h1>DM quest notes</h1>
        <textarea   name="dmNotes" 
                    rows="5">{{ .Quest.DmNotes }}</textarea>
    </div>
</form>
{{ end}}
