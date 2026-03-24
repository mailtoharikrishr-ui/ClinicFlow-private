# Notification System Integration Guide

## Overview
This guide explains how to integrate the notification system with the Clinic-Flow application, including:
1. Notification Bell component for users
2. Appointment Booking with automatic notifications
3. Admin Notification Template Manager

## Components Created

### 1. NotificationBell.jsx & NotificationBell.css
**Location:** `clinicflow-frontend/src/components/`

**Features:**
- Displays notification count badge
- Shows unread notifications in a dropdown
- Allows marking notifications as read
- Delete notifications
- Real-time polling every 30 seconds

**Props:**
- `userId`: Required - User ID to fetch notifications for

**Usage in App.jsx:**
```jsx
import NotificationBell from './components/NotificationBell';

// In your navbar/header
<NotificationBell userId={localStorage.getItem('userId')} />
```

---

### 2. AppointmentBooking.jsx & AppointmentBooking.css
**Location:** `clinicflow-frontend/src/components/`

**Features:**
- Book appointments with service, provider, and room selection
- Automatically sends notification when appointment is booked
- Form validation
- Auto-fill patient ID if user is a patient
- Success/error messages

**Usage in App.jsx:**
```jsx
import AppointmentBooking from './components/AppointmentBooking';

// In your routes
<Route path="/booking" element={<AppointmentBooking />} />
```

---

### 3. NotificationTemplateManager.jsx & NotificationTemplateManager.css
**Location:** `clinicflow-frontend/src/components/`

**Features:**
- Admin-only component for managing notification templates
- Create, edit, delete templates
- Support for multiple channels (Email, SMS, In-App, Push)
- Template variables with JSON configuration
- Enable/disable templates
- Status badges showing active/inactive templates

**Usage in App.jsx:**
```jsx
import NotificationTemplateManager from './components/NotificationTemplateManager';

// In your admin routes
<Route path="/admin/templates" element={<NotificationTemplateManager />} />
```

---

## Integration Steps

### Step 1: Update App.jsx
Add the notification bell to your navbar and routes for booking and templates:

```jsx
import NotificationBell from './components/NotificationBell';
import AppointmentBooking from './components/AppointmentBooking';
import NotificationTemplateManager from './components/NotificationTemplateManager';

function App() {
  const userId = localStorage.getItem('userId');
  const userRole = localStorage.getItem('userRole');

  return (
    <div>
      {/* Navbar */}
      <nav className="navbar">
        <div className="navbar-content">
          {/* ... other navbar items ... */}
          {userId && <NotificationBell userId={userId} />}
        </div>
      </nav>

      {/* Routes */}
      <Routes>
        {/* ... existing routes ... */}
        <Route path="/booking" element={<AppointmentBooking />} />
        
        {userRole === 'ADMIN' && (
          <Route path="/admin/templates" element={<NotificationTemplateManager />} />
        )}
      </Routes>
    </div>
  );
}
```

### Step 2: Create Notification Templates (Admin)
1. Login as Admin
2. Navigate to `/admin/templates`
3. Click "+ Create New Template"
4. Fill in the template details:

**Example: Appointment Confirmation Email**
```
Channel: EMAIL
Subject: Appointment Confirmation
Body Template: 
"Dear {patientName},

Your appointment has been confirmed with Dr. {doctorName} on {appointmentDate} at {appointmentTime}.

Location: {location}
Duration: {duration} minutes

If you need to reschedule, please call us at least 24 hours in advance.

Thank you!"

Variables JSON:
{
  "patientName": "string",
  "doctorName": "string",
  "appointmentDate": "date",
  "appointmentTime": "time",
  "location": "string",
  "duration": "number"
}
```

### Step 3: How Notifications Are Sent

**When a Patient Books an Appointment:**
1. Patient fills appointment booking form
2. System creates appointment in database
3. System sends notification with:
   - `userId`: Patient's ID
   - `appointmentId`: Created appointment ID
   - `templateId`: Default template ID (1)
   - `channel`: EMAIL
   - `status`: SENT

**Flow:**
```
Appointment Booking Form
    ↓
Create Appointment (Backend)
    ↓
Send Notification with Template
    ↓
Notification appears in Patient's Bell
    ↓
Patient sees notification dropdown
```

---

## Backend Endpoints Used

### Notification Endpoints
```
GET  /api/notifications/user/{userId}           - Get user's notifications
PUT  /api/notifications/{notificationId}        - Mark as read/update
DELETE /api/notifications/{notificationId}      - Delete notification
POST /api/notifications                         - Create notification
```

### Appointment Endpoints
```
POST /api/appointments                          - Create appointment
GET  /api/services                              - List services
GET  /api/providers                             - List providers
GET  /api/rooms                                 - List rooms
```

### Notification Template Endpoints (Admin)
```
GET    /api/admin/notification-templates        - Get all templates
POST   /api/admin/notification-templates        - Create template
GET    /api/admin/notification-templates/{id}   - Get template by ID
PUT    /api/admin/notification-templates/{id}   - Update template
DELETE /api/admin/notification-templates/{id}   - Delete template
GET    /api/admin/notification-templates/active/all      - Get active templates
GET    /api/admin/notification-templates/active/channel/{channel} - Get active by channel
```

---

## Notification Workflow

### 1. Admin Creates Template
Admin defines notification templates with variables (e.g., patient name, appointment date)

### 2. Patient Books Appointment
- Selects service, provider, date/time
- System creates appointment
- System creates notification with template reference
- Notification sent to patient's inbox

### 3. Patient Receives Notification
- Bell icon shows unread count
- Notification appears in dropdown
- Patient can mark as read or delete
- Notification persisted in database

### 4. Notification Status
- **SENT**: Initial status when created
- **READ**: After patient marks as read
- Can be deleted by user

---

## Important Notes

1. **Template ID Default**: Currently using template ID 1. You should either:
   - Create a default template with ID 1, OR
   - Modify AppointmentBooking to select template dynamically

2. **Real-time Updates**: Currently using polling (every 30 seconds). For real-time notifications, consider:
   - WebSockets
   - Server-Sent Events (SSE)
   - Push notifications

3. **Email Sending**: Current system stores notifications but doesn't actually send emails. To implement:
   - Add email service (JavaMail, SendGrid, etc.)
   - Integrate with Spring Mail
   - Send when notification status is SENT

4. **Variable Substitution**: Templates support `{variable}` syntax but you need to implement actual substitution:
   - Parse template body
   - Replace variables with actual values
   - Send formatted message

5. **Permissions**: 
   - Only admins can manage templates
   - Patients see only their notifications
   - Ensure role-based access control in backend

---

## Testing the System

### 1. Create a Notification Template
```bash
curl -X POST http://localhost:9090/api/admin/notification-templates \
  -H "Content-Type: application/json" \
  -d '{
    "channel": "EMAIL",
    "subject": "Appointment Confirmed",
    "bodyTemplate": "Dear {patientName}, your appointment is confirmed",
    "variablesJson": "{\"patientName\": \"string\"}",
    "active": true
  }'
```

### 2. Book an Appointment (triggers notification)
Visit `/booking` and fill the form

### 3. Check Patient's Notifications
Click the notification bell icon or visit `/notifications`

---

## Customization Options

### Styling
- Modify CSS files to match your theme
- Update colors, fonts, spacing in .css files

### Features to Add
- Email/SMS actual delivery
- Real-time notifications (WebSocket)
- Notification preferences (which types to receive)
- Notification history/archive
- Notification scheduling

### Extensions
- Add notification templates for other events (cancellation, reminder, etc.)
- Implement notification retries
- Add analytics/logs for notification delivery
