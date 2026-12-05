(function () {
    function parseExpiryMillis(expiryStr) {
        if (!expiryStr) return null;
        const numeric = Number(expiryStr);
        if (!Number.isNaN(numeric)) return numeric;
        const parsed = new Date(expiryStr).getTime();
        return Number.isNaN(parsed) ? null : parsed;
    }

    function updateCountdowns() {
        const now = Date.now();
        document.querySelectorAll('.countdown-timer').forEach(el => {
            const status = el.getAttribute('data-status');
            if (status === 'DELIVERED') {
                el.textContent = '✅ Delivered';
                el.style.backgroundColor = '#d4efdf';
                el.style.color = '#1e8449';
                return;
            }
            if (status === 'EXPIRED') {
                el.textContent = '⚠️ EXPIRED';
                el.style.backgroundColor = '#fadbd8';
                el.style.color = '#922b21';
                return;
            }

            const expiryMillis = parseExpiryMillis(el.getAttribute('data-expiry'));
            if (expiryMillis === null) {
                el.textContent = 'No Limit';
                return;
            }

            const diff = expiryMillis - now;
            if (diff <= 0) {
                el.textContent = '⚠️ EXPIRED';
                el.style.backgroundColor = '#fadbd8';
                el.style.color = '#922b21';
                const row = el.closest('tr');
                if (row) {
                    row.querySelectorAll('.expire-action-btn').forEach(btn => {
                        btn.disabled = true;
                        btn.textContent = 'Expired';
                        btn.style.opacity = '0.6';
                        btn.style.cursor = 'not-allowed';
                    });
                }
            } else {
                const h = Math.floor(diff / 3600000);
                const m = Math.floor((diff % 3600000) / 60000);
                const s = Math.floor((diff % 60000) / 1000);
                el.textContent = `⏳ ${h}h ${m}m ${s}s`;
                if (h < 1) {
                    el.style.backgroundColor = '#fadbd8';
                    el.style.color = '#922b21';
                }
            }
        });
    }

    setInterval(updateCountdowns, 1000);
    updateCountdowns();
})();
