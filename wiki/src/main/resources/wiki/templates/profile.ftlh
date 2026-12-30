{{ block "full-profile" . }}
{{ template "profile" . }}
{{ template "profile-activity" . }}
{{ end }}

{{ block "profile" . }}
    <div id="profile" class="profile">
        <div class="profile-top-container">
            <div class="profile-image-container">
                {{ if .Character.Image.Valid }}
                <img class="profile-avatar" alt="Profile picture" src="/assets/uploaded/profile_image/{{ .Character.Image.String }}">
                {{ else }}
                <img class="profile-avatar" alt="Profile picture" src="/assets/static/profile_full_v2.webp">
                {{ end }}
                <img class="profile-frame" alt="Profile frame" src="/assets/static/profile_frame.webp">
                {{ if .CanEdit }}
                <div class="profile-actions">
                    <a class="profile-action transition"
                        hx-post="/profile/edit?character={{ .Character.Slug }}"
                        hx-target="#profile">
                        <span class="material-symbols-outlined">edit</span>
                    </a>
                    <a  class="profile-action transition" 
                        title="Notes" 
                        hx-post="/user-notes?character={{ .Character.Slug }}"
                        hx-target="#main"
                        hx-swap="show:window:top"
                        hx-push-url="true">
                        <span class="material-symbols-outlined">comment</span>
                    </a>
                </div>
                {{ end }}
            </div>
            <div class="profile-info">
                <h1>{{ .Character.Name }}</h1>
                <h2>{{ .Character.Race }} {{ .Character.Class }}</h2>
                <div class="profile-stats">
                    <div class="profile-stat-group grid">
                        <div class="profile-stat" title="Level">
                            <span class="material-symbols-outlined">star</span>
                            <span>{{ .Character.Level }}</span>
                        </div>
                        <div class="profile-stat" title="Speed">
                            <span class="material-symbols-outlined">double_arrow</span>
                            <span>{{ .Character.Speed }}ft</span>
                        </div>
                        <div class="profile-stat" title="Armor class">
                            <span class="material-symbols-outlined">shield</span>
                            <span>{{ .Character.ArmorClass }}</span>
                        </div>
                        <div class="profile-stat" title="Initiative">
                            <span class="material-symbols-outlined">bolt</span>
                            <span>{{ .Character.Initiative }}</span>
                        </div>
                        <div class="profile-stat" title="Passive perception">
                            <span class="material-symbols-outlined">visibility</span>
                            <span>{{ .Character.PassivePerception }}</span>
                        </div>
                        <div class="profile-stat" title="Passive insight">
                            <span class="material-symbols-outlined">psychology</span>
                            <span>{{ .Character.PassiveInsight }}</span>
                        </div>
                    </div>
                    <div></div>
                    <div class="profile-stat-group">
                        <div class="profile-stat" title="Languages">
                            <span class="material-symbols-outlined">auto_stories</span>
                            <span>{{ .Character.Languages }}</span>
                        </div>
                    </div>
                    <div class="profile-stat-group">
                        <div class="profile-stat" title="Tools">
                            <span class="material-symbols-outlined">construction</span>
                            <span>{{ .Character.Tools }}</span>
                        </div>
                    </div>
                    <div class="profile-stat-group">
                        <div class="profile-stat" title="Xp">
                            <span class="material-symbols-outlined">science</span>
                            <span>{{ .Character.Xp }}</span>
                        </div>
                    </div>
                    {{ if .Character.Points }}
                    <div class="profile-stat-group">
                        <div class="profile-stat" title="Points">
                            <span class="material-symbols-outlined">rewarded_ads</span>
                            <a class="reward-button"
                                href="/rewards"
                                hx-post="/rewards"
                                hx-target="#main"
                                hx-swap="show:window:top"
                                hx-push-url="true">
                                {{ .Character.Points }}
                            </a>
                        </div>
                    </div>
                    {{ end }}
                </div>
            </div>
        </div>
        <div class="profile-bottom-container">
            <div class="profile-bio">
                <h2>Bio</h2>
                <p>{{ .Character.Bio }}</p>
            </div>
        </div>
    </div>
{{ end }}

