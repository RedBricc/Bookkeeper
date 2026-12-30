{{ block "homunculus" . }}
<h1>Homunculus</h1>
<div class="chat-container">
    <div id="chatWindow" class="chat-window"></div>
    <form
        class="chat-box"
        id="chatForm"
        autocomplete="off"
        hx-post="/homunculus/send"
        hx-target="#chatWindow"
        hx-swap="beforeend"
        hx-push-url="false"
        hx-on::after-request="document.getElementById('messageInput').value = ''">
        <input type="hidden" name="uuid" value="{{ .UUID }}">
        <div class="chat-input">
            <input  id="messageInput"
                    type="text" 
                    name="message" 
                    placeholder="Type your message...">
            <button type="submit">Send</button>
        </div>
        <select name="model" class="model-select">
            <option value="deepseek-r1:8b">DeepSeek-R1 8B</option>
            <option value="deepseek-r1:14b">DeepSeek-R1 14B</option>
            <option value="deepseek-r1:32b">DeepSeek-R1 32B</option>
        </select>
    </form>
</div>

<script>
document.body.addEventListener('htmx:sseMessage', function (e) {
    var chatWindow = document.getElementById('chatWindow');
    var distanceFromBottom = chatWindow.scrollHeight - chatWindow.scrollTop - chatWindow.clientHeight;

    if (distanceFromBottom < 700) {
        chatWindow.scrollBy(0, chatWindow.scrollHeight);
    }
});
</script>

{{ end }}

{{ block "homunculus-message" . }}
<div class="message 
    {{ if eq .Author "System" }}system
    {{ else if eq .Author "Homunculus" }}assistant
    {{ end }}">
    <div    class="message-body"
            {{ if eq .Author "Homunculus" }}
            hx-ext="sse"
            sse-connect="/homunculus/chat?uuid={{ .UUID }}&message={{ .Message }}&model={{ .Model }}"
            sse-swap="token"
            sse-close="done"
            {{ end }}>
        {{ .Body }}
        {{ if eq .Author "Homunculus" }}
        <span class="loader"></span>
        {{ end }}
    </div>
    <div class="message-footer">
        <span class="message-author">{{ .Author }}</span>
        <span class="message-timestamp">{{ .Timestamp }}</span>
    </div>
</div>
{{ end }}