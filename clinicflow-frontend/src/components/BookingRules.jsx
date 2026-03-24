import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './AdminPanel.css'; // Assuming you're sharing the same CSS file

const BookingRules = () => {
  const [rules, setRules] = useState({
    minLeadTimeHours: 24,
    maxAdvanceBookingDays: 30,
    cancellationWindowHours: 12 // This matches your Java Entity
  });

  useEffect(() => {
    // Fetch current rules on load
    axios.get('http://localhost:9090/admin/rules')
      .then(res => {
        // Only set rules if data exists
        if(res.data) setRules(res.data);
      })
      .catch(err => console.error("Error fetching rules", err));
  }, []);

  const handleUpdate = async () => {
    try {
      await axios.put('http://localhost:9090/admin/rules/update', rules);
      alert("Booking rules updated successfully! 🚀");
    } catch (err) {
      alert("Error updating rules. Check the backend.");
    }
  };

  const adjustValue = (field, amount) => {
    setRules(prev => ({ 
      ...prev, 
      [field]: Math.max(0, prev[field] + amount) 
    }));
  };

  return (
    <div className="rules-config-card">
      <h3 className="gradient-title" style={{ fontSize: '20px' }}>
        Global Booking Rules Configuration
      </h3>
      
      {/* 1. MINIMUM LEAD TIME */}
      <div className="rule-row">
        <div className="rule-info">
          <label>Minimum Lead Time</label>
          <p className="rule-subtext">Prevent last-minute bookings</p>
        </div>
        <div className="counter-group">
          <button className="count-btn" onClick={() => adjustValue('minLeadTimeHours', -1)}>-</button>
          <span className="count-display">{rules.minLeadTimeHours} Hours</span>
          <button className="count-btn" onClick={() => adjustValue('minLeadTimeHours', 1)}>+</button>
        </div>
      </div>

      {/* 2. MAXIMUM ADVANCE BOOKING */}
      <div className="rule-row">
        <div className="rule-info">
          <label>Maximum Advance Booking</label>
          <p className="rule-subtext">How far in advance can they book?</p>
        </div>
        <div className="counter-group">
          <button className="count-btn" onClick={() => adjustValue('maxAdvanceBookingDays', -1)}>-</button>
          <span className="count-display">{rules.maxAdvanceBookingDays} Days</span>
          <button className="count-btn" onClick={() => adjustValue('maxAdvanceBookingDays', 1)}>+</button>
        </div>
      </div>

      {/* 3. CANCELLATION WINDOW (FIXED) */}
      <div className="rule-row">
        <div className="rule-info">
          <label>Cancellation Window</label>
          <p className="rule-subtext">Minimum notice required to cancel</p>
        </div>
        <div className="counter-group">
          <button className="count-btn" onClick={() => adjustValue('cancellationWindowHours', -1)}>-</button>
          <span className="count-display">{rules.cancellationWindowHours} Hours</span>
          <button className="count-btn" onClick={() => adjustValue('cancellationWindowHours', 1)}>+</button>
        </div>
      </div>

      <button className="btn-save-rules" onClick={handleUpdate}>
        Update Rules
      </button>
    </div>
  );
};

export default BookingRules;