const API_BASE = '/api';
let stompClient = null;
let currentSection = 'dashboard';
let currentFireRiderId = null;
let currentFireRiderName = '';

document.addEventListener('DOMContentLoaded', function() {
    initWebSocket();
    loadDashboard();
    loadDistricts();
    
    setInterval(function() {
        if (currentSection === 'dashboard') {
            loadDashboard();
        }
    }, 3000);

    setInterval(function() {
        loadOrders();
        loadDistrictStatus();
        loadRecentAlerts();
    }, 5000);

    initHeatmap();
});

function initWebSocket() {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);

    stompClient.connect({}, function(frame) {
        console.log('WebSocket连接成功:', frame);

        stompClient.subscribe('/topic/orders', function(message) {
            const data = JSON.parse(message.body);
            if (data.type === 'NEW_ORDER') {
                showToast('新订单', '收到新订单: ' + data.data.orderNo, 'info');
            }
            if (currentSection === 'dashboard') {
                loadOrders();
            }
        });

        stompClient.subscribe('/topic/exceptions', function(message) {
            const data = JSON.parse(message.body);
            if (data.type === 'EXCEPTION') {
                showToast('异常告警', data.data.description, 'danger');
            }
        });
    }, function(error) {
        console.log('WebSocket连接失败:', error);
    });
}

function showSection(sectionId) {
    currentSection = sectionId;
    
    document.querySelectorAll('.section').forEach(function(section) {
        section.style.display = 'none';
    });

    document.getElementById(sectionId).style.display = 'block';

    document.querySelectorAll('.nav-link').forEach(function(link) {
        link.classList.remove('active');
    });
    event.target.classList.add('active');

    switch(sectionId) {
        case 'dashboard':
            loadDashboard();
            break;
        case 'orders':
            loadAllOrders();
            break;
        case 'riders':
            loadRiders();
            break;
        case 'heatmap':
            loadHeatmap();
            break;
        case 'exceptions':
            loadExceptions();
            break;
        case 'reports':
            loadReport();
            break;
    }
}

async function loadDashboard() {
    try {
        const response = await fetch(API_BASE + '/dashboard');
        const data = await response.json();

        document.getElementById('lastUpdateTime').textContent = '最后更新: ' + new Date().toLocaleTimeString();

        animateCounter('totalOrders', data.totalOrders);
        animateCounter('completedOrders', data.completedOrders);
        animateCounter('totalRiders', data.totalRiders);
        animateCounter('openExceptions', data.openExceptions);

        document.getElementById('pendingCount').textContent = data.pendingOrders;
        document.getElementById('deliveringCount').textContent = data.deliveringOrders;
        document.getElementById('availableRiders').textContent = data.availableRiders;
        document.getElementById('circuitRiders').textContent = data.circuitBreakerRiders;

        const total = data.totalOrders || 1;
        document.getElementById('pendingProgress').style.width = (data.pendingOrders / total * 100) + '%';
        document.getElementById('deliveringProgress').style.width = (data.deliveringOrders / total * 100) + '%';
        
        const totalRiders = data.totalRiders || 1;
        document.getElementById('availableProgress').style.width = (data.availableRiders / totalRiders * 100) + '%';
        document.getElementById('circuitProgress').style.width = (data.circuitBreakerRiders / totalRiders * 100) + '%';

    } catch (error) {
        console.error('加载仪表盘失败:', error);
    }
}

function animateCounter(elementId, value) {
    const element = document.getElementById(elementId);
    const current = parseInt(element.textContent) || 0;
    const target = parseInt(value) || 0;
    
    if (current !== target) {
        element.textContent = target;
        element.classList.add('fade-in');
        setTimeout(() => element.classList.remove('fade-in'), 500);
    }
}

async function loadOrders() {
    const filter = document.getElementById('orderFilter')?.value || '';
    let url = API_BASE + '/orders';
    if (filter) {
        url += '?status=' + filter;
    }

    try {
        const response = await fetch(url);
        const orders = await response.json();
        
        const tbody = document.getElementById('ordersTableBody');
        if (tbody) {
            tbody.innerHTML = orders.slice(0, 10).map(order => `
                <tr>
                    <td><code class="text-primary">${order.orderNo}</code></td>
                    <td>${order.businessDistrictName || '-'}</td>
                    <td>¥${order.orderAmount?.toFixed(2) || '0.00'}</td>
                    <td>${order.riderName || '-'}</td>
                    <td>${getStatusBadge(order.status)}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-secondary" onclick="viewOrderDetail(${order.id})">
                            <i class="bi bi-eye"></i>
                        </button>
                    </td>
                </tr>
            `).join('');
        }
    } catch (error) {
        console.error('加载订单失败:', error);
    }
}

