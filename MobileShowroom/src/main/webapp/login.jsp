<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.showroom.util.Inputs" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - TILLU GADGETS 📱</title>
    <!-- Include Google Fonts for modern typography -->
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700;800&display=swap" rel="stylesheet">
    <!-- Include FontAwesome for icons -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: 'Inter', sans-serif;
        }

        body {
            /* Full-screen gradient background: Dark blue + purple + pink gradient blend */
            background: radial-gradient(circle at top left, #1a0b2e 0%, #4a154b 50%, #8a2387 100%);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            position: relative;
            overflow: hidden;
            color: #ffffff;
        }

        /* Smooth radial lighting effect */
        body::before {
            content: '';
            position: absolute;
            top: -50%;
            left: -50%;
            width: 200%;
            height: 200%;
            background: radial-gradient(circle, rgba(233, 64, 87, 0.15) 0%, transparent 60%);
            animation: pulse-glow 8s infinite alternate;
            z-index: 0;
        }

        @keyframes pulse-glow {
            0% { transform: scale(1); opacity: 0.5; }
            100% { transform: scale(1.1); opacity: 1; }
        }

        /* Main Header */
        .brand-header {
            position: absolute;
            top: 40px;
            text-align: center;
            width: 100%;
            z-index: 2;
        }

        .brand-header h1 {
            font-size: 2.8rem;
            font-weight: 800;
            /* Gradient text (purple to pink) */
            background: linear-gradient(135deg, #e0aaff, #ff7eb3);
            -webkit-background-clip: text;
            background-clip: text;
            -webkit-text-fill-color: transparent;
            /* Slight glow effect */
            text-shadow: 0 0 20px rgba(255, 126, 179, 0.4);
            letter-spacing: 2px;
            animation: fade-in-down 1s ease-out;
        }

        /* Login Card */
        .login-card {
            /* Centered glassmorphism login card */
            background: rgba(255, 255, 255, 0.05); /* Semi-transparent background */
            backdrop-filter: blur(15px); /* Blur effect */
            -webkit-backdrop-filter: blur(15px);
            border-radius: 24px; /* Rounded corners */
            border: 1px solid rgba(255, 255, 255, 0.1); /* Soft border */
            box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2), 
                        inset 0 0 0 1px rgba(255, 255, 255, 0.05); /* slight glow */
            padding: 45px 50px;
            width: 100%;
            max-width: 420px;
            z-index: 10;
            text-align: center;
            /* Fade-in login card */
            animation: fade-in-up 1s ease-out forwards;
            opacity: 0;
            transform: translateY(30px);
        }

        @keyframes fade-in-up {
            to { opacity: 1; transform: translateY(0); }
        }
        @keyframes fade-in-down {
            from { opacity: 0; transform: translateY(-20px); }
            to { opacity: 1; transform: translateY(0); }
        }

        /* Card Content */
        .lock-icon {
            font-size: 3rem;
            color: #ff7eb3;
            margin-bottom: 15px;
            filter: drop-shadow(0 0 15px rgba(255, 126, 179, 0.5));
        }

        .login-card h2 {
            font-size: 1.8rem;
            font-weight: 600;
            margin-bottom: 35px;
            color: #ffffff;
            letter-spacing: 1px;
        }

        .error-msg {
            background: rgba(255, 75, 75, 0.15);
            border-left: 4px solid #ff4b4b;
            color: #ffb3b3;
            padding: 10px 15px;
            margin-bottom: 25px;
            border-radius: 4px;
            font-size: 0.9rem;
            text-align: left;
        }

        /* Input Fields */
        .form-group {
            position: relative;
            margin-bottom: 28px;
            text-align: left;
        }

        .form-group i {
            position: absolute;
            left: 15px;
            top: 50%;
            transform: translateY(-50%);
            color: rgba(255, 255, 255, 0.5);
            font-size: 1.1rem;
            transition: color 0.3s ease;
        }

        .form-control {
            width: 100%;
            padding: 15px 15px 15px 45px;
            background: transparent; /* Transparent input */
            border: none;
            border-bottom: 2px solid rgba(255, 255, 255, 0.2); /* bottom border */
            outline: none;
            color: #ffffff;
            font-size: 1rem;
            transition: all 0.3s ease; /* Focus glow, smooth transitions */
        }

        .form-control::placeholder {
            color: rgba(255, 255, 255, 0.4);
        }

        .form-control:focus {
            border-bottom: 2px solid #ff7eb3;
            background: rgba(255, 255, 255, 0.03);
            border-radius: 8px 8px 0 0;
            box-shadow: 0 10px 15px -10px rgba(255, 126, 179, 0.2);
        }

        .form-control:focus + i, 
        .form-control:valid + i {
            color: #ff7eb3;
        }

        /* Button */
        .btn-login {
            width: 100%;
            padding: 16px;
            margin-top: 10px;
            /* Gradient button: Purple → Pink */
            background: linear-gradient(135deg, #8a2387, #e94057, #f27121);
            background-size: 200% auto;
            border: none;
            border-radius: 50px; /* Rounded corners */
            color: white;
            font-size: 1.1rem;
            font-weight: 700;
            cursor: pointer;
            text-transform: uppercase;
            letter-spacing: 1.5px;
            /* Hover animation: Slight scale-up, Glow effect */
            transition: all 0.4s ease;
            box-shadow: 0 5px 15px rgba(233, 64, 87, 0.4);
            position: relative;
            overflow: hidden;
        }

        .btn-login:hover {
            background-position: right center;
            transform: scale(1.03); /* scale-up */
            box-shadow: 0 10px 25px rgba(233, 64, 87, 0.6); /* glow effect */
        }

        /* Button click ripple effect */
        .btn-login:active {
            transform: scale(0.98);
        }

        /* Extra Elements */
        .extra-links {
            margin-top: 25px;
            text-align: center;
        }

        .forgot-password {
            color: rgba(255, 255, 255, 0.5);
            text-decoration: none;
            font-size: 0.95rem;
            transition: color 0.3s ease;
        }

        .forgot-password:hover {
            color: #ff7eb3;
            text-decoration: underline;
        }

        /* Responsiveness */
        @media (max-width: 480px) {
            .brand-header h1 {
                font-size: 2rem;
            }
            .login-card {
                padding: 40px 30px;
                border-radius: 20px;
                margin: 0 20px;
            }
        }
    </style>
</head>
<body>

    <div class="brand-header">
        <h1>TILLU GADGETS 📱</h1>
    </div>

    <div class="login-card">
        <div class="lock-icon">
            <i class="fa-solid fa-shield-halved"></i>
        </div>
        <h2>Admin Login</h2>

        <% 
            String error = request.getParameter("error"); 
            if(error != null) {
        %>
            <div class="error-msg"><i class="fa-solid fa-circle-exclamation" style="margin-right: 8px;"></i><%= Inputs.escape(error) %></div>
        <% } %>

        <form action="LoginServlet" method="POST">
                <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
            <div class="form-group">
                <input type="text" name="username" id="username" class="form-control" placeholder="Username" required autocomplete="off">
                <i class="fa-regular fa-user"></i>
            </div>
            
            <div class="form-group">
                <input type="password" name="password" id="password" class="form-control" placeholder="Password" required>
                <i class="fa-solid fa-lock"></i>
            </div>

            <button type="submit" class="btn-login">Login</button>
        </form>

        <div class="extra-links">
            <p class="forgot-password">Contact your showroom administrator for password assistance.</p>
            <% if (com.showroom.util.DBConnection.isDemo()) { %><p>Local demo mode: use sample data only. Email delivery is disabled.</p><% } %>
        </div>
    </div>

</body>
</html>
