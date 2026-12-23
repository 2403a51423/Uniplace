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

    // 3. Confirm delete forms
    document.querySelectorAll('form[data-confirm]').forEach(form => {
        form.addEventListener('submit', e => {
            const msg = form.getAttribute('data-confirm') || 'Are you sure you want to proceed?';
            if (!window.confirm(msg)) {
                e.preventDefault();
            }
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
