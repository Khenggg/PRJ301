<%-- Welcome file: forward thẳng sang AuthController để redirect login --%>
    <%@page contentType="text/html" pageEncoding="UTF-8" %>
        <jsp:forward page="/MainController">
            <jsp:param name="controller" value="AuthController" />
        </jsp:forward>