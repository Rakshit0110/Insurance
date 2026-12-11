/* LIPAS - Minimal Vanilla JS Helpers (2004-style branch application) */

function confirmAction(message) {
    return window.confirm(message || "Confirm this transaction?");
}

function toggleChequeFields(modeSelect) {
    var val = modeSelect.value;
    var row = document.getElementById("instrumentRow");
    if (row) {
        row.style.display = (val === "CHEQUE" || val === "DEMAND_DRAFT") ? "" : "none";
    }
}

function printCurrentPage() {
    window.print();
}

function validateRequired(formObj, fieldNames) {
    for (var i = 0; i < fieldNames.length; i++) {
        var el = formObj.elements[fieldNames[i]];
        if (el && (!el.value || el.value.replace(/^\s+|\s+$/g, "") === "")) {
            alert("Please enter required field: " + fieldNames[i]);
            el.focus();
            return false;
        }
    }
    return true;
}