async function loadAllOrders() {
    try {
        const [allResponse, pendingResponse, activeResponse] = await Promise.all([
            fetch(API_BASE + '/orders'),
            fetch(API_BASE + '/orders?status=PENDING'),
            fetch(API_BASE + '/orders')
        ]);

        const allOrders = await allResponse.json();
        const pendingOrders = await pendingResponse.json();
        const allOrdersData = await activeResponse.json();

        document.getElementById('orderPendingStat').textContent = 
            allOrders.filter(o => o.status === 'PENDING').length;
        document.getElementById('orderAssignedStat').textContent = 
            allOrders.filter(o => o.status === 'ASSIGNED' || o.status === 'ACCEPTED').length;
        document.getElementById('orderDeliveringStat').textContent = 
            allOrders.filter(o => o.status === 'PICKING_UP' || o.status === 'DELIVERING').length;
        document.getElementById('orderDeliveredStat').textContent = 
            allOrders.filter(o => o.status === 'DELIVERED').length;

        const allTable = document.getElementById('allOrdersTable');
        if (allTable) {
            allTable.innerHTML = allOrders.slice(0, 20).map(order => `
                <tr>
                    <td><code class="text-primary">${order.orderNo}</code></td>
                    <td>${order.restaurantName || '-'}</td>
                    <td>${order.customerName || '-'}</td>
                    <td>${order.businessDistrictName || '-'}</td>
                    <td>${order.riderName || '-'}</td>
                    <td>¥${order.orderAmount?.toFixed(2) || '0.00'}</td>
                    <td>${getStatusBadge(order.status)}</td>
                    <td>${formatTime(order.createTime)}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-secondary" onclick="viewOrderDetail(${order.id})">
                            <i class="bi bi-eye"></i>
                        </button>
                    </td>
                </tr>
            `).join('');
        }

        const pendingTable = document.getElementById('pendingOrdersTable');
        if (pendingTable) {
            pendingTable.innerHTML = pendingOrders.slice(0, 20).map(order => `
                <tr>
                    <td><code class="text-primary">${order.orderNo}</code></td>
                    <td>${order.restaurantName || '-'}</td>
                    <td>${order.customerName || '-'}</td>
                    <td>${order.businessDistrictName || '-'}</td>
                    <td>¥${order.orderAmount?.toFixed(2) || '0.00'}</td>
                    <td>${getStatusBadge(order.status)}</td>
                    <td>${formatTime(order.createTime)}</td>
                    <td>
                        <button class="btn btn-sm btn-primary" onclick="viewOrderDetail(${order.id})">
                            处理
                        </button>
                    </td>
                </tr>
            `).join('');
        }

        const activeTable = document.getElementById('activeOrdersTable');
        if (activeTable) {
            const activeOrders = allOrdersData.filter(o => 
                o.status === 'ASSIGNED' || o.status === 'ACCEPTED' || 
                o.status === 'PICKING_UP' || o.status === 'DELIVERING');
            activeTable.innerHTML = activeOrders.slice(0, 20).map(order => `
                <tr>
                    <td><code class="text-primary">${order.orderNo}</code></td>
                    <td>${order.restaurantName || '-'}</td>
                    <td>${order.customerName || '-'}</td>
                    <td>${order.riderName || '-'}</td>
                    <td>${getStatusBadge(order.status)}</td>
                    <td>${order.estimatedDeliveryTime || '-'}分钟</td>
                    <td>
                        <button class="btn btn-sm btn-outline-secondary" onclick="viewOrderDetail(${order.id})">
                            <i class="bi bi-eye"></i>
                        </button>
                    </td>
                </tr>
            `).join('');
        }

    } catch (error) {
        console.error('加载所有订单失败:', error);
    }
}

