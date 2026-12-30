<#macro contentWidget>
<div class="content-widget transition" id="content-widget">
    <div class="content-widget-header transition">
        <button class="widget-icon"
                title="Menu"
                onclick="htmx.toggleClass(document.getElementById('content-widget'), 'toggled')">
            <span class="material-symbols-outlined">menu</span>
        </button>
        <a      class="widget-icon"
                title="Home"
                href="${home}"
                hx-post="${home}"
                hx-target="#main"
                hx-swap="innerHTML show:window:top"
                hx-push-url="true">
            <span class="material-symbols-outlined">home</span>
        </a>
        <a      class="widget-icon transition"
                disabled
                title="Back"
                href="javascript:history.back()"
                hx-on:click="javascript:history.back()">
            <span class="material-symbols-outlined">search</span>
        </a>
    </div>
    <#if (content.region)?? || (content.locationMap)?has_content || links?has_content>
    <div class="content-widget-body">
        <#if (content.locationMap)?has_content>
        <a  class="map-container"
            href="${content.locationLink}"
            hx-post="${content.locationLink}"
            hx-swap="innerHTML show:window:top"
            hx-target="#main"
            hx-push-url="true"
            id="map">
            <img loading="lazy" decoding="async" fetchpriority="low" class="map" alt="Map" src="${content.locationMap}">
        </a>
        <#elseif (content.region)??>
        <a class="map-container unavailable" id="map">
            <img loading="lazy" decoding="async" fetchpriority="low" class="map" alt="Map" src="/assets/static/${content.region.file}.webp"
                 width="${content.region.width}" height="${content.region.height}">
        </a>
        </#if>
        <#if links?has_content>
        <h3>Available links</h3>
        <div class="related-links-container" id="related-links">
            <#list links as link>
            <a class="related-link transition"
                    href="${link.url}"
                    hx-post="${link.url}"
                    hx-swap="innerHTML show:window:top"
                    hx-target="#main"
                    hx-push-url="true">
                ${link.title}
            </a>
            </#list>
        </div>
        </#if>
    </div>
    </#if>
</div>
</#macro>

<#if fullPage>
<#-- Resolve the session token before the inline stylesheet can flush the response. -->
<#assign csrfToken = _csrf.token>
<!DOCTYPE html>
<html lang="en">
    <head>
        <title>Vallterra Wiki</title>
        <meta charset="utf-8">
        <meta name="keywords" content="Vallterra, Wiki, Grendoor, Eldoor, Guide">
        <meta name="robots" content="index, follow">
        <meta lang="en">
        <meta name="description" content="Wiki for Vallterra">
        <meta name="author" content="Juris Ozoliņš https://github.com/RedBricc">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <meta name="htmx-config" content='{"withCredentials": true}'>

        <link rel="icon" href="/assets/static/logo_64.webp">
        <link rel="preload" href="${symbols}" as="font" type="font/woff2" crossorigin>
        <style>${stylesheet?no_esc}</style>
        <script defer src="${script}"></script>
    </head>
    <body id="body" hx-headers='{"${_csrf.headerName}":"${csrfToken}"}' hx-history="false">
        <div class="background-container" id="background"></div>
        <div class="filler"></div>
        <div class="content-widget-container" id="content-widget-container">
            <@contentWidget/>
        </div>
        <div class="main-container" id="main">
            <#include view.template>
        </div>
        <div class="filler"></div>
        <div class="profile-widget-container" id="profile-widget">
            <#include "profile-widget.ftlh">
        </div>
        <div class="background-container loading" id="background-end"></div>
        <div id="update-user-preferences">
            <#include "preferences.ftlh">
        </div>
    </body>
</html>
<#else>
    <div class="content-widget-container" id="content-widget-container" hx-swap-oob="innerHTML">
        <@contentWidget/>
    </div>
    <#if view?string == "PROFILE_UPDATE">
        <div class="profile-widget-container" id="profile-widget" hx-swap-oob="innerHTML">
            <#include "profile-widget.ftlh">
        </div>
    </#if>
    <#include view.template>
</#if>
