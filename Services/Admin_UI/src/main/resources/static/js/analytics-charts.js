// src/main/resources/static/js/analytics-charts.js
class AnalyticsCharts {
    constructor() {
        this.charts = new Map();
        this.colorPalette = {
            primary: '#4e73df',
            success: '#1cc88a',
            info: '#36b9cc',
            warning: '#f6c23e',
            danger: '#e74a3b',
            secondary: '#858796',
            light: '#f8f9fc',
            dark: '#5a5c69'
        };

        this.init();
    }

    init() {
        this.loadChartJS().then(() => {
            this.renderAllCharts();
            this.setupChartResizeListener();
        });
    }

    async loadChartJS() {
        if (typeof Chart === 'undefined') {
            await this.loadScript('https://cdn.jsdelivr.net/npm/chart.js');
        }
        return Chart;
    }

    loadScript(src) {
        return new Promise((resolve, reject) => {
            const script = document.createElement('script');
            script.src = src;
            script.onload = resolve;
            script.onerror = reject;
            document.head.appendChild(script);
        });
    }

    setupChartResizeListener() {
        let resizeTimer;
        window.addEventListener('resize', () => {
            clearTimeout(resizeTimer);
            resizeTimer = setTimeout(() => {
                this.charts.forEach(chart => {
                    if (chart && typeof chart.resize === 'function') {
                        chart.resize();
                    }
                });
            }, 250);
        });
    }

    renderAllCharts() {
        // Find and render all chart containers
        document.querySelectorAll('[data-chart]').forEach(container => {
            const chartType = container.dataset.chart;
            this.renderChart(container, chartType);
        });
    }

    async renderChart(container, chartType) {
        const chartId = container.id || `chart-${Date.now()}`;
        container.id = chartId;

        try {
            // Load data based on chart type
            const data = await this.loadChartData(chartType, container.dataset);

            // Create canvas if not exists
            let canvas = container.querySelector('canvas');
            if (!canvas) {
                canvas = document.createElement('canvas');
                container.appendChild(canvas);
            }

            // Destroy existing chart
            if (this.charts.has(chartId)) {
                this.charts.get(chartId).destroy();
            }

            // Create new chart
            const chart = new Chart(canvas, this.getChartConfig(chartType, data));
            this.charts.set(chartId, chart);

            // Add download button
            this.addChartControls(container, chart, chartType);

        } catch (error) {
            console.error(`Failed to render ${chartType} chart:`, error);
            container.innerHTML = `<div class="alert alert-danger">Failed to load chart data</div>`;
        }
    }

    async loadChartData(chartType, params = {}) {
        // Load data from API Gateway based on chart type
        switch (chartType) {
            case 'student-progress':
                return await Gateway.getAnalytics('progress');
            case 'course-performance':
                return await Gateway.getAnalytics('performance');
            case 'enrollment-trends':
                return await Gateway.getAnalytics('enrollments');
            case 'assessment-scores':
                return await Gateway.getAnalytics('assessments');
            case 'system-usage':
                return await Gateway.getSystemAnalytics();
            default:
                return this.getSampleData(chartType);
        }
    }

    getChartConfig(type, data) {
        const configs = {
            'line': this.getLineChartConfig(data),
            'bar': this.getBarChartConfig(data),
            'pie': this.getPieChartConfig(data),
            'doughnut': this.getDoughnutChartConfig(data),
            'radar': this.getRadarChartConfig(data),
            'polarArea': this.getPolarAreaChartConfig(data)
        };

        return configs[type] || this.getLineChartConfig(data);
    }

    getLineChartConfig(data) {
        return {
            type: 'line',
            data: {
                labels: data.labels || [],
                datasets: data.datasets.map((dataset, index) => ({
                    label: dataset.label,
                    data: dataset.data,
                    borderColor: this.getColor(index),
                    backgroundColor: this.transparentize(this.getColor(index), 0.1),
                    borderWidth: 2,
                    fill: true,
                    tension: 0.4
                }))
            },
            options: this.getCommonOptions()
        };
    }

    getBarChartConfig(data) {
        return {
            type: 'bar',
            data: {
                labels: data.labels || [],
                datasets: data.datasets.map((dataset, index) => ({
                    label: dataset.label,
                    data: dataset.data,
                    backgroundColor: this.transparentize(this.getColor(index), 0.8),
                    borderColor: this.getColor(index),
                    borderWidth: 1
                }))
            },
            options: this.getCommonOptions()
        };
    }