async function loadRiders() {
    const districtFilter = document.getElementById('riderDistrictFilter')?.value || '';
    let url = API_BASE + '/riders';
    if (districtFilter) {
        url += '?districtId=' + districtFilter;
    }

    try {
        const response = await fetch(url);
        const riders = await response.json();

        const allCount = riders.length;
        const availableCount = riders.filter(r => r.status === 'AVAILABLE' && !r.isCircuitBreakerOpen).length;
        const busyCount = riders.filter(r => r.status === 'BUSY').length;
        const circuitCount = riders.filter(r => r.isCircuitBreakerOpen).length;

        const allRidersCountEl = document.getElementById('allRidersCount');
        const availableRidersCountEl = document.getElementById('availableRidersCount');
        const busyRidersCountEl = document.getElementById('busyRidersCount');
        const circuitRidersCountEl = document.getElementById('circuitRidersCount');
        
        if (allRidersCountEl) allRidersCountEl.textContent = allCount;
        if (availableRidersCountEl) availableRidersCountEl.textContent = availableCount;
        if (busyRidersCountEl) busyRidersCountEl.textContent = busyCount;
        if (circuitRidersCountEl) circuitRidersCountEl.textContent = circuitCount;

        const grid = document.getElementById('ridersGrid');
        if (grid) {
            grid.innerHTML = riders.map(rider => `
                <div class="col-xl-3 col-md-6">
                    <div class="card p-4">
                        <div class="d-flex align-items-center mb-3">
                            <div class="rider-avatar ${getRiderAvatarClass(rider)} me-3">
                                ${rider.name?.charAt(0) || '?'}
                            </div>
                            <div>
                                <h6 class="mb-0">${rider.name}</h6>
                                <small class="text-muted">${rider.riderNo}</small>
                            </div>
                        </div>
                        <div class="row text-center mb-3">
                            <div class="col-4">
                                <div class="stat-value" style="font-size: 1.25rem;">${rider.currentOrderCount || 0}</div>
                                <div class="stat-label">当前订单</div>
                            </div>
                            <div class="col-4">
                                <div class="stat-value" style="font-size: 1.25rem;">${rider.maxOrderCapacity || 0}</div>
                                <div class="stat-label">最大容量</div>
                            </div>
                            <div class="col-4">
                                <div class="stat-value" style="font-size: 1.25rem;">${rider.onTimeRate?.toFixed(1) || '-'}%</div>
                                <div class="stat-label">准时率</div>
                            </div>
                        </div>
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="${getRiderStatusClass(rider)}">${getStatusText(rider)}</span>
                            <div class="btn-group btn-group-sm">
                                <button class="btn btn-sm btn-outline-secondary" onclick="viewRiderDetail(${rider.id})">
                                    <i class="bi bi-eye"></i>
                                </button>
                                <button class="btn btn-sm btn-warning" onclick="toggleRiderOffline(${rider.id}, '${rider.status}')">
                                    <i class="bi bi-power"></i>
                                </button>
                                <button class="btn btn-sm btn-danger" onclick="openFireRiderModal(${rider.id}, '${rider.name}')">
                                    <i class="bi bi-trash"></i>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            `).join('');
        }
    } catch (error) {
        console.error('加载骑手失败:', error);
    }
}

async function loadDistrictStatus() {
    try {
        const response = await fetch(API_BASE + '/districts');
        const districts = await response.json();

        const container = document.getElementById('districtStatus');
        if (container) {
            container.innerHTML = districts.map(district => `
                <div class="district-card mb-3 ${district.isSurge ? 'surge' : ''}">
                    <div class="d-flex justify-content-between align-items-center">
                        <div>
                            <h6 class="mb-0">
                                ${district.name}
                                ${district.isSurge ? '<span class="badge badge-surge">爆单</span>' : ''}
                            </h6>
                            <small class="text-muted">
                                待处理: ${district.ordersPending || 0} | 
                                运力: ${district.availableRiders || 0}/${district.totalRiders || 0}
                            </small>
                        </div>
                        <div class="text-end">
                            <div class="progress" style="width: 80px; height: 6px;">
                                <div class="progress-bar ${district.isSurge ? 'progress-bar-danger' : 'progress-bar-success'}" 
                                     style="width: ${Math.min(100, (district.ordersPending || 0) * 10)}%"></div>
                            </div>
                            <small class="text-muted">${district.orderIntensity?.toFixed(1) || 0}</small>
                        </div>
                    </div>
                </div>
            `).join('');
        }
    } catch (error) {
        console.error('加载商圈状态失败:', error);
    }
}

