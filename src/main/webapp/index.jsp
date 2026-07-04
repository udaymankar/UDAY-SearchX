<%@ page contentType="text/html;charset=UTF-8" %>
<%
    // Redirect to /search if already logged in, otherwise to /login
    if (session.getAttribute("userId") != null) {
        response.sendRedirect(request.getContextPath() + "/search");
    } else {
        response.sendRedirect(request.getContextPath() + "/login");
    }
%>
