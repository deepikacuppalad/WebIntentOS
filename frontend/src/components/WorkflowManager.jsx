
import { useEffect, useState } from "react";
import {
    getWorkflowConfigurations,
    updateWorkflowStatus
} from "../services/api";

function WorkflowManager() {

    const [workflows, setWorkflows] = useState([]);
    const [loading, setLoading] = useState(true);
    const [updating, setUpdating] = useState("");
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const loadWorkflows = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await getWorkflowConfigurations();
            setWorkflows(data);

        } catch (err) {
            console.error(err);
            setError("Unable to load workflow configurations.");

        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadWorkflows();
    }, []);

    const handleToggle = async (workflow) => {

        const newStatus = !workflow.enabled;

        try {
            setUpdating(workflow.intent);
            setError("");
            setMessage("");

            const updatedWorkflow = await updateWorkflowStatus(
                workflow.intent,
                newStatus
            );

            setWorkflows(previous =>
                previous.map(item =>
                    item.intent === workflow.intent
                        ? updatedWorkflow
                        : item
                )
            );

            setMessage(
                `${workflow.name} ${newStatus ? "enabled" : "disabled"} successfully.`
            );

        } catch (err) {
            console.error(err);

            const serverMessage =
                err.response?.data?.detail ||
                err.response?.data?.message ||
                "Unable to update workflow status.";

            setError(serverMessage);

        } finally {
            setUpdating("");
        }
    };

    return (
        <section className="workflow-manager">

            <div className="workflow-manager-header">
                <div>
                    <h2>Workflow Management</h2>
                    <p>Manage and monitor your available AI workflows.</p>
                </div>

                <button onClick={loadWorkflows} disabled={loading}>
                    ↻ Refresh
                </button>
            </div>

            {loading && <p>Loading workflows...</p>}

            {error && (
                <p className="workflow-error">{error}</p>
            )}

            {message && (
                <p className="workflow-success">{message}</p>
            )}

            {!loading && !error && (
                <div className="workflow-grid">

                    {workflows.map((workflow, index) => (

                        <div className="workflow-card" key={workflow.intent}>

                            <div className="workflow-card-top">

                                <span className="workflow-number">
                                    {String(index + 1).padStart(2, "0")}
                                </span>

                                <span className={
                                    workflow.implementationStatus === "ACTIVE"
                                        ? "workflow-active"
                                        : "workflow-planned"
                                }>
                                    {workflow.implementationStatus}
                                </span>

                            </div>

                            <h3>{workflow.name}</h3>

                            <p>{workflow.description}</p>

                            <div className="workflow-intent">
                                <span>INTENT</span>
                                <strong>{workflow.intent}</strong>
                            </div>

                            <div className="workflow-toggle-row">

                                <span>
                                    {workflow.enabled ? "Enabled" : "Disabled"}
                                </span>

                                <button
                                    className={
                                        workflow.enabled
                                            ? "workflow-toggle enabled"
                                            : "workflow-toggle disabled"
                                    }
                                    onClick={() => handleToggle(workflow)}
                                    disabled={
                                        updating === workflow.intent ||
                                        workflow.implementationStatus !== "ACTIVE"
                                    }
                                    aria-label={`Toggle ${workflow.name}`}
                                >
                                    <span className="workflow-toggle-knob"></span>
                                </button>

                            </div>

                            {updating === workflow.intent && (
                                <small>Updating...</small>
                            )}

                            {workflow.implementationStatus === "PLANNED" && (
                                <small>Not yet implemented</small>
                            )}

                        </div>

                    ))}

                </div>
            )}

        </section>
    );
}

export default WorkflowManager;
