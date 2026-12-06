
import { useEffect, useState } from "react";
import { getWorkflowHistory } from "../services/api";

function WorkflowHistory() {
    const [history, setHistory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const loadHistory = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await getWorkflowHistory();
            setHistory(data);
        } catch (err) {
            console.error("History loading failed:", err);
            setError("Unable to load workflow history.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadHistory();
    }, []);

    return (
        <section className="history-section" id="execution-history">
            <div className="history-header">
                <div>
                    <h2>Execution History</h2>
                    <p>Track your previous AI workflow executions.</p>
                </div>

                <button onClick={loadHistory}>
                    ↻ Refresh
                </button>
            </div>

            {loading && <p>Loading execution history...</p>}

            {error && <p className="history-error">{error}</p>}

            {!loading && !error && history.length === 0 && (
                <p>No workflow executions found.</p>
            )}

            {!loading && !error && history.length > 0 && (
                <div className="history-table-wrapper">
                    <table className="history-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Command</th>
                                <th>Intent</th>
                                <th>Provider</th>
                                <th>Status</th>
                                <th>Executed At</th>
                            </tr>
                        </thead>

                        <tbody>
                            {history.map((item) => (
                                <tr key={item.id}>
                                    <td>{item.id}</td>
                                    <td>{item.command}</td>
                                    <td>{item.detectedIntent}</td>
                                    <td>{item.provider}</td>
                                    <td>
                                        <span className={
                                            item.status === "SUCCESS"
                                                ? "history-status success"
                                                : "history-status failed"
                                        }>
                                            {item.status}
                                        </span>
                                    </td>
                                    <td>
                                        {new Date(item.executedAt).toLocaleString()}
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </section>
    );
}

export default WorkflowHistory;
