/* =====================================================================
   VoltCharge India — General UI & Booking Interactivity JS
   ===================================================================== */

document.addEventListener("DOMContentLoaded", function () {
    // Mobile sidebar toggle
    const toggleBtn = document.getElementById("sidebarToggle");
    const sidebar = document.getElementById("evSidebar");
    const backdrop = document.getElementById("sidebarBackdrop");

    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener("click", function () {
            sidebar.classList.toggle("show");
            if (backdrop) backdrop.classList.toggle("show");
        });
    }
    if (backdrop && sidebar) {
        backdrop.addEventListener("click", function () {
            sidebar.classList.remove("show");
            backdrop.classList.remove("show");
        });
    }

    // Auto-dismiss success alerts after 5s
    document.querySelectorAll(".alert-dismissible.auto-hide").forEach(function (el) {
        setTimeout(function () {
            if (typeof bootstrap !== "undefined" && bootstrap.Alert) {
                bootstrap.Alert.getOrCreateInstance(el).close();
            } else {
                el.remove();
            }
        }, 5500);
    });

    // Booking page: Dynamic charger list & slot availability
    const stationSelect = document.getElementById("stationId");
    const chargerSelect = document.getElementById("chargerId");
    const dateInput = document.getElementById("bookingDate");
    const slotHiddenInput = document.getElementById("timeSlot");
    const slotGrid = document.getElementById("slotGrid");
    const chargerSummary = document.getElementById("chargerSummary");

    if (stationSelect && chargerSelect) {
        const updateChargerSummary = () => {
            const opt = chargerSelect.options[chargerSelect.selectedIndex];
            if (!chargerSummary) return;
            if (!opt || !opt.value) {
                chargerSummary.classList.add("d-none");
                return;
            }
            const type = opt.getAttribute("data-type") || "";
            const kw = opt.getAttribute("data-kw") || "";
            const price = opt.getAttribute("data-price") || "";
            const connector = opt.getAttribute("data-connector") || "";
            const status = opt.getAttribute("data-status") || "";
            chargerSummary.innerHTML =
                `<div class="d-flex flex-wrap gap-3 align-items-center">
                    <div><span class="text-muted small d-block">Type</span><strong>${type}</strong></div>
                    <div><span class="text-muted small d-block">Connector</span><strong>${connector}</strong></div>
                    <div><span class="text-muted small d-block">Capacity</span><strong>${kw} kW</strong></div>
                    <div><span class="text-muted small d-block">Rate</span><strong>₹${price} / kWh</strong></div>
                    <div><span class="text-muted small d-block">Status</span><span class="status-pill ${status === 'AVAILABLE' ? 'badge-soft-green' : 'badge-soft-amber'}">${status}</span></div>
                </div>`;
            chargerSummary.classList.remove("d-none");
        };

        const loadSlots = () => {
            if (!slotGrid || !chargerSelect.value || !dateInput || !dateInput.value) {
                return;
            }
            fetch(`/api/bookings/slots?chargerId=${encodeURIComponent(chargerSelect.value)}&date=${encodeURIComponent(dateInput.value)}`)
                .then(r => r.json())
                .then(res => {
                    if (!res || !res.success || !res.data) return;
                    const allSlots = res.data.allSlots || [];
                    const booked = res.data.bookedSlots || [];
                    const currentSelected = slotHiddenInput ? slotHiddenInput.value : "";

                    slotGrid.innerHTML = "";
                    allSlots.forEach(slot => {
                        const col = document.createElement("div");
                        col.className = "col-6 col-sm-4 col-md-3";
                        const btn = document.createElement("button");
                        btn.type = "button";
                        btn.className = "slot-btn";
                        btn.textContent = slot;

                        if (booked.includes(slot)) {
                            btn.disabled = true;
                            btn.title = "Already booked";
                            if (currentSelected === slot && slotHiddenInput) {
                                slotHiddenInput.value = "";
                            }
                        } else {
                            if (currentSelected === slot) {
                                btn.classList.add("selected");
                            }
                            btn.addEventListener("click", function () {
                                slotGrid.querySelectorAll(".slot-btn").forEach(b => b.classList.remove("selected"));
                                btn.classList.add("selected");
                                if (slotHiddenInput) slotHiddenInput.value = slot;
                            });
                        }
                        col.appendChild(btn);
                        slotGrid.appendChild(col);
                    });
                })
                .catch(err => console.error("Failed to fetch slot availability:", err));
        };

        stationSelect.addEventListener("change", function () {
            const stId = stationSelect.value;
            chargerSelect.innerHTML = '<option value="">-- Loading chargers... --</option>';
            if (chargerSummary) chargerSummary.classList.add("d-none");
            if (!stId) {
                chargerSelect.innerHTML = '<option value="">-- Select a station first --</option>';
                return;
            }
            fetch(`/api/stations/${encodeURIComponent(stId)}/chargers`)
                .then(r => r.json())
                .then(res => {
                    chargerSelect.innerHTML = '<option value="">-- Choose a charger --</option>';
                    if (res && res.success && res.data) {
                        res.data.forEach(c => {
                            const opt = document.createElement("option");
                            opt.value = c.id;
                            opt.textContent = `${c.chargerName} (${c.chargerCode}) — ${c.chargerTypeLabel} • ${c.powerCapacityKw} kW • ₹${c.pricePerKwh}/kWh [${c.status}]`;
                            opt.setAttribute("data-type", c.chargerTypeLabel);
                            opt.setAttribute("data-kw", c.powerCapacityKw);
                            opt.setAttribute("data-price", c.pricePerKwh);
                            opt.setAttribute("data-connector", c.connectorType);
                            opt.setAttribute("data-status", c.status);
                            if (c.status === "MAINTENANCE") {
                                opt.disabled = true;
                            }
                            chargerSelect.appendChild(opt);
                        });
                    }
                    loadSlots();
                })
                .catch(() => {
                    chargerSelect.innerHTML = '<option value="">Error loading chargers</option>';
                });
        });

        chargerSelect.addEventListener("change", function () {
            updateChargerSummary();
            loadSlots();
        });

        if (dateInput) {
            dateInput.addEventListener("change", loadSlots);
        }

        // Bind existing slot buttons on initial server-rendered page
        if (slotGrid) {
            slotGrid.querySelectorAll(".slot-btn").forEach(btn => {
                if (!btn.disabled) {
                    btn.addEventListener("click", function () {
                        slotGrid.querySelectorAll(".slot-btn").forEach(b => b.classList.remove("selected"));
                        btn.classList.add("selected");
                        if (slotHiddenInput) slotHiddenInput.value = btn.getAttribute("data-slot") || btn.textContent.trim();
                    });
                }
            });
        }

        updateChargerSummary();
        if (chargerSelect.value && dateInput && dateInput.value) {
            loadSlots();
        }
    }
});
