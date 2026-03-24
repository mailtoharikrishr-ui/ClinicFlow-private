import React, { useState, useEffect } from 'react';
import axios from 'axios';
import NotificationBell from './NotificationBell';
import AppointmentBooking from './AppointmentBooking';
import './PatientPortal.css';

const PatientPortal = () => {
  const userId = localStorage.getItem('userId');
  const userEmail = localStorage.getItem('userEmail');
  const [activeTab, setActiveTab] = useState('appointments');
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(false);
  const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:9090';

  useEffect(() => {
    if (activeTab === 'appointments') {
      fetchAppointments();
    }
  }, [activeTab]);

  const fetchAppointments = async () => {
    try {
      setLoading(true);
      // Fetch appointments for this patient
      const response = await axios.get(`${apiUrl}/api/appointments/patient/${userId}`);
      setAppointments(response.data);
    } catch (error) {
      console.error('Error fetching appointments:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="patient-portal">
      <div className="portal-header">
        <div>
          <h1>Patient Portal</h1>
          <p>Welcome, {userEmail}</p>
        </div>
        <NotificationBell userId={userId} />
      </div>

      <div className="portal-tabs">
        <button 
          className={`tab ${activeTab === 'appointments' ? 'active' : ''}`}
          onClick={() => setActiveTab('appointments')}
        >
          📅 My Appointments
        </button>
        <button 
          className={`tab ${activeTab === 'book' ? 'active' : ''}`}
          onClick={() => setActiveTab('book')}
        >
          ➕ Book Appointment
        </button>
      </div>

      <div className="portal-content">
        {activeTab === 'appointments' && (
          <div className="appointments-section">
            <h2>Your Appointments</h2>
            {loading ? (
              <p>Loading appointments...</p>
            ) : appointments.length === 0 ? (
              <p className="empty-state">No appointments booked yet. <a onClick={() => setActiveTab('book')}>Book one now!</a></p>
            ) : (
              <div className="appointments-list">
                {appointments.map((apt) => (
                  <div key={apt.appointmentId} className="appointment-card">
                    <div className="apt-time">
                      <strong>{new Date(apt.startTime).toLocaleDateString()}</strong>
                      <span>{new Date(apt.startTime).toLocaleTimeString()}</span>
                    </div>
                    <div className="apt-details">
                      <p><strong>Service ID:</strong> {apt.serviceId}</p>
                      <p><strong>Provider ID:</strong> {apt.providerId}</p>
                      <p><strong>Status:</strong> <span className="status-badge">{apt.status}</span></p>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {activeTab === 'book' && (
          <div className="booking-section">
            <AppointmentBooking onBookingSuccess={() => {
              setActiveTab('appointments');
              fetchAppointments();
            }} />
          </div>
        )}
      </div>
    </div>
  );
};

export default PatientPortal;