{{ block "profile-activity" . }}
<div id="profile-activity" class="profile-activity">
    <div class="profile-adventures {{ if not .CanEdit }} party {{ end }}"  >
        <header class="profile-adventure-heder">
            <h2>Adventures</h2>
            {{ if .CanEdit }}
            <h2>Notes</h2>
            {{ else }}
            <h2>Party</h2>
            {{ end }}
        </header>
        <div class="profile-adventure-container">
            {{ if .CanEdit }}
            {{ range .FullCharacterAdventures }}
            <form class="profile-adventure-item transition"
                onerror="alert('Error: ' + JSON.stringify(event.detail));"
                hx-post="/adventure/user-notes/update?characterAdventureId={{ .CharacterAdventure.Id }}"
                hx-target="#submit-result-{{ .CharacterAdventure.Id }}" 
                hx-swap="outerHTML"
                hx-trigger="submit, input delay:200ms">
                <a  class="adventure-link {{ if eq .CharacterAdventure.InParty false }} removed {{ end }}"
                    href="/adventure/{{ .Adventure.Slug }}"
                    title="{{ .Quest.Name }}" 
                    hx-post="/adventure/{{ .Adventure.Slug }}"
                    hx-target="#main"
                    hx-swap="show:window:top"
                    hx-push-url="true">
                    <span>{{ .Quest.Name }}</span>
                </a>
                <textarea   class="adventure-note transition" 
                            placeholder="Add a note..." 
                            id="adventure-user-notes-{{ .CharacterAdventure.Id }}" 
                            name="characterAdventureNotes">{{ .CharacterAdventure.Notes }}</textarea>
                <div class="result" id="submit-result-{{ .CharacterAdventure.Id }}"></div>
            </form>
            {{ end }}
            {{ else }}
            {{ range .FullCharacterAdventures }}
            <div class="profile-adventure-item transition">
                <a  class="adventure-link"
                    title="{{ .Quest.Name }}" 
                    hx-post="/adventure/{{ .Adventure.Slug }}"
                    hx-target="#main"
                    hx-swap="show:window:top"
                    hx-push-url="true">
                    <span>{{ .Quest.Name }}</span>
                </a>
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
            {{ end }}
            {{ end }}
        </div>
    </div>
</div>
{{ end }}

{{ block "update-profile-widget" . }}
<div class="profile-widget-container" id="profile-widget" hx-swap-oob="innerHTML">
    {{ template "profile-widget" . }}
</div>
{{ end }}

{{ block "profile-widget" . }}
<button class="profile-widget closed" onclick="htmx.toggleClass(this, 'closed')">
    <div class="avatar-container">
        {{ if .CurrentCharacter.Image.Valid }}
        <img class="avatar transition" alt="Profile picture" src="/assets/uploaded/profile_image/{{ .CurrentCharacter.Image.String }}">
        {{ else }}
        <img class="avatar transition full" alt="Profile picture" src="/assets/static/profile_small.webp">
        {{ end }}
    </div>
    <a class="username" 
            href="/profile"
            hx-post="/profile" 
            hx-target="#main"
            hx-swap="show:window:top"
            hx-push-url="true">
            {{ .CurrentCharacter.ShortName }} </a>
    {{ if .IsLoggedIn }}
    <a  class="widget-icon" 
            title="Notes" 
            hx-post="/user-notes?character={{ .CurrentCharacter.Slug }}"
            hx-target="#main"
            hx-swap="show:window:top"
            hx-push-url="true">
            <span class="material-symbols-outlined">comment</span>
        </a>
    <a class="widget-icon" 
            href="/settings"
            hx-post="/settings" 
            hx-target="#main"
            hx-swap="show:window:top"
            hx-push-url="true">
        <span class="material-symbols-outlined">settings</span>
    </a>
    {{ end }}
    <a class="widget-icon" 
            href="/logout"
            hx-post="/logout" 
            hx-target="#main"
            hx-swap="show:window:top"
            hx-push-url="true">
        <span class="material-symbols-outlined">logout</span>
    </a>
</button>
{{ end }}

