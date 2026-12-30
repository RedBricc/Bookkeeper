<#assign profile = content.profile>
<#assign character = profile.character>
<#if view?string != "PROFILE_EDIT">
<div id="profile" class="profile">
        <div class="profile-top-container">
            <div class="profile-image-container">
                <#if character.image?has_content>
                <img class="profile-avatar" alt="Profile picture" src="/assets/uploaded/profile_image/${character.image?url}">
                <#else>
                <img class="profile-avatar" alt="Profile picture" src="/assets/static/profile_full_v2.webp">
                </#if>
                <img class="profile-frame" alt="Profile frame" src="/assets/static/profile_frame.webp">
                <#if profile.canEdit>
                <div class="profile-actions">
                    <a class="profile-action transition"
                        hx-post="/profile/edit?character=${(character.slug!"")?url}"
                        hx-swap="outerHTML" hx-target="#profile">
                        <span class="material-symbols-outlined">edit</span>
                    </a>
                    <a  class="profile-action transition"
                        title="Notes"
                        hx-post="/user-notes?character=${(character.slug!"")?url}"
                        hx-target="#main"
                        hx-swap="show:window:top"
                        hx-push-url="true">
                        <span class="material-symbols-outlined">comment</span>
                    </a>
                </div>
                </#if>
            </div>
            <div class="profile-info">
                <h1>${character.name!""}</h1>
                <h2>${character.race!""} ${character.mainClass}</h2>
                <div class="profile-stats">
                    <div class="profile-stat-group grid">
                        <div class="profile-stat" title="Level">
                            <span class="material-symbols-outlined">star</span>
                            <span>${character.level!""}</span>
                        </div>
                        <div class="profile-stat" title="Speed">
                            <span class="material-symbols-outlined">double_arrow</span>
                            <span>${character.speed!""}ft</span>
                        </div>
                        <div class="profile-stat" title="Armor class">
                            <span class="material-symbols-outlined">shield</span>
                            <span>${character.armorClass!""}</span>
                        </div>
                        <div class="profile-stat" title="Initiative">
                            <span class="material-symbols-outlined">bolt</span>
                            <span>${character.initiative!""}</span>
                        </div>
                        <div class="profile-stat" title="Passive perception">
                            <span class="material-symbols-outlined">visibility</span>
                            <span>${character.passivePerception!""}</span>
                        </div>
                        <div class="profile-stat" title="Passive insight">
                            <span class="material-symbols-outlined">psychology</span>
                            <span>${character.passiveInsight!""}</span>
                        </div>
                    </div>
                    <div></div>
                    <div class="profile-stat-group">
                        <div class="profile-stat" title="Languages">
                            <span class="material-symbols-outlined">auto_stories</span>
                            <span>${character.languages!""}</span>
                        </div>
                    </div>
                    <div class="profile-stat-group">
                        <div class="profile-stat" title="Tools">
                            <span class="material-symbols-outlined">construction</span>
                            <span>${character.tools!""}</span>
                        </div>
                    </div>
                    <div class="profile-stat-group">
                        <div class="profile-stat" title="Xp">
                            <span class="material-symbols-outlined">science</span>
                            <span>${character.xp!""}</span>
                        </div>
                    </div>
                    <#if (character.points!0) != 0>
                    <div class="profile-stat-group">
                        <div class="profile-stat" title="Points">
                            <span class="material-symbols-outlined">rewarded_ads</span>
                            <a class="reward-button"
                                href="/rewards"
                                hx-post="/rewards"
                                hx-target="#main"
                                hx-swap="show:window:top"
                                hx-push-url="true">
                                ${character.points!""}
                            </a>
                        </div>
                    </div>
                    </#if>
                </div>
            </div>
        </div>
        <div class="profile-bottom-container">
            <div class="profile-bio">
                <h2>Bio</h2>
                <p>${character.bio!""}</p>
            </div>
        </div>
    </div>
<#if view?string == "PROFILE">
<div id="profile-activity" class="profile-activity">
    <div class="profile-adventures <#if !profile.canEdit> party </#if>"  >
        <header class="profile-adventure-heder">
            <h2>Adventures</h2>
            <#if profile.canEdit>
            <h2>Notes</h2>
            <#else>
            <h2>Party</h2>
            </#if>
        </header>
        <div class="profile-adventure-container">
            <#if profile.canEdit>
            <#list profile.activity as activity>
            <form class="profile-adventure-item transition"
                onerror="alert('Error: ' + JSON.stringify(event.detail));"
                hx-post="/adventure/user-notes/update?characterAdventureId=${activity.id}"
                hx-target="#submit-result-${activity.id}"
                hx-swap="outerHTML"
                hx-trigger="submit, input delay:200ms" hx-sync="this:queue last">
                <a  class="adventure-link <#if !activity.inParty> removed </#if>"
                    href="/adventure/${activity.slug?url}"
                    title="${activity.questName}"
                    hx-post="/adventure/${activity.slug?url}"
                    hx-target="#main"
                    hx-swap="show:window:top"
                    hx-push-url="true">
                    <span>${activity.questName}</span>
                </a>
                <textarea   class="adventure-note transition"
                            placeholder="Add a note..."
                            id="adventure-user-notes-${activity.id}"
                            name="characterAdventureNotes">${activity.notes}</textarea>
                <div class="result" id="submit-result-${activity.id}"></div>
            </form>
            </#list>
            <#else>
            <#list profile.activity as activity>
            <div class="profile-adventure-item transition">
                <a  class="adventure-link"
                    title="${activity.questName}"
                    hx-post="/adventure/${activity.slug?url}"
                    hx-target="#main"
                    hx-swap="show:window:top"
                    hx-push-url="true">
                    <span>${activity.questName}</span>
                </a>
                <div class="party-members">
                    <#list profile.party(activity.adventureId) as member>
                    <a  title="${member.name}"
                        hx-post="/profile?character=${(member.slug!"")?url}"
                        hx-target="#main"
                        hx-swap="show:window:top"
                        hx-push-url="true">${member.name}</a>
                    </#list>
                </div>
            </div>
            </#list>
            </#if>
        </div>
    </div>
