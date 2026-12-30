(function() {
    const pingUrl = "/version";
    const pingInterval = 5000;
    let lastVersion = null;

    function pingServer() {
        const startTime = Date.now();
        
        fetch(pingUrl, { method: 'GET', credentials: "include" })
            .then(async response => {
                if (!response.ok) {
                    throw new Error('Response not OK');
                }

                nweVersion = await response.text();

                console.log('Ping time:', Date.now() - startTime, 'ms', ' Current version:', nweVersion);
                if (lastVersion && lastVersion !== nweVersion) {
                    console.log('Reloading page...');
                    reloadPage();
                }
                lastVersion = nweVersion;
            })
            .catch(error => {
                console.error('Error pinging server:', error);
            });
    }

    function reloadPage() {
        window.location.reload();
    }

    // Start pinging at the defined interval
    setInterval(pingServer, pingInterval);
})();
