
import { useState } from "react";
import { loginUser, registerUser } from "../services/api";
import "./Auth.css";

function Auth({ onLogin }) {

    const [isLogin, setIsLogin] = useState(true);

    const [formData, setFormData] = useState({
        name: "",
        email: "",
        password: ""
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        setError("");
        setLoading(true);

        try {
            if (isLogin) {

                const response = await loginUser({
                    email: formData.email,
                    password: formData.password
                });

                onLogin(response);

            } else {

                await registerUser(formData);

                setIsLogin(true);

                setFormData({
                    name: "",
                    email: formData.email,
                    password: ""
                });
            }

        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Something went wrong. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-container">

            <div className="auth-card">

                <div className="auth-logo">
                    <span>W</span>
                </div>

                <h1>WebIntentOS</h1>

                <p className="auth-subtitle">
                    {isLogin
                        ? "Welcome back! Sign in to your workspace."
                        : "Create your personal productivity workspace."}
                </p>

                <div className="auth-tabs">

                    <button
                        type="button"
                        className={isLogin ? "active" : ""}
                        onClick={() => {
                            setIsLogin(true);
                            setError("");
                        }}
                    >
                        Login
                    </button>

                    <button
                        type="button"
                        className={!isLogin ? "active" : ""}
                        onClick={() => {
                            setIsLogin(false);
                            setError("");
                        }}
                    >
                        Register
                    </button>

                </div>

                <form onSubmit={handleSubmit}>

                    {!isLogin && (
                        <div className="auth-field">
                            <label>Full Name</label>
                            <input
                                type="text"
                                name="name"
                                placeholder="Enter your name"
                                value={formData.name}
                                onChange={handleChange}
                                required
                            />
                        </div>
                    )}

                    <div className="auth-field">
                        <label>Email Address</label>
                        <input
                            type="email"
                            name="email"
                            placeholder="Enter your email"
                            value={formData.email}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <div className="auth-field">
                        <label>Password</label>
                        <input
                            type="password"
                            name="password"
                            placeholder="Enter your password"
                            value={formData.password}
                            onChange={handleChange}
                            minLength={8}
                            required
                        />
                    </div>

                    {error && (
                        <div className="auth-error">
                            {error}
                        </div>
                    )}

                    <button
                        type="submit"
                        className="auth-submit"
                        disabled={loading}
                    >
                        {loading
                            ? "Please wait..."
                            : isLogin
                                ? "Sign In"
                                : "Create Account"}
                    </button>

                </form>

                <p className="auth-footer">
                    AI-powered productivity starts here.
                </p>

            </div>

        </div>
    );
}

export default Auth;
