import './scripts/import.js';
import 'htmx-ext-sse';
import './scripts/background.js';

if (APP_ENV === 'development') {
    require('./scripts/hotReload.js');
}

// Import all files in the styles folder
const req_css = require.context('./styles', true, /\.css$/);
req_css.keys().forEach(req_css);
