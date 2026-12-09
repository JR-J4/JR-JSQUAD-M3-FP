package ua.com.javarush.jsquad.m3.andrii.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ua.com.javarush.jsquad.m3.andrii.model.QuestNode;
import ua.com.javarush.jsquad.m3.andrii.repository.QuestRepository;


import java.io.IOException;
    // реєструємо сервлет одразу за двома адресами — "/quest" та "/welcome" у веб-контейнері (Tomcat)
 @WebServlet(urlPatterns = {"/quest", "/welcome"})

    // Клас-контролер: приймає запити браузера, оновлює стан у сесії та передає дані на JSP

public class QuestServlet extends HttpServlet {

     // Отримуємо єдиний екземпляр репозиторію з усіма вузлами сюжету

        private final QuestRepository repository = QuestRepository.getInstance();

        // Перевизначаємо метод doGet для обробки GET-запитів
       @Override
        // Сигнатура методу doGet з винятками сервлета та вводу-виводу

        protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
           //  якщо запит прийшов на "/welcome", відкриваємо вітальну сторінку
           if("/welcome".equals(req.getServletPath())) {
               //передаємо керування welcome.jsp і одразу виходимо з методу
               req.getRequestDispatcher("/WEB-INF/jsp/welcome.jsp").forward(req, resp);
               return;
           }
  // Отримуємо поточну сесію гравця (або створюємо нову, якщо її ще немає)
           HttpSession session = req.getSession();

           // Дістаємо поточну сцену із сесії та приводимо тип Object до QuestNode

        QuestNode currentNode = (QuestNode) session.getAttribute("currentNode");
           // Перевіряємо, чи гравець зайшов уперше і в сесії ще немає сцени
           if (currentNode == null) {
               // Беремо стартовий вузол квесту з репозиторію
               currentNode = repository.getStartNode();
               // Зберігаємо стартову сцену в сесію для наступних запитів
               session.setAttribute("currentNode" , currentNode);

               // ``збільшуємо лічильник зіграних ігор при першому старті квесту
               incrementGamesCount(session);

           }


        // Кладємо поточну сцену в request, щоб JSP міг звернутися до неї як ${node}
        req.setAttribute("node" , currentNode);
        // Передаємо керування JSP-сторінці без зміни URL у браузері
       req.getRequestDispatcher("/WEB-INF/jsp/quest.jsp").forward(req, resp);
    }
// Перевизначаємо метод doPost для обробки POST-запитів (кліки по кнопках)
@Override

// Сигнатура методу doPost з винятком вводу-виводу
protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    // Встановлюємо кодування UTF-8, щоб кирилиця в параметрах не псувалась
    req.setCharacterEncoding("UTF-8");
    // дістаємо сесію в змінну session, щоб зручно оновлювати атрибути
  HttpSession session = req.getSession();

// Перевіряємо, чи прийшов параметр action зі значенням "restart"
    if ("restart".equals(req.getParameter("action") )) {
        //  оновлюємо поточний вузол на стартовий через змінну session
        session.setAttribute("currentNode", repository.getStartNode());
// збільшуємо лічильник зіграних ігор
        incrementGamesCount(session);

        resp.sendRedirect(req.getContextPath() + "/quest");
        return;
    }

    String nextNodeId = req.getParameter("nextNodeId");

    // Шукаємо вузол за nextNodeId у репозиторії через Optional
    //записуємо обраний вузол у сесію через змінну session

    repository.findById(nextNodeId).ifPresent(node -> session.setAttribute("currentNode", node));

    // Робимо редирект на "/quest" (патерн PRG), щоб браузер при оновленні сторінки не надіслав POST-запит вдруге
    resp.sendRedirect(req.getContextPath() + "/quest");
}
        // допоміжний метод для безпечного інкременту лічильника ігор у сесії
private void  incrementGamesCount(HttpSession session){
    // читаємо поточне значення лічильника (може бути null для нової сесії)
           Integer gamesCount = (Integer) session.getAttribute("gamesCount");
    // якщо ігор ще не було — ставимо 1, інакше додаємо 1 та зберігаємо в сесію
           session.setAttribute("gamesCount",(gamesCount == null) ? 1: gamesCount + 1);
}


}

