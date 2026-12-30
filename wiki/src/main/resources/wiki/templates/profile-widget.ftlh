<button class="profile-widget closed" onclick="htmx.toggleClass(this, 'closed')">
    <div class="avatar-container">
        <#assign travelerAvatar = "/assets/static/profile_small.webp">
        <#if avatarUrl??>
        <img class="avatar transition" alt="Profile picture" src="${avatarUrl}"
             onerror="this.onerror = null; this.classList.add('full'); this.src = '${travelerAvatar}'">
        <#else>
        <img class="avatar transition full" alt="Profile picture" src="${travelerAvatar}">
        </#if>
    </div>
    <a class="username"
            href="/profile"
            hx-post="/profile"
            hx-target="#main"
            hx-swap="show:window:top"
            hx-push-url="true">
            ${(viewer.character.shortName)!"Traveler"} </a>
    <#if viewer.account.isLoggedIn()>
    <a  class="widget-icon"
            title="Notes"
            hx-post="/user-notes?character=${((viewer.character.slug)!"")?url}"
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
    </#if>
    <a class="widget-icon"
            href="/logout"
            hx-post="/logout"
            hx-target="#main"
            hx-swap="show:window:top"
            hx-push-url="true">
        <span class="material-symbols-outlined">logout</span>
    </a>
</button>