async function loadRecentAlerts() {
    try {
        const response = await fetch(API_BASE + '/exceptions?minutes=10');
        const exceptions = await response.json();

        const container = document.getElementById('recentAlerts');
        if (container) {
            if (exceptions.length === 0) {
                container.innerHTML = '<p class="text-muted text-center mb-0">暂无告警</p>';
            } else {
                container.innerHTML = exceptions.slice(0, 5).map(ex => `
                    <div class="alert alert-${getAlertType(ex.severity)} mb-2 py-2 px-3">
                        <div class="d-flex justify-content-between align-items-center">
                            <div>
                                <i class="bi bi-exclamation-triangle me-1"></i>
                                <small>${ex.description}</small>
                            </div>
                            <small class="text-muted">${formatTime(ex.eventTime)}</small>
                        </div>
                    </div>
                `).join('');
            }
        }
    } catch (error) {
        console.error('加载告警失败:', error);
    }
}

async function loadExceptions() {
    try {
        const response = await fetch(API_BASE + '/exceptions?minutes=60');
        const exceptions = await response.json();

        const container = document.getElementById('exceptionsList');
        if (container) {
            container.innerHTML = exceptions.map(ex => `
                <div class="card mb-3">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <h6 class="mb-1">
                                    <i class="bi ${getExceptionIcon(ex.type)} text-${getSeverityColor(ex.severity)} me-2"></i>
                                    ${getExceptionTypeText(ex.type)}
                                </h6>
                                <p class="text-muted small mb-0">${ex.description}</p>
                                <small class="text-muted">
                                    ${ex.orderNo ? '订单: ' + ex.orderNo + ' | ' : ''}
                                    ${ex.riderName ? '骑手: ' + ex.riderName + ' | ' : ''}
                                    ${formatTime(ex.eventTime)}
                                </small>
                            </div>
                            <div class="d-flex align-items-center">
                                <span class="badge ${getSeverityBadge(ex.severity)} me-2">
                                    ${getSeverityText(ex.severity)}
                                </span>
                                ${ex.status === 'OPEN' ? `
                                    <button class="btn btn-sm btn-success" onclick="resolveException(${ex.id})">
                                        <i class="bi bi-check-lg"></i>
                                    </button>
                                ` : '<span class="badge bg-success">已解决</span>'}
                            </div>
                        </div>
                    </div>
                </div>
            `).join('');
        }

        updateExceptionStats(exceptions);
    } catch (error) {
        console.error('加载异常失败:', error);
    }
}

function updateExceptionStats(exceptions) {
    document.getElementById('timeoutExceptions').textContent = 
        exceptions.filter(e => e.type === 'ORDER_TIMEOUT').length;
    document.getElementById('surgeExceptions').textContent = 
        exceptions.filter(e => e.type === 'DISTRICT_SURGE').length;
    document.getElementById('circuitExceptions').textContent = 
        exceptions.filter(e => e.type === 'RIDER_CIRCUIT_BREAKER').length;
    document.getElementById('reassignExceptions').textContent = 
        exceptions.filter(e => e.type === 'ORDER_REASSIGN_NEEDED').length;
}

async function loadReport() {
    try {
        const response = await fetch(API_BASE + '/report');
        const report = await response.json();

        document.getElementById('avgDeliveryTime').textContent = report.averageDeliveryTimeMinutes || '-';
        document.getElementById('onTimeRate').textContent = report.onTimeRate || '-';
        document.getElementById('totalDeliveredReport').textContent = report.totalDeliveredOrders || 0;

        const table = document.getElementById('districtReportTable');
        if (table && report.districtPerformance) {
            table.innerHTML = report.districtPerformance.map(dp => `
                <tr>
                    <td>
                        <div class="d-flex align-items-center">
                            ${dp.isSurge ? '<span class="badge badge-surge me-2">爆单</span>' : ''}
                            ${dp.districtName}
                        </div>
                    </td>
                    <td>${dp.totalOrders || 0}</td>
                    <td>${dp.completedOrders || 0}</td>
                    <td>${dp.isSurge ? '<span class="text-danger">是</span>' : '<span class="text-success">否</span>'}</td>
                    <td>${dp.onTimeRate}</td>
                </tr>
            `).join('');
        }
    } catch (error) {
        console.error('加载报表失败:', error);
    }
}

function initHeatmap() {
    const grid = document.getElementById('heatmapGrid');
    if (grid) {
        let html = '';
        for (let i = 0; i < 100; i++) {
            html += `<div class="map-cell intensity-${Math.floor(Math.random() * 5)}" data-index="${i}"></div>`;
        }
        grid.innerHTML = html;
    }
}

