<#macro toggle id label checked>
<div class="<#if checked>checked </#if>toggle-input-container" id="${id}-container">
    <label for="${id}" class="toggle-switch transition"></label>
    <input  type="checkbox"
            id="${id}"
            name="${id}"
            hidden
            onchange="htmx.toggleClass(document.getElementById('${id}-container'), 'checked')"
            <#if checked>checked</#if>
    >
    <label for="${id}" class="toggle-label">${label}</label>
</div>
</#macro>
