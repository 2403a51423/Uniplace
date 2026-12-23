// ============================================================================
// Campus Placement Management Portal — Client-Side JavaScript
// ============================================================================

document.addEventListener('DOMContentLoaded', () => {
    // 1. Mobile sidebar toggle
    const sidebar = document.getElementById('dashboardSidebar');
    const toggleBtn = document.getElementById('sidebarToggleBtn');
    const backdrop = document.getElementById('sidebarBackdrop');

    if (sidebar && toggleBtn) {
        const closeSidebar = () => {
            sidebar.classList.remove('open');
            if (backdrop) backdrop.classList.remove('show');
        };
        toggleBtn.addEventListener('click', () => {
            sidebar.classList.toggle('open');
            if (backdrop) backdrop.classList.toggle('show');
        });
        if (backdrop) {
            backdrop.addEventListener('click', closeSidebar);
        }
    }

    // 2. Auto-dismiss flash alerts after 5 seconds
    document.querySelectorAll('.alert-auto-dismiss').forEach(alertEl => {
        setTimeout(() => {
            if (typeof bootstrap !== 'undefined' && bootstrap.Alert) {
                const bsAlert = bootstrap.Alert.getOrCreateInstance(alertEl);
                bsAlert.close();
            }
        }, 5500);
    });

    // 3. Confirmation dialog modal for destructive forms
    let pendingConfirmForm = null;
    const confirmModalEl = document.getElementById('confirmActionModal');
    const confirmMessageEl = document.getElementById('confirmActionMessage');
    const confirmBtnEl = document.getElementById('confirmActionBtn');
    const confirmModal = (confirmModalEl && typeof bootstrap !== 'undefined' && bootstrap.Modal)
        ? new bootstrap.Modal(confirmModalEl)
        : null;

    if (confirmBtnEl && confirmModal) {
        confirmBtnEl.addEventListener('click', () => {
            if (pendingConfirmForm) {
                const formToSubmit = pendingConfirmForm;
                pendingConfirmForm = null;
                formToSubmit.setAttribute('data-confirmed', 'true');
                confirmModal.hide();
                formToSubmit.submit();
            }
        });
    }

    document.querySelectorAll('form[data-confirm]').forEach(form => {
        form.addEventListener('submit', e => {
            if (form.getAttribute('data-confirmed') === 'true') return;
            const msg = form.getAttribute('data-confirm') || 'Are you sure you want to proceed?';
            if (confirmModal && confirmMessageEl) {
                e.preventDefault();
                pendingConfirmForm = form;
                confirmMessageEl.textContent = msg;
                confirmModal.show();
            } else if (!window.confirm(msg)) {
                e.preventDefault();
            }
        });
    });

    // 3b. Client-side sortable columns for all data tables
    document.querySelectorAll('table.table-portal').forEach(table => {
        const headers = table.querySelectorAll('thead th');
        headers.forEach((th, colIdx) => {
            const label = th.textContent.trim().toLowerCase();
            if (!label || label.includes('action') || label.includes('update') || label.includes('result') && label.includes('quick')) {
                return;
            }
            th.classList.add('sortable-col');
            th.title = 'Click to sort';
            th.addEventListener('click', () => {
                const tbody = table.querySelector('tbody');
                if (!tbody) return;
                const rows = Array.from(tbody.querySelectorAll('tr')).filter(r => r.children.length > 1);
                if (rows.length < 2) return;

                const asc = th.getAttribute('data-sort-dir') !== 'asc';
                headers.forEach(h => h.removeAttribute('data-sort-dir'));
                th.setAttribute('data-sort-dir', asc ? 'asc' : 'desc');

                rows.sort((a, b) => {
                    const aText = (a.children[colIdx]?.textContent || '').trim();
                    const bText = (b.children[colIdx]?.textContent || '').trim();
                    const aNum = parseFloat(aText.replace(/[^0-9.\-]/g, ''));
                    const bNum = parseFloat(bText.replace(/[^0-9.\-]/g, ''));
                    const bothNumeric = !isNaN(aNum) && !isNaN(bNum) && /^[0-9.\-+\s%LPA]+$/i.test(aText) && /^[0-9.\-+\s%LPA]+$/i.test(bText);
                    const cmp = bothNumeric ? (aNum - bNum) : aText.localeCompare(bText, undefined, { numeric: true, sensitivity: 'base' });
                    return asc ? cmp : -cmp;
                });

                rows.forEach(r => tbody.appendChild(r));
            });
        });
    });

    // 4. Render Chart.js analytics charts if canvas elements exist
    const hasCharts = document.getElementById('deptPlacementChart')
        || document.getElementById('appStatusChart')
        || document.getElementById('companySelectionChart');

    if (hasCharts && typeof Chart !== 'undefined') {
        fetch('/api/analytics/summary')
            .then(res => res.ok ? res.json() : null)
            .then(data => {
                if (!data) return;
                renderDepartmentChart(data.departmentStats || []);
                renderApplicationStatusChart(data.applicationStatusBreakdown || []);
                renderCompanySelectionChart(data.topCompanyPlacements || []);
            })
            .catch(err => console.warn('Analytics chart load skipped:', err));
    }

    // 5. Client-side table quick filter
    document.querySelectorAll('[data-table-search]').forEach(input => {
        const targetId = input.getAttribute('data-table-search');
        const table = document.getElementById(targetId);
        if (!table) return;
        input.addEventListener('input', () => {
            const q = input.value.toLowerCase().trim();
            table.querySelectorAll('tbody tr').forEach(row => {
                row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
            });
        });
    });

    // 6. Demo credential quick-fill on login pages
    document.querySelectorAll('[data-fill-user]').forEach(btn => {
        btn.addEventListener('click', () => {
            const userInput = document.getElementById('loginUsername');
            const passInput = document.getElementById('loginPassword');
            if (userInput && passInput) {
                userInput.value = btn.getAttribute('data-fill-user');
                passInput.value = btn.getAttribute('data-fill-pass');
            }
        });
    });
});