async function loadHeatmap() {
    try {
        const response = await fetch(API_BASE + '/heatmap');
        const data = await response.json();

        const grid = document.getElementById('heatmapGrid');
        if (grid && data.districts) {
            const cells = grid.querySelectorAll('.map-cell');
            cells.forEach((cell, index) => {
                const row = Math.floor(index / 10);
                const col = index % 10;
                
                let intensity = 0;
                data.districts.forEach(district => {
                    const districtCol = Math.floor((district.centerLng || 116.4) % 1 * 10);
                    const districtRow = Math.floor((district.centerLat || 39.9) % 1 * 10);
                    
                    const distance = Math.abs(row - districtRow) + Math.abs(col - districtCol);
                    if (distance < 3) {
                        const orderIntensity = district.orderIntensity || 0;
                        const pendingRatio = (district.ordersPending || 0) / Math.max(1, district.totalRiders || 1);
                        intensity = Math.min(4, Math.floor(orderIntensity / 20 + pendingRatio));
                    }
                });
                
                cell.className = `map-cell intensity-${intensity}`;
            });
        }

        loadDistrictRanking(data.districts);
    } catch (error) {
        console.error('加载热力图失败:', error);
    }
}

function loadDistrictRanking(districts) {
    const container = document.getElementById('districtRanking');
    if (container && districts) {
        const sorted = [...districts].sort((a, b) => 
            (b.orderIntensity || 0) - (a.orderIntensity || 0));
        
        container.innerHTML = sorted.slice(0, 5).map((district, index) => `
            <div class="d-flex justify-content-between align-items-center mb-3 pb-3 border-bottom" style="border-color: rgba(102, 126, 234, 0.15) !important;">
                <div class="d-flex align-items-center">
                    <span class="badge bg-primary me-2">${index + 1}</span>
                    <div>
                        <h6 class="mb-0">${district.name}</h6>
                        <small class="text-muted">待处理: ${district.ordersPending || 0}</small>
                    </div>
                </div>
                <div class="text-end">
                    <div class="text-${district.isSurge ? 'danger' : 'primary'}">
                        ${district.orderIntensity?.toFixed(1) || 0}
                    </div>
                    <small class="text-muted">订单强度</small>
                </div>
            </div>
        `).join('');
    }
}

async function loadDistricts() {
    try {
        const response = await fetch(API_BASE + '/districts');
        const districts = await response.json();

        const riderFilter = document.getElementById('riderDistrictFilter');
        const riderDistrictSelect = document.getElementById('riderDistrict');
        if (riderFilter) {
            riderFilter.innerHTML = '<option value="">全部商圈</option>' +
                districts.map(d => `<option value="${d.id}">${d.name}</option>`).join('');
        }
        if (riderDistrictSelect) {
            riderDistrictSelect.innerHTML = districts.map(d => `<option value="${d.id}">${d.name}</option>`).join('');
        }
    } catch (error) {
        console.error('加载商圈失败:', error);
    }
}