    getPieChartConfig(data) {
        return {
            type: 'pie',
            data: {
                labels: data.labels || [],
                datasets: [{
                    data: data.data || [],
                    backgroundColor: data.labels?.map((_, i) => this.getColor(i)),
                    borderWidth: 1
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: {
                        position: 'right'
                    },
                    tooltip: {
                        callbacks: {
                            label: function(context) {
                                const label = context.label || '';
                                const value = context.raw || 0;
                                const total = context.dataset.data.reduce((a, b) => a + b, 0);
                                const percentage = Math.round((value / total) * 100);
                                return `${label}: ${value} (${percentage}%)`;
                            }
                        }
                    }
                }
            }
        };
    }

    getDoughnutChartConfig(data) {
        const config = this.getPieChartConfig(data);
        config.type = 'doughnut';
        return config;
    }

    getRadarChartConfig(data) {
        return {
            type: 'radar',
            data: {
                labels: data.labels || [],
                datasets: data.datasets.map((dataset, index) => ({
                    label: dataset.label,
                    data: dataset.data,
                    backgroundColor: this.transparentize(this.getColor(index), 0.2),
                    borderColor: this.getColor(index),
                    borderWidth: 2,
                    pointBackgroundColor: this.getColor(index)
                }))
            },
            options: {
                responsive: true,
                scales: {
                    r: {
                        beginAtZero: true,
                        ticks: {
                            display: false
                        }
                    }
                }
            }
        };
    }

    getPolarAreaChartConfig(data) {
        return {
            type: 'polarArea',
            data: {
                labels: data.labels || [],
                datasets: [{
                    data: data.data || [],
                    backgroundColor: data.labels?.map((_, i) => this.transparentize(this.getColor(i), 0.7)),
                    borderColor: data.labels?.map((_, i) => this.getColor(i)),
                    borderWidth: 1
                }]
            },
            options: {
                responsive: true,
                scales: {
                    r: {
                        ticks: {
                            display: false
                        }
                    }
                }
            }
        };
    }

    getCommonOptions() {
        return {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: true,
                    position: 'top'
                },
                tooltip: {
                    mode: 'index',
                    intersect: false
                }
            },
            interaction: {
                mode: 'nearest',
                axis: 'x',
                intersect: false
            },
            scales: {
                x: {
                    grid: {
                        display: false
                    }
                },
                y: {
                    beginAtZero: true,
                    grid: {
                        borderDash: [2]
                    }
                }
            }
        };
    }

    getColor(index) {
        const colors = Object.values(this.colorPalette);
        return colors[index % colors.length];
    }

    transparentize(color, opacity) {
        // Simple transparency function
        return color + Math.round(opacity * 255).toString(16).padStart(2, '0');
    }

    addChartControls(container, chart, chartType) {
        const controls = document.createElement('div');
        controls.className = 'chart-controls mt-2';

        controls.innerHTML = `
            <div class="btn-group btn-group-sm" role="group">
                <button type="button" class="btn btn-outline-secondary" data-action="download-chart">
                    <i class="bi bi-download"></i> Download
                </button>
                <button type="button" class="btn btn-outline-secondary" data-action="toggle-legend">
                    <i class="bi bi-eye"></i> Toggle Legend
                </button>
                <button type="button" class="btn btn-outline-secondary" data-action="refresh-chart">
                    <i class="bi bi-arrow-clockwise"></i> Refresh
                </button>
            </div>
        `;

        container.appendChild(controls);

        // Add event listeners
        controls.querySelector('[data-action="download-chart"]').addEventListener('click', () => {
            this.downloadChart(chart, chartType);
        });

        controls.querySelector('[data-action="toggle-legend"]').addEventListener('click', () => {
            this.toggleLegend(chart);
        });

        controls.querySelector('[data-action="refresh-chart"]').addEventListener('click', () => {
            this.refreshChart(container, chartType);
        });
    }

    downloadChart(chart, filename) {
        const link = document.createElement('a');
        link.download = `${filename || 'chart'}-${new Date().toISOString().slice(0,10)}.png`;
        link.href = chart.toBase64Image();
        link.click();
    }

    toggleLegend(chart) {
        chart.options.plugins.legend.display = !chart.options.plugins.legend.display;
        chart.update();
    }

    async refreshChart(container, chartType) {
        const refreshBtn = container.querySelector('[data-action="refresh-chart"]');
        const originalHTML = refreshBtn.innerHTML;

        refreshBtn.innerHTML = '<span class="spinner-border spinner-border-sm"></span>';
        refreshBtn.disabled = true;

        try {
            await this.renderChart(container, chartType);
        } finally {
            refreshBtn.innerHTML = originalHTML;
            refreshBtn.disabled = false;
        }
    }

    getSampleData(type) {
        // Sample data for demonstration
        const sampleData = {
            'student-progress': {
                labels: ['Week 1', 'Week 2', 'Week 3', 'Week 4', 'Week 5'],
                datasets: [{
                    label: 'Course Progress',
                    data: [20, 45, 60, 75, 90]
                }]
            },
            'course-performance': {
                labels: ['Mathematics', 'Science', 'History', 'Literature', 'Programming'],
                datasets: [{
                    label: 'Average Score',
                    data: [85, 78, 92, 88, 95]
                }]
            },
            'enrollment-trends': {
                labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
                datasets: [{
                    label: 'New Enrollments',
                    data: [120, 150, 180, 210, 240, 270]
                }]
            }
        };

        return sampleData[type] || {
            labels: ['Data 1', 'Data 2', 'Data 3', 'Data 4', 'Data 5'],
            datasets: [{
                label: 'Sample Data',
                data: [12, 19, 3, 5, 2]
            }]
        };
    }

    // Helper method to render specific chart types
    renderProgressChart(containerId, progressData) {
        const container = document.getElementById(containerId);
        if (container) {
            container.dataset.chart = 'line';
            container.dataset.context = JSON.stringify(progressData);
            this.renderChart(container, 'line');
        }
    }

    renderPerformanceChart(containerId, performanceData) {
        const container = document.getElementById(containerId);
        if (container) {
            container.dataset.chart = 'bar';
            container.dataset.context = JSON.stringify(performanceData);
            this.renderChart(container, 'bar');
        }
    }

    renderDistributionChart(containerId, distributionData) {
        const container = document.getElementById(containerId);
        if (container) {
            container.dataset.chart = 'pie';
            container.dataset.context = JSON.stringify(distributionData);
            this.renderChart(container, 'pie');
        }
    }
}

// Initialize analytics charts
document.addEventListener('DOMContentLoaded', () => {
    window.AnalyticsCharts = new AnalyticsCharts();
});