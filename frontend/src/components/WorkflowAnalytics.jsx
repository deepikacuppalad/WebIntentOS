
import { useEffect, useState } from "react";
import { getWorkflowHistory } from "../services/api";

function WorkflowAnalytics() {
    const [history, setHistory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const loadAnalytics = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await getWorkflowHistory();
            setHistory(data);
        } catch (err) {
            console.error("Analytics loading failed:", err);
            setError("Unable to load workflow analytics.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadAnalytics();
    }, []);

    const total = history.length;

    const successful = history.filter(
        item => item.status === "SUCCESS"
    ).length;

    const failed = history.filter(
        item => item.status === "FAILED"
    ).length;

    const successRate = total > 0
        ? Math.round((successful / total) * 100)
        : 0;

    const providers = history.reduce((result, item) => {
        const name = item.provider || "UNKNOWN";
        result[name] = (result[name] || 0) + 1;
        return result;
    }, {});

    const providerColors = {
        OLLAMA: "#8b75f5",
        GEMINI: "#48b9ed",
        OPENAI: "#55d99b",
        UNKNOWN: "#9999aa"
    };

    return (
        <section className="analytics-section">

            <div className="analytics-header">
                <div>
                    <span className="analytics-tag">
                        ✦ WORKFLOW INSIGHTS
                    </span>

                    <h2>Workflow Analytics</h2>

                    <p>
                        Monitor automation performance and AI usage.
                    </p>
                </div>

                <button
                    onClick={loadAnalytics}
                    disabled={loading}
                    className="analytics-refresh"
                >
                    ↻ Refresh
                </button>
            </div>

            {loading && (
                <p className="analytics-message">
                    Loading analytics...
                </p>
            )}

            {error && (
                <p className="analytics-error">{error}</p>
            )}

            {!loading && !error && (
                <>
                    <div className="analytics-stats">

                        <div className="analytics-card">
                            <span className="analytics-icon purple">
                                ◈
                            </span>
                            <p>Total Executions</p>
                            <h3>{total}</h3>
                            <span>All workflows</span>
                        </div>

                        <div className="analytics-card">
                            <span className="analytics-icon green">
                                ✓
                            </span>
                            <p>Successful</p>
                            <h3>{successful}</h3>
                            <span>Completed workflows</span>
                        </div>

                        <div className="analytics-card">
                            <span className="analytics-icon red">
                                !
                            </span>
                            <p>Failed</p>
                            <h3>{failed}</h3>
                            <span>Failed workflows</span>
                        </div>

                        <div className="analytics-card">
                            <span className="analytics-icon blue">
                                %
                            </span>
                            <p>Success Rate</p>
                            <h3>{successRate}%</h3>
                            <span>Execution reliability</span>
                        </div>

                    </div>

                    <div className="analytics-charts">

                        <div className="analytics-chart-card">
                            <h3>Execution Overview</h3>
                            <p>Successful vs failed workflows</p>

                            <div className="overview-bar">
                                <div
                                    className="overview-success"
                                    style={{
                                        width: `${successRate}%`
                                    }}
                                />
                                <div
                                    className="overview-failed"
                                    style={{
                                        width: `${100 - successRate}%`
                                    }}
                                />
                            </div>

                            <div className="chart-legend">
                                <span>
                                    <i className="legend-dot success-dot"></i>
                                    Successful ({successful})
                                </span>

                                <span>
                                    <i className="legend-dot failed-dot"></i>
                                    Failed ({failed})
                                </span>
                            </div>
                        </div>

                        <div className="analytics-chart-card">
                            <h3>AI Provider Usage</h3>
                            <p>Executions by AI provider</p>

                            {Object.keys(providers).length === 0 ? (
                                <p className="analytics-message">
                                    No provider data available yet.
                                </p>
                            ) : (
                                Object.entries(providers).map(
                                    ([name, count]) => (
                                        <div
                                            className="provider-usage"
                                            key={name}
                                        >
                                            <div className="provider-usage-label">
                                                <span>{name}</span>
                                                <strong>{count}</strong>
                                            </div>

                                            <div className="provider-track">
                                                <div
                                                    className="provider-fill"
                                                    style={{
                                                        width: `${(count / total) * 100}%`,
                                                        backgroundColor:
                                                            providerColors[name] ||
                                                            "#9999aa"
                                                    }}
                                                />
                                            </div>
                                        </div>
                                    )
                                )
                            )}
                        </div>

                    </div>
                </>
            )}
        </section>
    );
}

export default WorkflowAnalytics;
