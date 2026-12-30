<div id="notes" data-navigation="${navigationVersion}"<#if content.version??> data-version="${content.version}"</#if>>
    <#if content.html?has_content>
        ${content.html?no_esc}
    <#else>
        <h1>${content.title}</h1>
        <p>
            <a  href="/notes/vallterra/grendoor/eldoor/notables/ThaldrinBlackbanner.md"
                hx-post="/notes/vallterra/grendoor/eldoor/notables/ThaldrinBlackbanner.md"
                hx-push-url="true"
                hx-swap="outerHTML show:window:top"
                hx-target="#notes">Guildmaster Thaldrin Blackbanner</a>
            might know more about this topic...
        </p>
    </#if>
</div>
