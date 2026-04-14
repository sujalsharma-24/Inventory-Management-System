/**
 * IMS — Sales Form JavaScript
 * Handles dynamic product rows, totals, hidden inputs, and validation.
 */

const productPrices = {};
const productNames  = {};
const productStock  = {};
const addedProducts = new Set();

/* ── Bootstrap data from <select> options ── */
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('#productSelect option').forEach(function (opt) {
        if (opt.value) {
            productPrices[opt.value] = parseFloat(opt.dataset.price) || 0;
            productNames[opt.value]  = opt.textContent.trim();
            productStock[opt.value]  = parseInt(opt.dataset.stock) || 0;
        }
    });
});

/* ── Add a product row ── */
function addProduct() {
    const select    = document.getElementById('productSelect');
    const qtyInput  = document.getElementById('qtyInput');
    const productId = select.value;
    const qty       = parseInt(qtyInput.value);
    const stock     = productStock[productId] || 0;

    if (!productId) {
        showWarning('Please select a product.'); return;
    }
    if (isNaN(qty) || qty < 1) {
        showWarning('Quantity must be at least 1.'); return;
    }
    if (qty > stock) {
        showWarning('Insufficient stock. Available: ' + stock); return;
    }
    if (addedProducts.has(productId)) {
        showWarning('This product is already in the list. Adjust the quantity instead.'); return;
    }

    addedProducts.add(productId);

    const price    = productPrices[productId];
    const subtotal = (price * qty).toFixed(2);
    const name     = productNames[productId];

    const tbody = document.getElementById('saleItemsBody');
    const row   = document.createElement('tr');
    row.dataset.productId = productId;
    row.innerHTML =
        '<td>' + name + '</td>' +
        '<td>$' + price.toFixed(2) + '</td>' +
        '<td>' +
            '<input type="number" value="' + qty + '" min="1" max="' + stock + '" ' +
            'class="form-control qty-field" style="width:80px;" ' +
            'onchange="updateRow(this,\'' + productId + '\',' + price + ')" />' +
        '</td>' +
        '<td class="subtotal-cell text-warning-custom fw-medium">$' + subtotal + '</td>' +
        '<td>' +
            '<button type="button" class="btn btn-sm btn-danger" ' +
            'onclick="removeRow(this,\'' + productId + '\')">' +
            '<i class="bi bi-trash3"></i></button>' +
        '</td>';

    tbody.appendChild(row);

    // Hide empty-cart message, reset selects
    const emptyMsg = document.getElementById('emptyCartMsg');
    if (emptyMsg) emptyMsg.style.display = 'none';
    select.value  = '';
    qtyInput.value = 1;

    updateTotals();
    updateHiddenInputs();
}

/* ── Remove a product row ── */
function removeRow(btn, productId) {
    btn.closest('tr').remove();
    addedProducts.delete(productId);

    const tbody   = document.getElementById('saleItemsBody');
    const emptyMsg = document.getElementById('emptyCartMsg');
    if (emptyMsg && tbody.children.length === 0) {
        emptyMsg.style.display = 'flex';
    }

    updateTotals();
    updateHiddenInputs();
}

/* ── Update subtotal for a single row after qty change ── */
function updateRow(input, productId, price) {
    const qty      = parseInt(input.value) || 1;
    const maxStock = productStock[productId] || 9999;

    if (qty > maxStock) {
        input.value = maxStock;
        showWarning('Cannot exceed available stock (' + maxStock + ').');
    }

    const subtotal = (price * parseInt(input.value)).toFixed(2);
    input.closest('tr').querySelector('.subtotal-cell').textContent = '$' + subtotal;

    updateTotals();
    updateHiddenInputs();
}

/* ── Recompute order summary totals ── */
function updateTotals() {
    const rows  = document.querySelectorAll('#saleItemsBody tr');
    let   total = 0;

    rows.forEach(function (row) {
        const cell = row.querySelector('.subtotal-cell');
        if (cell) total += parseFloat(cell.textContent.replace('$', '')) || 0;
    });

    const countEl = document.getElementById('summaryItemCount');
    const totalEl = document.getElementById('summaryTotal');
    if (countEl) countEl.textContent = rows.length;
    if (totalEl) totalEl.textContent = '$' + total.toFixed(2);
}

/* ── Rebuild hidden form inputs before submission ── */
function updateHiddenInputs() {
    const container = document.getElementById('hiddenInputs');
    if (!container) return;
    container.innerHTML = '';

    let idx = 0;
    document.querySelectorAll('#saleItemsBody tr').forEach(function (row) {
        const pid = row.dataset.productId;
        const qty = row.querySelector('.qty-field').value;
        container.innerHTML +=
            '<input type="hidden" name="items[' + idx + '].productId" value="' + pid + '"/>' +
            '<input type="hidden" name="items[' + idx + '].quantity"  value="' + qty + '"/>';
        idx++;
    });
}

/* ── Pre-submit validation ── */
function validateSaleForm() {
    const tbody = document.getElementById('saleItemsBody');
    if (!tbody || tbody.children.length === 0) {
        showWarning('Please add at least one product before recording the sale.');
        return false;
    }
    return true;
}

/* ── Inline warning banner ── */
function showWarning(msg) {
    let box = document.getElementById('saleWarning');
    if (!box) {
        box = document.createElement('div');
        box.id        = 'saleWarning';
        box.className = 'alert alert-warning mt-2';
        box.style.cssText = 'font-size:13px;border-radius:8px;';

        const ref = document.querySelector('.add-product-row');
        if (ref) ref.parentNode.insertBefore(box, ref.nextSibling);
    }
    box.innerHTML  = '<i class="bi bi-exclamation-triangle me-2"></i>' + msg;
    box.style.display = 'block';
    clearTimeout(box._timer);
    box._timer = setTimeout(function () { box.style.display = 'none'; }, 3500);
}