async function toggleSimulation() {
    try {
        const response = await fetch(API_BASE + '/simulation/toggle', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        const data = await response.json();
        showToast('切换成功', data.message, 'success');
    } catch (error) {
        console.error('切换模拟状态失败:', error);
        showToast('操作失败', '无法切换模拟状态', 'danger');
    }
}

async function generateManualOrders() {
    const countSelect = document.getElementById('manualOrderCount');
    const count = countSelect ? parseInt(countSelect.value) : 1;
    
    try {
        const response = await fetch(API_BASE + '/simulation/generate?count=' + count, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        const data = await response.json();
        showToast('生成成功', data.message, 'success');
        loadOrders();
        loadDashboard();
    } catch (error) {
        console.error('生成订单失败:', error);
        showToast('操作失败', '无法生成订单', 'danger');
    }
}

async function resolveException(id) {
    try {
        const response = await fetch(API_BASE + '/exceptions/' + id + '/resolve', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        showToast('解决成功', '异常事件已标记为已解决', 'success');
        loadExceptions();
    } catch (error) {
        console.error('解决异常失败:', error);
        showToast('操作失败', '无法解决异常事件', 'danger');
    }
}

function getStatusBadge(status) {
    const badgeClasses = {
        'PENDING': 'badge-pending',
        'ASSIGNED': 'badge-assigned',
        'ACCEPTED': 'badge-assigned',
        'PICKING_UP': 'badge-delivering',
        'DELIVERING': 'badge-delivering',
        'DELIVERED': 'badge-delivered',
        'TIMEOUT': 'badge-timeout',
        'CANCELLED': 'badge-timeout',
        'REASSIGNING': 'badge-warning'
    };
    const statusTexts = {
        'PENDING': '待派单',
        'ASSIGNED': '已派单',
        'ACCEPTED': '已接单',
        'PICKING_UP': '取餐中',
        'DELIVERING': '配送中',
        'DELIVERED': '已完成',
        'TIMEOUT': '已超时',
        'CANCELLED': '已取消',
        'REASSIGNING': '重新派单中'
    };
    return `<span class="badge ${badgeClasses[status] || 'badge-secondary'}">${statusTexts[status] || status}</span>`;
}

function getRiderAvatarClass(rider) {
    if (rider.isCircuitBreakerOpen) return 'circuit';
    if (rider.status === 'AVAILABLE') return 'available';
    if (rider.status === 'BUSY') return 'busy';
    return '';
}

function getRiderStatusClass(rider) {
    if (rider.isCircuitBreakerOpen) return 'text-danger';
    if (rider.status === 'AVAILABLE') return 'text-success';
    if (rider.status === 'BUSY') return 'text-warning';
    return 'text-muted';
}

function getStatusText(rider) {
    if (rider.isCircuitBreakerOpen) return '熔断中';
    const statusTexts = {
        'OFFLINE': '离线',
        'AVAILABLE': '空闲',
        'BUSY': '忙碌',
        'RESTRICTED': '受限',
        'CIRCUIT_BREAKER': '熔断中'
    };
    return statusTexts[rider.status] || rider.status;
}

function getAlertType(severity) {
    const types = {
        'LOW': 'info',
        'MEDIUM': 'warning',
        'HIGH': 'warning',
        'CRITICAL': 'danger'
    };
    return types[severity] || 'info';
}

function getSeverityColor(severity) {
    const colors = {
        'LOW': 'info',
        'MEDIUM': 'warning',
        'HIGH': 'warning',
        'CRITICAL': 'danger'
    };
    return colors[severity] || 'secondary';
}

function getSeverityBadge(severity) {
    const badges = {
        'LOW': 'bg-info',
        'MEDIUM': 'bg-warning',
        'HIGH': 'bg-warning',
        'CRITICAL': 'bg-danger'
    };
    return badges[severity] || 'bg-secondary';
}

function getSeverityText(severity) {
    const texts = {
        'LOW': '低',
        'MEDIUM': '中',
        'HIGH': '高',
        'CRITICAL': '严重'
    };
    return texts[severity] || severity;
}

function getExceptionIcon(type) {
    const icons = {
        'ORDER_TIMEOUT': 'bi-clock-history',
        'DISTRICT_SURGE': 'bi-fire',
        'RIDER_UNDERPERFORM': 'bi-person-x',
        'CAPACITY_SHORTAGE': 'bi-exclamation-triangle',
        'ORDER_REASSIGN_NEEDED': 'bi-arrow-repeat',
        'RIDER_CIRCUIT_BREAKER': 'bi-plug',
        'DISTRICT_FALLBACK': 'bi-shield-exclamation'
    };
    return icons[type] || 'bi-exclamation-circle';
}

function getExceptionTypeText(type) {
    const texts = {
        'ORDER_TIMEOUT': '订单超时',
        'DISTRICT_SURGE': '商圈爆单',
        'RIDER_UNDERPERFORM': '骑手表现异常',
        'CAPACITY_SHORTAGE': '运力不足',
        'ORDER_REASSIGN_NEEDED': '订单需要重新分配',
        'RIDER_CIRCUIT_BREAKER': '骑手熔断',
        'DISTRICT_FALLBACK': '商圈降级'
    };
    return texts[type] || type;
}

function formatTime(time) {
    if (!time) return '-';
    const date = new Date(time);
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
}

function showToast(title, message, type = 'info') {
    const container = document.getElementById('toastContainer');
    const toastId = 'toast_' + Date.now();
    
    const bgClass = {
        'success': 'bg-success',
        'danger': 'bg-danger',
        'warning': 'bg-warning',
        'info': 'bg-info'
    }[type] || 'bg-info';

    const toastHtml = `
        <div id="${toastId}" class="toast" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="toast-header">
                <span class="badge ${bgClass} me-2">${title}</span>
                <button type="button" class="btn-close ms-auto" data-bs-dismiss="toast"></button>
            </div>
            <div class="toast-body">
                ${message}
            </div>
        </div>
    `;
    
    container.insertAdjacentHTML('beforeend', toastHtml);
    
    const toast = new bootstrap.Toast(document.getElementById(toastId));
    toast.show();
    
    setTimeout(() => {
        const element = document.getElementById(toastId);
        if (element) element.remove();
    }, 5000);
}

function viewOrderDetail(id) {
    showToast('查看订单', '订单详情功能开发中', 'info');
}

function viewRiderDetail(id) {
    showToast('查看骑手', '骑手详情功能开发中', 'info');
}

function openAddRiderModal() {
    document.getElementById('riderModalTitle').textContent = '招募骑手';
    document.getElementById('riderForm').reset();
    const modal = new bootstrap.Modal(document.getElementById('riderModal'));
    modal.show();
}

function openFireRiderModal(riderId, riderName) {
    currentFireRiderId = riderId;
    currentFireRiderName = riderName;
    document.getElementById('fireRiderName').textContent = riderName;
    const modal = new bootstrap.Modal(document.getElementById('fireRiderModal'));
    modal.show();
}

async function confirmFireRider() {
    if (!currentFireRiderId) return;
    
    try {
        const response = await fetch(API_BASE + '/riders/' + currentFireRiderId, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        
        if (response.ok) {
            showToast('裁员成功', '骑手 ' + currentFireRiderName + ' 已裁退', 'success');
            bootstrap.Modal.getInstance(document.getElementById('fireRiderModal')).hide();
            loadRiders();
            loadDashboard();
        } else {
            const data = await response.json();
            showToast('操作失败', data.message || '无法裁退骑手', 'danger');
        }
    } catch (error) {
        console.error('裁退骑手失败:', error);
        showToast('操作失败', '网络错误', 'danger');
    }
}

async function submitRiderForm() {
    const name = document.getElementById('riderName').value;
    const phone = document.getElementById('riderPhone').value;
    const districtId = document.getElementById('riderDistrict').value;
    const maxCapacity = document.getElementById('riderCapacity').value;
    const initialScore = document.getElementById('riderScore').value;
    const statusStr = document.getElementById('riderStatus').value;
    
    if (!name || !districtId) {
        showToast('填写错误', '请填写必填项', 'warning');
        return;
    }
    
    let url = API_BASE + '/riders?name=' + encodeURIComponent(name) + 
                '&districtId=' + districtId;
    
    if (phone) url += '&phone=' + encodeURIComponent(phone);
    if (maxCapacity) url += '&maxCapacity=' + maxCapacity;
    if (initialScore) url += '&initialScore=' + initialScore;
    if (statusStr) url += '&statusStr=' + statusStr;
    
    try {
        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        
        const data = await response.json();
        
        if (data.success) {
            showToast('招募成功', '骑手 ' + name + ' 已成功招募', 'success');
            bootstrap.Modal.getInstance(document.getElementById('riderModal')).hide();
            loadRiders();
            loadDashboard();
        } else {
            showToast('招募失败', data.message, 'danger');
        }
    } catch (error) {
        console.error('招募骑手失败:', error);
        showToast('操作失败', '网络错误', 'danger');
    }
}

async function toggleRiderOffline(riderId, currentStatus) {
    let newStatus;
    if (currentStatus === 'OFFLINE') {
        newStatus = 'AVAILABLE';
    } else if (currentStatus === 'AVAILABLE') {
        newStatus = 'OFFLINE';
    } else {
        showToast('无法切换', '忙碌中的骑手无法切换状态', 'warning');
        return;
    }
    
    try {
        const response = await fetch(API_BASE + '/riders/' + riderId + '/status?statusStr=' + newStatus, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        
        const data = await response.json();
        
        if (data.success) {
            showToast('状态更新成功', '骑手状态已' + (newStatus === 'OFFLINE' ? '离线' : '上线'), 'success');
            loadRiders();
            loadDashboard();
        } else {
            showToast('操作失败', data.message, 'danger');
        }
    } catch (error) {
        console.error('切换骑手状态失败:', error);
        showToast('操作失败', '网络错误', 'danger');
    }
}
