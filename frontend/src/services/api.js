
import axios from "axios";

const API = axios.create({
    baseURL: "http://localhost:8080/api",
    headers: {
        "Content-Type": "application/json"
    }
});

// Automatically attach JWT to protected API requests.
API.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem("jwtToken");

        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }

        return config;
    },
    (error) => Promise.reject(error)
);

// Authentication APIs
export const registerUser = async (userData) => {
    const response = await API.post("/auth/register", userData);
    return response.data;
};

export const loginUser = async (credentials) => {
    const response = await API.post("/auth/login", credentials);

    if (response.data.token) {
        localStorage.setItem("jwtToken", response.data.token);
    }

    return response.data;
};

export const logoutUser = () => {
    localStorage.removeItem("jwtToken");
};

// Task APIs
export const createTask = async (task) => {
    const response = await API.post("/tasks", task);
    return response.data;
};

export const getAllTasks = async () => {
    const response = await API.get("/tasks");
    return response.data;
};

export const getPendingTasks = async () => {
    const response = await API.get("/tasks/pending");
    return response.data;
};

export const deleteTask = async (id) => {
    const response = await API.delete(`/tasks/${id}`);
    return response.data;
};

// Workflow APIs
export const executeWorkflow = async (command, provider) => {
    const response = await API.post("/workflow/execute", {
        command,
        provider
    });
    return response.data;
};

export const confirmWorkflow = async (confirmationToken) => {
    const response = await API.post("/workflow/confirm", {
        confirmationToken
    });
    return response.data;
};

// Workflow history
export const getWorkflowHistory = async () => {
    const response = await API.get("/workflow-history");
    return response.data;
};

// Workflow configuration
export const getAllWorkflows = async () => {
    const response = await API.get("/workflows");
    return response.data;
};

export const getWorkflowConfigurations = async () => {
    const response = await API.get("/workflow-configurations");
    return response.data;
};

export const updateWorkflowStatus = async (intent, enabled) => {
    const response = await API.patch(
        `/workflow-configurations/${intent}`,
        { enabled }
    );
    return response.data;
};
