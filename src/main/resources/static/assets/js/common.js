(function () {
    'use strict';

    function getCsrfToken() {
        const m = document.cookie.match(/XSRF-TOKEN=([^;]+)/);
        return m ? decodeURIComponent(m[1]) : null;
    }

    async function loadHeader() {
        const host = document.getElementById('header-placeholder');
        if (!host) return;

        const htmlResp = await fetch('/fragments/header.html');
        if (!htmlResp.ok) throw new Error('header fragment: ' + htmlResp.status);
        host.innerHTML = await htmlResp.text();

        const token = getCsrfToken();
        if (token) {
            document.getElementById('logout-csrf').value = token;
        }

        const currentUserResp = await fetch('/api/user', {headers: {'Accept': 'application/json'}});
        if (!currentUserResp.ok) throw new Error('current-user: ' + currentUserResp.status);

        const currentUser = await currentUserResp.json();
        const roleNames = currentUser.roles.map(role => role.title);
        const roleNamesStr = roleNames.join(', ');

        document.getElementById('header-email').textContent = currentUser.email;
        document.getElementById('header-roles').textContent = roleNamesStr;
    }

    // Promise наружу: если page-скрипту нужно дождаться шапки, он может сделать
    // Common.headerReady.then(...)
    window.Common = {
        getCsrfToken: getCsrfToken,
        headerReady: loadHeader().catch(function (e) {
            console.error('Header load failed:', e);
        })
    };
})();