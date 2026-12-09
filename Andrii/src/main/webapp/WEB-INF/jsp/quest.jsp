
<%@ page contentType ="text/html; charset=UTF-8" language ="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
   <title>Квест</title>
</head>
  <body>
<p><strong>Зіграно ігор:</strong> ${sessionScope.gamesCount}</p>
  <hr>
    <p>${node.text}</p>
      <form method ="post" action="${pageContext.request.contextPath}/quest">
        <c:choose>
          <c:when test="${node.ending}">
            <p>Фінал: ${node.endingType}</p>
            <button type= "submit" name="action" value="restart">Почати спочатку</button>
          </c:when>
          <c:otherwise>
            <c:forEach var = "choice" items = "${node.choices}">
             <button type = "submit" name = "nextNodeId" value = "${choice.nextNodeId}">
              ${choice.text}
              </button>
             </c:forEach>
            </c:otherwise>
          </c:choose>
         </form>
        </body>
       </html>

