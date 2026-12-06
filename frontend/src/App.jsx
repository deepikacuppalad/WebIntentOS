
import { useState } from "react";
import "./App.css";

import Auth from "./components/Auth";
import TaskManager from "./components/TaskManager";
import WorkflowHistory from "./components/WorkflowHistory";
import WorkflowAnalytics from "./components/WorkflowAnalytics";
import WorkflowManager from "./components/WorkflowManager";

import {
    executeWorkflow,
    confirmWorkflow,
    logoutUser
} from "./services/api";

function getStoredUser() {
    const token = localStorage.getItem("jwtToken");
    const savedUser = localStorage.getItem("webintent_user");

    if (!token || !savedUser) {
        return null;
    }

    try {
        return JSON.parse(savedUser);
    } catch {
        localStorage.removeItem("webintent_user");
        localStorage.removeItem("jwtToken");
        return null;
    }
}

function App() {

    // Authentication
    const [currentUser, setCurrentUser] = useState(getStoredUser);

    const handleLogin = (userData) => {
        localStorage.setItem("webintent_user", JSON.stringify(userData));
        setCurrentUser(userData);
    };

    const handleLogout = () => {
        logoutUser();
        localStorage.removeItem("webintent_user");
        setCurrentUser(null);
    };

    // Command Center
    const [command, setCommand] = useState("");
    const [provider, setProvider] = useState("OLLAMA");
    const [loading, setLoading] = useState(false);
    const [confirming, setConfirming] = useState(false);
    const [result, setResult] = useState(null);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    const suggestions = [
        "Show all pending tasks",
        "Create a new task for tomorrow",
        "Show my recent activities",
        "Generate a monthly report"
    ];

    const handleExecute = async () => {

        if (!command.trim()) {
            alert("Please enter a command first.");
            return;
        }

        setLoading(true);
        setError("");
        setSuccess("");
        setResult(null);

        try {
            const data = await executeWorkflow(command, provider);

            console.log("WORKFLOW RESPONSE:", data);

            setResult(data);

        } catch (err) {
            console.error("Workflow execution error:", err);

            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                err.message ||
                "Something went wrong. Please try again."
            );

        } finally {
            setLoading(false);
        }
    };

    const handleConfirm = async () => {

        setConfirming(true);
        setError("");
        setSuccess("");

        try {
            const token = result?.executionResult?.confirmationToken;

            if (!token) {
                throw new Error(
                    "Confirmation token is missing. Please execute the command again."
                );
            }

            const data = await confirmWorkflow(token);

            setSuccess(data.message || "Task created successfully!");
            setResult(null);
            setCommand("");

        } catch (err) {
            console.error("Confirmation error:", err);

            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                err.message ||
                "Task creation failed. Please try again."
            );

        } finally {
            setConfirming(false);
        }
    };

    const taskDetails =
        result?.executionResult?.taskDetails || {};

    const confirmationRequired =
        result?.detectedIntent?.intent === "CREATE_TASK" &&
        result?.detectedIntent?.requiresConfirmation === true &&
        result?.executionResult?.confirmationRequired === true;

    // Show authentication screen if user is not logged in.
    if (!currentUser) {
        return <Auth onLogin={handleLogin} />;
    }

    return (
        <div className="app-container">

            {/* Sidebar */}
            <aside className="sidebar">

                <div className="brand">
                    <div className="brand-icon">W</div>

                    <div>
                        <h2>WebIntentOS</h2>
                        <span>AI WORKSPACE</span>
                    </div>
                </div>

                <div className="sidebar-label">WORKSPACE</div>

                <nav className="navigation">

                    <button className="nav-item active">
                        ⌘ <span>Command Center</span>
                    </button>

                    <button className="nav-item">
                        ◈ <span>Workflows</span>
                    </button>

                    <button
                        className="nav-item"
                        onClick={() =>
                            document.getElementById("execution-history")
                                ?.scrollIntoView({ behavior: "smooth" })
                        }
                    >
                        ◷ <span>Execution History</span>
                    </button>

                    <button className="nav-item">
                        ▥ <span>Reports</span>
                    </button>

                </nav>

                <div className="sidebar-label management-label">
                    MANAGEMENT
                </div>

                <nav className="navigation">

                    <button className="nav-item">
                        ♙ <span>Permissions</span>
                    </button>

                    <button className="nav-item">
                        ⚙ <span>Settings</span>
                    </button>

                </nav>

                {/* User Profile */}
                <div className="sidebar-bottom">

                    <div className="profile-avatar">
                        {currentUser.name?.charAt(0).toUpperCase() || "U"}
                    </div>

                    <div>
                        <h4>{currentUser.name || "Workspace User"}</h4>
                        <span>{currentUser.email || "Personal Workspace"}</span>
                    </div>

                    <button
                        className="logout-button"
                        onClick={handleLogout}
                        title="Logout"
                    >
                        Logout
                    </button>

                </div>

            </aside>

            {/* Main Content */}
            <main className="main-content">

                <header className="topbar">

                    <div className="breadcrumb">
                        Workspace <span>/</span> Command Center
                    </div>

                    <div className="topbar-right">

                        <div className="ai-status">
                            <span className="status-dot"></span>
                            AI Workflow Ready
                        </div>

                        <div className="notification">♧</div>

                    </div>

                </header>

                <section className="dashboard">

                    <div className="welcome-section">

                        <div className="welcome-tag">
                            <span>✦</span> INTELLIGENT WORKSPACE
                        </div>

                        <h1>
                            Turn your intentions
                            <br />
                            into <span>actions.</span>
                        </h1>

                        <p>
                            Describe what you want to accomplish. WebIntentOS
                            understands your intent, builds a workflow and executes
                            approved actions for you.
                        </p>

                    </div>

                    {/* Command Center */}
                    <div className="command-card">

                        <div className="command-card-header">

                            <div>
                                <span className="command-icon">✦</span>
                                <strong>AI Command Center</strong>
                                <span className="beta-tag">BETA</span>
                            </div>

                            <span className="secure-label">
                                ⌑ Secure execution
                            </span>

                        </div>

                        <textarea
                            placeholder="Tell WebIntentOS what you want to do..."
                            value={command}
                            onChange={(e) => setCommand(e.target.value)}
                            disabled={loading || confirming}
                        />

                        <div className="command-card-footer">

                            <span>✧ Natural language commands</span>

                            <div className="command-actions">

                                <select
                                    value={provider}
                                    onChange={(e) => setProvider(e.target.value)}
                                    disabled={loading || confirming}
                                    className="provider-select"
                                >
                                    <option value="OLLAMA">Ollama</option>
                                    <option value="GEMINI">Gemini</option>
                                    <option value="OPENAI">ChatGPT</option>
                                </select>

                                <button
                                    onClick={handleExecute}
                                    disabled={loading || confirming}
                                >
                                    <span>✦</span>
                                    {loading ? "Executing..." : "Execute Command"}
                                    <span>→</span>
                                </button>

                            </div>

                        </div>

                    </div>

                    {/* Error Message */}
                    {error && (
                        <div className="execution-error">
                            <strong>Execution failed</strong>
                            <p>{error}</p>
                        </div>
                    )}

                    {/* Success Message */}
                    {success && (
                        <div className="execution-result">

                            <div className="result-header">

                                <div>
                                    <span className="result-icon">✓</span>
                                    <strong>{success}</strong>
                                </div>

                                <span className="result-provider">SUCCESS</span>

                            </div>

                            <p>
                                Your task has been saved. Check Task Management below.
                            </p>

                        </div>
                    )}

                    {/* Execution Results */}
                    {result && (
                        <div className="execution-result">

                            <div className="result-header">

                                <div>
                                    <span className="result-icon">✓</span>

                                    <strong>
                                        {confirmationRequired
                                            ? "Confirmation Required"
                                            : "Workflow Executed"}
                                    </strong>
                                </div>

                                <span className="result-provider">{provider}</span>

                            </div>

                            <div className="result-details">

                                <div className="result-section">
                                    <span className="result-label">YOUR COMMAND</span>
                                    <p>{result.command}</p>
                                </div>

                                <div className="result-section">

                                    <span className="result-label">DETECTED INTENT</span>

                                    <h3>
                                        {result.detectedIntent?.intent || "Unknown"}
                                    </h3>

                                    <p>
                                        {result.detectedIntent?.description}
                                    </p>

                                </div>

                                {confirmationRequired ? (

                                    <div className="result-section">

                                        <span className="result-label">
                                            PROPOSED TASK DETAILS
                                        </span>

                                        <div className="task-result-item">

                                            <h3>
                                                {taskDetails.title || "Title not provided"}
                                            </h3>

                                            <p>
                                                {taskDetails.description || "No description provided"}
                                            </p>

                                            <div className="task-result-meta">

                                                <span>
                                                    Due: {taskDetails.dueDate || "Not set"}
                                                </span>

                                                <span>Status: PENDING</span>

                                            </div>

                                        </div>

                                        <p>
                                            Please review these details. The task will only
                                            be saved after you confirm.
                                        </p>

                                        <button
                                            onClick={handleConfirm}
                                            disabled={confirming || loading}
                                        >
                                            {confirming
                                                ? "Creating Task..."
                                                : "✓ Confirm & Create Task"}
                                        </button>

                                    </div>

                                ) : (

                                    <div className="result-section">

                                        <span className="result-label">
                                            EXECUTION RESULT
                                        </span>

                                        {Array.isArray(result.executionResult) ? (

                                            result.executionResult.length > 0 ? (

                                                <div className="task-result-list">

                                                    {result.executionResult.map((task) => (
                                                        <div
                                                            className="task-result-item"
                                                            key={task.id}
                                                        >
                                                            <h3>{task.title}</h3>
                                                            <p>{task.description}</p>

                                                            <div className="task-result-meta">
                                                                <span>Task ID: {task.id}</span>
                                                                <span>Status: {task.status}</span>
                                                                <span>
                                                                    Due: {task.dueDate || "Not set"}
                                                                </span>
                                                            </div>
                                                        </div>
                                                    ))}

                                                </div>

                                            ) : (
                                                <p>No tasks found.</p>
                                            )

                                        ) : (

                                            <pre className="result-output">
                                                {typeof result.executionResult === "object"
                                                    ? JSON.stringify(result.executionResult, null, 2)
                                                    : String(result.executionResult)}
                                            </pre>

                                        )}

                                    </div>

                                )}

                            </div>

                        </div>
                    )}

                    {/* Suggestions */}
                    <div className="suggestions-section">

                        <h3>Try asking WebIntentOS</h3>

                        <div className="suggestion-list">

                            {suggestions.map((item, index) => (
                                <button
                                    className="suggestion-chip"
                                    key={index}
                                    onClick={() => {
                                        setCommand(item);
                                        setResult(null);
                                        setError("");
                                        setSuccess("");
                                    }}
                                >
                                    <span>✧</span> {item}
                                </button>
                            ))}

                        </div>

                    </div>

                    {/* Feature Cards */}
                    <div className="feature-grid">

                        <div className="feature-card">
                            <div className="feature-icon purple">✦</div>
                            <h3>Understand Intent</h3>
                            <p>
                                AI interprets natural language and identifies what you need.
                            </p>
                            <span>01 / INTELLIGENCE</span>
                        </div>

                        <div className="feature-card">
                            <div className="feature-icon blue">◈</div>
                            <h3>Build Workflows</h3>
                            <p>
                                Convert your instructions into structured workflows.
                            </p>
                            <span>02 / AUTOMATION</span>
                        </div>

                        <div className="feature-card">
                            <div className="feature-icon green">✓</div>
                            <h3>Verify Actions</h3>
                            <p>
                                Validate results and maintain a record of execution.
                            </p>
                            <span>03 / RELIABILITY</span>
                        </div>

                    </div>

                    {/* Existing Dashboard Components */}
                    <TaskManager />

                    <WorkflowManager />

                    <WorkflowAnalytics />

                    <WorkflowHistory />

                    <footer className="dashboard-footer">

                        <span>WebIntentOS © 2026</span>

                        <span>
                            Built for intelligent automation
                            <span className="footer-star">✦</span>
                        </span>

                    </footer>

                </section>

            </main>

        </div>
    );
}

export default App;