</div>
</#if>
<#else>
<form   enctype="multipart/form-data" hx-encoding="multipart/form-data"
        onerror="alert('Error: ' + JSON.stringify(event.detail));"
        id="profile-edit"
        class="profile edit"
        hx-post="/profile/update?character=${(character.slug!"")?url}"
        hx-swap="outerHTML" hx-target="this"
        hx-trigger="submit">
    <input type="hidden" hidden id="id" name="id" value="${character.id!""}">
    <div class="profile-top-container">
        <div class="profile-image-container edit">
            <#if character.image?has_content>
            <img class="profile-avatar" alt="Profile picture" src="/assets/uploaded/profile_image/${character.image?url}">
            <#else>
            <img class="profile-avatar" alt="Profile picture" src="/assets/static/profile_full_v2.webp">
            </#if>
            <img class="profile-frame" alt="Profile frame" src="/assets/static/profile_frame.webp">
            <div class="profile-image-upload">
                <label for="image" class="edit-image">
                    <span class="material-symbols-outlined">upload_file</span>
                </label>
                <input type="file" id="image" name="image" accept="image/*">
            </div>
            <#if profile.canEdit>
            <div class="profile-actions">
                <input class="profile-action transition material-symbols-outlined" type="submit" value="save">
                <a class="profile-action transition" title="Notes" disabled>
                    <span class="material-symbols-outlined">comment</span>
                </a>
            </div>
            </#if>
        </div>
        <div class="profile-info">
            <h2>
                <input type="text" name="name" id="name" value="${character.name!""}" required>
                <input type="text" name="shortName" id="shortName" value="${character.shortName!""}" required>
            </h2>
            <h2>
                <input type="text" name="race" id="race" value="${character.race!""}">
                <input type="text" name="class" id="class" value="${character.mainClass}">
            </h2>
            <div class="profile-stats">
                <div class="profile-stat-group grid">
                    <div class="profile-stat" title="Level">
                        <label for="level" class="material-symbols-outlined">star</label>
                        <input type="number" name="level" id="level" value="${character.level!""}">
                    </div>
                    <div class="profile-stat" title="Speed">
                        <label for="speed" class="material-symbols-outlined">double_arrow</label>
                        <input type="number" name="speed" id="speed" value="${character.speed!""}">
                    </div>
                    <div class="profile-stat" title="Armor class">
                        <label for="armorClass" class="material-symbols-outlined">shield</label>
                        <input type="number" name="armorClass" id="armorClass" value="${character.armorClass!""}">
                    </div>
                    <div class="profile-stat" title="Initiative">
                        <label for="initiative" class="material-symbols-outlined">bolt</label>
                        <input type="number" name="initiative" id="initiative" value="${character.initiative!""}">
                    </div>
                    <div class="profile-stat" title="Passive perception">
                        <label for="passivePerception" class="material-symbols-outlined">visibility</label>
                        <input type="number" name="passivePerception" id="passivePerception" value="${character.passivePerception!""}">
                    </div>
                    <div class="profile-stat" title="Passive insight">
                        <label for="passiveInsight" class="material-symbols-outlined">psychology</label>
                        <input type="number" name="passiveInsight" id="passiveInsight" value="${character.passiveInsight!""}">
                    </div>
                </div>
                <div></div>
                <div class="profile-stat-group">
                    <div class="profile-stat" title="Languages">
                        <label for="languages" class="material-symbols-outlined">auto_stories</label>
                        <input type="text" name="languages" id="languages" value="${character.languages!""}">
                    </div>
                </div>
                <div class="profile-stat-group">
                    <div class="profile-stat" title="Tools">
                        <label for="tools" class="material-symbols-outlined">construction</label>
                        <input type="text" name="tools" id="tools" value="${character.tools!""}">
                    </div>
                </div>
                <div class="profile-stat-group">
                    <div class="profile-stat" title="Xp">
                        <label for="xp" class="material-symbols-outlined">science</label>
                        <input type="number" name="xp" id="xp" value="${character.xp!""}">
                    </div>
                </div>
                <#if (character.points!0) != 0>
                <div class="profile-stat-group">
                        <div class="profile-stat" title="Points">
                        <#if viewer.account.isAdmin()>
                            <label for="points" class="material-symbols-outlined">rewarded_ads</label>
                            <input type="number" name="points" id="points" value="${character.points!""}">
                        <#else>
                                <span class="material-symbols-outlined">rewarded_ads</span>
                                <span class="reward-button">${character.points!""}</span>
                        </#if>
                    </div>
                </div>
                </#if>
            </div>
        </div>
    </div>
    <div class="profile-bottom-container">
        <div class="profile-bio">
            <h2>Bio</h2>
            <textarea name="bio" id="bio" rows="10">${character.bio!""}</textarea>
        </div>
    </div>
</form>
</#if>
