<#assign profile = content.profile>
<#assign character = profile.character>
<div id="user-notes" class="notes">
    <form   class="notes-container"
            <#if profile.canEdit>
            onerror="alert('Error: ' + JSON.stringify(event.detail));"
            hx-trigger="submit, input delay:200ms" hx-sync="this:queue last"
            hx-post="/user-notes/update?character=${(character.slug!"")?url}"
            hx-target="#user-notes-result"
            hx-swap="outerHTML"
            </#if>>
        <h2>${character.name!""}'s notes</h2>
        <input type="hidden" name="id" value="${character.id!""}">
        <textarea id="characterNotes" name="characterNotes" rows="20" <#if !profile.canEdit>readonly</#if> >${character.notes!""}</textarea>
        <#if profile.canEdit>
        <div class="submit-container">
            <input type="submit" value="Save" class="default">
            <div class="result" id="user-notes-result"></div>
        </div>
        </#if>
    </form>
</div>
