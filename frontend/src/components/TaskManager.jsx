
import { useEffect, useState } from "react";
import {
    createTask,
    getAllTasks,
    deleteTask
} from "../services/api";

function TaskManager() {

    const [tasks, setTasks] = useState([]);
    const [title, setTitle] = useState("");
    const [description, setDescription] = useState("");
    const [dueDate, setDueDate] = useState("");
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState("");

    // Load tasks when the component opens
    const loadTasks = async () => {
        try {
            const data = await getAllTasks();
            setTasks(data);
        } catch (error) {
            setMessage("Unable to load tasks. Check backend connection.");
            console.error(error);
        }
    };

    useEffect(() => {
        loadTasks();
    }, []);

    // Create a new task
    const handleCreateTask = async (event) => {
        event.preventDefault();

        if (!title.trim()) {
            setMessage("Please enter a task title.");
            return;
        }

        try {
            setLoading(true);
            setMessage("");

            await createTask({
                title: title.trim(),
                description: description.trim(),
                dueDate: dueDate || null,
                status: "PENDING"
            });

            setTitle("");
            setDescription("");
            setDueDate("");

            setMessage("Task created successfully!");
            await loadTasks();

        } catch (error) {
            setMessage("Unable to create task.");
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    // Delete a task
    const handleDeleteTask = async (id) => {
        try {
            await deleteTask(id);
            setMessage("Task deleted successfully!");
            await loadTasks();
        } catch (error) {
            setMessage("Unable to delete task.");
            console.error(error);
        }
    };

    return (
        <section className="task-manager">

            <div className="task-manager-header">
                <div>
                    <h2>Task Management</h2>
                    <p>Create and manage your tasks in one place.</p>
                </div>

                <span className="task-count">
                    {tasks.length} Tasks
                </span>
            </div>

            <form className="task-form" onSubmit={handleCreateTask}>

                <input
                    type="text"
                    placeholder="Enter task title"
                    value={title}
                    onChange={(event) => setTitle(event.target.value)}
                />

                <textarea
                    placeholder="Enter task description"
                    value={description}
                    onChange={(event) => setDescription(event.target.value)}
                    rows="3"
                />

                <label>Due Date</label>

                <input
                    type="date"
                    value={dueDate}
                    onChange={(event) => setDueDate(event.target.value)}
                />

                <button type="submit" disabled={loading}>
                    {loading ? "Creating..." : "+ Create Task"}
                </button>

            </form>

            {message && (
                <p className="task-message">{message}</p>
            )}

            <div className="task-list">

                <h3>Your Tasks</h3>

                {tasks.length === 0 ? (
                    <p className="empty-tasks">
                        No tasks available. Create your first task!
                    </p>
                ) : (
                    tasks.map((task) => (
                        <div className="task-item" key={task.id}>

                            <div className="task-details">
                                <h4>{task.title}</h4>

                                <p>{task.description}</p>

                                <small>
                                    Due: {task.dueDate || "No due date"}
                                </small>

                                <span className="task-status">
                                    {task.status}
                                </span>
                            </div>

                            <button
                                className="delete-task-button"
                                onClick={() => handleDeleteTask(task.id)}
                            >
                                Delete
                            </button>

                        </div>
                    ))
                )}

            </div>

        </section>
    );
}

export default TaskManager;
