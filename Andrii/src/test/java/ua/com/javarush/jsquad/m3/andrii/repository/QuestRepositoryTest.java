package ua.com.javarush.jsquad.m3.andrii.repository;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Імпортуємо колекції та Optional для перевірок графа й пошуку за id
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

// Імпортуємо моделі вибору, типу фіналу та вузла квесту

import ua.com.javarush.jsquad.m3.andrii.model.Choice;
import ua.com.javarush.jsquad.m3.andrii.model.EndingType;
import ua.com.javarush.jsquad.m3.andrii.model.QuestNode;


public class QuestRepositoryTest {

    // Отримуємо єдиний екземпляр репозиторію (Singleton) для всіх тестів

    private final QuestRepository repository = QuestRepository.getInstance();

    // Тест 1: перевіряємо, що стартовий вузол існує, має правильний id і варіанти вибору
    @Test
    void startNodeHasChoices() {
        // Дістаємо початковий вузол квесту
        QuestNode start = repository.getStartNode();
        // Перевіряємо, що стартовий вузол не дорівнює null
        assertNotNull(start);
        // Перевіряємо збіг id стартового вузла з константою START_NODE_ID
        assertEquals(QuestRepository.START_NODE_ID, start.getId());
        // Перевіряємо, що гравець може зробити принаймні один вибір на старті
        assertFalse(start.getChoices().isEmpty());

    }

    // Тест 2: перевіряємо, що кожен перехід Choice веде в існуючий вузол графа
    @Test
    void choicesLeadToExistingNodes() {
        // Перебираємо всі вузли, які є у репозиторії
        for (QuestNode node : repository.getAllNodes().values()) {
            // Перебираємо всі кнопки вибору в поточному вузлі
            for (Choice choice : node.getChoices()) {
                // Перевіряємо, що цільовий вузол за targetNodeId реально існує
                assertTrue(
                        repository.findById(choice.getNextNodeId()).isPresent(),
                        // Пояснення помилки, якщо в targetNodeId є помилка або неіснуючий id
                        "Не знайдено цільову сцену '" + choice.getNextNodeId() + " ' із вузла '" + node.getId() + "'"
                );

            }
        }

    }

    // Тест 3: перевіряємо, що фінальні вузли не містять подальших варіантів вибору
    @Test
    void endingsHaveNoChoices() {
        // Проходимо по всіх вузлах репозиторію
        for (QuestNode node : repository.getAllNodes().values()) {
            // Якщо endingType задано, вузол є фіналом (перемога або поразка)
            if (node.isEnding()) {
                // Фінальний екран не повинен мати кнопок переходу в наступні сцени
                assertTrue(
                        // isEmpty() повертає true, коли список виборів порожній
                        node.getChoices().isEmpty(),
                        // Повідомлення про помилку, якщо у фіналу залишилися вибори
                        "У фінального вузла '" + node.getId() + "' не повинно бути варіантів вибору"
                );
            }
        }

    }

    // Тест 4: перевіряємо пошук за id — існуючий вузол знаходиться, а неіснуючий повертає порожній Optional
    @Test
    void findByIdWorksProperly() {
        // Шукаємо вузол за відомим стартовим id
        Optional<QuestNode> found = repository.findById(QuestRepository.START_NODE_ID);
        // Перевіряємо, що Optional не порожній
        assertTrue(found.isPresent());
        // Перевіряємо, що знайдено саме стартовий вузол
        assertEquals(QuestRepository.START_NODE_ID, found.get().getId());
        // Шукаємо вузол за id, якого точно немає в репозиторії
        Optional<QuestNode> missing = repository.findById(("non_existent_node_999"));
        // Перевіряємо, що результат порожній (isEmpty() == true)
        assertTrue((missing.isEmpty()));
    }

    // Тест 5: перевіряємо наявність обох типів фіналів (VICTORY і DEFEAT)
    @Test
    void endingsExist() {
        boolean hasVictory = false;
        boolean hasDefeat = false;
// Проходимо по всіх вузлах у репозиторії
        for (QuestNode node : repository.getAllNodes().values()) {
            EndingType ending = node.getEndingType();
            if (ending == EndingType.VICTORY) {
                hasVictory = true;
            } else if (ending == EndingType.DEFEAT) {
                hasDefeat = true;
            }
        }
        // Перевіряємо, що в квесті є сценарій перемоги
        assertTrue(hasVictory, "У квесті має бути хоча б один фінал типу VICTORY");
        // Перевіряємо, що в квесті є сценарій поразки
        assertTrue(hasDefeat, "У квесті має бути хоча б один фінал типу DEFEAT");

    }

    // Тест 6: перевіряємо, що всі вузли репозиторію досяжні з графа переходів (немає «мертвих» сцен)
    @Test
    void allNodesAreReachable() {
        // Збираємо множину id усіх вузлів, куди можна потрапити через Choice
        Set<String> reachableNodeIds = new HashSet<>();
        // Стартовий вузол доступний від самого початку гри
        reachableNodeIds.add(QuestRepository.START_NODE_ID);
        // Додаємо всі цільові id із виборів кожного вузла
        for (QuestNode node : repository.getAllNodes().values()) {
            for (Choice choice : node.getChoices()) {
                reachableNodeIds.add(choice.getNextNodeId());
            }
        }

// Множина всіх ключів у репозиторії має збігатися з множиною досяжних вузлів
        assertEquals(repository.getAllNodes().keySet(), reachableNodeIds, "У квесті є недосяжні («мертві») вузли");

    }
}