function renderDepartmentChart(stats) {
    const canvas = document.getElementById('deptPlacementChart');
    if (!canvas || stats.length === 0) return;

    new Chart(canvas, {
        type: 'bar',
        data: {
            labels: stats.map(s => s.code),
            datasets: [
                {
                    label: 'Total Students',
                    data: stats.map(s => s.total),
                    backgroundColor: 'rgba(15, 41, 66, 0.22)',
                    borderColor: '#0f2942',
                    borderWidth: 1,
                    borderRadius: 6
                },
                {
                    label: 'Placed Students',
                    data: stats.map(s => s.placed),
                    backgroundColor: '#1d4ed8',
                    borderRadius: 6
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { position: 'bottom' }
            },
            scales: {
                y: { beginAtZero: true, ticks: { precision: 0 } }
            }
        }
    });
}

function renderApplicationStatusChart(items) {
    const canvas = document.getElementById('appStatusChart');
    if (!canvas || items.length === 0) return;

    const palette = ['#2563eb', '#d97706', '#7c3aed', '#0ea5e9', '#059669', '#dc2626'];
    new Chart(canvas, {
        type: 'doughnut',
        data: {
            labels: items.map(i => i.label),
            datasets: [{
                data: items.map(i => i.value),
                backgroundColor: palette,
                borderWidth: 2,
                borderColor: '#ffffff'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: '64%',
            plugins: {
                legend: { position: 'bottom', labels: { boxWidth: 12, padding: 12 } }
            }
        }
    });
}

function renderCompanySelectionChart(companies) {
    const canvas = document.getElementById('companySelectionChart');
    if (!canvas) return;
    if (companies.length === 0) return;

    new Chart(canvas, {
        type: 'bar',
        data: {
            labels: companies.map(c => c.companyName),
            datasets: [{
                label: 'Students Selected',
                data: companies.map(c => c.selectedCount),
                backgroundColor: '#059669',
                borderRadius: 6
            }]
        },
        options: {
            indexAxis: 'y',
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false }
            },
            scales: {
                x: { beginAtZero: true, ticks: { precision: 0 } }
            }
        }
    });
}
