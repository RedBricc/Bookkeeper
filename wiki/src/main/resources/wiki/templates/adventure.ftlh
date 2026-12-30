<#assign details = content.details>
<#assign adventure = details.adventure>
<#assign quest = details.quest>
<#if view?string == "ADVENTURE">
<div id="notes">
    <div class="adventure" id="adventure">
        <div class="adventure-section">
            <h1>
                ${quest.name}
                <#if viewer.account.isAdmin()>
                <a class="page-edit transition"
                    hx-post="/adventure/edit?slug=${adventure.slug?url}"
                    hx-target="#adventure" hx-swap="outerHTML">
                    <span class="material-symbols-outlined">edit</span>
                </a>
                </#if>
            </h1>
            <div class="adventure-header">
                <div class="adventure-details">
                    <div class="adventure-details-container">
                        <h2>Party</h2>
                        <div class="party-members">
                            <#list details.party as member>
                            <a  title="${member.name}"
                                hx-post="/profile?character=${(member.slug!"")?url}"
                                hx-target="#main"
                                hx-swap="show:window:top"
                                hx-push-url="true">${member.name}</a>
                            </#list>
                        </div>
                    </div>
                    <#if quest.contact?has_content>
                    <div class="adventure-details-container">
                    <h2>Contact</h2>
                        <div class="party-members">
                            <a  title="${quest.contact}"
                                href="${content.contactLink}"
                                hx-post="${content.contactLink}"
                                hx-target="#main"
                                hx-swap="show:window:top"
                                hx-push-url="true">${quest.contact}</a>
                        </div>
                    </div>
                    </#if>
                    <div class="adventure-details-container">
                        <h2>Rank: <a class="unavailable">${quest.difficulty}</a></h2>
                    </div>
                </div>
                <div class="adventure-description">${content.description?no_esc}</div>
            </div>
        </div>
        <#if adventure.notes?has_content>
        <div class="adventure-section">
            <h2>Adventure notes</h2>
            <div class="notes-section-container">${content.notes?no_esc}</div>
        </div>
        </#if>
        <#if details.membership??>
        <div class="adventure-section">
            <h2>${viewer.character.name}'s adventure notes</h2>
            <form   class="notes-container"
                    onerror="alert('Error: ' + JSON.stringify(event.detail));"
                    hx-post="/adventure/user-notes/update?characterAdventureId=${details.membership.id}"
                    hx-target="#submit-result-${details.membership.id}"
                    hx-swap="outerHTML"
                    hx-trigger="submit, input delay:200ms" hx-sync="this:queue last">
                    <textarea   id="characterAdventureNotes"
                                name="characterAdventureNotes"
                                rows="20"
                                >${details.membership.notes}</textarea>
                <div class="submit-container">
                    <input type="submit" value="Save" class="default">
                    <div class="result" id="submit-result-${details.membership.id}"></div>
                </div>
            </form>
        </div>
        </#if>

        <#if viewer.account.isAdmin()>
            <#if quest.dmNotes?has_content>
            <div class="adventure-section">
                <h2>DM notes</h2>
                <div class="notes-section-container">${content.dmNotes?no_esc}</div>
            </div>
            </#if>
        </#if>
    </div>
</div>
<#else>
<form   enctype="multipart/form-data" hx-encoding="multipart/form-data"
        class="adventure edit"
        id="adventure"
        onerror="alert('Error: ' + JSON.stringify(event.detail));"
        hx-post="/adventure/update?slug=${adventure.slug?url}"
        hx-target="#notes" hx-swap="outerHTML"
        hx-trigger="submit">
    <h1>
        <input  type="text"
                name="name"
                value="${quest.name}"
                required>
        <input class="page-edit transition material-symbols-outlined" type="submit" value="save">
    </h1>
    <div class="adventure-section">
        <div class="adventure-header">
            <div class="adventure-details">
                <div class="adventure-details-container">
                    <h2>Party</h2>
                    <div class="party-members">
                        <#list details.members as member>
                        <input  type="checkbox"
                                id="party[${member?index}]"
                                name="party[${member?index}]"
                                value="${member.id}"
                                <#if details.isInParty(member.id)>checked</#if>>
                        <label for="party[${member?index}]">${member.name}</label>
                        </#list>
                    </div>
                </div>
                <div class="adventure-details-container">
                    <h2>Contact</h2>
                    <input  type="text"
                            name="contact"
                            placeholder="Contact"
                            value="${quest.contact}">
                </div>
                <div class="adventure-details-container">
                    <h2>Contact Link</h2>
                    <input  type="text"
                            name="contactLink"
                            placeholder="Contact link"
                            value="${quest.contactLink}">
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
                            value="${quest.location}">
                </div>
                <div class="adventure-details-container">
                    <h2>Location Link</h2>
                    <input  type="text"
                            name="locationLink"
                            value="${quest.locationLink}">
                </div>
                <div class="adventure-details-container">
                    <h2>Points</h2>
                    <input  type="number"
                            name="points"
                            value="${quest.points}">
                </div>
                <div class="adventure-details-container">
                    <h2>Completed At</h2>
                    <input  type="datetime-local"
                            name="completedAt"
                            value="${content.completedAt}">
                </div>
                <div class="adventure-details-container">
                    <h2>Rank</h2>
                    <select name="difficulty" required>
                        <option value="D" <#if quest.difficulty == "D">selected</#if>>D</option>
                        <option value="C" <#if quest.difficulty == "C">selected</#if>>C</option>
                        <option value="B" <#if quest.difficulty == "B">selected</#if>>B</option>
                        <option value="A" <#if quest.difficulty == "A">selected</#if>>A</option>
                        <option value="S" <#if quest.difficulty == "S">selected</#if>>S</option>
                    </select>
                </div>
            </div>
            <h2>Description</h2>
            <textarea   name="description"
                        rows="5"
                        required>${quest.description}</textarea>
        </div>
    </div>
    <div class="adventure-section">
        <h2>Adventure notes</h2>
        <textarea   name="adventureNotes"
                    rows="5">${adventure.notes}</textarea>
    </div>
    <div class="adventure-section">
        <h1>DM quest notes</h1>
        <textarea   name="dmNotes"
                    rows="5">${quest.dmNotes}</textarea>
    </div>
</form>
</#if>
