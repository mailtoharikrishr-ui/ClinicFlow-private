import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useLocation, useNavigate } from 'react-router-dom';
import './Auth.css';

const Register = () => {
  const navigate = useNavigate();
  const params = new URLSearchParams(location.search);
  const urlRole = params.get('role');

  const [formData, setFormData] = useState({ 
    name: '', 
    email: '', 
    password: '', 
    phone: '', 
    dob: '',           // New for Patient
    gender: 'Male',    // New for Patient
    primaryContact: '', // New for Patient
    role: urlRole ? urlRole.toUpperCase() : 'PATIENT',
    status: 'ACTIVE'   // Patients are usually active immediately
  });

  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState({ text: '', type: '' });

  const isPatient = formData.role === 'PATIENT';

  useEffect(() => {
    if (urlRole) {
      setFormData((prev) => ({ ...prev, role: urlRole.toUpperCase() }));
    }
  }, [urlRole]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData({ ...formData, [name]: value });
    if (fieldErrors[name]) {
      setFieldErrors(prev => {
        const newErrors = { ...prev };
        delete newErrors[name];
        return newErrors;
      });
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage({ text: "", type: "" });
    setFieldErrors({});

    try {
      // All registrations now go through /auth/register
      // The backend handles creating both User and Patient records
      const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:9090';
      const endpoint = `${apiUrl}/auth/register`;

      await axios.post(endpoint, formData);
      
      setMessage({ 
        text: isPatient ? "Patient account created! Redirecting..." : "Staff registration submitted for approval!", 
        type: "success" 
      });

      setTimeout(() => navigate('/'), 2500);
    } catch (error) {
      if (error.response && error.response.status === 400) {
        setFieldErrors(error.response.data);
        setMessage({ text: "Please fix the highlighted errors.", type: "error" });
      } else {
        setMessage({ text: "Server error. Check if your Backend is running.", type: "error" });
      }
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        <h2>{isPatient ? 'Patient Registration' : 'Staff Sign Up'}</h2>
        <p className="role-indicator">Creating <strong>{formData.role.replace('_', ' ')}</strong> account</p>
        
        <form onSubmit={handleSubmit} noValidate>
          {/* COMMON FIELD: NAME */}
          <div className={`form-group ${fieldErrors.name ? 'has-error' : ''}`}>
            <label>Full Name</label>
            <input type="text" name="name" value={formData.name} onChange={handleChange} className={fieldErrors.name ? 'input-error' : ''} placeholder="John Doe" />
            {fieldErrors.name && <span className="error-msg">{fieldErrors.name}</span>}
          </div>

          <div className="form-row">
             {/* COMMON FIELD: EMAIL */}
            <div className={`form-group ${fieldErrors.email || fieldErrors.contactInfo ? 'has-error' : ''}`}>
              <label>Email Address</label>
              <input type="email" name="email" value={formData.email} onChange={handleChange} className={fieldErrors.email || fieldErrors.contactInfo ? 'input-error' : ''} placeholder="name@email.com" />
              {(fieldErrors.email || fieldErrors.contactInfo) && <span className="error-msg">{fieldErrors.email || fieldErrors.contactInfo}</span>}
            </div>

            {/* COMMON FIELD: PHONE */}
            <div className={`form-group ${fieldErrors.phone ? 'has-error' : ''}`}>
              <label>Phone Number</label>
              <input type="tel" name="phone" value={formData.phone} onChange={handleChange} className={fieldErrors.phone ? 'input-error' : ''} placeholder="10-digit number" />
              {fieldErrors.phone && <span className="error-msg">{fieldErrors.phone}</span>}
            </div>
          </div>

          {/* PATIENT ONLY FIELDS */}
          {isPatient && (
            <>
              <div className="form-row">
                <div className={`form-group ${fieldErrors.dob ? 'has-error' : ''}`}>
                  <label>Date of Birth</label>
                  <input type="date" name="dob" value={formData.dob} onChange={handleChange} className={fieldErrors.dob ? 'input-error' : ''} />
                  {fieldErrors.dob && <span className="error-msg">{fieldErrors.dob}</span>}
                </div>

                <div className="form-group">
                  <label>Gender</label>
                  <select name="gender" value={formData.gender} onChange={handleChange}>
                    <option value="Male">Male</option>
                    <option value="Female">Female</option>
                    <option value="Other">Other</option>
                  </select>
                </div>
              </div>

              <div className={`form-group ${fieldErrors.primaryContact ? 'has-error' : ''}`}>
                <label>Primary Emergency Contact (Name)</label>
                <input type="text" name="primaryContact" value={formData.primaryContact} onChange={handleChange} className={fieldErrors.primaryContact ? 'input-error' : ''} placeholder="Emergency Contact Name" />
                {fieldErrors.primaryContact && <span className="error-msg">{fieldErrors.primaryContact}</span>}
              </div>
            </>
          )}

          {/* COMMON FIELD: PASSWORD */}
          <div className={`form-group ${fieldErrors.password ? 'has-error' : ''}`}>
            <label>Password</label>
            <input type="password" name="password" value={formData.password} onChange={handleChange} className={fieldErrors.password ? 'input-error' : ''} placeholder="Secure Password" />
            {fieldErrors.password && <span className="error-msg">{fieldErrors.password}</span>}
          </div>

          <button type="submit" className="auth-button">
            {isPatient ? 'Register as Patient' : 'Submit for Approval'}
          </button>
        </form>

        {/* Use the teammate's status-banner class here */}
        {message.text && (
          <div className={`status-banner ${message.type}`}>
            {message.type === 'error' ? '⚠️' : '✅'} {message.text}
          </div>
        )}
      </div>
    </div>
  );
};

export default Register;