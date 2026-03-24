import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './ClinicianDashboard.css';

const ClinicianDashboard = () => {
  const [provider, setProvider] = useState(null);
  const [isEditOpen, setIsEditOpen] = useState(false);
  const [isServicesOpen, setIsServicesOpen] = useState(false);
  const [isNewProvider, setIsNewProvider] = useState(false); // Track if profile needs creation
  
  const [formData, setFormData] = useState({
    specialty: '',
    qualifications: '',
    defaultSessionLength: ''
  });
  
  const [allServices, setAllServices] = useState([]);
  const [selectedServices, setSelectedServices] = useState([]);
  const [providerServices, setProviderServices] = useState([]);
  const [schedule, setSchedule] = useState([]);
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const userEmail = localStorage.getItem('userEmail');
  const userId = localStorage.getItem('userId');

  useEffect(() => {
    fetchClinicianData();
  }, []);

  const fetchClinicianData = async () => {
    try {
      setLoading(true);
      setError('');
      
      if (!userId) {
        setError('User ID not found. Please log in again.');
        return;
      }

      // 1. Fetch provider data
      try {
        const providerResponse = await axios.get(`http://localhost:9090/providers/user/${userId}`);
        setProvider(providerResponse.data);
        setIsNewProvider(false);
        setFormData({
          specialty: providerResponse.data.specialty || '',
          qualifications: providerResponse.data.qualifications || '',
          defaultSessionLength: providerResponse.data.defaultSessionLength || ''
        });

        // 2. Fetch provider's current services (Only if provider exists)
        const psResponse = await axios.get(`http://localhost:9090/provider-services/provider/${providerResponse.data.providerId}`);
        setProviderServices(psResponse.data);

        // 3. Fetch provider's schedule (rosters)
        try {
          const scheduleResponse = await axios.get(`http://localhost:9090/rostering/shifts/${providerResponse.data.providerId}`);
          const sortedSchedule = scheduleResponse.data.sort((a, b) => new Date(a.date) - new Date(b.date));
          setSchedule(sortedSchedule);
        } catch (scheduleErr) {
          // No schedule yet is okay
          setSchedule([]);
        }

      } catch (err) {
        if (err.response?.status === 404) {
          // Profile doesn't exist yet - this is okay!
          setIsNewProvider(true);
        } else {
          throw err; // Pass other errors to outer catch
        }
      }

      // 4. Always fetch all active services (for the "Add Services" modal)
      const servicesResponse = await axios.get('http://localhost:9090/provider-services/services');
      setAllServices(servicesResponse.data);

    } catch (err) {
      setError('Error loading data: ' + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSave = async (e) => {
    e.preventDefault();
    
    if (!formData.specialty.trim() || !formData.qualifications.trim()) {
      setMessage('Specialty and Qualifications are required');
      return;
    }

    try {
      const payload = {
        ...formData,
        defaultSessionLength: formData.defaultSessionLength ? parseInt(formData.defaultSessionLength) : null,
        userId: parseInt(userId) // Ensure userId is passed for creation
      };

      let response;
      if (isNewProvider) {
        // Create new profile
        response = await axios.post(`http://localhost:9090/providers`, payload);
        setIsNewProvider(false);
      } else {
        // Update existing profile
        response = await axios.put(`http://localhost:9090/providers/${provider.providerId}`, payload);
      }

      setProvider(response.data);
      setMessage('✓ Profile saved successfully!');
      setIsEditOpen(false);
      setTimeout(() => setMessage(''), 3000);
      fetchClinicianData(); // Refresh to get providerId for services
    } catch (err) {
      setMessage('✗ Error: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleServiceSelection = (e) => {
    const serviceId = parseInt(e.target.value);
    setSelectedServices(prev => 
      e.target.checked ? [...prev, serviceId] : prev.filter(id => id !== serviceId)
    );
  };

  const handleAddServices = async (e) => {
    e.preventDefault();
    try {
      const servicesToAdd = selectedServices.map(id => ({ serviceId: id, active: true }));
      const response = await axios.post(
        `http://localhost:9090/provider-services/${provider.providerId}/add-services`,
        { services: servicesToAdd }
      );
      setMessage('✓ ' + response.data);
      setIsServicesOpen(false);
      setSelectedServices([]);
      setTimeout(() => fetchClinicianData(), 1500);
    } catch (err) {
      setMessage('✗ Error: ' + (err.response?.data?.message || err.message));
    }
  };

  if (loading) return <div className="clinician-container"><div className="loading">Loading...</div></div>;
  if (error) return <div className="clinician-container"><div className="error-message">{error}</div></div>;

  // Render "Setup Profile" view if 404 was returned
  if (isNewProvider) {
    return (
      <div className="clinician-container">
        <div className="clinician-header">
          <h1>Welcome, Clinician!</h1>
          <p>Logged in as: <strong>{userEmail}</strong></p>
        </div>
        <div className="profile-card empty-state-card">
          <div className="empty-state-content">
            <span className="setup-icon">🏥</span>
            <h2>Complete Your Profile</h2>
            <p>You haven't set up your professional clinician profile yet. Add your specialty and qualifications to start offering services.</p>
            <button className="btn-edit" onClick={() => setIsEditOpen(true)}>
              Initialize My Profile
            </button>
          </div>
        </div>
        {isEditOpen && renderEditModal()}
      </div>
    );
  }

  // Helper to render Edit/Create Modal
  function renderEditModal() {
    return (
      <div className="modal-overlay" onClick={() => setIsEditOpen(false)}>
        <div className="modal-content" onClick={(e) => e.stopPropagation()}>
          <div className="modal-header">
            <h2>{isNewProvider ? 'Create' : 'Edit'} Professional Profile</h2>
            <button className="close-btn" onClick={() => setIsEditOpen(false)}>✕</button>
          </div>
          <form onSubmit={handleSave}>
            <div className="form-group">
              <label>Specialty *</label>
              <input type="text" name="specialty" value={formData.specialty} onChange={handleInputChange} placeholder="e.g. Cardiology" required />
            </div>
            <div className="form-group">
              <label>Qualifications *</label>
              <textarea name="qualifications" value={formData.qualifications} onChange={handleInputChange} rows="4" required />
            </div>
            <div className="form-group">
              <label>Default Session (mins)</label>
              <input type="number" name="defaultSessionLength" value={formData.defaultSessionLength} onChange={handleInputChange} min="15" />
            </div>
            <div className="form-actions">
              <button type="button" className="btn-cancel" onClick={() => setIsEditOpen(false)}>Cancel</button>
              <button type="submit" className="btn-save">Save Profile</button>
            </div>
          </form>
        </div>
      </div>
    );
  }

  return (
    <div className="clinician-container">
      <div className="clinician-header">
        <h1>Clinician Dashboard</h1>
        <p>Logged in as: <strong>{userEmail}</strong></p>
      </div>

      {message && <div className={`alert ${message.startsWith('✓') ? 'alert-success' : 'alert-error'}`}>{message}</div>}

      <div className="profile-card">
        <div className="profile-section">
          <h2>Professional Information</h2>
          <div className="info-group">
            <label>Name:</label>
            <p className="info-value">{provider?.name || 'N/A'}</p>
          </div>
          <div className="info-group">
            <label>Specialty:</label>
            <p className="info-value">{provider?.specialty}</p>
          </div>
          <div className="info-group">
            <label>Status:</label>
            <p className="info-value"><span className="status-active">{provider?.status}</span></p>
          </div>
          <button className="btn-edit" onClick={() => setIsEditOpen(true)}>✎ Edit Info</button>
        </div>

        <div className="profile-section" style={{ marginTop: '30px' }}>
          <h2>Services Offered</h2>
          {providerServices.length > 0 ? (
            <div className="services-list">
              {providerServices.map(ps => (
                <div key={ps.providerServiceId} className="service-item">
                  <span className="service-name">{ps.serviceName || ps.serviceId?.name || 'Unknown Service'}</span>
                  <span className="service-duration">
                    {ps.customDuration ? `${ps.customDuration} min` : `${ps.serviceId?.durationMinutes || '60'} min`}
                  </span>
                </div>
              ))}
            </div>
          ) : <p className="empty">No services added yet.</p>}
          <button className="btn-edit" onClick={() => setIsServicesOpen(true)}>+ Add Services</button>
        </div>
      </div>

      {/* SCHEDULE SECTION */}
      <div className="schedule-card">
        <div className="schedule-header">
          <h2>📅 My Schedule</h2>
        </div>
        {schedule.length > 0 ? (
          <div className="schedule-list">
            {schedule.map((shift, index) => {
              const shiftDate = new Date(shift.date);
              const formattedDate = shiftDate.toLocaleDateString('en-US', { 
                weekday: 'short', 
                year: 'numeric', 
                month: 'short', 
                day: 'numeric' 
              });
              return (
                <div key={shift.rosterId || index} className="schedule-item">
                  <div className="schedule-date-col">
                    <span className="schedule-date">{formattedDate}</span>
                  </div>
                  <div className="schedule-time-col">
                    <span className="schedule-time">
                      {shift.startTime} - {shift.endTime}
                    </span>
                  </div>
                  <div className="schedule-location-col">
                    <span className="schedule-location">📍 {shift.location}</span>
                  </div>
                  <div className="schedule-status-col">
                    <span className={`schedule-status ${shift.status?.toLowerCase()}`}>
                      {shift.status}
                    </span>
                  </div>
                </div>
              );
            })}
          </div>
        ) : (
          <div className="empty-schedule">
            <p className="empty-icon">📭</p>
            <p className="empty-text">No shifts assigned yet</p>
            <p className="empty-subtext">Your clinic manager will assign shifts to you</p>
          </div>
        )}
      </div>

      {isEditOpen && renderEditModal()}

      {isServicesOpen && (
        <div className="modal-overlay" onClick={() => setIsServicesOpen(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Select Services</h2>
              <button className="close-btn" onClick={() => setIsServicesOpen(false)}>✕</button>
            </div>
            <form onSubmit={handleAddServices}>
              <div className="services-grid">
                {allServices.map(s => (
                  <div key={s.serviceId} className="service-checkbox">
                    <label>
                      <input type="checkbox" value={s.serviceId} checked={selectedServices.includes(s.serviceId)} onChange={handleServiceSelection} />
                      <span><strong>{s.name}</strong><br/><small>{s.durationMinutes} min</small></span>
                    </label>
                  </div>
                ))}
              </div>
              <div className="form-actions">
                <button type="button" className="btn-cancel" onClick={() => setIsServicesOpen(false)}>Cancel</button>
                <button type="submit" className="btn-save" disabled={selectedServices.length === 0}>Add Selected</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default ClinicianDashboard;