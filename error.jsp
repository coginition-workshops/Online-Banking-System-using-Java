<%@ page isErrorPage="true" %>
<%@ page import="java.io.*" %>
<!DOCTYPE html>
<html>
<head><title>Error</title></head>
<body bgcolor='#F1F1FD'>
    <h3 align='center' style='color: #cc0000;'>An Error Occurred</h3>
    <p align='center'>We're sorry, but an unexpected error has occurred while processing your request.</p>
    <p align='center'>Please try again later or contact support if the problem persists.</p>
    <p align='center'><a href='login.html'>Return to Login</a></p>
    <%
    if (exception != null) {
        System.err.println("JSP Error: " + exception.getMessage());
        exception.printStackTrace();
    }
    %>
</body>
</html>
