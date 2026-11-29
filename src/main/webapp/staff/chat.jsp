<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="common/staff-header.jsp" />

<c:set var="chatApiUrl" value="${pageContext.request.contextPath}/staff/chat" scope="request" />
<jsp:include page="../common/chat-workspace.jsp" />

<jsp:include page="common/staff-footer.jsp" />
