/* =====================================================================
   VoltCharge India — Lightweight Zero-Dependency Canvas Charts
   Works 100% offline with crisp HiDPI rendering.
   ===================================================================== */

window.EVCharts = {
    drawBarChart: function (canvasId, labels, values, barColor, valuePrefix) {
        const canvas = document.getElementById(canvasId);
        if (!canvas || !canvas.getContext) return;
        const dpr = window.devicePixelRatio || 1;
        const rect = canvas.getBoundingClientRect();
        const width = Math.max(rect.width || 420, 260);
        const height = Math.max(rect.height || 240, 180);
        canvas.width = width * dpr;
        canvas.height = height * dpr;
        const ctx = canvas.getContext("2d");
        ctx.scale(dpr, dpr);
        ctx.clearRect(0, 0, width, height);

        if (!labels || labels.length === 0) {
            ctx.fillStyle = "#94a3b8";
            ctx.font = "14px sans-serif";
            ctx.textAlign = "center";
            ctx.fillText("No data available yet", width / 2, height / 2);
            return;
        }

        const pad = { top: 28, right: 20, bottom: 42, left: 52 };
        const chartW = width - pad.left - pad.right;
        const chartH = height - pad.top - pad.bottom;
        const maxVal = Math.max(...values, 10) * 1.18;

        // Horizontal grid lines
        ctx.strokeStyle = "#e2e8f0";
        ctx.lineWidth = 1;
        ctx.fillStyle = "#64748b";
        ctx.font = "11px sans-serif";
        ctx.textAlign = "right";
        for (let i = 0; i <= 4; i++) {
            const y = pad.top + chartH - (chartH * i) / 4;
            ctx.beginPath();
            ctx.moveTo(pad.left, y);
            ctx.lineTo(width - pad.right, y);
            ctx.stroke();
            const val = Math.round((maxVal * i) / 4);
            ctx.fillText((valuePrefix || "") + val, pad.left - 8, y + 4);
        }

        const slotW = chartW / labels.length;
        const barW = Math.min(44, slotW * 0.56);

        labels.forEach((lbl, idx) => {
            const v = Number(values[idx] || 0);
            const h = (v / maxVal) * chartH;
            const x = pad.left + idx * slotW + (slotW - barW) / 2;
            const y = pad.top + chartH - h;

            const grad = ctx.createLinearGradient(x, y, x, pad.top + chartH);
            grad.addColorStop(0, barColor || "#10b981");
            grad.addColorStop(1, "#059669");
            ctx.fillStyle = grad;

            const r = Math.min(6, h / 2, barW / 2);
            ctx.beginPath();
            ctx.moveTo(x, pad.top + chartH);
            ctx.lineTo(x, y + r);
            ctx.quadraticCurveTo(x, y, x + r, y);
            ctx.lineTo(x + barW - r, y);
            ctx.quadraticCurveTo(x + barW, y, x + barW, y + r);
            ctx.lineTo(x + barW, pad.top + chartH);
            ctx.closePath();
            ctx.fill();

            ctx.fillStyle = "#0f172a";
            ctx.font = "bold 11px sans-serif";
            ctx.textAlign = "center";
            ctx.fillText((valuePrefix || "") + (Number.isInteger(v) ? v : v.toFixed(0)), x + barW / 2, y - 6);

            ctx.fillStyle = "#475569";
            ctx.font = "11px sans-serif";
            const shortLbl = lbl.length > 10 ? lbl.slice(0, 9) + "…" : lbl;
            ctx.fillText(shortLbl, x + barW / 2, pad.top + chartH + 20);
        });
    },

    drawDonutChart: function (canvasId, labels, values, colors) {
        const canvas = document.getElementById(canvasId);
        if (!canvas || !canvas.getContext) return;
        const dpr = window.devicePixelRatio || 1;
        const rect = canvas.getBoundingClientRect();
        const width = Math.max(rect.width || 300, 220);
        const height = Math.max(rect.height || 240, 180);
        canvas.width = width * dpr;
        canvas.height = height * dpr;
        const ctx = canvas.getContext("2d");
        ctx.scale(dpr, dpr);
        ctx.clearRect(0, 0, width, height);

        const total = values.reduce((a, b) => a + Number(b || 0), 0);
        const cx = width * 0.34;
        const cy = height / 2;
        const radius = Math.min(cx - 14, cy - 18, 78);

        if (total === 0) {
            ctx.beginPath();
            ctx.arc(cx, cy, radius, 0, Math.PI * 2);
            ctx.strokeStyle = "#e2e8f0";
            ctx.lineWidth = 22;
            ctx.stroke();
            ctx.fillStyle = "#94a3b8";
            ctx.font = "13px sans-serif";
            ctx.textAlign = "center";
            ctx.fillText("No Data", cx, cy + 5);
            return;
        }

        let startAngle = -Math.PI / 2;
        values.forEach((val, idx) => {
            const v = Number(val || 0);
            if (v <= 0) return;
            const sliceAngle = (v / total) * Math.PI * 2;
            ctx.beginPath();
            ctx.arc(cx, cy, radius, startAngle, startAngle + sliceAngle);
            ctx.strokeStyle = colors[idx % colors.length];
            ctx.lineWidth = 24;
            ctx.stroke();
            startAngle += sliceAngle;
        });

        // Center total
        ctx.fillStyle = "#0f172a";
        ctx.font = "bold 22px sans-serif";
        ctx.textAlign = "center";
        ctx.fillText(String(total), cx, cy + 4);
        ctx.fillStyle = "#64748b";
        ctx.font = "11px sans-serif";
        ctx.fillText("Total", cx, cy + 20);

        // Legend
        const lx = width * 0.64;
        let ly = Math.max(30, (height - labels.length * 26) / 2);
        labels.forEach((lbl, idx) => {
            ctx.fillStyle = colors[idx % colors.length];
            ctx.fillRect(lx, ly, 12, 12);
            ctx.fillStyle = "#334155";
            ctx.font = "12px sans-serif";
            ctx.textAlign = "left";
            ctx.fillText(`${lbl} (${values[idx] || 0})`, lx + 18, ly + 10);
            ly += 26;
        });
    }
};
