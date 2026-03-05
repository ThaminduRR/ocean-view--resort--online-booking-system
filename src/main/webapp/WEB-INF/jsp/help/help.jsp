<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.oceanview.resort.util.SessionUtil" %>
<%@ page import="com.oceanview.resort.model.User" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Help - Ocean View Resort</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
</head>
<body>
    <%
        User user = SessionUtil.getCurrentUser(request);
    %>

    <div class="header">
        <h1><a href="<%= request.getContextPath() %>/dashboard" class="brand-link">Ocean View Resort</a></h1>
        <div>
            <span><%= user.getFullName() != null ? user.getFullName() : user.getUsername() %></span>
            <a href="<%= request.getContextPath() %>/dashboard">Dashboard</a>
            <a href="<%= request.getContextPath() %>/login?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <a href="<%= request.getContextPath() %>/dashboard" class="back-link">← Back to Dashboard</a>

        <div class="page-header">
            <h1>Help & Documentation</h1>
            <p>Welcome to the Ocean View Resort Room Reservation System</p>
        </div>

        <div class="help-section">
            <h2> System Overview</h2>
            <p>The Ocean View Resort Room Reservation System is a comprehensive web-based application designed to manage hotel room reservations efficiently. This system allows staff to create, view, modify, and cancel room reservations, calculate bills, and generate reports.</p>

            <div class="feature-grid">
                <div class="feature-card">
                    <div class="icon"></div>
                    <h4>Secure Login</h4>
                    <p>Password protected access with role-based permissions</p>
                </div>
                <div class="feature-card">
                    <div class="icon"></div>
                    <h4>Easy Reservations</h4>
                    <p>Quick booking creation with real-time availability check</p>
                </div>
                <div class="feature-card">
                    <div class="icon"></div>
                    <h4>Bill Calculation</h4>
                    <p>Automatic billing with tax calculation</p>
                </div>
                <div class="feature-card">
                    <div class="icon"></div>
                    <h4>Reports</h4>
                    <p>View occupancy and revenue statistics</p>
                </div>
            </div>
        </div>

        <div class="help-section">
            <h2> Getting Started</h2>

            <h3>1. Logging In</h3>
            <div class="step">
                <strong>Step 1:</strong> Navigate to the login page and enter your username and password.<br>
                <strong>Step 2:</strong> Click "Sign In" to access the dashboard.<br>
                <strong>Step 3:</strong> Upon successful login, you will be redirected to the main dashboard.
            </div>

            <h3>2. Creating a New Reservation</h3>
            <div class="step">
                <strong>Step 1:</strong> Click "New Reservation" from the dashboard or navigation menu.<br>
                <strong>Step 2:</strong> Fill in the guest information (name, contact, email, address).<br>
                <strong>Step 3:</strong> Select the room type from the dropdown. Room details and rates will be displayed.<br>
                <strong>Step 4:</strong> Choose check-in and check-out dates. The system will calculate the number of nights.<br>
                <strong>Step 5:</strong> Enter the number of guests and any special requests.<br>
                <strong>Step 6:</strong> Click "Create Reservation" to complete the booking.
            </div>

            <h3>3. Viewing Reservations</h3>
            <div class="step">
                <strong>Step 1:</strong> Click "Reservations" from the navigation menu.<br>
                <strong>Step 2:</strong> You will see a list of all reservations with their status.<br>
                <strong>Step 3:</strong> Click "View" on any reservation to see full details.<br>
                <strong>Step 4:</strong> From the detail view, you can edit, view bill, or cancel the reservation.
            </div>

            <h3>4. Searching Reservations</h3>
            <div class="step">
                <strong>Step 1:</strong> Go to the Reservations list page.<br>
                <strong>Step 2:</strong> Use the search form to find by Reservation ID, Guest Name, or Contact Number.<br>
                <strong>Step 3:</strong> You can also filter by status (Confirmed, Checked In, Checked Out, Cancelled).
            </div>

            <h3>5. Generating Bills</h3>
            <div class="step">
                <strong>Step 1:</strong> View a reservation from the list.<br>
                <strong>Step 2:</strong> Click "View Bill" to see the detailed bill.<br>
                <strong>Step 3:</strong> The bill shows room charges, tax, and total amount.<br>
                <strong>Step 4:</strong> Click "Print Bill" to get a printable version.
            </div>
        </div>

        <div class="help-section">
            <h2> User Roles & Permissions</h2>
            <ul>
                <li><strong>Admin:</strong> Full access to all features including user management and reports.</li>
                <li><strong>Manager:</strong> Can manage reservations, view reports, and access dashboard statistics.</li>
                <li><strong>Receptionist:</strong> Can create, view, and edit reservations; generate bills.</li>
            </ul>
        </div>

        <div class="help-section">
            <h2> Tips & Best Practices</h2>
            <ul>
                <li><strong>Check Availability:</strong> Always verify room availability before creating a reservation.</li>
                <li><strong>Validate Dates:</strong> Ensure check-out date is after check-in date.</li>
                <li><strong>Guest Information:</strong> Collect accurate contact details for booking confirmations.</li>
                <li><strong>Special Requests:</strong> Note any special requirements in the requests field.</li>
                <li><strong>Billing:</strong> Review bills before final checkout to ensure accuracy.</li>
            </ul>
        </div>

        <div class="help-section">
            <h2> Security Features</h2>
            <p>The system implements several security measures:</p>
            <ul>
                <li><strong>Password Hashing:</strong> All passwords are securely hashed using BCrypt.</li>
                <li><strong>Session Management:</strong> Sessions automatically timeout after 30 minutes of inactivity.</li>
                <li><strong>Input Validation:</strong> All form inputs are validated to prevent invalid data entry.</li>
                <li><strong>Role-Based Access:</strong> Users can only access features based on their assigned role.</li>
            </ul>
        </div>

        <div class="help-section">
            <h2> Frequently Asked Questions</h2>

            <h3>Q: What should I do if I forget my password?</h3>
            <p>A: Please contact the system administrator to reset your password.</p>

            <h3>Q: Can I modify a reservation after it's created?</h3>
            <p>A: Yes, you can edit reservations that are in "Confirmed" or "Checked In" status. Checked-out or cancelled reservations cannot be modified.</p>

            <h3>Q: How is the total amount calculated?</h3>
            <p>A: Total = (Room Rate × Number of Nights) + 10% Tax. Discounts are applied to the subtotal before tax if applicable.</p>

            <h3>Q: What happens when I cancel a reservation?</h3>
            <p>A: The reservation status is changed to "Cancelled" and it will no longer appear in active reservations. Cancellations are permanent.</p>

            <h3>Q: How do I print a bill?</h3>
            <p>A: View the reservation, click "View Bill", then click the "Print Bill" button. Use your browser's print dialog to save as PDF or print to a printer.</p>
        </div>

        <div class="contact-info">
            <h3> Need More Help?</h3>
            <p>Contact the system administrator or IT support team.</p>
            <p><strong>Email:</strong> support@oceanview.com</p>
            <p><strong>Phone:</strong> +94 91 2234567</p>
            <p><strong>Location:</strong> Ocean View Resort, Galle, Sri Lanka</p>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