{{ block "profile-edit" . }}
<form   enctype="multipart/form-data"
        onerror="alert('Error: ' + JSON.stringify(event.detail));"
        id="profile-edit"
        class="profile edit"
        hx-post="/profile/update?character={{ .Character.Slug }}"
        hx-target="#profile" 
        hx-trigger="submit">
    <input type="hidden" hidden id="id" name="id" value="{{ .Character.Id }}">
    <div class="profile-top-container">
        <div class="profile-image-container edit">
            {{ if .Character.Image.Valid }}
            <img class="profile-avatar" alt="Profile picture" src="/assets/uploaded/profile_image/{{ .Character.Image.String }}">
            {{ else }}
            <img class="profile-avatar" alt="Profile picture" src="/assets/static/profile_full_v2.webp">
            {{ end }}
            <img class="profile-frame" alt="Profile frame" src="/assets/static/profile_frame.webp">
            <div class="profile-image-upload">
                <label for="image" class="edit-image">
                    <span class="material-symbols-outlined">upload_file</span>
                </label>
                <input type="file" id="image" name="image" accept="image/*">
            </div>
            {{ if .CanEdit }}
            <div class="profile-actions">
                <input class="profile-action transition material-symbols-outlined" type="submit" value="save">
                <a class="profile-action transition" title="Notes" disabled>
                    <span class="material-symbols-outlined">comment</span>
                </a>
            </div>
            {{ end }}
        </div>
        <div class="profile-info">
            <h2>
                <input type="text" name="name" id="name" value="{{ .Character.Name }}" required>
                <input type="text" name="shortName" id="shortName" value="{{ .Character.ShortName }}" required>
            </h2>
            <h2>
                <input type="text" name="race" id="race" value="{{ .Character.Race }}">
                <input type="text" name="class" id="class" value="{{ .Character.Class }}">
            </h2>
            <div class="profile-stats">
                <div class="profile-stat-group grid">
                    <div class="profile-stat" title="Level">
                        <label for="level" class="material-symbols-outlined">star</label>
                        <input type="number" name="level" id="level" value="{{ .Character.Level }}">
                    </div>
                    <div class="profile-stat" title="Speed">
                        <label for="speed" class="material-symbols-outlined">double_arrow</label>
                        <input type="number" name="speed" id="speed" value="{{ .Character.Speed }}">
                    </div>
                    <div class="profile-stat" title="Armor class">
                        <label for="armorClass" class="material-symbols-outlined">shield</label>
                        <input type="number" name="armorClass" id="armorClass" value="{{ .Character.ArmorClass }}">
                    </div>
                    <div class="profile-stat" title="Initiative">
                        <label for="initiative" class="material-symbols-outlined">bolt</label>
                        <input type="number" name="initiative" id="initiative" value="{{ .Character.Initiative }}">
                    </div>
                    <div class="profile-stat" title="Passive perception">
                        <label for="passivePerception" class="material-symbols-outlined">visibility</label>
                        <input type="number" name="passivePerception" id="passivePerception" value="{{ .Character.PassivePerception }}">
                    </div>
                    <div class="profile-stat" title="Passive insight">
                        <label for="passiveInsight" class="material-symbols-outlined">psychology</label>
                        <input type="number" name="passiveInsight" id="passiveInsight" value="{{ .Character.PassiveInsight }}">
                    </div>
                </div>
                <div></div>
                <div class="profile-stat-group">
                    <div class="profile-stat" title="Languages">
                        <label for="languages" class="material-symbols-outlined">auto_stories</label>
                        <input type="text" name="languages" id="languages" value="{{ .Character.Languages }}">
                    </div>
                </div>
                <div class="profile-stat-group">
                    <div class="profile-stat" title="Tools">
                        <label for="tools" class="material-symbols-outlined">construction</label>
                        <input type="text" name="tools" id="tools" value="{{ .Character.Tools }}">
                    </div>
                </div>
                <div class="profile-stat-group">
                    <div class="profile-stat" title="Xp">
                        <label for="xp" class="material-symbols-outlined">science</label>
                        <input type="number" name="xp" id="xp" value="{{ .Character.Xp }}">
                    </div>
                </div>
                {{ if .Character.Points }}
                <div class="profile-stat-group">
                        <div class="profile-stat" title="Points">
                        {{ if .IsAdmin }}
                            <label for="points" class="material-symbols-outlined">rewarded_ads</label>
                            <input type="number" name="points" id="points" value="{{ .Character.Points }}">
                        {{ else }}
                                <span class="material-symbols-outlined">rewarded_ads</span>
                                <span class="reward-button">{{ .Character.Points }}</span>
                        {{ end }}
                    </div>
                </div>
                {{ end }}
            </div>
        </div>
    </div>
    <div class="profile-bottom-container">
        <div class="profile-bio">
            <h2>Bio</h2>
            <textarea name="bio" id="bio" rows="10">{{ .Character.Bio }}</textarea>
        </div>
    </div>
</form>
{{ end}}
