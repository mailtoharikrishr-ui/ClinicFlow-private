import React, { useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import './Auth.css';

const Login = ({ onLoginSuccess }) => {
  const [credentials, setCredentials] = useState({ email: '', password: '' });
  const [message, setMessage] = useState('');
  const navigate = useNavigate();

  const handleChange = (e) => {
    const { name, value } = e.target;
    setCredentials({ ...credentials, [name]: value });
  };

 const handleLogin = async (e) => {
  e.preventDefault();
  setMessage(""); 
  
  try {
    // Sending the object { email, password } as JSON
    const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:9090';
    console.log("API URL being used:", apiUrl); // DEBUG
    console.log("Credentials:", credentials); // DEBUG
    
    const response = await axios.post(`${apiUrl}/users/login`, credentials);
    const data = response.data;
    
    console.log("Login response:", data); // DEBUG
    
    // Robustly get the Role and ID
    const role = typeof data.role === 'object' ? data.role.roleName : data.role;
    const userId = data.userId || data.id; 

    if (!userId || !role) {
      setMessage("Login Failed: Missing user data from server.");
      return;
    }

    localStorage.setItem('userRole', role);
    localStorage.setItem('userEmail', credentials.email);
    localStorage.setItem('userId', userId.toString());
    localStorage.setItem('isLoggedIn', 'true');

    if (onLoginSuccess) onLoginSuccess();

    setMessage("Login Successful! Redirecting...");

    setTimeout(() => {
      if (role === "ADMIN") navigate('/admin/dashboard');
      else if (role === "CLINICIAN") navigate('/clinician/dashboard');
      else if (role === "PATIENT") navigate('/patient-portal');
      else navigate('/'); 
    }, 1000);

  } catch (error) {
    // IMPROVED ERROR HANDLING:
    // This looks for the message sent by your Java 'UnauthorizedException'
    const errorMsg = error.response?.data || error.message || "Connection failed";
    console.error("Login Error Details:", error.response); // Useful for debugging
    setMessage("Login Failed: " + errorMsg);
  }
};

  return (
    <div className="auth-container">
      <div className="auth-card">
        <h2>ClinicFlow Login</h2>
        <form onSubmit={handleLogin}>
          <div className="form-group">
            <label>Email Address</label>
            <input type="email" name="email" value={credentials.email} onChange={handleChange} required />
          </div>
          <div className="form-group">
            <label>Password</label>
            <input type="password" name="password" value={credentials.password} onChange={handleChange} required />
          </div>
          <button type="submit" className="auth-button">Sign In</button>
        </form>
        {message && <div className={`message ${message.includes('Failed') ? 'error' : 'success'}`}>{message}</div>}
      </div>
    </div>
  );
};

export default Login;