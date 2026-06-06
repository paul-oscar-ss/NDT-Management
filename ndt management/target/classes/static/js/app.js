document.addEventListener("DOMContentLoaded", function () {
    
    // 1. DYNAMIC CASCADING DROPDOWNS BINDINGS
    const componentSelect = document.getElementById("componentName");
    if (componentSelect) {
        componentSelect.addEventListener("change", function () {
            const selectedComponent = this.value;
            updateCascadingDropdowns(selectedComponent);
        });

        // Trigger on load if edit form
        if (componentSelect.value) {
            updateCascadingDropdowns(componentSelect.value, true);
        }
    }

    function updateCascadingDropdowns(component, keepSelection = false) {
        const itemSelect = document.getElementById("stageOfInspection"); // Stage selector
        const specDetailsSelect = document.getElementById("specificItemDetails"); // Item Name selector or generic details

        if (!component) return;

        // Fetch Items
        fetch(`/api/dropdowns/items?component=${encodeURIComponent(component)}`)
            .then(res => res.json())
            .then(data => {
                const selectElement = document.getElementById("itemNameSelect");
                if (selectElement) {
                    const originalVal = selectElement.value;
                    selectElement.innerHTML = '<option value="">Select Item Name...</option>';
                    data.forEach(opt => {
                        const optElem = document.createElement("option");
                        optElem.value = opt.value;
                        optElem.textContent = opt.value;
                        selectElement.appendChild(optElem);
                    });
                    if (keepSelection && originalVal) {
                        selectElement.value = originalVal;
                    }
                }
            });

        // Fetch Stages
        fetch(`/api/dropdowns/stages?component=${encodeURIComponent(component)}`)
            .then(res => res.json())
            .then(data => {
                const selectElement = document.getElementById("inspectionStageSelect");
                if (selectElement) {
                    const originalVal = selectElement.value;
                    selectElement.innerHTML = '<option value="">Select Inspection Stage...</option>';
                    data.forEach(opt => {
                        const optElem = document.createElement("option");
                        optElem.value = opt.value;
                        optElem.textContent = opt.value;
                        selectElement.appendChild(optElem);
                    });
                    if (keepSelection && originalVal) {
                        selectElement.value = originalVal;
                    }
                }
            });
    }

    // 2. DYNAMIC TABLE LINE EXPANSION (ANNEXURE DEFECTS)
    const addRowBtn = document.getElementById("addDefectRowBtn");
    const defectsBody = document.getElementById("defectsTableBody");
    if (addRowBtn && defectsBody) {
        addRowBtn.addEventListener("click", function () {
            const index = defectsBody.rows.length;
            const newRow = defectsBody.insertRow();
            newRow.innerHTML = `
                <td>
                    <input type="text" name="panelId" class="form-control" placeholder="Panel ID" required />
                </td>
                <td>
                    <input type="number" name="numDefects" class="form-control" placeholder="Defects Count" min="0" required />
                </td>
                <td>
                    <input type="number" name="areaPerPanel" class="form-control area-panel" placeholder="Area (mm²)" step="0.01" min="0.01" required />
                </td>
                <td>
                    <input type="number" name="defectArea" class="form-control area-defect" placeholder="Defect Area (mm²)" step="0.01" min="0.00" required />
                </td>
                <td>
                    <span class="badge bg-secondary pct-area">0.00 %</span>
                </td>
                <td>
                    <button type="button" class="btn btn-outline-danger btn-sm remove-row-btn"><i class="bi bi-trash"></i> Remove</button>
                </td>
            `;
            attachRowCalculationListeners(newRow);
        });

        // Delegate row deletion
        defectsBody.addEventListener("click", function (e) {
            if (e.target && (e.target.classList.contains("remove-row-btn") || e.target.closest(".remove-row-btn"))) {
                const row = e.target.closest("tr");
                row.remove();
            }
        });

        // Attach listeners to pre-existing rows
        Array.from(defectsBody.rows).forEach(row => attachRowCalculationListeners(row));
    }

    function attachRowCalculationListeners(row) {
        const areaPanelInput = row.querySelector(".area-panel");
        const areaDefectInput = row.querySelector(".area-defect");
        const pctSpan = row.querySelector(".pct-area");

        if (areaPanelInput && areaDefectInput && pctSpan) {
            const calculatePct = () => {
                const panelArea = parseFloat(areaPanelInput.value) || 0;
                const defectArea = parseFloat(areaDefectInput.value) || 0;
                if (panelArea > 0) {
                    const pct = (defectArea / panelArea) * 100;
                    pctSpan.textContent = pct.toFixed(2) + " %";
                    if (pct > 5) {
                        pctSpan.className = "badge bg-danger pct-area"; // Highlight heavy defects
                    } else if (pct > 0) {
                        pctSpan.className = "badge bg-warning pct-area";
                    } else {
                        pctSpan.className = "badge bg-success pct-area";
                    }
                } else {
                    pctSpan.textContent = "0.00 %";
                    pctSpan.className = "badge bg-secondary pct-area";
                }
            };

            areaPanelInput.addEventListener("input", calculatePct);
            areaDefectInput.addEventListener("input", calculatePct);
        }
    }
});
