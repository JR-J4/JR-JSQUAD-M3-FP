package ua.com.javarush.jsquad.m3.andrii.model;

import lombok.Builder;
import lombok.Data;
import lombok.Singular;

import java.util.List;

// Генерує геттери, сеттери, equals, hashCode та toString
@Data
// Генерує внутрішній builder і метод QuestNode.builder() для покрокового створення об'єкта
@Builder
public class QuestNode {
    // Унікальний ідентифікатор сцени (наприклад, "start", "river_fork", "eldorado_victory")
  private String id;
    // Текст ситуації або події, який бачить гравець
  private String text;

    // Генерує в будівельнику метод .choice(...) для додавання варіантів по одному і захищає список від null
  @Singular
    private List<Choice> choices;

    // Зберігає значення EndingType.NONE, якщо .endingType(...) не викликали в будівельнику
  @Builder.Default
    private EndingType endingType = EndingType.NONE;

  // Повертає true, якщо поточний вузол є фінальним (endingType не дорівнює NONE: перемога або поразка)
  public boolean isEnding(){
      return endingType != EndingType.NONE;
  }


}

