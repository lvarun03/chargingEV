/* =====================================================================
   VoltCharge India — Live EV Charging Simulation Client
   Polls the Spring Boot Java backend every 1.2s for real ScheduledExecutorService
   progress updates (SOC %, Energy kWh, Duration, Estimated Cost INR).
   ===================================================================== */

document.addEventListener("DOMContentLoaded", function () {
    const root = document.getElementById("chargingMonitor");
    if (!root) return;

    const sessionId = root.getAttribute("data-session-id");
    const initialStatus = root.getAttribute("data-status");
    const circle = document.getElementById("socCircle");
    const socText = document.getElementById("socValue");
    const energyText = document.getElementById("energyValue");
    const durationText = document.getElementById("durationValue");
    const costText = document.getElementById("costValue");
    const statusBadge = document.getElementById("sessionStatusBadge");
    const progressBar = document.getElementById("socProgressBar");
    const finishBanner = document.getElementById("finishBanner");
    const invoiceLink = document.getElementById("invoiceLink");
    const stopForm = document.getElementById("stopChargingForm");

    const radius = circle ? Number(circle.getAttribute("r")) : 100;
    const circumference = 2 * Math.PI * radius;
    if (circle) {
        circle.style.strokeDasharray = `${circumference}`;
    }

    function updateUI(data) {
        const soc = Math.min(100, Math.max(0, Number(data.currentSocPercent || 0)));
        if (circle) {
            const offset = circumference - (soc / 100) * circumference;
            circle.style.strokeDashoffset = `${offset}`;
        }
        if (socText) socText.textContent = soc.toFixed(1) + "%";
        if (energyText) energyText.textContent = Number(data.energyConsumedKwh || 0).toFixed(2) + " kWh";
        if (durationText) durationText.textContent = data.formattedDuration || "00:00:00";
        if (costText) costText.textContent = "₹" + Number(data.estimatedCost || 0).toFixed(2);
        if (progressBar) {
            progressBar.style.width = soc + "%";
            progressBar.setAttribute("aria-valuenow", soc);
        }

        if (statusBadge) {
            statusBadge.textContent = data.status.replace("_", " ");
        }

        if (data.finished) {
            if (stopForm) stopForm.classList.add("d-none");
            if (finishBanner) finishBanner.classList.remove("d-none");
            if (invoiceLink && data.paymentId) {
                invoiceLink.href = `/payments/invoice/${data.paymentId}`;
            }
            if (statusBadge) {
                statusBadge.className = "status-pill badge-soft-green";
            }
        }
    }

    if (initialStatus !== "IN_PROGRESS") {
        fetch(`/api/charging/status/${encodeURIComponent(sessionId)}`)
            .then(r => r.json())
            .then(res => {
                if (res && res.success && res.data) updateUI(res.data);
            })
            .catch(() => {});
        return;
    }

    let timerId = null;
    function poll() {
        fetch(`/api/charging/status/${encodeURIComponent(sessionId)}`)
            .then(r => r.json())
            .then(res => {
                if (!res || !res.success || !res.data) return;
                updateUI(res.data);
                if (res.data.finished && timerId) {
                    clearInterval(timerId);
                }
            })
            .catch(err => console.error("Polling error:", err));
    }

    poll();
    timerId = setInterval(poll, 1200);
});
