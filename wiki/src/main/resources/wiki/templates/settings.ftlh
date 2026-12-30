<#include "common.ftlh">
<h1>Settings</h1>
<form   id="settings-edit"
        class="settings"
        hx-target="#update-user-preferences"
        hx-trigger="submit, input"
        hx-post="/settings/update">
    <div class="settings-container" id="settings">
        <@toggle id="prefersDark" label="Dark Mode" checked=viewer.account.prefersDark/>
        <#if viewer.account.canUseLargeText()>
        <@toggle id="prefersLarge" label="Old Man Mode" checked=viewer.account.prefersLarge/>
        </#if>
    </div>
    <input hidden type="submit" value="Save" class="default transition">
</form>
