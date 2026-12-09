<%@ page contentType = "text/html; charset=UTF-8" language ="java" %>
<%@ taglib prefix ="c" uri="jakarta.tags.core"%>
<html>
<head>
   <title>Пошуки Ельдорадо — Вступ</title>
</head>
<body>
    <h1>Пошуки Ельдорадо — Вступ</h1>
    <p>
         Ти — дослідник, який вирушив у глибини непрохідних джунглів Амазонки в пошуках легендарного золотого міста Ельдорадо.
         Стародавня карта обривається на межі незвіданих земель, а попереду — небезпечні стежки, загадки джунглів і рішення,
         від яких залежить твоє життя та успіх експедиції.
    </p>
     <p>Чи зможеш ти дістатися мети і повернутися живим?</p>

    <form method="get" action="${pageContext.request.contextPath}/quest">
        <button type="submit">Почати гру</button>
    </form>
</body>
</html>























