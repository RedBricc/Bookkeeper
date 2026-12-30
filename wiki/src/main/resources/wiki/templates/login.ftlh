<#if view?string == "LOGIN">
<div id="login">
    <form   method="post" action="/login" hx-post="/login"
            hx-target="#main"
            hx-trigger="submit"
            hx-push-url="true">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
        <label for="username">Username:</label><br>
        <input type="text" id="username" name="username" autocomplete="username"><br>
        <label for="password">Password:</label><br>
        <input type="password" id="password" name="password" autocomplete="current-password"><br>
        <input type="submit" value="Submit" class="default">
    </form>
</div>
<#else>
<div id="character-select">
    <form class="character-select"
        hx-post="/profile/select-character"
        hx-target="#main"
        hx-swap="innerHTML"
        hx-push-url="true">
        <h2>Select Character</h2>
        <select name="characterId" id="characterId">
            <#list viewer.characters as character>
            <option value="${character.id}">${character.name}</option>
            </#list>
        </select>
        <input type="submit" value="Select" class="default">
    </form>
</div>
</#if>
