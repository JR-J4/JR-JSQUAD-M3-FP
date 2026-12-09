package ua.com.javarush.jsquad.m3.andrii.repository;

import ua.com.javarush.jsquad.m3.andrii.model.Choice;
import ua.com.javarush.jsquad.m3.andrii.model.EndingType;
import ua.com.javarush.jsquad.m3.andrii.model.QuestNode;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class QuestRepository {
    // Ідентифікатор початкового вузла квесту (винесено в константу, щоб не дублювати рядок у коді)
     public static final String START_NODE_ID = "start";

    // Єдиний екземпляр репозиторію (патерн Singleton), створюється один раз під час завантаження класу
   private static final QuestRepository INSTANCE = new QuestRepository();

    // Сховище всіх сцен квесту: ключ — унікальний id вузла, значення — сам об'єкт QuestNode
    private final Map<String,QuestNode> nodes = new HashMap<>();

   // Приватний конструктор забороняє створювати копії репозиторію через new QuestRepository() ззовні
    private QuestRepository(){
        initQuest();
    }
    // Точка доступу до єдиного екземпляра репозиторію для сервлетів та тестів
    public static QuestRepository getInstance() {
        return INSTANCE;
    }
    // Повертає стартову сцену гри
    public QuestNode getStartNode() {
        return nodes.get(START_NODE_ID);
    }

    // Безпечно шукає сцену за її id; якщо передано null або неіснуючий id — повертає порожній Optional
    public Optional<QuestNode> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(nodes.get(id));
    }
    // Повертає карту всіх вузлів тільки для читання (захищає внутрішню мапу від випадкових змін ззовні)
    public Map<String, QuestNode> getAllNodes() {
        return Collections.unmodifiableMap(nodes);
    }
    // Допоміжний метод для зручного додавання зібраного вузла у мапу за його id
    private void addNode(QuestNode node){
        nodes.put(node.getId(), node);
    }

    // Ініціалізує всі вузли сюжету та зв'язує їх між собою через nextNodeId у варіантах вибору
    private void initQuest() {
        // Стартова точка експедиції
        addNode(QuestNode.builder()
                .id(START_NODE_ID)
                .text("Експедиція висадилася на краю непрохідних джунглів Амазонії. У руках у тебе стара карта, що веде до загубленого міста Ельдорадо. Попереду каламутна річка з підготовленим дерев'яним човном та вузька стежка, яка губиться в густих заростях. Як почнеш шлях?")
                .choice(new Choice("Спустити човен на воду й поплисти проти течії", "river_fork"))
                .choice(new Choice("Пробиватися пішки давньою стежкою крізь джунглі", "jungle_path"))
                .build());

        // Гілка річки: розвилка
        addNode(QuestNode.builder()
                .id("river_fork")
                .text("Човен упевнено йде проти течії, але попереду річка роздвоюється: ліворуч чути гуркіт бурхливих порогів, а праворуч русло завертає у тихий туманний рукав, обплетений ліанами.")
                .choice(new Choice("Ризикнути й пройти пороги на веслах", "rapids_defeat"))
                .choice(new Choice("Звернути у тихий туманний рукав", "stone_pier"))
                .build());

        // Гілка річки: поразка на порогах
        addNode(QuestNode.builder()
                .id("rapids_defeat")
                .text("Бурхливий потік кидає човен на гострі валуни. Судно розбито, карта й припаси пішли на дно. Вибравшись на берег без спорядження, ти змушений припинити пошуки. Поразка!")
                .endingType(EndingType.DEFEAT)
                .build());

        // Гілка річки: кам'яний причал
        addNode(QuestNode.builder().
                id("stone_pier")
                .text("Туман розсіюється, і ти бачиш напівзруйнований кам'яний причал, вкритий мохом. Від нього вглиб скель ведуть сходи до брами із зображенням сонця.")
                .choice(new Choice("Причалити й піднятися до сонячної брами", "sun_gate"))
                .choice(new Choice("Плисти далі водою, не виходячи на берег", "swamp_defeat"))
                        .build());

        // Гілка річки: поразка на болотах
        addNode(QuestNode.builder()
                .id("swamp_defeat")
                .text("Рукав річки виводить у безкраї тхнучі трясовини, де течія зовсім зникає, а весла грузнуть у мулі. Експедиція заблукала в болотах. Поразка!")
                .endingType(EndingType.DEFEAT)
                .build());

        // Гілка джунглів: кам'яний ідол
        addNode(QuestNode.builder()
                .id("jungle_path")
                .text("За кілька годин шляху крізь ліани ти виходиш до давнього кам'яного ідола. У його основі видно два символи — Ягуар і Сонце, а поруч стежка спускається у темну ущелину.")
                .choice(new Choice("Повернути диск із символом Сонця", "sun_gate"))
                .choice(new Choice("Не чіпати ідола й спуститися у темну ущелину", "quicksand_defeat"))
                .build());

        // Гілка джунглів: поразка у пливучих пісках
        addNode(QuestNode.builder()
                .id("quicksand_defeat")
                .text("На дні ущелини стежка обривається, і земля під ногами перетворюється на пливучі піски. Ледве вибравшись за допомогою мотузки, ти втрачаєш наплічник із картою та компасом. Поразка!")
                .endingType(EndingType.DEFEAT)
                .build());

        // Спільна точка обох маршрутів перед фіналом: сонячна брама
        addNode(QuestNode.builder()
                .id("sun_gate")
                .text("Перед тобою масивна кам'яна брама Ельдорадо. На вівтарі висічена загадка: «Що освітлює шлях у джунглях, але зникає з настанням ночі?»")
                .choice(new Choice("Натиснути на золотий барельєф Сонця", "eldorado_victory"))
                .choice(new Choice("Спробувати зламати браму ломом", "trap_defeat"))
                .build());

        // Фінальна гілка: поразка від пастки
        addNode(QuestNode.builder()
                .id("trap_defeat")
                .text("Спрацьовує давній захисний механізм: кам'яні плити перекривають прохід, а коридор починає засипати піском. Доводиться терміново тікати назад у джунглі. Поразка!")
                .endingType(EndingType.DEFEAT)
                .build());

        // Фінальна гілка: перемога
        addNode(QuestNode.builder()
                .id("eldorado_victory")
                .text("Важкі плити зі скреготом розходяться в боки! За брамою відкривається сяюча золотими куполами долина загубленого Ельдорадо. Експедиція завершилася тріумфом! Перемога!")
                .endingType(EndingType.VICTORY)
                .build());

    }

}
