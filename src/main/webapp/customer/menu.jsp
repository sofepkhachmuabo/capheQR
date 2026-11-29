<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%
    String qs = request.getQueryString();
    String target = request.getContextPath() + "/menu" + (qs != null && !qs.isEmpty() ? "?" + qs : "");
    response.sendRedirect(target);
%>
