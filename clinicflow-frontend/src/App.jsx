import React, { useState, useEffect } from 'react';

import { BrowserRouter as Router, Routes, Route, Link,Navigate } from 'react-router-dom';

import Login from './components/Login';
import Register from './components/Register';
import AdminDashboard from './components/AdminDashboard';
import ServiceManagement from './components/ServiceManagement';
import ClinicianDashboard from './components/ClinicianDashboard';
import ClinicManagerDashboard from './components/ClinicManagerDashboard';
import PatientPortal from './components/PatientPortal';
import './App.css';

function App() {
  const [userRole, setUserRole] = useState(localStorage.getItem('userRole'));

  useEffect(() => {
    const handleStorageChange = () => setUserRole(localStorage.getItem('userRole'));
    window.addEventListener('storage', handleStorageChange);
    return () => window.removeEventListener('storage', handleStorageChange);
  }, []);

  const handleLogout = () => {
    localStorage.clear();
    setUserRole(null);
    window.location.href = "/"; 
  };

  return (
    <Router>
      <div className="app-container">
        <nav className="navbar">
          <div className="nav-left">
            <Link to="/" className="nav-logo-group">
              <div className="clinic-logo-sq">CF</div>
              <div className="logo-text">ClinicFlow</div>
            </Link>
            {/* NOTE: The "Service Catalog" button was removed from here 
               because it now lives in the Admin Dashboard Sidebar.
            */}
          </div>

          <div className="nav-links">
            {!userRole ? (
              <>
                <Link to="/" className="nav-item">Login</Link>
                <div className="dropdown">
                  <button className="dropbtn">Register</button>
                  <div className="dropdown-content">
                    <Link to="/register?role=PATIENT">Patient</Link>
                    <Link to="/register?role=CLINICIAN">Clinician</Link>
                    <Link to="/register?role=CLINIC_MANAGER">Clinic Manager</Link>
                    <Link to="/register?role=FRONT_DESK">Front Desk Staff</Link>
                  </div>
                </div>
              </>
            ) : (
              <>
               
                {userRole === 'ADMIN' && (
                  <Link to="/admin/dashboard" className="nav-item">Command Center</Link>
                )}
                
                {userRole === 'CLINICIAN' && (
                  <Link to="/clinician/dashboard" className="nav-item">My Dashboard</Link>
                )}

                {userRole === 'CLINIC_MANAGER' && (
                  <Link to="/clinic-manager/dashboard" className="nav-item">Shift Control</Link>
                )}

                {userRole === 'PATIENT' && (
                  <Link to="/patient-portal" className="nav-item">Patient Portal</Link>
                )}

                <button onClick={handleLogout} className="logout-btn">Logout</button>
              </>
            )}
          </div>
        </nav>

        <div className="content-wrapper">
          <Routes>
            <Route path="/" element={<Login onLoginSuccess={() => setUserRole(localStorage.getItem('userRole'))} />} />
            <Route path="/register" element={<Register />} />
            
            {/* Consolidating Admin Views */}
            <Route path="/admin/dashboard" element={<AdminDashboard />} />
            
            {/* REDIRECT: If someone tries to go to the old service URL, 
               send them to the Dashboard where the tab is.
            */}
            <Route path="/admin/services" element={<Navigate to="/admin/dashboard" replace />} />
            
            {/* User Portals */}
            <Route path="/patient-portal" element={<PatientPortal />} />
            <Route path="/clinician/dashboard" element={<ClinicianDashboard />} />
            <Route path="/clinic-manager/dashboard" element={<ClinicManagerDashboard />} />
            
            {/* Fallback */}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </div>
      </div>
    </Router>
  );
}

export default App;