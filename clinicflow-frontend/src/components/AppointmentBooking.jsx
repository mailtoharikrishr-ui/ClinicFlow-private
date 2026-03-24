import React, { useState } from 'react';
import './AppointmentBooking.css';

const AppointmentBooking = ({ onBookingSuccess }) => {
  const [formData, setFormData] = useState({
    startTime: '',
    endTime: '',
    notes: '',
  });

  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [messageType, setMessageType] = useState('');

  const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:9090';
  const patientId = localStorage.getItem('userId');
  const userEmail = localStorage.getItem('userEmail');
  const userId = localStorage.getItem('userId');

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setMessage('');

    // Validation
    if (!formData.startTime || !formData.endTime) {
      setMessageType('error');
      setMessage('Please select appointment date and time');
      setLoading(false);
      return;
    }

    if (new Date(formData.startTime) >= new Date(formData.endTime)) {
      setMessageType('error');
      setMessage('End time must be after start time');
      setLoading(false);
      return;
    }

    try {
      // First, fetch the patient record by email to get the correct patient ID
      const patientResponse = await fetch(`${apiUrl}/patients/email/${encodeURIComponent(userEmail)}`);
      let patientId = null;
      
      if (patientResponse.ok) {
        const patientData = await patientResponse.json();
        patientId = patientData.id;
      } else {
        // Fallback: use userId as patientId (for backward compatibility)
        patientId = userId;
        console.warn('Could not fetch patient by email, using userId as patientId');
      }

      // Create basic appointment
      const appointmentResponse = await fetch(`${apiUrl}/api/appointments`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          patient: {
            id: parseInt(patientId),
          },
          provider: {
            providerId: 1, // Default provider
          },
          service: {
            serviceId: 1, // Default service
          },
          startTime: formData.startTime,
          endTime: formData.endTime,
          status: 'Booked',
          createdBy: {
            id: parseInt(userId),
          },
        }),
      });

      if (!appointmentResponse.ok) {
        const error = await appointmentResponse.text();
        throw new Error(error || 'Failed to create appointment');
      }

      const appointmentData = await appointmentResponse.json();
      const appointmentId = appointmentData.appointmentId;

      console.log('Appointment created:', appointmentId);

      // Send notification based on notification template
      try {
        const notificationPayload = {
          userId: parseInt(patientId),
          appointmentId: appointmentId,
          templateId: 1, // Appointment confirmation template
          channel: 'EMAIL',
          status: 'SENT',
          sentAt: new Date().toISOString(),
        };
        
        console.log('Sending notification with payload:', notificationPayload);

        const notificationResponse = await fetch(`${apiUrl}/api/notifications`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify(notificationPayload),
        });

        if (notificationResponse.ok) {
          const notificationData = await notificationResponse.json();
          console.log('Notification sent successfully:', notificationData);
        } else {
          const errorText = await notificationResponse.text();
          console.warn('Notification response not ok:', notificationResponse.status, errorText);
        }
      } catch (notifError) {
        console.warn('Could not send notification:', notifError);
      }

      setMessageType('success');
      setMessage(`✅ Appointment booked successfully! (ID: ${appointmentId})`);

      // Reset form
      setFormData({
        startTime: '',
        endTime: '',
        notes: '',
      });

      // Callback to refresh appointments list
      if (onBookingSuccess) {
        setTimeout(() => onBookingSuccess(), 1500);
      }

      setTimeout(() => setMessage(''), 3000);
    } catch (error) {
      console.error('Error booking appointment:', error);
      setMessageType('error');
      setMessage(`Error: ${error.message}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="appointment-booking">
      <h3>📅 Book New Appointment</h3>
      
      {message && (
        <div className={`message ${messageType}`}>
          {message}
        </div>
      )}

      <form onSubmit={handleSubmit} className="booking-form">
        <div className="form-group">
          <label>Start Date & Time *</label>
          <input
            type="datetime-local"
            name="startTime"
            value={formData.startTime}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>End Date & Time *</label>
          <input
            type="datetime-local"
            name="endTime"
            value={formData.endTime}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Notes (Optional)</label>
          <textarea
            name="notes"
            value={formData.notes}
            onChange={handleChange}
            placeholder="Any additional notes about your appointment..."
            rows="3"
          />
        </div>

        <button
          type="submit"
          className="submit-btn"
          disabled={loading}
        >
          {loading ? 'Booking...' : 'Book Appointment'}
        </button>
      </form>
    </div>
  );
};

export default AppointmentBooking;